package interview.guide.modules.knowledgebase.service;

import interview.guide.common.constant.AsyncTaskStreamConstants;
import interview.guide.common.exception.BusinessException;
import interview.guide.common.exception.ErrorCode;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseEntity;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseQuestionEntity;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseQuestionStatus;
import interview.guide.modules.knowledgebase.model.QuestionGenStatus;
import interview.guide.modules.knowledgebase.model.QuestionGenStatusResponse;
import interview.guide.modules.knowledgebase.model.QuestionGenerationConfig;
import interview.guide.modules.knowledgebase.model.VectorStatus;
import interview.guide.modules.knowledgebase.repository.KnowledgeBaseQuestionRepository;
import interview.guide.modules.knowledgebase.repository.KnowledgeBaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.UUID;

/**
 * 知识库题目生成状态的事务边界。
 */
@Service
@RequiredArgsConstructor
public class QuestionGenerationStateService {

  public static final String SAFE_FAILURE_MESSAGE = "题目生成失败，请稍后重试";

  private final KnowledgeBaseRepository knowledgeBaseRepository;
  private final KnowledgeBaseQuestionRepository questionRepository;
  private final ObjectMapper objectMapper;

  @Transactional(rollbackFor = Exception.class)
  public QuestionGenStatusResponse createTask(
      Long knowledgeBaseId,
      QuestionGenerationConfig config
  ) {
    KnowledgeBaseEntity kb = lockKnowledgeBase(knowledgeBaseId);
    if (kb.getVectorStatus() != VectorStatus.COMPLETED) {
      throw new BusinessException(ErrorCode.BAD_REQUEST, "知识库尚未完成向量化");
    }
    if (isActive(kb.getQuestionGenStatus())) {
      throw new BusinessException(ErrorCode.BAD_REQUEST, "知识库问题正在生成中，请勿重复提交");
    }

    LocalDateTime now = LocalDateTime.now();
    kb.setQuestionGenTaskId(UUID.randomUUID().toString());
    kb.setQuestionGenAttemptId(null);
    kb.setQuestionGenRetryCount(0);
    kb.setQuestionGenStatus(QuestionGenStatus.QUEUED);
    kb.setQuestionGenConfig(writeConfig(config));
    kb.setQuestionGenError(null);
    kb.setQuestionGenMessage(null);
    kb.setQuestionGenSavedCount(0);
    kb.setQuestionGenSkippedCount(0);
    kb.setQuestionGenUpdatedAt(now);
    knowledgeBaseRepository.save(kb);
    return toResponse(kb, config);
  }

  @Transactional(readOnly = true)
  public QuestionGenStatusResponse getStatus(Long knowledgeBaseId) {
    KnowledgeBaseEntity kb = knowledgeBaseRepository.findById(knowledgeBaseId)
        .orElseThrow(() -> new BusinessException(ErrorCode.KNOWLEDGE_BASE_NOT_FOUND));
    return toResponse(kb, readConfigOrNull(kb.getQuestionGenConfig()));
  }

  @Transactional(readOnly = true)
  public QuestionGenerationConfig getConfig(Long knowledgeBaseId, String taskId) {
    KnowledgeBaseEntity kb = knowledgeBaseRepository.findById(knowledgeBaseId)
        .orElseThrow(() -> new BusinessException(ErrorCode.KNOWLEDGE_BASE_NOT_FOUND));
    if (!taskId.equals(kb.getQuestionGenTaskId())) {
      throw new BusinessException(ErrorCode.BAD_REQUEST, "题目生成任务已失效");
    }
    QuestionGenerationConfig config = readConfigOrNull(kb.getQuestionGenConfig());
    if (config == null) {
      throw new BusinessException(ErrorCode.INTERNAL_ERROR, "题目生成配置不存在");
    }
    return config;
  }

  @Transactional(rollbackFor = Exception.class)
  public boolean tryMarkProcessing(
      Long knowledgeBaseId, String taskId, String attemptId, int retryCount
  ) {
    KnowledgeBaseEntity kb = lockKnowledgeBaseOrNull(knowledgeBaseId);
    if (!matches(kb, taskId, QuestionGenStatus.QUEUED)
        || retryCount < kb.getQuestionGenRetryCount()
        || retryCount > AsyncTaskStreamConstants.MAX_RETRY_COUNT) {
      return false;
    }
    // 兼容迁移前已经入队的重试消息。迟到的旧消息不能回退已持久化的次数。
    kb.setQuestionGenRetryCount(retryCount);
    kb.setQuestionGenAttemptId(Objects.requireNonNull(attemptId));
    kb.setQuestionGenStatus(QuestionGenStatus.PROCESSING);
    kb.setQuestionGenError(null);
    kb.setQuestionGenUpdatedAt(LocalDateTime.now());
    return true;
  }

  @Transactional(rollbackFor = Exception.class)
  public boolean resetForRetry(Long knowledgeBaseId, String taskId, String attemptId) {
    KnowledgeBaseEntity kb = lockKnowledgeBaseOrNull(knowledgeBaseId);
    return ownsClaim(kb, taskId, attemptId) && requeueOrFail(kb);
  }

  private boolean requeueOrFail(KnowledgeBaseEntity kb) {
    if (kb.getQuestionGenRetryCount() >= AsyncTaskStreamConstants.MAX_RETRY_COUNT) {
      fail(kb);
      return false;
    }
    kb.setQuestionGenRetryCount(kb.getQuestionGenRetryCount() + 1);
    kb.setQuestionGenAttemptId(null);
    kb.setQuestionGenStatus(QuestionGenStatus.QUEUED);
    kb.setQuestionGenUpdatedAt(LocalDateTime.now());
    return true;
  }

