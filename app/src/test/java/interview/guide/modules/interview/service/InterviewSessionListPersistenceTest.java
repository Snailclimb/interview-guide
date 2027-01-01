package interview.guide.modules.interview.service;

import interview.guide.common.exception.BusinessException;
import interview.guide.common.model.AsyncTaskStatus;
import interview.guide.infrastructure.export.PdfExportService;
import interview.guide.infrastructure.mapper.InterviewMapper;
import interview.guide.modules.interview.model.InterviewQuestionDTO;
import interview.guide.modules.interview.model.InterviewReportDTO;
import interview.guide.modules.interview.model.InterviewSessionEntity.SessionStatus;
import interview.guide.modules.interview.model.InterviewSessionEntity;
import interview.guide.modules.interview.model.SessionListItemDTO;
import interview.guide.modules.interview.model.SubmitAnswerRequest;
import interview.guide.modules.interview.repository.InterviewSessionRepository;
import interview.guide.modules.resume.model.ResumeEntity;
import interview.guide.modules.resume.repository.ResumeRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

@SpringBootTest(classes = InterviewSessionListPersistenceTest.Config.class,
    properties = "spring.datasource.url=jdbc:h2:mem:interview-session-list-items;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@Transactional
@DisplayName("面试会话列表查询（H2 实际执行 SQL）")
class InterviewSessionListPersistenceTest {
  @ImportAutoConfiguration({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
  @EnableTransactionManagement
  @EntityScan(basePackageClasses = {InterviewSessionEntity.class, ResumeEntity.class})
  @EnableJpaRepositories(basePackageClasses = {InterviewSessionRepository.class, ResumeRepository.class})
  @Import(InterviewPersistenceService.class)
  static class Config {
  }

  @Autowired private InterviewPersistenceService service;
  @Autowired private InterviewSessionRepository sessions;
  @Autowired private ResumeRepository resumes;
  @Autowired private EntityManagerFactory entityManagerFactory;
  @PersistenceContext private EntityManager entityManager;

  @MockitoBean private ObjectMapper objectMapper;

  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 6, 1, 10, 0);

  @Test
  @DisplayName("相同请求编号可由不同账号复用，列表、答题锁与删除均受账号限制")
  void isolatesSessions() {
    var mine = session("mine", null, 2, CREATED_AT);
    mine.setRequestId("shared");
    var other = new InterviewSessionEntity();
    other.setUserId(2L);
    other.setSessionId("other");
    other.setRequestId("shared");
    sessions.saveAndFlush(other);

    assertThat(listItems()).extracting(SessionListItemDTO::sessionId).containsExactly("mine");
    assertThat(service.findByRequestId(2L, "shared")).get()
        .extracting(InterviewSessionEntity::getSessionId).isEqualTo("other");
    assertThat(sessions.findByUserIdAndSessionIdForUpdate(1L, "other")).isEmpty();
    assertThat(service.findOwnedSession(1L, "other")).isEmpty();
    var detail = service.requireOwnedSession(1L, "mine");
    entityManager.clear();
    assertThat(detail.getAnswers()).isEmpty();
    assertThatThrownBy(() -> service.deleteSessionBySessionId(1L, "other"))
        .isInstanceOf(BusinessException.class);
    assertThat(service.findOwnedSession(2L, "other")).isPresent();
  }

  @Test
  @DisplayName("其他账号不能暂存、提交答案、查看详情或导出 PDF")
  void rejectsForeignAnswersAndExport() {
    session("private", null, 2, CREATED_AT);
    var pdf = mock(PdfExportService.class);
    var history = new InterviewHistoryService(service, pdf, objectMapper, mock(InterviewMapper.class));
    var request = new SubmitAnswerRequest("private", 0, "无权写入");
    var question = InterviewQuestionDTO.create(0, "问题", "Java", "Java");
    assertThatThrownBy(() -> service.saveAnswer(2L, request, question, 0, false))
        .isInstanceOf(BusinessException.class);
    assertThatThrownBy(() -> service.saveAnswer(2L, request, question, 1, false))
        .isInstanceOf(BusinessException.class);
    assertThatThrownBy(() -> history.getInterviewDetail(2L, "private"))
        .isInstanceOf(BusinessException.class);
    assertThatThrownBy(() -> history.exportInterviewPdf(2L, "private"))
        .isInstanceOf(BusinessException.class);
    verifyNoInteractions(pdf);
    assertThat(service.findAnswersBySessionId(1L, "private")).isEmpty();
  }

  @Test
  @DisplayName("旧数据已评估但仍标记处理中，列表和详情均展示完成，未评估的保持原状")
  void normalizesStaleProcessingOnlyAfterEvaluation() {
    var row = session("legacy", null, 1, CREATED_AT);
    row.setStatus(SessionStatus.EVALUATED);
    row.setEvaluateStatus(AsyncTaskStatus.PROCESSING);
    row.setEvaluateError("上次重试");
    row.setOverallScore(84);
    var running = session("running", null, 1, CREATED_AT.minusMinutes(1));
    running.setStatus(SessionStatus.COMPLETED);
    running.setEvaluateStatus(AsyncTaskStatus.PROCESSING);

    var items = listItems();
    assertThat(items).extracting(SessionListItemDTO::evaluateStatus)
        .containsExactly(AsyncTaskStatus.COMPLETED, AsyncTaskStatus.PROCESSING);
    assertThat(items.getFirst().evaluateError()).isNull();
    var detail = service.requireOwnedSession(1L, "legacy");
    assertThat(detail.getEvaluateStatus()).isEqualTo(AsyncTaskStatus.COMPLETED);
    assertThat(detail.getEvaluateError()).isNull();
  }

  @Test
  @DisplayName("报告和评估完成状态同时落库，保留原来的交卷时间")
  void savesEvaluationStateWithReport() {
    var row = session("graded", null, 1, CREATED_AT);
    row.setStatus(SessionStatus.COMPLETED);
    row.setCompletedAt(CREATED_AT.plusMinutes(1));
    row.setEvaluateStatus(AsyncTaskStatus.PROCESSING);
    row.setEvaluateError("上次失败");
    var report = new InterviewReportDTO("graded", 1, 84, List.of(),
        List.of(new InterviewReportDTO.QuestionEvaluation(0, "问题", "Java", null, 84, "反馈")),
        "总评", List.of(), List.of(), List.of());

    service.saveReport(1L, "graded", report);
    entityManager.flush();
    entityManager.clear();

    assertThat(entityManager.createQuery("""
        select s.evaluateStatus from InterviewSessionEntity s where s.sessionId = 'graded'
        """, AsyncTaskStatus.class).getSingleResult()).isEqualTo(AsyncTaskStatus.COMPLETED);
    var result = service.requireOwnedSession(1L, "graded");
    assertThat(result.getOverallScore()).isEqualTo(84);
    assertThat(result.getStatus()).isEqualTo(SessionStatus.EVALUATED);
    assertThat(result.getEvaluateStatus()).isEqualTo(AsyncTaskStatus.COMPLETED);
    assertThat(result.getEvaluateError()).isNull();
    assertThat(result.getCompletedAt()).isEqualTo(CREATED_AT.plusMinutes(1));
    assertThat(service.updatePendingEvaluation("graded", AsyncTaskStatus.PROCESSING, null)).isFalse();
    assertThat(service.updatePendingEvaluation("graded", AsyncTaskStatus.FAILED, "迟到的失败")).isFalse();
    entityManager.clear();
    assertThat(service.requireOwnedSession(1L, "graded").getEvaluateStatus())
        .isEqualTo(AsyncTaskStatus.COMPLETED);
  }

  @Test
  @DisplayName("暂存不推进题号，正式提交覆盖同一条答案并触发评估状态")
  void submitsSavedDraft() {
    session("draft", null, 1, CREATED_AT);
    var question = InterviewQuestionDTO.create(0, "问题", "Java", "Java");
    service.saveAnswer(1L, new SubmitAnswerRequest("draft", 0, "草稿"), question, 0, false);
    entityManager.flush();
    entityManager.clear();
    assertThat(service.requireOwnedSession(1L, "draft").getCurrentQuestionIndex()).isZero();

    service.saveAnswer(1L, new SubmitAnswerRequest("draft", 0, "提交"), question, 1, true);
    entityManager.flush();
    entityManager.clear();
    var completed = service.requireOwnedSession(1L, "draft");
    assertThat(completed.getAnswers()).singleElement().satisfies(answer ->
        assertThat(answer.getUserAnswer()).isEqualTo("提交"));
    assertThat(completed.getCurrentQuestionIndex()).isOne();
    assertThat(completed.getStatus()).isEqualTo(SessionStatus.COMPLETED);
    assertThat(completed.getEvaluateStatus()).isEqualTo(AsyncTaskStatus.PENDING);
  }

  @Nested
  @DisplayName("列表内容")
  class ListItems {

    @Test
    @DisplayName("空表返回空列表")
    void emptyTableReturnsEmptyList() {
      assertThat(listItems()).isEmpty();
    }

    @Test
    @DisplayName("多条记录按创建时间倒序，时间并列时 id 更大者在前")
    void ordersByCreatedAtDescThenIdDesc() {
      InterviewSessionEntity first = session("first", null, 1, CREATED_AT);
      InterviewSessionEntity second = session("second", null, 1, CREATED_AT);
      InterviewSessionEntity newest = session("newest", null, 1, CREATED_AT.plusMinutes(1));
      session("oldest", null, 1, CREATED_AT.minusMinutes(1));

      assertThat(listItems())
          .extracting(SessionListItemDTO::sessionId)
          .containsExactly(
              newest.getSessionId(),
              second.getSessionId(),
              first.getSessionId(),
              "oldest");
    }

    @Test
    @DisplayName("普通与知识库面试的全部字段原样返回，简历可空、题数为空转 0")
    void returnsAllFieldsForNormalAndKnowledgeBaseSessions() {
      LocalDateTime normalCreatedAt = LocalDateTime.of(2026, 6, 2, 9, 0);
      LocalDateTime kbCreatedAt = LocalDateTime.of(2026, 6, 1, 9, 0);
      LocalDateTime kbCompletedAt = LocalDateTime.of(2026, 6, 1, 9, 30);
      ResumeEntity resume = resume("resume.pdf");

      InterviewSessionEntity normal = session("normal-1", resume, 5, normalCreatedAt);
      normal.setSkillId("java-backend");
      normal.setDifficulty("mid");
      normal.setStatus(SessionStatus.CREATED);
      normal.setEvaluateStatus(null);
      normal.setEvaluateError(null);
      normal.setOverallScore(null);
      normal.setSourceType("NORMAL");
      normal.setKnowledgeBaseId(null);
      normal.setInterviewCategory(null);
      normal.setCompletedAt(null);
      sessions.save(normal);

      InterviewSessionEntity kb = session("kb-1", null, null, kbCreatedAt);
      kb.setSkillId("knowledge-base");
      kb.setDifficulty("senior");
      kb.setStatus(SessionStatus.EVALUATED);
      kb.setEvaluateStatus(AsyncTaskStatus.FAILED);
      kb.setEvaluateError("模型调用超时");
      kb.setOverallScore(82);
      kb.setSourceType("KNOWLEDGE_BASE");
      kb.setKnowledgeBaseId(7L);
      kb.setInterviewCategory("MySQL");
      kb.setCompletedAt(kbCompletedAt);
      sessions.save(kb);

      assertThat(listItems()).containsExactly(
          new SessionListItemDTO("normal-1", "java-backend", "mid", resume.getId(), 5,
              SessionStatus.CREATED, null, null, null, "NORMAL", null, null,
              normalCreatedAt, null),
          new SessionListItemDTO("kb-1", "knowledge-base", "senior", null, 0,
              SessionStatus.EVALUATED, AsyncTaskStatus.FAILED, "模型调用超时", 82,
              "KNOWLEDGE_BASE", 7L, "MySQL", kbCreatedAt, kbCompletedAt));
    }

    @Test
    @DisplayName("题数为空时返回 0，简历为空时 resumeId 为 null")
    void nullTotalQuestionsBecomesZeroAndResumeIdStaysNull() {
      session("nullable", null, null, CREATED_AT);

      assertThat(listItems()).singleElement().satisfies(item -> {
        assertThat(item.totalQuestions()).isZero();
        assertThat(item.resumeId()).isNull();
      });
    }
  }

  /**
   * 清空一级缓存后调用一次列表服务：断言只执行一条 SQL 且不加载实体，返回列表供继续断言内容。
   */
  private List<SessionListItemDTO> listItems() {
    entityManager.flush();
    entityManager.clear();
    Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    statistics.setStatisticsEnabled(true);
    statistics.clear();

    List<SessionListItemDTO> items = service.findAllListItems(1L);

    assertThat(statistics.getPrepareStatementCount()).isOne();
    assertThat(statistics.getEntityLoadCount()).isZero();
    return items;
  }

  private ResumeEntity resume(String filename) {
    ResumeEntity resume = new ResumeEntity();
    resume.setUserId(1L);
    resume.setFileHash(filename);
    resume.setOriginalFilename(filename);
    return resumes.save(resume);
  }

  private InterviewSessionEntity session(String sessionId, ResumeEntity resume, Integer totalQuestions,
                                        LocalDateTime createdAt) {
    InterviewSessionEntity session = new InterviewSessionEntity();
    session.setUserId(1L);
    session.setSessionId(sessionId);
    session.setSkillId("java-backend");
    session.setDifficulty("mid");
    session.setResume(resume);
    session.setTotalQuestions(totalQuestions);
    session.setStatus(SessionStatus.CREATED);
    session.setSourceType("NORMAL");
    InterviewSessionEntity saved = sessions.save(session);
    saved.setCreatedAt(createdAt);
    return sessions.save(saved);
  }
}
