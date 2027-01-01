package interview.guide.modules.interview.service;

import interview.guide.common.constant.CommonConstants.InterviewDefaults;
import interview.guide.common.exception.BusinessException;
import interview.guide.common.exception.ErrorCode;
import interview.guide.common.model.AsyncTaskStatus;
import interview.guide.modules.interview.model.HistoricalQuestion;
import interview.guide.modules.interview.model.InterviewAnswerEntity;
import interview.guide.modules.interview.model.InterviewQuestionDTO;
import interview.guide.modules.interview.model.InterviewReportDTO;
import interview.guide.modules.interview.model.InterviewSessionEntity.SessionStatus;
import interview.guide.modules.interview.model.InterviewSessionEntity;
import interview.guide.modules.interview.model.SessionListItemDTO;
import interview.guide.modules.interview.model.SubmitAnswerRequest;
import interview.guide.modules.interview.repository.InterviewAnswerRepository;
import interview.guide.modules.interview.repository.InterviewSessionRepository;
import interview.guide.modules.resume.model.ResumeEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 面试持久化服务
 * 面试会话和答案的持久化
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InterviewPersistenceService {
    
    private final InterviewSessionRepository sessionRepository;
    private final InterviewAnswerRepository answerRepository;
    private final ObjectMapper objectMapper;
    
    /**
     * 保存新的面试会话（支持可选简历）
     */
    @Transactional(rollbackFor = Exception.class)
    public InterviewSessionEntity saveSession(Long userId, String sessionId, ResumeEntity resume,
                                              List<InterviewQuestionDTO> questions, String llmProvider,
                                              String skillId, String difficulty, String requestId,
                                              Long knowledgeBaseId, String interviewCategory) {
        if (resume != null && !userId.equals(resume.getUserId())) {
            throw new BusinessException(ErrorCode.RESUME_NOT_FOUND);
        }
        try {
            InterviewSessionEntity session = new InterviewSessionEntity();
            session.setUserId(userId);
            session.setSessionId(sessionId);
            session.setRequestId(requestId);
            session.setTotalQuestions(questions.size());
            session.setCurrentQuestionIndex(0);
            session.setStatus(InterviewSessionEntity.SessionStatus.CREATED);
            session.setQuestionsJson(objectMapper.writeValueAsString(questions));
            session.setLlmProvider(llmProvider != null ? llmProvider : "default");
            session.setSkillId(skillId != null ? skillId : InterviewDefaults.SKILL_ID);
            session.setDifficulty(difficulty != null ? difficulty : InterviewDefaults.DIFFICULTY);
            session.setSourceType(knowledgeBaseId == null ? "NORMAL" : "KNOWLEDGE_BASE");
            session.setKnowledgeBaseId(knowledgeBaseId);
            session.setInterviewCategory(interviewCategory);

            session.setResume(resume);

            InterviewSessionEntity saved = sessionRepository.save(session);
            log.info("面试会话已保存: sessionId={}, skillId={}, resumeId={}, sourceType={}",
                sessionId, skillId, resume == null ? null : resume.getId(), session.getSourceType());

            return saved;
        } catch (JacksonException e) {
            log.error("序列化问题列表失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "保存会话失败");
        }
    }
    
    /**
     * 更新会话状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateSessionStatus(Long userId, String sessionId, SessionStatus status) {
        var session = lockUnfinishedSession(userId, sessionId);
        session.setStatus(status);
        if (status == SessionStatus.COMPLETED) {
            session.setCompletedAt(LocalDateTime.now());
            session.setEvaluateStatus(AsyncTaskStatus.PENDING);
            session.setEvaluateError(null);
        }
    }

    /**
     * 在同一事务中校验题号并保存答案和面试进度。
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveAnswer(Long userId, SubmitAnswerRequest request, InterviewQuestionDTO question,
                             int nextIndex, boolean completed) {
        var session = lockUnfinishedSession(userId, request.sessionId());
        if (!request.questionIndex().equals(session.getCurrentQuestionIndex())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "面试进度已变化，请刷新后继续");
        }

        var answer = answerRepository
            .findBySession_UserIdAndSession_SessionIdAndQuestionIndex(userId, request.sessionId(), request.questionIndex())
            .orElseGet(InterviewAnswerEntity::new);
        answer.setSession(session);
        answer.setQuestionIndex(request.questionIndex());
        answer.setQuestion(question.question());
        answer.setCategory(question.category());
        answer.setUserAnswer(request.answer());
        answer.setScore(0);
        answer.setFeedback(null);
        answerRepository.save(answer);

        session.setCurrentQuestionIndex(nextIndex);
        session.setStatus(completed ? SessionStatus.COMPLETED : SessionStatus.IN_PROGRESS);
        if (completed) {
            session.setCompletedAt(LocalDateTime.now());
            session.setEvaluateStatus(AsyncTaskStatus.PENDING);
        }
    }

    private InterviewSessionEntity lockUnfinishedSession(Long userId, String sessionId) {
        var session = sessionRepository.findByUserIdAndSessionIdForUpdate(userId, sessionId)
            .orElseThrow(() -> new BusinessException(ErrorCode.INTERVIEW_SESSION_NOT_FOUND));
        if (session.getStatus() == SessionStatus.COMPLETED || session.getStatus() == SessionStatus.EVALUATED) {
            throw new BusinessException(ErrorCode.INTERVIEW_ALREADY_COMPLETED);
        }
        return session;
    }

    @Transactional
    public boolean updatePendingEvaluation(String sessionId, AsyncTaskStatus status, String error) {
        return sessionRepository.updatePendingEvaluation(sessionId, status, error) == 1;
    }

    /** 报告、逐题评分和评估终态必须在同一事务中提交。 */
    @Transactional(rollbackFor = Exception.class)
    public void saveReport(Long userId, String sessionId, InterviewReportDTO report) {
        try {
            var session = sessionRepository.findByUserIdAndSessionIdForUpdate(userId, sessionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INTERVIEW_SESSION_NOT_FOUND));
            session.setOverallScore(report.overallScore());
            session.setOverallFeedback(report.overallFeedback());
            session.setStrengthsJson(objectMapper.writeValueAsString(report.strengths()));
            session.setImprovementsJson(objectMapper.writeValueAsString(report.improvements()));
            session.setReferenceAnswersJson(objectMapper.writeValueAsString(report.referenceAnswers()));
            session.setStatus(InterviewSessionEntity.SessionStatus.EVALUATED);
            session.setEvaluateStatus(AsyncTaskStatus.COMPLETED);
            session.setEvaluateError(null);

            // 查询已存在的答案，建立索引
            List<InterviewAnswerEntity> existingAnswers = findAnswersBySessionId(userId, sessionId);
            Map<Integer, InterviewAnswerEntity> answerMap = existingAnswers.stream()
                .collect(Collectors.toMap(
                    InterviewAnswerEntity::getQuestionIndex,
                    a -> a,
                    (a1, a2) -> a1
                ));

            // 建立参考答案索引
            Map<Integer, InterviewReportDTO.ReferenceAnswer> refAnswerMap = report.referenceAnswers().stream()
                .collect(Collectors.toMap(
                    InterviewReportDTO.ReferenceAnswer::questionIndex,
                    r -> r,
                    (r1, r2) -> r1
                ));

            List<InterviewAnswerEntity> answersToSave = new ArrayList<>();

            // 遍历所有评估结果，更新或创建答案记录
            for (InterviewReportDTO.QuestionEvaluation eval : report.questionDetails()) {
                InterviewAnswerEntity answer = answerMap.get(eval.questionIndex());

                if (answer == null) {
                    // 未回答的题目，创建新记录
                    answer = new InterviewAnswerEntity();
                    answer.setSession(session);
                    answer.setQuestionIndex(eval.questionIndex());
                    answer.setQuestion(eval.question());
                    answer.setCategory(eval.category());
                    answer.setUserAnswer(null);  // 未回答
                    log.debug("为未回答的题目 {} 创建答案记录", eval.questionIndex());
                }

                // 更新评分和反馈
                answer.setScore(eval.score());
                answer.setFeedback(eval.feedback());

                // 设置参考答案和关键点
                InterviewReportDTO.ReferenceAnswer refAns = refAnswerMap.get(eval.questionIndex());
                if (refAns != null) {
                    answer.setReferenceAnswer(refAns.referenceAnswer());
                    if (refAns.keyPoints() != null && !refAns.keyPoints().isEmpty()) {
                        answer.setKeyPointsJson(objectMapper.writeValueAsString(refAns.keyPoints()));
                    }
                }

                answersToSave.add(answer);
            }

            answerRepository.saveAll(answersToSave);
            log.info("面试报告已保存: sessionId={}, score={}, 答案数={}",
                sessionId, report.overallScore(), answersToSave.size());

        } catch (JacksonException e) {
            throw new BusinessException(ErrorCode.INTERVIEW_EVALUATION_FAILED, "保存面试报告失败", e);
        }
    }
    
    public boolean ownsSession(Long userId, String sessionId) {
        return sessionRepository.existsByUserIdAndSessionId(userId, sessionId);
    }

    public Optional<InterviewSessionEntity> findOwnedSession(Long userId, String sessionId) {
        return sessionRepository.findWithResumeByUserIdAndSessionId(userId, sessionId);
    }

    public InterviewSessionEntity requireOwnedSession(Long userId, String sessionId) {
        return sessionRepository.findWithAnswersByUserIdAndSessionId(userId, sessionId)
            .orElseThrow(() -> new BusinessException(ErrorCode.INTERVIEW_SESSION_NOT_FOUND));
    }

    public Optional<InterviewSessionEntity> findByRequestId(Long userId, String requestId) {
        return sessionRepository.findByUserIdAndRequestId(userId, requestId);
    }
    
    /**
     * 获取简历的所有面试记录
     */
    public List<InterviewSessionEntity> findByResumeId(Long userId, Long resumeId) {
        return sessionRepository.findByUserIdAndResumeIdOrderByCreatedAtDesc(userId, resumeId);
    }

    @Transactional(readOnly = true)
    public List<SessionListItemDTO> findAllListItems(Long userId) {
        return sessionRepository.findAllListItems(userId);
    }
    
    /**
     * 删除简历的所有面试会话
     * 由于InterviewSessionEntity设置了cascade = CascadeType.ALL, orphanRemoval = true
     * 删除会话会自动删除关联的答案
     */
    @Transactional(rollbackFor = Exception.class)
    public List<String> deleteSessionsByResumeId(Long userId, Long resumeId) {
        List<InterviewSessionEntity> sessions = findByResumeId(userId, resumeId);
        if (!sessions.isEmpty()) {
            sessionRepository.deleteAll(sessions);
            log.info("已删除 {} 个面试会话（包含所有答案）", sessions.size());
        }
        return sessions.stream().map(InterviewSessionEntity::getSessionId).toList();
    }
    
    /**
     * 删除单个面试会话
     * 由于InterviewSessionEntity设置了cascade = CascadeType.ALL, orphanRemoval = true
     * 删除会话会自动删除关联的答案
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteSessionBySessionId(Long userId, String sessionId) {
        sessionRepository.delete(requireOwnedSession(userId, sessionId));
        log.info("已删除面试会话: sessionId={}", sessionId);
    }
    
    /**
     * 查找未完成的面试会话（CREATED或IN_PROGRESS状态）
     */
    public Optional<InterviewSessionEntity> findUnfinishedSession(Long userId, Long resumeId) {
        List<InterviewSessionEntity.SessionStatus> unfinishedStatuses = List.of(
            InterviewSessionEntity.SessionStatus.CREATED,
            InterviewSessionEntity.SessionStatus.IN_PROGRESS
        );
        return sessionRepository.findFirstByUserIdAndResumeIdAndStatusInOrderByCreatedAtDesc(
            userId, resumeId, unfinishedStatuses);
    }
    
    /**
     * 根据会话ID查找所有答案
     */
    public List<InterviewAnswerEntity> findAnswersBySessionId(Long userId, String sessionId) {
        return answerRepository.findBySession_UserIdAndSession_SessionIdOrderByQuestionIndex(userId, sessionId);
    }

    private static final int MAX_HISTORICAL_QUESTIONS = 60;

    /**
     * 获取历史提问列表（结构化，按分类压缩用）。
     * 有 resumeId 时精确匹配 resumeId + skillId；无 resumeId 时按 skillId 查全部（通用模式兜底）。
     */
    public List<HistoricalQuestion> getHistoricalQuestions(Long userId, String skillId, Long resumeId) {
        List<InterviewSessionEntity> sessions;
        if (resumeId != null) {
            sessions = sessionRepository.findTop10ByUserIdAndResumeIdAndSkillIdOrderByCreatedAtDesc(
                userId, resumeId, skillId);
        } else {
            sessions = sessionRepository.findTop10ByUserIdAndSkillIdOrderByCreatedAtDesc(userId, skillId);
        }

        log.info("加载历史题目: skillId={}, resumeId={}, 查到 {} 个历史会话", skillId, resumeId, sessions.size());

        LinkedHashSet<String> seen = new LinkedHashSet<>();
        List<HistoricalQuestion> result = sessions.stream()
            .map(InterviewSessionEntity::getQuestionsJson)
            .filter(json -> json != null && !json.isEmpty())
            .flatMap(json -> {
                try {
                    List<InterviewQuestionDTO> questions = objectMapper.readValue(json,
                        new TypeReference<List<InterviewQuestionDTO>>() {});
                    return questions.stream()
                        .filter(q -> !q.isFollowUp())
                        .map(q -> new HistoricalQuestion(q.question(), q.type(), q.topicSummary()));
                } catch (Exception e) {
                    log.error("解析历史问题JSON失败", e);
                    return Stream.<HistoricalQuestion>empty();
                }
            })
            .filter(hq -> seen.add(hq.question()))
            .limit(MAX_HISTORICAL_QUESTIONS)
            .toList();

        log.info("历史题目加载完成: 去重后 {} 道主问题，按分类: {}", result.size(),
            result.stream().collect(Collectors.groupingBy(
                hq -> hq.type() != null ? hq.type() : "GENERAL",
                Collectors.counting())));

        return result;
    }
}