  @Transactional(rollbackFor = Exception.class)
  public boolean markFailed(Long knowledgeBaseId, String taskId, String attemptId) {
    KnowledgeBaseEntity kb = lockKnowledgeBaseOrNull(knowledgeBaseId);
    if (!ownsClaim(kb, taskId, attemptId)) {
      return false;
    }
    fail(kb);
    return true;
  }

  private void fail(KnowledgeBaseEntity kb) {
    kb.setQuestionGenAttemptId(null);
    kb.setQuestionGenStatus(QuestionGenStatus.FAILED);
    kb.setQuestionGenError(SAFE_FAILURE_MESSAGE);
    kb.setQuestionGenUpdatedAt(LocalDateTime.now());
  }

  @Transactional(rollbackFor = Exception.class)
  public boolean replaceQuestionsAndComplete(
      Long knowledgeBaseId,
      String taskId,
      String attemptId,
      List<KnowledgeBaseQuestionEntity> questions,
      int skippedCount
  ) {
    KnowledgeBaseEntity kb = lockKnowledgeBaseOrNull(knowledgeBaseId);
    if (!ownsClaim(kb, taskId, attemptId)) {
      return false;
    }

    questions.forEach(question -> question.setKnowledgeBase(kb));
    questionRepository.deleteByKnowledgeBaseAndStatus(knowledgeBaseId, KnowledgeBaseQuestionStatus.DRAFT);
    questionRepository.saveAll(questions);

    int savedCount = questions.size();
    String message = skippedCount > 0
        ? String.format("已生成 %d 道题，跳过 %d 道重复题", savedCount, skippedCount)
        : String.format("已生成 %d 道题", savedCount);
    kb.setQuestionGenAttemptId(null);
    kb.setQuestionGenStatus(QuestionGenStatus.COMPLETED);
    kb.setQuestionGenError(null);
    kb.setQuestionGenMessage(message);
    kb.setQuestionGenSavedCount(savedCount);
    kb.setQuestionGenSkippedCount(skippedCount);
    kb.setQuestionGenUpdatedAt(LocalDateTime.now());
    return true;
  }

  @Transactional(rollbackFor = Exception.class)
  public OptionalInt recoverIfStale(
      Long knowledgeBaseId,
      String taskId,
      QuestionGenStatus expectedStatus,
      LocalDateTime threshold
  ) {
    KnowledgeBaseEntity kb = lockKnowledgeBaseOrNull(knowledgeBaseId);
    if (!isActive(expectedStatus) || !matches(kb, taskId, expectedStatus)
        || !isStale(kb.getQuestionGenUpdatedAt(), threshold)) {
      return OptionalInt.empty();
    }
    // 只有领取执行后超时才消耗重试次数，单纯补投尚未领取的消息不计次。
    if (expectedStatus == QuestionGenStatus.QUEUED) {
      kb.setQuestionGenUpdatedAt(LocalDateTime.now());
    } else if (!requeueOrFail(kb)) {
      return OptionalInt.empty();
    }
    return OptionalInt.of(kb.getQuestionGenRetryCount());
  }

  private KnowledgeBaseEntity lockKnowledgeBase(Long knowledgeBaseId) {
    return knowledgeBaseRepository.findByIdForUpdate(knowledgeBaseId)
        .orElseThrow(() -> new BusinessException(ErrorCode.KNOWLEDGE_BASE_NOT_FOUND));
  }

  private KnowledgeBaseEntity lockKnowledgeBaseOrNull(Long knowledgeBaseId) {
    return knowledgeBaseRepository.findByIdForUpdate(knowledgeBaseId).orElse(null);
  }

  private boolean matches(
      KnowledgeBaseEntity kb,
      String taskId,
      QuestionGenStatus expectedStatus
  ) {
    return kb != null
        && taskId.equals(kb.getQuestionGenTaskId())
        && kb.getQuestionGenStatus() == expectedStatus;
  }

  private boolean ownsClaim(KnowledgeBaseEntity kb, String taskId, String attemptId) {
    return matches(kb, taskId, QuestionGenStatus.PROCESSING)
        && attemptId != null && attemptId.equals(kb.getQuestionGenAttemptId());
  }

  private boolean isActive(QuestionGenStatus status) {
    return status == QuestionGenStatus.QUEUED || status == QuestionGenStatus.PROCESSING;
  }

  private boolean isStale(LocalDateTime updatedAt, LocalDateTime threshold) {
    return updatedAt == null || updatedAt.isBefore(threshold);
  }

  private String writeConfig(QuestionGenerationConfig config) {
    try {
      return objectMapper.writeValueAsString(config);
    } catch (JacksonException e) {
      throw new BusinessException(ErrorCode.INTERNAL_ERROR, "序列化题目生成配置失败", e);
    }
  }

  private QuestionGenerationConfig readConfigOrNull(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    try {
      return objectMapper.readValue(value, QuestionGenerationConfig.class);
    } catch (JacksonException e) {
      throw new BusinessException(ErrorCode.INTERNAL_ERROR, "解析题目生成配置失败", e);
    }
  }

  private QuestionGenStatusResponse toResponse(
      KnowledgeBaseEntity kb,
      QuestionGenerationConfig config
  ) {
    return new QuestionGenStatusResponse(
        kb.getId(),
        kb.getQuestionGenStatus() == null ? QuestionGenStatus.NONE : kb.getQuestionGenStatus(),
        kb.getQuestionGenTaskId(),
        config,
        kb.getQuestionGenSavedCount() == null ? 0 : kb.getQuestionGenSavedCount(),
        kb.getQuestionGenSkippedCount() == null ? 0 : kb.getQuestionGenSkippedCount(),
        kb.getQuestionGenMessage(),
        kb.getQuestionGenError(),
        kb.getQuestionGenUpdatedAt()
    );
  }
}
