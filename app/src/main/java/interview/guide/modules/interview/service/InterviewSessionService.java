package interview.guide.modules.interview.service;

import interview.guide.common.ai.LlmProviderRegistry;
import interview.guide.common.constant.CommonConstants.InterviewDefaults;
import interview.guide.common.exception.BusinessException;
import interview.guide.common.exception.ErrorCode;
import interview.guide.infrastructure.mapper.InterviewMapper;
import interview.guide.infrastructure.redis.InterviewSessionCache.CachedSession;
import interview.guide.infrastructure.redis.InterviewSessionCache;
import interview.guide.infrastructure.redis.RedisService.LockedOperation;
import interview.guide.infrastructure.redis.RedisService;
import interview.guide.modules.auth.model.AccountPrincipal;
import interview.guide.modules.interview.listener.EvaluateStreamProducer;
import interview.guide.modules.interview.model.CreateInterviewRequest;
import interview.guide.modules.interview.model.HistoricalQuestion;
import interview.guide.modules.interview.model.InterviewAnswerEntity;
import interview.guide.modules.interview.model.InterviewQuestionDTO;
import interview.guide.modules.interview.model.InterviewReportDTO;
import interview.guide.modules.interview.model.InterviewSessionDTO.SessionStatus;
import interview.guide.modules.interview.model.InterviewSessionDTO;
import interview.guide.modules.interview.model.InterviewSessionEntity;
import interview.guide.modules.interview.model.SubmitAnswerRequest;
import interview.guide.modules.interview.model.SubmitAnswerResponse;
import interview.guide.modules.resume.model.ResumeEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.HashMap;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 面试会话管理服务
 * 管理面试会话的生命周期，使用 Redis 缓存会话状态
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InterviewSessionService {

    private static final String CREATE_LOCK_PREFIX = "interview:create:";

    private final InterviewQuestionService questionService;
    private final AnswerEvaluationService evaluationService;
    private final InterviewPersistenceService persistenceService;
    private final InterviewSessionCache sessionCache;
    private final ObjectMapper objectMapper;
    private final EvaluateStreamProducer evaluateStreamProducer;
    private final LlmProviderRegistry llmProviderRegistry;
    private final RedisService redisService;
    private final InterviewMapper interviewMapper;

    /**
     * 创建新的面试会话
     * 注意：如果已有未完成的会话，不会创建新的，而是返回现有会话
     * 前端应该先调用 findUnfinishedSession 检查，或者使用 forceCreate 参数强制创建
     */
    public InterviewSessionDTO createSession(AccountPrincipal account, CreateInterviewRequest request,
                                             ResumeEntity resume) {
        String requestId = normalizeRequestId(request.requestId());
        if (requestId == null) {
            return createSessionInternal(account, request, resume, null);
        }
        Long userId = account.getUserId();
        String key = userId + ":" + requestId;
        return redisService.executeWithLock(CREATE_LOCK_PREFIX + key, 185, 600, TimeUnit.SECONDS, () -> {
            // 复用未完成的会话时，新的请求编号只存在于 Redis 中。
            String resultKey = "interview:create:result:" + key;
            String previous = redisService.get(resultKey);
            if (previous != null && persistenceService.ownsSession(userId, previous)) {
                return getSession(userId, previous);
            }
            var created = createSessionInternal(account, request, resume, requestId);
            redisService.set(resultKey, created.sessionId(), Duration.ofDays(1));
            return created;
        });
    }

    private InterviewSessionDTO createSessionInternal(AccountPrincipal account, CreateInterviewRequest request,
                                                      ResumeEntity resume, String requestId) {
        Long userId = account.getUserId();
        if (requestId != null) {
            var existing = persistenceService.findByRequestId(userId, requestId);
            if (existing.isPresent()) {
                return getSession(userId, existing.get().getSessionId());
            }
        }
        // 如果指定了resumeId且未强制创建，检查是否有未完成的会话
        if (request.resumeId() != null && !Boolean.TRUE.equals(request.forceCreate())) {
            Optional<InterviewSessionDTO> unfinishedOpt = findUnfinishedSession(userId, request.resumeId());
            if (unfinishedOpt.isPresent()) {
                log.info("检测到未完成的面试会话，返回现有会话: resumeId={}, sessionId={}",
                    request.resumeId(), unfinishedOpt.get().sessionId());
                return unfinishedOpt.get();
            }
        }

        String sessionId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        String skillId = request.skillId() != null ? request.skillId() : InterviewDefaults.SKILL_ID;
        String difficulty = request.difficulty() != null ? request.difficulty() : InterviewDefaults.DIFFICULTY;

        log.info("创建新面试会话: {}, skill: {}, difficulty: {}, questionCount: {}, resumeId: {}",
            sessionId, skillId, difficulty, request.questionCount(), request.resumeId());

        // 获取历史问题（通用模式按 skillId 查询，有简历时按 resumeId + skillId 精确匹配）
        List<HistoricalQuestion> historicalQuestions =
            persistenceService.getHistoricalQuestions(userId, skillId, request.resumeId());

        String provider = account.isAdmin() ? request.llmProvider() : null;
        // 关联简历时只使用已校验归属的数据库正文。
        String resumeText = resume == null ? request.resumeText() : resume.getResumeText();
        if (resumeText == null) {
            resumeText = "";
        }
        List<InterviewQuestionDTO> questions = questionService.generateQuestionsBySkill(
            provider, skillId, difficulty, resumeText, request.questionCount(), historicalQuestions,
            request.customCategories(), request.jdText());

        try {
            persistenceService.saveSession(userId, sessionId, resume, questions, provider, skillId,
                difficulty, requestId, null, null);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            if (requestId != null) {
                var existing = persistenceService.findByRequestId(userId, requestId);
                if (existing.isPresent()) {
                    return getSession(userId, existing.get().getSessionId());
                }
            }
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "创建面试会话失败，请重试", e);
        }

        // 题单落库成功后才能写缓存并返回会话 ID。
        sessionCache.saveSession(
            userId, sessionId,
            resumeText,
            request.resumeId(),
            null,
            null,
            questions,
            0,
            SessionStatus.CREATED
        );

        return new InterviewSessionDTO(
            sessionId,
            resumeText,
            questions.size(),
            0,
            questions,
            SessionStatus.CREATED,
            null,
            null
        );
    }

    public InterviewSessionDTO createSessionFromQuestions(Long userId, List<InterviewQuestionDTO> questions,
                                                          String llmProvider,
                                                          String skillId,
                                                          String difficulty,
                                                          Long knowledgeBaseId,
                                                          String interviewCategory) {
        if (questions == null || questions.isEmpty()) {
            throw new BusinessException(ErrorCode.INTERVIEW_QUESTION_NOT_FOUND, "面试题目不能为空");
        }

        String sessionId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        persistenceService.saveSession(
            userId, sessionId, null, questions, llmProvider, skillId, difficulty,
            null, knowledgeBaseId, interviewCategory);
        sessionCache.saveSession(userId, sessionId, "", null, knowledgeBaseId, interviewCategory,
            questions, 0, SessionStatus.CREATED);

        return new InterviewSessionDTO(
            sessionId,
            "",
            questions.size(),
            0,
            questions,
            SessionStatus.CREATED,
            knowledgeBaseId,
            interviewCategory
        );
    }

    private String normalizeRequestId(String requestId) {
        if (requestId == null || requestId.isBlank()) {
            return null;
        }

        String normalized = requestId.trim();
        if (!normalized.matches("[A-Za-z0-9_-]{8,64}")) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "requestId 格式不正确");
        }
        return normalized;
    }

    /**
     * 获取会话信息（优先从缓存获取，缓存未命中则从数据库恢复）
     */
    public InterviewSessionDTO getSession(Long userId, String sessionId) {
        return toDTO(getOrRestoreSession(userId, sessionId));
    }

    /**
     * 查找并恢复未完成的面试会话
     */
    public Optional<InterviewSessionDTO> findUnfinishedSession(Long userId, Long resumeId) {
        try {
            var cached = sessionCache.findUnfinishedSession(userId, resumeId);
            if (cached.isPresent() && persistenceService.ownsSession(userId, cached.get().getSessionId())) {
                return Optional.of(toDTO(cached.get()));
            }

            // 缓存未命中，从数据库查找
            Optional<InterviewSessionEntity> entityOpt = persistenceService.findUnfinishedSession(userId, resumeId);
            if (entityOpt.isEmpty()) {
                return Optional.empty();
            }

            InterviewSessionDTO session = getSession(userId, entityOpt.get().getSessionId());
            if (isUnfinished(session.status())) {
                return Optional.of(session);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "恢复未完成会话失败", e);
        }
        return Optional.empty();
    }

    private boolean isUnfinished(SessionStatus status) {
        return status == SessionStatus.CREATED || status == SessionStatus.IN_PROGRESS;
    }

    /**
     * 查找并恢复未完成的面试会话，如果不存在则抛出异常
     */
    public InterviewSessionDTO findUnfinishedSessionOrThrow(Long userId, Long resumeId) {
        return findUnfinishedSession(userId, resumeId)
            .orElseThrow(() -> new BusinessException(ErrorCode.INTERVIEW_SESSION_NOT_FOUND, "未找到未完成的面试会话"));
    }

    private <T> T withSessionLock(Long userId, String sessionId, LockedOperation<T> operation) {
        // 同一场面试的缓存回填、暂存和提交顺序执行。Redisson 在持锁期间自动续期。
        return redisService.executeWithLock("interview:progress:" + userId + ":" + sessionId, 5, -1,
            TimeUnit.SECONDS, operation);
    }

    private List<InterviewQuestionDTO> loadQuestionsWithAnswers(Long userId, InterviewSessionEntity entity) {
        List<InterviewQuestionDTO> questions = objectMapper.readValue(
            entity.getQuestionsJson(),
            new TypeReference<>() {}
        );

        List<InterviewAnswerEntity> answers = persistenceService.findAnswersBySessionId(userId, entity.getSessionId());
        for (InterviewAnswerEntity answer : answers) {
            int index = answer.getQuestionIndex();
            if (index >= 0 && index < questions.size()) {
                InterviewQuestionDTO question = questions.get(index);
                questions.set(index, question.withAnswer(answer.getUserAnswer()));
            }
        }
        return questions;
    }

    /**
     * 从实体恢复会话并缓存到 Redis
     */
    private CachedSession restoreSessionFromEntity(Long userId, InterviewSessionEntity entity) {
        try {
            var questions = loadQuestionsWithAnswers(userId, entity);
            SessionStatus status = convertStatus(entity.getStatus());

            // 保存到 Redis 缓存
            return sessionCache.saveSession(
                userId, entity.getSessionId(),
                entity.getResume() != null ? entity.getResume().getResumeText() : "",
                entity.getResume() != null ? entity.getResume().getId() : null,
                entity.getKnowledgeBaseId(),
                entity.getInterviewCategory(),
                questions,
                entity.getCurrentQuestionIndex(),
                status
            );
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "恢复面试会话失败", e);
        }
    }

    private SessionStatus convertStatus(InterviewSessionEntity.SessionStatus status) {
        return switch (status) {
            case CREATED -> SessionStatus.CREATED;
            case IN_PROGRESS -> SessionStatus.IN_PROGRESS;
            case COMPLETED -> SessionStatus.COMPLETED;
            case EVALUATED -> SessionStatus.EVALUATED;
        };
    }

    /**
     * 获取当前问题的响应（包含完成状态）
     */
    public Map<String, Object> getCurrentQuestionResponse(Long userId, String sessionId) {
        InterviewQuestionDTO question = getCurrentQuestion(userId, sessionId);
        if (question == null) {
            return Map.of("completed", true, "message", "面试已结束");
        }
        return Map.of(
            "completed", false,
            "question", question
        );
    }

    /**
     * 获取当前问题
     */
    public InterviewQuestionDTO getCurrentQuestion(Long userId, String sessionId) {
        return withSessionLock(userId, sessionId, () -> readCurrentQuestion(userId, sessionId));
    }

    private InterviewQuestionDTO readCurrentQuestion(Long userId, String sessionId) {
        CachedSession session = getOrRestoreSession(userId, sessionId);
        // 提前交卷保留真实答题进度，题号可能仍指向未答题。
        if (!isUnfinished(session.getStatus())) {
            return null;
        }
        List<InterviewQuestionDTO> questions = session.getQuestions(objectMapper);

        if (session.getCurrentIndex() >= questions.size()) {
            return null; // 所有问题已回答完
        }

        // 更新状态为进行中
        if (session.getStatus() == SessionStatus.CREATED) {
            persistenceService.updateSessionStatus(userId, sessionId, InterviewSessionEntity.SessionStatus.IN_PROGRESS);
            sessionCache.updateSessionStatus(userId, sessionId, SessionStatus.IN_PROGRESS);
        }

        return questions.get(session.getCurrentIndex());
    }

    /**
     * 提交答案（并进入下一题）
     * 如果是最后一题，自动触发异步评估
     */
    public SubmitAnswerResponse submitAnswer(Long userId, SubmitAnswerRequest request) {
        return withSessionLock(userId, request.sessionId(), () -> saveCurrentAnswer(userId, request, true));
    }

    public void saveAnswer(Long userId, SubmitAnswerRequest request) {
        withSessionLock(userId, request.sessionId(), () -> saveCurrentAnswer(userId, request, false));
    }

    private SubmitAnswerResponse saveCurrentAnswer(Long userId, SubmitAnswerRequest request, boolean advance) {
        String sessionId = request.sessionId();
        CachedSession session = getOrRestoreSession(userId, sessionId);
        var questions = session.getQuestions(objectMapper);
        int index = request.questionIndex();
        if (index < 0 || index >= questions.size()) {
            throw new BusinessException(ErrorCode.INTERVIEW_QUESTION_NOT_FOUND, "无效的问题索引: " + index);
        }
        if (!isUnfinished(session.getStatus())) {
            throw new BusinessException(ErrorCode.INTERVIEW_ALREADY_COMPLETED, "面试已结束");
        }
        if (index != session.getCurrentIndex()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "面试进度已变化，请刷新后继续");
        }

        // 暂存和提交共用同一把锁与事务，只有正式提交才推进题号。
        var question = questions.get(index);
        int nextIndex = advance ? index + 1 : index;
        boolean completed = nextIndex == questions.size();
        sessionCache.invalidateProgress(userId, sessionId);
        try {
            persistenceService.saveAnswer(userId, request, question, nextIndex, completed);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERVIEW_ANSWER_SAVE_FAILED, "保存答案失败，请稍后重试", e);
        }

        questions.set(index, question.withAnswer(request.answer()));
        try {
            sessionCache.saveProgress(userId, session, questions, nextIndex,
                completed ? SessionStatus.COMPLETED : SessionStatus.IN_PROGRESS);
        } catch (Exception e) {
            log.warn("面试进度已落库，缓存写入失败: sessionId={}", sessionId, e);
        }
        if (completed) {
            evaluateStreamProducer.sendEvaluateTask(sessionId);
        }
        return new SubmitAnswerResponse(!completed, completed ? null : questions.get(nextIndex),
            nextIndex, questions.size());
    }

    /**
     * 提前交卷（触发异步评估）
     */
    public void completeInterview(Long userId, String sessionId) {
        withSessionLock(userId, sessionId, () -> {
            completeSession(userId, sessionId);
            return null;
        });
    }

    private void completeSession(Long userId, String sessionId) {
        CachedSession session = getOrRestoreSession(userId, sessionId);

        if (session.getStatus() == SessionStatus.COMPLETED || session.getStatus() == SessionStatus.EVALUATED) {
            throw new BusinessException(ErrorCode.INTERVIEW_ALREADY_COMPLETED);
        }

        // 与正常交卷一样，先让旧进度失效。回写失败时，后续读请求会持锁从数据库恢复。
        sessionCache.invalidateProgress(userId, sessionId);
        persistenceService.updateSessionStatus(userId, sessionId, InterviewSessionEntity.SessionStatus.COMPLETED);
        try {
            sessionCache.saveProgress(userId, session, session.getQuestions(objectMapper),
                session.getCurrentIndex(), SessionStatus.COMPLETED);
        } catch (Exception e) {
            log.warn("面试已交卷，缓存更新失败: sessionId={}", sessionId, e);
        }
        // 发送评估任务到 Redis Stream
        evaluateStreamProducer.sendEvaluateTask(sessionId);

        log.info("会话 {} 提前交卷，评估任务已入队", sessionId);
    }

    /**
     * 获取或恢复会话（优先从缓存获取）
     */
    private CachedSession getOrRestoreSession(Long userId, String sessionId) {
        var cached = sessionCache.getSession(userId, sessionId);
        if (cached.isPresent()) {
            // 清理缓存可能失败。数据库中已删除的会话不能凭旧缓存恢复。
            if (!persistenceService.ownsSession(userId, sessionId)) {
                throw new BusinessException(ErrorCode.INTERVIEW_SESSION_NOT_FOUND);
            }
            sessionCache.refreshSessionTTL(userId, sessionId);
            return cached.get();
        }

        return withSessionLock(userId, sessionId, () -> {
            var entity = persistenceService.findOwnedSession(userId, sessionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INTERVIEW_SESSION_NOT_FOUND));
            return sessionCache.getSession(userId, sessionId)
                .orElseGet(() -> restoreSessionFromEntity(userId, entity));
        });
    }

    /**
     * 报告请求和 Stream 消费共用可续期的评估锁。拿到锁后再查库，避免等待期间读取旧快照。
     * 与进度锁分开，模型调用不阻塞答题状态查询，也不占用数据库事务。
     */
    public InterviewReportDTO generateReport(Long userId, String sessionId) {
        return redisService.executeWithLock("interview:evaluate:" + userId + ":" + sessionId,
            180, -1, TimeUnit.SECONDS, () -> loadOrGenerateReport(userId, sessionId));
    }

    private InterviewReportDTO loadOrGenerateReport(Long userId, String sessionId) {
        var entity = persistenceService.findOwnedSession(userId, sessionId)
            .orElseThrow(() -> new BusinessException(ErrorCode.INTERVIEW_SESSION_NOT_FOUND));
        if (entity.getStatus() == InterviewSessionEntity.SessionStatus.EVALUATED) {
            return readSavedReport(entity);
        }
        if (entity.getStatus() != InterviewSessionEntity.SessionStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.INTERVIEW_NOT_COMPLETED, "面试尚未完成，无法生成报告");
        }

        var questions = loadQuestionsWithAnswers(userId, entity);
        // 未关联简历时，创建请求直接提交的正文只保存在该账号的会话缓存中。
        String resumeText = entity.getResume() != null
            ? entity.getResume().getResumeText()
            : sessionCache.getSession(userId, sessionId).map(CachedSession::getResumeText).orElse("");
        ChatClient chatClient = llmProviderRegistry.getChatClientOrDefault(entity.getLlmProvider());
        InterviewReportDTO report = evaluationService.evaluateInterview(
            chatClient, sessionId, resumeText, questions, entity.getSkillId());

        persistenceService.saveReport(userId, sessionId, report);
        try {
            sessionCache.updateSessionStatus(userId, sessionId, SessionStatus.EVALUATED);
        } catch (Exception e) {
            log.warn("面试报告已落库，缓存更新失败: sessionId={}", sessionId, e);
        }
        return report;
    }

    private InterviewReportDTO readSavedReport(InterviewSessionEntity session) {
        var answers = persistenceService.findAnswersBySessionId(session.getUserId(), session.getSessionId());
        var details = interviewMapper.toQuestionEvaluations(answers);
        // 与 UnifiedEvaluationService 保持相同的题号顺序、类别分组和均分取整规则。
        var scores = new HashMap<String, IntSummaryStatistics>();
        for (var detail : details) {
            scores.computeIfAbsent(detail.category(), key -> new IntSummaryStatistics()).accept(detail.score());
        }
        var categories = scores.entrySet().stream().map(entry -> new InterviewReportDTO.CategoryScore(
            entry.getKey(), (int) entry.getValue().getAverage(), (int) entry.getValue().getCount())).toList();
        return new InterviewReportDTO(session.getSessionId(), details.size(), session.getOverallScore(),
            categories, details, session.getOverallFeedback(),
            readList(session.getStrengthsJson(), new TypeReference<>() {}),
            readList(session.getImprovementsJson(), new TypeReference<>() {}),
            readList(session.getReferenceAnswersJson(), new TypeReference<>() {}));
    }

    private <T> List<T> readList(String json, TypeReference<List<T>> type) {
        return json == null ? List.of() : objectMapper.readValue(json, type);
    }

    public void deleteSession(Long userId, String sessionId) {
        withSessionLock(userId, sessionId, () -> {
            persistenceService.deleteSessionBySessionId(userId, sessionId);
            try {
                sessionCache.deleteSession(userId, sessionId);
            } catch (Exception e) {
                log.warn("会话已删除，清理缓存失败: sessionId={}", sessionId, e);
            }
            return null;
        });
    }

    // 简历级联删除已经在数据库提交，等正在保存的草稿完成回写后再清理缓存。
    public void clearDeletedSessionCache(Long userId, String sessionId) {
        withSessionLock(userId, sessionId, () -> {
            sessionCache.deleteSession(userId, sessionId);
            return null;
        });
    }

    /**
     * 将缓存会话转换为 DTO
     */
    private InterviewSessionDTO toDTO(CachedSession session) {
        List<InterviewQuestionDTO> questions = session.getQuestions(objectMapper);
        return new InterviewSessionDTO(
            session.getSessionId(),
            session.getResumeText(),
            questions.size(),
            session.getCurrentIndex(),
            questions,
            session.getStatus(),
            session.getKnowledgeBaseId(),
            session.getInterviewCategory()
        );
    }
}
