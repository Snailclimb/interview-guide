package interview.guide.modules.interview.service;

import interview.guide.common.ai.LlmProviderRegistry;
import interview.guide.common.exception.BusinessException;
import interview.guide.common.exception.ErrorCode;
import interview.guide.common.model.AsyncTaskStatus;
import interview.guide.infrastructure.mapper.InterviewMapper;
import interview.guide.infrastructure.redis.InterviewSessionCache.CachedSession;
import interview.guide.infrastructure.redis.InterviewSessionCache;
import interview.guide.infrastructure.redis.RedisService;
import interview.guide.modules.auth.model.AccountPrincipal;
import interview.guide.modules.interview.listener.EvaluateStreamProducer;
import interview.guide.modules.interview.model.CreateInterviewRequest;
import interview.guide.modules.interview.model.InterviewAnswerEntity;
import interview.guide.modules.interview.model.InterviewQuestionDTO;
import interview.guide.modules.interview.model.InterviewReportDTO;
import interview.guide.modules.interview.model.InterviewSessionDTO.SessionStatus;
import interview.guide.modules.interview.model.InterviewSessionDTO;
import interview.guide.modules.interview.model.InterviewSessionEntity;
import interview.guide.modules.interview.model.SubmitAnswerRequest;
import interview.guide.modules.resume.model.ResumeEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.BeanUtils;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("文字面试的创建与进度一致性")
class InterviewSessionIdempotencyTest {

  @Mock private AccountPrincipal account;
  @Mock
  private InterviewQuestionService questionService;
  @Mock
  private AnswerEvaluationService evaluationService;
  @Mock
  private InterviewPersistenceService persistenceService;
  @Mock
  private InterviewSessionCache sessionCache;
  @Mock
  private EvaluateStreamProducer evaluateStreamProducer;
  @Mock
  private LlmProviderRegistry llmProviderRegistry;
  @Mock
  private RedisService redisService;

  private ObjectMapper objectMapper;
  private final InterviewMapper interviewMapper = Mappers.getMapper(InterviewMapper.class);
  private InterviewSessionService service;

  @BeforeEach
  void setUp() {
    objectMapper = new ObjectMapper();
    service = new InterviewSessionService(
        questionService,
        evaluationService,
        persistenceService,
        sessionCache,
        objectMapper,
        evaluateStreamProducer,
        llmProviderRegistry,
        redisService,
        interviewMapper
    );
  }

  private void executeLockedOperation() {
    when(redisService.executeWithLock(anyString(), anyLong(), anyLong(), any(), any()))
        .thenAnswer(invocation -> {
          RedisService.LockedOperation<?> operation = invocation.getArgument(4);
          return operation.execute();
        });
  }

  @Test
  @DisplayName("相同账号和请求编号从数据库恢复同一会话，不再次调用 LLM")
  void restoresExistingSessionByRequestId() {
    executeLockedOperation();
    String requestId = "request-20260803";
    String existingSessionId = "existing-session";
    InterviewQuestionDTO question = InterviewQuestionDTO.create(0, "什么是 JVM？", "JVM", "JVM");
    InterviewSessionEntity entity = new InterviewSessionEntity();
    entity.setSessionId(existingSessionId);
    entity.setRequestId(requestId);
    when(account.getUserId()).thenReturn(1L);
    when(persistenceService.ownsSession(1L, existingSessionId)).thenReturn(true);
    when(persistenceService.findByRequestId(1L, requestId)).thenReturn(Optional.of(entity));
    CachedSession cached = new CachedSession(
        existingSessionId,
        "",
        null,
        null,
        null,
        List.of(question),
        0,
        SessionStatus.CREATED,
        objectMapper
    );
    when(sessionCache.getSession(1L, existingSessionId)).thenReturn(Optional.of(cached));
    CreateInterviewRequest request = new CreateInterviewRequest(
        "",
        8,
        null,
        true,
        "glm",
        "java-backend",
        "mid",
        null,
        null,
        requestId
    );

    InterviewSessionDTO result = service.createSession(account, request, null);

    assertThat(result.sessionId()).isEqualTo(existingSessionId);
    verify(redisService).executeWithLock(
        eq("interview:create:1:" + requestId), anyLong(), anyLong(), any(), any());
    verify(questionService, never()).generateQuestionsBySkill(
        any(), anyString(), anyString(), any(), anyInt(), any(), any(), any());
  }

