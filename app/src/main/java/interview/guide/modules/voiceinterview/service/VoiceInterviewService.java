package interview.guide.modules.voiceinterview.service;

import interview.guide.common.constant.CommonConstants.InterviewDefaults;
import interview.guide.common.exception.BusinessException;
import interview.guide.common.exception.ErrorCode;
import interview.guide.common.model.AsyncTaskStatus;
import interview.guide.modules.resume.service.ResumePersistenceService;
import interview.guide.modules.voiceinterview.config.VoiceInterviewProperties;
import interview.guide.modules.voiceinterview.dto.CreateSessionRequest;
import interview.guide.modules.voiceinterview.dto.SessionMetaDTO;
import interview.guide.modules.voiceinterview.dto.SessionResponseDTO;
import interview.guide.modules.voiceinterview.dto.VoiceInterviewMessageDTO;
import interview.guide.modules.voiceinterview.listener.VoiceEvaluateStreamProducer;
import interview.guide.modules.voiceinterview.model.VoiceInterviewMessageEntity;
import interview.guide.modules.voiceinterview.model.VoiceInterviewSessionEntity;
import interview.guide.modules.voiceinterview.model.VoiceInterviewSessionStatus;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewEvaluationRepository;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewEvaluationRepository.SessionScore;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewMessageRepository.MessageCount;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewMessageRepository;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewSessionRepository.SessionAccess;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Voice Interview Service
 * 语音面试服务
 * <p>
 * Provides business logic for voice interview session management including:
 * - Session lifecycle management (create, end, retrieve)
 * - Phase transitions and state tracking
 * - Message persistence and conversation history
 * - Redis caching for active sessions
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VoiceInterviewService {

    private final VoiceInterviewSessionRepository sessionRepository;
    private final VoiceInterviewMessageRepository messageRepository;
    private final VoiceInterviewEvaluationRepository evaluationRepository;
    private final RedissonClient redissonClient;
    private final VoiceInterviewProperties properties;
    private final VoiceEvaluateStreamProducer voiceEvaluateStreamProducer;
    private final ResumePersistenceService resumes;

    private static final String SESSION_CACHE_KEY_PREFIX = "voice:interview:session:v2:";
    private static final int CACHE_TTL_HOURS = 1;
    private static final Duration PENDING_EVALUATION_REQUEUE_DELAY = Duration.ofMinutes(3);
    private static final Duration PROCESSING_EVALUATION_TIMEOUT = Duration.ofMinutes(30);

    /**
     * Create a new voice interview session
     * 创建新的语音面试会话
     *
     * @param request Session creation request with role type and phase configuration
     * @return SessionResponseDTO with session details and WebSocket URL
     */
    @Transactional
    public SessionResponseDTO createSession(Long userId, CreateSessionRequest request) {
        if (request.getResumeId() != null) {
            resumes.requireOwnedResumeForUpdate(userId, request.getResumeId());
        }
        String effectiveSkillId = request.getSkillId() != null ? request.getSkillId() : InterviewDefaults.SKILL_ID;
        String effectiveLlmProvider = (request.getLlmProvider() != null && !request.getLlmProvider().isBlank())
            ? request.getLlmProvider()
            : null;

        VoiceInterviewSessionEntity session = VoiceInterviewSessionEntity.builder()
                .userId(userId)
                .roleType(effectiveSkillId)
                .skillId(effectiveSkillId)
                .difficulty(request.getDifficulty() != null ? request.getDifficulty() : InterviewDefaults.DIFFICULTY)
                .customJdText(request.getCustomJdText())
                .resumeId(request.getResumeId())
                .introEnabled(request.getIntroEnabled())
                .techEnabled(request.getTechEnabled())
                .projectEnabled(request.getProjectEnabled())
                .hrEnabled(request.getHrEnabled())
                .llmProvider(effectiveLlmProvider)
                .plannedDuration(request.getPlannedDuration())
                .currentPhase(determineFirstPhase(request))
                .build();

        VoiceInterviewSessionEntity saved = sessionRepository.save(session);
        cacheSession(saved);

        log.info("Created voice interview session: {} with template: {}, phase: {}",
                saved.getId(), effectiveSkillId, saved.getCurrentPhase());

        return buildSessionResponse(saved);
    }

    /** 登录失效时保留进度，已暂停、结束或删除的面试不再变更。 */
    @Transactional
    public void pauseAfterLoginExpired(Long userId, Long sessionId) {
        activeSessionForUpdate(userId, sessionId)
            .ifPresent(session -> pauseSession(session, "login_expired"));
    }

    private Optional<VoiceInterviewSessionEntity> activeSessionForUpdate(Long userId, Long sessionId) {
        return sessionRepository.findByIdForUpdate(sessionId)
            .filter(session -> session.getUserId().equals(userId))
            .filter(session -> session.getStatus() == VoiceInterviewSessionStatus.IN_PROGRESS);
    }

    /** 宽限期内可能已通过 HTTP 暂停并恢复，旧连接不能再暂停或结束恢复后的面试。 */
    private Optional<VoiceInterviewSessionEntity> disconnectedSession(
            Long userId, Long sessionId, LocalDateTime disconnectedAt) {
        return activeSessionForUpdate(userId, sessionId)
            .filter(session -> session.getResumedAt() == null
                || session.getResumedAt().isBefore(disconnectedAt));
    }

    @Transactional
    public void pauseAfterDisconnect(Long userId, Long sessionId, LocalDateTime disconnectedAt) {
        disconnectedSession(userId, sessionId, disconnectedAt)
            .ifPresent(session -> pauseSession(session, "login_expired"));
    }

    @Transactional
    public void endSessionIfInProgress(Long userId, Long sessionId, LocalDateTime disconnectedAt) {
        var session = disconnectedSession(userId, sessionId, disconnectedAt).orElse(null);
        if (session == null) {
            return;
        }
        log.info("Auto-ending IN_PROGRESS session {} after WebSocket disconnect", sessionId);
        endSession(session);
        sendEvaluateTaskAfterCommit(sessionId);
    }

    /**
     * End interview session and update status
     * 结束面试会话并更新状态
     *
     * @param userId 当前登录账号 ID
     * @param sessionId 会话 ID
     */
    @Transactional
    public void endSession(Long userId, Long sessionId) {
        endSession(requireOwnedSession(userId, sessionId));
        sendEvaluateTaskAfterCommit(sessionId);
    }

    private void endSession(VoiceInterviewSessionEntity session) {
        session.setEndTime(LocalDateTime.now());
        session.setCurrentPhase(VoiceInterviewSessionEntity.InterviewPhase.COMPLETED);
        session.setStatus(VoiceInterviewSessionStatus.COMPLETED);
        session.setActualDuration((int) Duration.between(session.getStartTime(), LocalDateTime.now()).toSeconds());
        session.setEvaluateStatus(AsyncTaskStatus.PENDING);

        sessionRepository.save(session);
        invalidateSessionCache(session.getId());

        log.info("Ended voice interview session: {}, duration: {} seconds, evaluation triggered",
                session.getId(), session.getActualDuration());
    }

    /**
     * Get session by ID with Redis cache fallback
     * 通过ID获取会话，支持Redis缓存
     *
     * @param sessionId Session ID as Long
     * @return VoiceInterviewSessionEntity or null if not found
     */
    public VoiceInterviewSessionEntity getSession(Long sessionId) {
        if (sessionId == null) {
            return null;
        }

        // Try cache first
        VoiceInterviewSessionEntity cached = getCachedSession(sessionId);

        if (cached != null) {
            log.debug("Session {} found in cache", sessionId);
            return cached;
        }

        // Fallback to database
        return sessionRepository.findById(sessionId).orElse(null);
    }

    public VoiceInterviewSessionEntity requireOwnedSession(Long userId, Long sessionId) {
        // 对外请求以数据库中的归属和存续状态为准，缓存只供语音处理链路使用。
        return sessionRepository.findByIdAndUserId(sessionId, userId)
            .orElseThrow(() -> new BusinessException(ErrorCode.VOICE_SESSION_NOT_FOUND, "会话不存在: " + sessionId));
    }

    public boolean ownsSession(Long userId, Long sessionId) {
        return sessionRepository.existsByIdAndUserId(sessionId, userId);
    }

    public Map<Long, SessionAccess> findSessionAccess(Collection<Long> ids) {
        return sessionRepository.findSessionAccess(ids).stream()
            .collect(Collectors.toMap(SessionAccess::sessionId, access -> access));
    }

    private VoiceInterviewSessionEntity getCachedSession(Long sessionId) {
        return redissonClient.<VoiceInterviewSessionEntity>getBucket(getSessionCacheKey(sessionId)).get();
    }

    /**
     * Start a new interview phase
     * 开始新的面试阶段
     *
     * @param sessionId Session ID (String format)
     * @param phaseStr  Phase as string (INTRO, TECH, PROJECT, HR)
     */
    @Transactional
    public void startPhase(Long sessionId, String phaseStr) {
        VoiceInterviewSessionEntity session = getSession(sessionId);

        if (session == null) {
            log.warn("Cannot start phase - session not found: {}", sessionId);
            return;
        }

        try {
            VoiceInterviewSessionEntity.InterviewPhase newPhase =
                    VoiceInterviewSessionEntity.InterviewPhase.valueOf(phaseStr.toUpperCase());

            VoiceInterviewSessionEntity.InterviewPhase oldPhase = session.getCurrentPhase();
            session.setCurrentPhase(newPhase);
            sessionRepository.save(session);
            cacheSession(session); // Update cache

            log.info("Session {} transitioned from phase {} to {}", sessionId, oldPhase, newPhase);

        } catch (IllegalArgumentException e) {
            log.error("Invalid phase string: {}", phaseStr, e);
        }
    }

    /**
     * Get current phase for session
     * 获取会话当前阶段
     *
     * @param sessionId Session ID (String format)
     * @return Current InterviewPhase or null if session not found
     */
    public VoiceInterviewSessionEntity.InterviewPhase getCurrentPhase(Long sessionId) {
        VoiceInterviewSessionEntity session = getSession(sessionId);
        return session != null ? session.getCurrentPhase() : null;
    }

    /**
     * Save dialogue message (user and AI text) to database
     * 保存对话消息（用户和AI文本）到数据库
     *
     * @param sessionId Session ID (String format)
     * @param userText  User's recognized speech text
     * @param aiText    AI's generated response text
     */
    @Transactional
    public void saveMessage(Long sessionId, String userText, String aiText) {
        // 与删除会话共用行锁，避免异步回复借助旧缓存写回孤立消息。
        VoiceInterviewSessionEntity session = sessionRepository.findByIdForUpdate(sessionId).orElse(null);

        if (session == null) {
            log.warn("Cannot save message - session not found: {}", sessionId);
            return;
        }

        String normalizedUserText = VoiceInterviewMessageEntity.trimToNull(userText);
        String normalizedAiText = VoiceInterviewMessageEntity.trimToNull(aiText);

        boolean answerAttached = normalizedUserText != null
            && fillLatestUnansweredQuestion(sessionId, normalizedUserText);
        if (normalizedAiText == null) {
            return;
        }

        VoiceInterviewMessageEntity message = VoiceInterviewMessageEntity.builder()
                .sessionId(sessionId)
                .messageType("DIALOGUE")
                .phase(session.getCurrentPhase())
                .userRecognizedText(normalizedUserText != null && !answerAttached
                    ? normalizedUserText
                    : null)
                .aiGeneratedText(normalizedAiText)
                .sequenceNum(getNextSequenceNum(sessionId))
                .build();

        messageRepository.save(message);
        log.debug("Saved message for session: {}, phase: {}, sequence: {}",
                sessionId, session.getCurrentPhase(), message.getSequenceNum());
    }

    private boolean fillLatestUnansweredQuestion(Long sessionId, String userText) {
        return messageRepository
            .findFirstBySessionIdAndUserRecognizedTextIsNullAndAiGeneratedTextIsNotNullOrderBySequenceNumDesc(
                sessionId)
            .map(message -> {
                message.setUserRecognizedText(userText);
                messageRepository.save(message);
                log.debug("Filled answer for voice message: sessionId={}, sequence={}",
                    sessionId, message.getSequenceNum());
                return true;
            })
            .orElse(false);
    }

    /**
     * Get conversation history for a session
     * 获取会话的对话历史记录
     *
     * @param sessionId Session ID (String format)
     * @return List of messages ordered by sequence number
     */
    public List<VoiceInterviewMessageEntity> getConversationHistory(Long sessionId) {
        return messageRepository.findBySessionIdAndMessageTypeNotOrderBySequenceNumAsc(
            sessionId, VoiceInterviewMessageEntity.MESSAGE_TYPE_SUMMARY);
    }

    /**
     * 读取会话已持久化的上下文摘要行（message_type=SUMMARY）。无则空 Optional。
     */
    public Optional<VoiceInterviewMessageEntity> loadSummaryRow(Long sessionId) {
        return messageRepository.findFirstBySessionIdAndMessageTypeOrderBySequenceNumAsc(
            sessionId, VoiceInterviewMessageEntity.MESSAGE_TYPE_SUMMARY);
    }

    /**
     * 持久化上下文摘要行（真实覆盖边界版本，P1-06 起的唯一生产入口）。
     * 在会话行悲观锁内原地更新或创建 SUMMARY 行；锁内校验边界单调不回退。
     * LLM 压缩必须在事务外完成，本方法只做边界写入。
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveSummaryRow(Long sessionId, String summary, int coveredSequenceNum) {
        sessionRepository.findByIdForUpdate(sessionId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "会话不存在: " + sessionId));
        VoiceInterviewMessageEntity row = messageRepository
            .findFirstBySessionIdAndMessageTypeOrderBySequenceNumAsc(
                sessionId, VoiceInterviewMessageEntity.MESSAGE_TYPE_SUMMARY)
            .orElseGet(() -> VoiceInterviewMessageEntity.builder()
                .sessionId(sessionId)
                .messageType(VoiceInterviewMessageEntity.MESSAGE_TYPE_SUMMARY)
                .sequenceNum(-1)
                .build());
        Integer existingBoundary = row.getSummaryCoveredSequenceNum();
        if (existingBoundary != null && coveredSequenceNum < existingBoundary) {
            log.warn("摘要覆盖边界回退被拒绝: sessionId={}, existing={}, incoming={}",
                sessionId, existingBoundary, coveredSequenceNum);
            return;
        }
        row.setAiGeneratedText(summary);
        // 保留负 sequenceNum 排序语义，但不再作为覆盖边界的事实来源
        row.setSequenceNum(Math.min(row.getSequenceNum() != null ? row.getSequenceNum() : -1, -1));
        row.setSummaryCoveredSequenceNum(coveredSequenceNum);
        messageRepository.save(row);
    }

    /**
     * 旧版按轮数编码的摘要持久化（负 sequenceNum 编码 coveredTurns）。
     * 生产路径禁止再调用——会写出新字段为空的行导致迁移反复触发；
     * 仅供数据修复工具与旧测试兼容使用。
     */
    @Deprecated
    @Transactional(rollbackFor = Exception.class)
    public void saveSummaryRowLegacy(Long sessionId, String summary, int coveredTurns) {
        sessionRepository.findByIdForUpdate(sessionId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "会话不存在: " + sessionId));
        VoiceInterviewMessageEntity row = messageRepository
            .findFirstBySessionIdAndMessageTypeOrderBySequenceNumAsc(
                sessionId, VoiceInterviewMessageEntity.MESSAGE_TYPE_SUMMARY)
            .orElseGet(() -> VoiceInterviewMessageEntity.builder()
                .sessionId(sessionId)
                .messageType(VoiceInterviewMessageEntity.MESSAGE_TYPE_SUMMARY)
                .build());
        row.setAiGeneratedText(summary);
        row.setSequenceNum(-(coveredTurns + 1));
        messageRepository.save(row);
    }

    /**
     * Get conversation history as DTOs (for frontend)
     */
    public List<VoiceInterviewMessageDTO> getConversationHistoryDTO(Long userId, Long sessionId) {
        requireOwnedSession(userId, sessionId);
        return getConversationHistory(sessionId).stream()
            .map(msg -> VoiceInterviewMessageDTO.builder()
                .id(msg.getId())
                .sessionId(msg.getSessionId())
                .messageType(msg.getMessageType())
                .phase(msg.getPhase() != null ? msg.getPhase().name() : null)
                .userRecognizedText(msg.getUserRecognizedText())
                .aiGeneratedText(msg.getAiGeneratedText())
                .timestamp(msg.getTimestamp())
                .sequenceNum(msg.getSequenceNum())
                .build())
            .collect(Collectors.toList());
    }

    /**
     * Pause interview session
     * 暂停面试会话
     *
     * @param sessionId Session ID
     * @param reason Pause reason (user_initiated or timeout)
     */
    @Transactional
    public void pauseSession(Long sessionId, String reason) {

        VoiceInterviewSessionEntity session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "会话不存在: " + sessionId));
        pauseSession(session, reason);
    }

    @Transactional
    public void pauseSession(Long userId, Long sessionId, String reason) {
        VoiceInterviewSessionEntity session = requireOwnedSession(userId, sessionId);
        pauseSession(session, reason);
    }

    private void pauseSession(VoiceInterviewSessionEntity session, String reason) {
        if (session.getStatus() != VoiceInterviewSessionStatus.IN_PROGRESS) {
            throw new BusinessException(ErrorCode.BAD_REQUEST,
                "会话状态为 " + session.getStatus() + "，无法暂停"
            );
        }

        session.setStatus(VoiceInterviewSessionStatus.PAUSED);
        session.setPausedAt(LocalDateTime.now());

        sessionRepository.save(session);
        invalidateSessionCache(session.getId());

        log.info("Session {} paused, reason: {}", session.getId(), reason);
    }

    /**
     * Resume interview session
     * 恢复面试会话
     *
     * @param sessionId Session ID
     * @return SessionResponseDTO with WebSocket URL
     */
    @Transactional
    public SessionResponseDTO resumeSession(Long userId, Long sessionId) {
        VoiceInterviewSessionEntity session = requireOwnedSession(userId, sessionId);

        if (session.getStatus() != VoiceInterviewSessionStatus.PAUSED) {
            throw new BusinessException(ErrorCode.BAD_REQUEST,
                "会话状态为 " + session.getStatus() + "，无法恢复"
            );
        }

        session.setStatus(VoiceInterviewSessionStatus.IN_PROGRESS);
        session.setResumedAt(LocalDateTime.now());

        VoiceInterviewSessionEntity saved = sessionRepository.save(session);
        cacheSession(saved);

        log.info("Session {} resumed with {} messages in conversation history",
            sessionId, countDialogueMessages(sessionId));

        return buildSessionResponse(saved);
    }

    /**
     * Get all sessions for a user
     * 获取用户所有会话
     *
     * @param userId 当前登录账号 ID
     * @param status Filter by status (optional)
     * @return List of session metadata
     */
    public List<SessionMetaDTO> getAllSessions(Long userId, String status) {
        List<VoiceInterviewSessionEntity> sessions;
        if (status != null && !status.isEmpty()) {
            VoiceInterviewSessionStatus statusEnum =
                VoiceInterviewSessionStatus.valueOf(status.toUpperCase());
            sessions = sessionRepository.findByUserIdAndStatusOrderByUpdatedAtDesc(userId, statusEnum);
        } else {
            sessions = sessionRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        }

        if (sessions.isEmpty()) {
            return List.of();
        }
        var ids = sessions.stream().map(VoiceInterviewSessionEntity::getId).toList();
        var counts = messageRepository.countBySessionIds(ids, VoiceInterviewMessageEntity.MESSAGE_TYPE_SUMMARY)
            .stream().collect(Collectors.toMap(MessageCount::getSessionId, MessageCount::getTotal));

        var scores = evaluationRepository.findScores(ids).stream()
            .collect(Collectors.toMap(SessionScore::sessionId, SessionScore::overallScore));

        return sessions.stream()
            .map(session -> SessionMetaDTO.builder()
                .sessionId(session.getId())
                .roleType(session.getRoleType())
                .status(session.getStatus().name())
                .currentPhase(session.getCurrentPhase().name())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .actualDuration(session.getActualDuration())
                .messageCount(counts.getOrDefault(session.getId(), 0L))
                .overallScore(session.getEvaluateStatus() == AsyncTaskStatus.COMPLETED
                    ? scores.get(session.getId()) : null)
                .evaluateStatus(session.getEvaluateStatus() != null ? session.getEvaluateStatus().name() : null)
                .evaluateError(session.getEvaluateError())
                .build())
            .collect(Collectors.toList());
    }

    /**
     * Get session DTO by ID
     * 通过ID获取会话DTO
     *
     * @param sessionId Session ID as Long
     * @return SessionResponseDTO with session details
     */
    public SessionResponseDTO getSessionDTO(Long userId, Long sessionId) {
        return buildSessionResponse(requireOwnedSession(userId, sessionId));
    }

    /**
     * Check if session should transition to next phase based on duration and question count
     * 检查是否应该转换到下一个阶段（基于时长和问题数量）
     *
     * @param session        Current session
     * @param phaseStartTime Time when current phase started
     * @param questionCount  Number of questions asked in current phase
     * @return true if should transition, false otherwise
     */
    public boolean shouldTransitionToNextPhase(VoiceInterviewSessionEntity session,
                                                LocalDateTime phaseStartTime,
                                                int questionCount) {
        VoiceInterviewSessionEntity.InterviewPhase currentPhase = session.getCurrentPhase();
        if (currentPhase == null || currentPhase == VoiceInterviewSessionEntity.InterviewPhase.COMPLETED) {
            return false;
        }

        Duration phaseDuration = Duration.between(phaseStartTime, LocalDateTime.now());
        VoiceInterviewProperties.DurationConfig config = getPhaseConfig(currentPhase);

        // Rule 1: Max duration reached (forced transition)
        if (phaseDuration.toMinutes() >= config.getMaxDuration()) {
            log.info("Phase {} reached max duration {} minutes, forcing transition",
                    currentPhase, config.getMaxDuration());
            return true;
        }

        // Rule 2: Min questions reached and sufficient information gathered (AI judgment)
        // For MVP, we use a simple heuristic based on question count
        if (questionCount >= config.getMaxQuestions()) {
            log.info("Phase {} reached max questions {}, suggesting transition",
                    currentPhase, config.getMaxQuestions());
            return true;
        }

        // Rule 3: Suggested duration reached with min questions
        if (phaseDuration.toMinutes() >= config.getSuggestedDuration()
                && questionCount >= config.getMinQuestions()) {
            log.info("Phase {} reached suggested duration {} with {} questions, suggesting transition",
                    currentPhase, config.getSuggestedDuration(), questionCount);
            return true;
        }

        return false;
    }

    /**
     * Get the next enabled phase after current phase
     * 获取当前阶段之后的下一个启用的阶段
     *
     * @param session Current session
     * @return Next InterviewPhase or COMPLETED if no more phases
     */
    public VoiceInterviewSessionEntity.InterviewPhase getNextPhase(VoiceInterviewSessionEntity session) {
        VoiceInterviewSessionEntity.InterviewPhase current = session.getCurrentPhase();
        if (current == null) {
            return getFirstEnabledPhase(session);
        }

        return switch (current) {
            case INTRO -> session.getTechEnabled() ? VoiceInterviewSessionEntity.InterviewPhase.TECH :
                    session.getProjectEnabled() ? VoiceInterviewSessionEntity.InterviewPhase.PROJECT :
                            session.getHrEnabled() ? VoiceInterviewSessionEntity.InterviewPhase.HR :
                                    VoiceInterviewSessionEntity.InterviewPhase.COMPLETED;
            case TECH -> session.getProjectEnabled() ? VoiceInterviewSessionEntity.InterviewPhase.PROJECT :
                    session.getHrEnabled() ? VoiceInterviewSessionEntity.InterviewPhase.HR :
                            VoiceInterviewSessionEntity.InterviewPhase.COMPLETED;
            case PROJECT -> session.getHrEnabled() ? VoiceInterviewSessionEntity.InterviewPhase.HR :
                    VoiceInterviewSessionEntity.InterviewPhase.COMPLETED;
            case HR, COMPLETED -> VoiceInterviewSessionEntity.InterviewPhase.COMPLETED;
        };
    }

    // ==================== Private Helper Methods ====================

    /**
     * Determine the first phase based on enabled phases
     * 根据启用的阶段确定第一个阶段
     */
    private VoiceInterviewSessionEntity.InterviewPhase determineFirstPhase(CreateSessionRequest request) {
        if (request.getIntroEnabled()) return VoiceInterviewSessionEntity.InterviewPhase.INTRO;
        if (request.getTechEnabled()) return VoiceInterviewSessionEntity.InterviewPhase.TECH;
        if (request.getProjectEnabled()) return VoiceInterviewSessionEntity.InterviewPhase.PROJECT;
        if (request.getHrEnabled()) return VoiceInterviewSessionEntity.InterviewPhase.HR;
        return VoiceInterviewSessionEntity.InterviewPhase.COMPLETED;
    }

    /**
     * Get first enabled phase from session
     */
    private VoiceInterviewSessionEntity.InterviewPhase getFirstEnabledPhase(VoiceInterviewSessionEntity session) {
        if (session.getIntroEnabled()) return VoiceInterviewSessionEntity.InterviewPhase.INTRO;
        if (session.getTechEnabled()) return VoiceInterviewSessionEntity.InterviewPhase.TECH;
        if (session.getProjectEnabled()) return VoiceInterviewSessionEntity.InterviewPhase.PROJECT;
        if (session.getHrEnabled()) return VoiceInterviewSessionEntity.InterviewPhase.HR;
        return VoiceInterviewSessionEntity.InterviewPhase.COMPLETED;
    }

    private SessionResponseDTO buildSessionResponse(VoiceInterviewSessionEntity session) {
        return SessionResponseDTO.builder()
                .sessionId(session.getId())
                .roleType(session.getRoleType())
                .currentPhase(session.getCurrentPhase().name())
                .status(session.getStatus().name())
                .startTime(session.getStartTime())
                .plannedDuration(session.getPlannedDuration())
                .webSocketUrl(String.format("/ws/voice-interview/%d", session.getId()))
                .build();
    }

    /**
     * Get phase configuration from properties
     */
    private VoiceInterviewProperties.DurationConfig getPhaseConfig(VoiceInterviewSessionEntity.InterviewPhase phase) {
        return switch (phase) {
            case INTRO -> properties.getPhase().getIntro();
            case TECH -> properties.getPhase().getTech();
            case PROJECT -> properties.getPhase().getProject();
            case HR -> properties.getPhase().getHr();
            default -> new VoiceInterviewProperties.DurationConfig(0, 0, 0, 0, 0);
        };
    }

    /**
     * Get next sequence number for messages in a session
     */
    private int getNextSequenceNum(Long sessionId) {
        return (int) countDialogueMessages(sessionId) + 1;
    }

    private long countDialogueMessages(Long sessionId) {
        return messageRepository.countBySessionIdAndMessageTypeNot(
            sessionId, VoiceInterviewMessageEntity.MESSAGE_TYPE_SUMMARY);
    }

    /**
     * Update evaluation status on session entity (shared by Producer/Consumer/Controller)
     */
    public void updateEvaluateStatus(Long sessionId, AsyncTaskStatus status, String error) {
        try {
            sessionRepository.findById(sessionId).ifPresent(session -> {
                session.setEvaluateStatus(status);
                session.setEvaluateError(error);
                sessionRepository.save(session);
                invalidateSessionCache(sessionId);
                log.debug("Evaluation status updated: sessionId={}, status={}", sessionId, status);
            });
        } catch (Exception e) {
            log.error("Failed to update evaluation status: sessionId={}, status={}, error={}",
                    sessionId, status, e.getMessage(), e);
        }
    }

    /**
     * Trigger async evaluation for a session (called by Controller)
     */
    @Transactional
    public void triggerEvaluation(Long sessionId) {
        updateEvaluateStatus(sessionId, AsyncTaskStatus.PENDING, null);
        sendEvaluateTaskAfterCommit(sessionId);
    }

    private void sendEvaluateTaskAfterCommit(Long sessionId) {
        runAfterCommit(() -> voiceEvaluateStreamProducer.sendEvaluateTask(sessionId));
    }

    private void runAfterCommit(Runnable action) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            action.run();
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                action.run();
            }
        });
    }

    /**
     * 删除语音面试会话及其关联的消息和评估记录
     */
    @Transactional
    public void deleteSession(Long userId, Long sessionId) {
        sessionRepository.findByIdForUpdate(sessionId)
            .filter(session -> userId.equals(session.getUserId()))
            .orElseThrow(() -> new BusinessException(ErrorCode.VOICE_SESSION_NOT_FOUND,
                "会话不存在: " + sessionId));
        deleteLockedSessions(List.of(sessionId));
    }

    @Transactional
    public void deleteSessionsByResumeId(Long userId, Long resumeId) {
        var ids = sessionRepository.findByResumeForUpdate(userId, resumeId).stream()
            .map(VoiceInterviewSessionEntity::getId).toList();
        if (!ids.isEmpty()) {
            deleteLockedSessions(ids);
        }
    }

    private void deleteLockedSessions(List<Long> ids) {
        evaluationRepository.deleteBySessionIds(ids);
        messageRepository.deleteBySessionIds(ids);
        sessionRepository.deleteAllByIdInBatch(ids);
        runAfterCommit(() -> {
            try {
                redissonClient.getKeys().delete(ids.stream().map(this::getSessionCacheKey).toArray(String[]::new));
            } catch (Exception e) {
                log.warn("语音会话已删除，清理缓存失败: sessionIds={}", ids, e);
            }
        });
    }

    /**
     * Cache session in Redis
     */
    private void cacheSession(VoiceInterviewSessionEntity session) {
        String cacheKey = getSessionCacheKey(session.getId());
        RBucket<VoiceInterviewSessionEntity> bucket = redissonClient.getBucket(cacheKey);
        bucket.set(session, Duration.ofHours(CACHE_TTL_HOURS));
        log.debug("Cached session: {}", session.getId());
    }

    /**
     * Invalidate session cache in Redis
     */
    private void invalidateSessionCache(Long sessionId) {
        String cacheKey = getSessionCacheKey(sessionId);
        RBucket<VoiceInterviewSessionEntity> bucket = redissonClient.getBucket(cacheKey);
        bucket.delete();
        log.debug("Invalidated cache for session: {}", sessionId);
    }

    /**
     * Generate Redis cache key for session
     */
    private String getSessionCacheKey(Long sessionId) {
        return SESSION_CACHE_KEY_PREFIX + sessionId;
    }

    /**
     * 清理超时会话，重新投递卡住的 PENDING 评估，并结束超时的 PROCESSING 评估。
     * 由 @Scheduled 在 WebSocketHandler 中定时触发。
     */
    @Transactional
    public int cleanupStaleSessions() {
        LocalDateTime staleThreshold = LocalDateTime.now().minusHours(2);

        List<VoiceInterviewSessionEntity> staleSessions = sessionRepository
            .findByStatusAndStartTimeBefore(VoiceInterviewSessionStatus.IN_PROGRESS, staleThreshold);

        int cleaned = 0;
        for (VoiceInterviewSessionEntity session : staleSessions) {
            if (session.getResumedAt() != null && !session.getResumedAt().isBefore(staleThreshold)) {
                continue;
            }
            log.info("Cleaning up stale IN_PROGRESS session {}, started at {}",
                session.getId(), session.getStartTime());
            endSession(session);
            sendEvaluateTaskAfterCommit(session.getId());
            cleaned++;
        }

        LocalDateTime pendingStaleThreshold = LocalDateTime.now()
            .minus(PENDING_EVALUATION_REQUEUE_DELAY);
        List<VoiceInterviewSessionEntity> pendingEvals = sessionRepository
            .findByEvaluateStatusAndUpdatedAtBefore(AsyncTaskStatus.PENDING, pendingStaleThreshold);

        for (VoiceInterviewSessionEntity session : pendingEvals) {
            log.warn("Requeueing stale PENDING evaluation for session {}, last updated at {}",
                session.getId(), session.getUpdatedAt());
            session.setEvaluateError(null);
            session.setUpdatedAt(LocalDateTime.now());
            sessionRepository.save(session);
            invalidateSessionCache(session.getId());
            sendEvaluateTaskAfterCommit(session.getId());
            cleaned++;
        }

        LocalDateTime evalStaleThreshold = LocalDateTime.now()
            .minus(PROCESSING_EVALUATION_TIMEOUT);
        List<VoiceInterviewSessionEntity> stuckEvals = sessionRepository
            .findByEvaluateStatusAndUpdatedAtBefore(AsyncTaskStatus.PROCESSING, evalStaleThreshold);

        for (VoiceInterviewSessionEntity session : stuckEvals) {
            log.info("Resetting stuck PROCESSING evaluation for session {}", session.getId());
            session.setEvaluateStatus(AsyncTaskStatus.FAILED);
            session.setEvaluateError("评估超时，请重新触发");
            sessionRepository.save(session);
            invalidateSessionCache(session.getId());
            cleaned++;
        }

        return cleaned;
    }
}