  @Test
  @DisplayName("命中缓存时只校验归属，不重复读取同一会话")
  void checksOwnedCacheHits() {
    long userId = 2L;
    long resumeId = 42L;
    String sessionId = "cached-session";
    var cached = new CachedSession(sessionId, "", resumeId, null, null,
        List.of(), 0, SessionStatus.IN_PROGRESS, objectMapper);
    when(sessionCache.getSession(userId, sessionId)).thenReturn(Optional.of(cached));
    when(sessionCache.findUnfinishedSession(userId, resumeId)).thenReturn(Optional.of(cached));
    when(persistenceService.ownsSession(userId, sessionId)).thenReturn(true);

    assertThat(service.getSession(userId, sessionId).sessionId()).isEqualTo(sessionId);
    assertThat(service.findUnfinishedSessionOrThrow(userId, resumeId).sessionId()).isEqualTo(sessionId);
    verify(sessionCache).getSession(userId, sessionId);
  }

  @Test
  @DisplayName("网页直接提交第一题时，缓存一次写入正式回答、下一题号和进行中状态")
  void submitsFirstAnswerWithoutReadingOrSavingDraft() {
    executeLockedOperation();
    long userId = 1L;
    var first = InterviewQuestionDTO.create(0, "什么是 JVM？", "Java", "Java");
    var second = InterviewQuestionDTO.create(1, "什么是 JIT？", "Java", "Java");
    var session = new CachedSession("sid", "", null, null, null, List.of(first, second),
        0, SessionStatus.CREATED, objectMapper);
    when(sessionCache.getSession(userId, "sid")).thenReturn(Optional.of(session));
    when(persistenceService.ownsSession(userId, "sid")).thenReturn(true);
    var request = new SubmitAnswerRequest("sid", 0, "正式回答");

    var response = service.submitAnswer(userId, request);

    assertThat(response.currentIndex()).isEqualTo(1);
    var writes = inOrder(sessionCache, persistenceService);
    writes.verify(sessionCache).invalidateProgress(userId, "sid");
    writes.verify(persistenceService).saveAnswer(userId, request, first, 1, false);
    writes.verify(sessionCache).saveProgress(userId, session, List.of(first.withAnswer("正式回答"), second),
        1, SessionStatus.IN_PROGRESS);
    verifyNoInteractions(evaluateStreamProducer);
  }

  @ParameterizedTest
  @EnumSource(value = SessionStatus.class, names = {"COMPLETED", "EVALUATED"})
  @DisplayName("提前交卷后命中缓存时不再返回下一道题")
  void hidesQuestionsAfterEarlySubmission(SessionStatus status) {
    executeLockedOperation();
    var questions = List.of(InterviewQuestionDTO.create(0, "已答", "Java", "Java"),
        InterviewQuestionDTO.create(1, "未答", "Java", "Java"));
    var cached = new CachedSession("sid", "", null, null, null, questions, 1, status, objectMapper);
    when(sessionCache.getSession(2L, "sid")).thenReturn(Optional.of(cached));
    when(persistenceService.ownsSession(2L, "sid")).thenReturn(true);

    assertThat(service.getCurrentQuestionResponse(2L, "sid"))
        .containsEntry("completed", true).doesNotContainKey("question");
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("评估优先使用关联简历，未关联时只从本人的会话缓存读取正文")
  void evaluatesWithOwnedResumeText(boolean linked) {
    executeLockedOperation();
    var row = new InterviewSessionEntity();
    row.setUserId(2L);
    row.setSessionId("sid");
    row.setStatus(InterviewSessionEntity.SessionStatus.COMPLETED);
    row.setQuestionsJson("[]");
    when(persistenceService.findOwnedSession(2L, "sid")).thenReturn(Optional.of(row));
    if (linked) {
      var resume = new ResumeEntity();
      resume.setUserId(2L);
      resume.setResumeText("关联简历正文");
      row.setResume(resume);
    } else {
      var cached = new CachedSession("sid", "仅随请求提交的正文", null, null, null,
          List.of(), 0, SessionStatus.COMPLETED, objectMapper);
      when(sessionCache.getSession(2L, "sid")).thenReturn(Optional.of(cached));
    }

    service.generateReport(2L, "sid");

    verify(evaluationService).evaluateInterview(any(), eq("sid"),
        eq(linked ? "关联简历正文" : "仅随请求提交的正文"), any(), any());
  }

  @Test
  @DisplayName("交卷后两次并发评估只有一次调用模型，后取得锁的请求复用已保存的报告")
  void serializesConcurrentEvaluation() throws Exception {
    var evaluating = new CountDownLatch(1);
    var waiting = simulateContendedLock("interview:evaluate:2:sid");
    var row = new InterviewSessionEntity();
    row.setUserId(2L);
    row.setSessionId("sid");
    row.setStatus(InterviewSessionEntity.SessionStatus.COMPLETED);
    row.setQuestionsJson("[]");
    when(persistenceService.findOwnedSession(2L, "sid")).thenReturn(Optional.of(row));
    var report = new InterviewReportDTO("sid", 0, 0, List.of(), List.of(), "总评",
        List.of(), List.of(), List.of());
    when(evaluationService.evaluateInterview(any(), eq("sid"), any(), any(), any()))
        .thenAnswer(call -> {
          evaluating.countDown();
          assertThat(waiting.await(5, TimeUnit.SECONDS)).isTrue();
          return report;
        });
    doAnswer(call -> {
      row.setStatus(InterviewSessionEntity.SessionStatus.EVALUATED);
      row.setOverallScore(0);
      row.setOverallFeedback("总评");
      return null;
    }).when(persistenceService).saveReport(2L, "sid", report);

    var first = CompletableFuture.supplyAsync(() -> service.generateReport(2L, "sid"),
        Thread::startVirtualThread);
    assertThat(evaluating.await(5, TimeUnit.SECONDS)).isTrue();
    assertThat(service.generateReport(2L, "sid")).isEqualTo(report);
    assertThat(first.get(5, TimeUnit.SECONDS)).isEqualTo(report);
    verify(evaluationService).evaluateInterview(any(), eq("sid"), any(), any(), any());
    verify(persistenceService).saveReport(2L, "sid", report);
  }

  @Test
  @DisplayName("异步评估已经完成时，直接读取持久化报告，不再调用模型")
  void readsSavedReportAfterAsyncEvaluation() {
    executeLockedOperation();
    var row = new InterviewSessionEntity();
    row.setUserId(2L);
    row.setSessionId("sid");
    row.setStatus(InterviewSessionEntity.SessionStatus.EVALUATED);
    row.setEvaluateStatus(AsyncTaskStatus.COMPLETED);
    row.setTotalQuestions(2);
    row.setOverallScore(84);
    row.setOverallFeedback("反馈");
    row.setStrengthsJson("[\"表达\"]");
    row.setImprovementsJson("[]");
    var ref = new InterviewReportDTO.ReferenceAnswer(0, "问题", "参考", List.of("关键点"));
    row.setReferenceAnswersJson(objectMapper.writeValueAsString(List.of(ref)));
    var answer = new InterviewAnswerEntity();
    answer.setQuestionIndex(0);
    answer.setQuestion("问题");
    answer.setCategory("Java");
    answer.setUserAnswer("回答");
    answer.setScore(84);
    answer.setFeedback("正确");
    var next = new InterviewAnswerEntity();
    next.setQuestionIndex(1);
    next.setCategory("Java");
    next.setScore(85);
    next.setUserAnswer("回答二");
    when(persistenceService.findOwnedSession(2L, "sid")).thenReturn(Optional.of(row));
    when(persistenceService.findAnswersBySessionId(2L, "sid")).thenReturn(List.of(answer, next));

    var result = service.generateReport(2L, "sid");

    assertThat(result.overallScore()).isEqualTo(84);
    assertThat(result.strengths()).containsExactly("表达");
    assertThat(result.categoryScores()).containsExactly(new InterviewReportDTO.CategoryScore("Java", 84, 2));
    assertThat(result.questionDetails()).extracting(InterviewReportDTO.QuestionEvaluation::userAnswer)
        .containsExactly("回答", "回答二");
    assertThat(result.referenceAnswers()).containsExactly(ref);
    verifyNoInteractions(evaluationService, llmProviderRegistry);
  }

  @Test
  @DisplayName("提前交卷后缓存回写失败，重读从数据库恢复已完成状态，重复交卷不再入队")
  void restoresEarlySubmissionAfterCacheWriteFailure() {
    executeLockedOperation();
    var failNextWrite = new AtomicBoolean();
    var cache = inMemoryCache(failNextWrite);
    var subject = new InterviewSessionService(questionService, evaluationService,
        persistenceService, cache, objectMapper, evaluateStreamProducer, llmProviderRegistry, redisService,
        interviewMapper);
    var questions = List.of(InterviewQuestionDTO.create(0, "什么是 JVM？", "Java", "Java"));
    cache.saveSession(2L, "sid", "", 7L, null, null, questions, 0, SessionStatus.IN_PROGRESS);
    when(persistenceService.ownsSession(2L, "sid")).thenReturn(true);

    failNextWrite.set(true);
    subject.completeInterview(2L, "sid");

    var writes = inOrder(redisService, persistenceService, evaluateStreamProducer);
    writes.verify(redisService).delete("interview:session:2:sid");
    writes.verify(persistenceService).updateSessionStatus(
        2L, "sid", InterviewSessionEntity.SessionStatus.COMPLETED);
    writes.verify(evaluateStreamProducer).sendEvaluateTask("sid");
    assertThat(failNextWrite.get()).isFalse();
    assertThat(cache.getSession(2L, "sid")).isEmpty();
    assertThat(subject.findUnfinishedSession(2L, 7L)).isEmpty();

    var row = new InterviewSessionEntity();
    row.setSessionId("sid");
    row.setUserId(2L);
    row.setQuestionsJson(objectMapper.writeValueAsString(questions));
    row.setStatus(InterviewSessionEntity.SessionStatus.COMPLETED);
    when(persistenceService.findOwnedSession(2L, "sid")).thenReturn(Optional.of(row));
    assertThat(subject.getCurrentQuestionResponse(2L, "sid"))
        .containsEntry("completed", true).doesNotContainKey("question");
    assertThat(subject.getSession(2L, "sid").status()).isEqualTo(SessionStatus.COMPLETED);
    assertThatThrownBy(() -> subject.completeInterview(2L, "sid"))
        .isInstanceOfSatisfying(BusinessException.class, error ->
            assertThat(error.getCode()).isEqualTo(ErrorCode.INTERVIEW_ALREADY_COMPLETED.getCode()));
    verify(evaluateStreamProducer).sendEvaluateTask("sid");
  }

  @Test
  @DisplayName("提前交卷写库失败后不发送评估任务，也不缓存已完成状态")
  void skipsEvaluationWhenEarlySubmissionFails() {
    executeLockedOperation();
    var cached = new CachedSession("sid", "", null, null, null,
        List.of(), 0, SessionStatus.IN_PROGRESS, objectMapper);
    when(sessionCache.getSession(2L, "sid")).thenReturn(Optional.of(cached));
    when(persistenceService.ownsSession(2L, "sid")).thenReturn(true);
    var failure = new BusinessException(ErrorCode.INTERNAL_ERROR, "模拟写库失败");
    doThrow(failure).when(persistenceService).updateSessionStatus(
        2L, "sid", InterviewSessionEntity.SessionStatus.COMPLETED);

    assertThatThrownBy(() -> service.completeInterview(2L, "sid")).isSameAs(failure);
    verify(sessionCache).invalidateProgress(2L, "sid");
    verify(sessionCache, never()).saveProgress(any(), any(), any(), anyInt(), any());
    verifyNoInteractions(evaluateStreamProducer);
  }

  @Test
  @DisplayName("恢复已有会话遇到锁超时时，返回原错误并保留原题单")
  void propagatesLockFailureWhenResumingExistingInterview() {
    long userId = 1L;
    var existing = new InterviewSessionEntity();
    existing.setSessionId("sid");
    when(persistenceService.findUnfinishedSession(userId, 7L)).thenReturn(Optional.of(existing));
    var failure = new BusinessException(ErrorCode.INTERNAL_ERROR, "获取锁失败");
    when(redisService.executeWithLock(anyString(), anyLong(), anyLong(), any(), any()))
        .thenThrow(failure);
    var request = new CreateInterviewRequest("", 3, 7L, false, "glm", "java-backend", "mid",
        null, null, null);

    when(account.getUserId()).thenReturn(userId);
    assertThatThrownBy(() -> service.createSession(account, request, null)).isSameAs(failure);
    verifyNoInteractions(questionService);
  }

  @Test
  @DisplayName("未传请求编号时，题单写库失败也不能创建仅存在于缓存的面试")
  void requiresDurableQuestionsWithoutRequestId() {
    long userId = 2L;
    var questions = List.of(InterviewQuestionDTO.create(0, "什么是 JVM？", "JVM", "JVM"));
    var request = new CreateInterviewRequest("", 2, null, true, "glm", "java-backend", "mid",
        null, null, null);
    when(questionService.generateQuestionsBySkill(any(), anyString(), anyString(), any(), anyInt(), any(), any(), any()))
        .thenReturn(questions);
    when(persistenceService.saveSession(anyLong(), anyString(), any(), any(), any(), any(), any(), any(), any(), any()))
        .thenThrow(new IllegalStateException("模拟写库失败"));

    when(account.getUserId()).thenReturn(userId);
    assertThatThrownBy(() -> service.createSession(account, request, null)).isInstanceOf(BusinessException.class);
    verifyNoInteractions(sessionCache);
  }

  @Test
  @DisplayName("普通用户出题和保存时只用默认模型，简历正文取自数据库")
  void usesOwnedResumeAndDefaultModel() {
    when(account.getUserId()).thenReturn(2L);
    var resume = new ResumeEntity();
    resume.setId(7L);
    resume.setUserId(2L);
    resume.setResumeText("数据库正文");
    var request = new CreateInterviewRequest("客户端正文", 3, 7L, true, "other", "java-backend",
        "mid", null, null, null);
    var session = service.createSession(account, request, resume);
    assertThat(session.resumeText()).isEqualTo("数据库正文");
    verify(questionService).generateQuestionsBySkill(null, "java-backend", "mid", "数据库正文",
        3, List.of(), null, null);
    verify(persistenceService).saveSession(2L, session.sessionId(), resume, List.of(), null,
        "java-backend", "mid", null, null, null);
  }

  @Test
  @DisplayName("管理员可使用选定的模型出题并保存到面试")
  void keepsAdminProvider() {
    when(account.getUserId()).thenReturn(1L);
    when(account.isAdmin()).thenReturn(true);
    var request = new CreateInterviewRequest("", 3, null, true, "glm", "java-backend",
        "mid", null, null, null);
    var session = service.createSession(account, request, null);
    verify(questionService).generateQuestionsBySkill("glm", "java-backend", "mid", "",
        3, List.of(), null, null);
    verify(persistenceService).saveSession(1L, session.sessionId(), null, List.of(), "glm",
        "java-backend", "mid", null, null, null);
  }

  @Test
  @DisplayName("面试已删除但 Redis 仍有副本时，不能读取、暂存或生成报告")
  void rejectsStaleSession() {
    executeLockedOperation();
    var stale = new CachedSession("sid", "原简历", null, null, null,
        List.of(), 0, SessionStatus.COMPLETED, objectMapper);
    when(sessionCache.getSession(2L, "sid")).thenReturn(Optional.of(stale));
    when(sessionCache.findUnfinishedSession(2L, 7L)).thenReturn(Optional.of(stale));
    assertThat(service.findUnfinishedSession(2L, 7L)).isEmpty();
    assertThatThrownBy(() -> service.getSession(2L, "sid")).isInstanceOf(BusinessException.class);
    assertThatThrownBy(() -> service.saveAnswer(2L, new SubmitAnswerRequest("sid", 0, "答案")))
        .isInstanceOf(BusinessException.class);
    assertThatThrownBy(() -> service.generateReport(2L, "sid")).isInstanceOf(BusinessException.class);
    verifyNoInteractions(evaluationService, llmProviderRegistry);
    verify(sessionCache, never()).saveProgress(any(), any(), any(), anyInt(), any());
  }

  private InterviewSessionCache inMemoryCache(AtomicBoolean failNextWrite) {
    var data = new HashMap<String, Object>();
    doAnswer(call -> {
      if (failNextWrite.getAndSet(false)) {
        throw new IllegalStateException("模拟一次 Redis 写入失败");
      }
      data.put(call.getArgument(0), call.getArgument(1));
      return null;
    }).when(redisService).set(anyString(), any(), any(Duration.class));
    when(redisService.get(anyString())).thenAnswer(call -> {
      var value = data.get((String) call.getArgument(0));
      if (!(value instanceof CachedSession session)) {
        return value;
      }
      // Redis 读取返回独立快照，修改内存对象不会改写缓存。
      var copy = new CachedSession();
      BeanUtils.copyProperties(session, copy);
      return copy;
    });
    when(redisService.delete(anyString())).thenAnswer(call -> data.remove((String) call.getArgument(0)) != null);
    return new InterviewSessionCache(redisService, objectMapper);
  }

  @Test
  @DisplayName("相同会话和简历编号的缓存、未完成映射和清理都按账号隔离")
  void scopesSessionAndResumeKeysByOwner() {
    var cache = inMemoryCache(new AtomicBoolean());
    cache.saveSession(1L, "same", "甲", 7L, null, null, List.of(), 0, SessionStatus.CREATED);
    cache.saveSession(2L, "same", "乙", 7L, null, null, List.of(), 0, SessionStatus.CREATED);

    assertThat(cache.findUnfinishedSession(1L, 7L).orElseThrow().getResumeText()).isEqualTo("甲");
    verify(redisService).get("interview:session:1:same");
    cache.deleteSession(1L, "same");
    assertThat(cache.getSession(1L, "same")).isEmpty();
    assertThat(cache.findUnfinishedSession(1L, 7L)).isEmpty();
    assertThat(cache.findUnfinishedSession(2L, 7L).orElseThrow().getResumeText()).isEqualTo("乙");
  }

  private CountDownLatch simulateContendedLock(String key) {
    var lock = new ReentrantLock();
    var waiting = new CountDownLatch(1);
    when(redisService.executeWithLock(eq(key), anyLong(), eq(-1L), eq(TimeUnit.SECONDS), any()))
        .thenAnswer(call -> {
          if (lock.isLocked()) {
            waiting.countDown();
          }
          lock.lock();
          try {
            RedisService.LockedOperation<?> operation = call.getArgument(4);
            return operation.execute();
          } finally {
            lock.unlock();
          }
        });
    return waiting;
  }

  @Test
  @DisplayName("删除等待同一账号的草稿写入完成，清理后不会再回写缓存")
  void serializesDraftAndDeletion() throws Exception {
    var saving = new CountDownLatch(1);
    var deleting = simulateContendedLock("interview:progress:2:sid");
    var question = InterviewQuestionDTO.create(0, "问题", "Java", "Java");
    var cached = new CachedSession("sid", "", null, null, null, List.of(question),
        0, SessionStatus.CREATED, objectMapper);
    var request = new SubmitAnswerRequest("sid", 0, "草稿");
    when(sessionCache.getSession(2L, "sid")).thenReturn(Optional.of(cached));
    when(persistenceService.ownsSession(2L, "sid")).thenReturn(true);
    doAnswer(call -> {
      saving.countDown();
      assertThat(deleting.await(5, TimeUnit.SECONDS)).isTrue();
      return null;
    }).when(persistenceService).saveAnswer(2L, request, question, 0, false);

    var draft = CompletableFuture.runAsync(() -> service.saveAnswer(2L, request), Thread::startVirtualThread);
    assertThat(saving.await(5, TimeUnit.SECONDS)).isTrue();
    service.deleteSession(2L, "sid");
    draft.get(5, TimeUnit.SECONDS);

    var writes = inOrder(sessionCache, persistenceService);
    writes.verify(sessionCache).saveProgress(2L, cached, List.of(question.withAnswer("草稿")), 0, SessionStatus.IN_PROGRESS);
    writes.verify(persistenceService).deleteSessionBySessionId(2L, "sid");
    writes.verify(sessionCache).deleteSession(2L, "sid");
    verifyNoInteractions(evaluateStreamProducer);
  }
}
