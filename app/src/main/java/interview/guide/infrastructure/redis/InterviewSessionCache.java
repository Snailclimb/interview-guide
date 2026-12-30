package interview.guide.infrastructure.redis;

import interview.guide.common.exception.BusinessException;
import interview.guide.common.exception.ErrorCode;
import interview.guide.modules.interview.model.InterviewQuestionDTO;
import interview.guide.modules.interview.model.InterviewSessionDTO.SessionStatus;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.Serializable;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * 面试会话 Redis 缓存服务
 * 管理面试会话在 Redis 中的存储
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InterviewSessionCache {

    private final RedisService redisService;
    private final ObjectMapper objectMapper;

    /**
     * 缓存键前缀
     */
    private static final String SESSION_KEY_PREFIX = "interview:session:";

    /**
     * 简历ID到会话ID的映射前缀（用于查找未完成会话）
     */
    private static final String RESUME_SESSION_KEY_PREFIX = "interview:resume:";

    /**
     * 会话默认过期时间（24小时）
     */
    private static final Duration SESSION_TTL = Duration.ofHours(24);

    /**
     * 缓存的会话数据
     */
    @Data
    public static class CachedSession implements Serializable {
        private String sessionId;
        private String resumeText;
        private Long resumeId;
        private Long knowledgeBaseId;
        private String interviewCategory;
        private String questionsJson;  // 序列化的问题列表
        private int currentIndex;
        private SessionStatus status;

        public CachedSession() {
        }

        public CachedSession(String sessionId, String resumeText, Long resumeId, Long knowledgeBaseId,
                            String interviewCategory,
                            List<InterviewQuestionDTO> questions, int currentIndex,
                            SessionStatus status, ObjectMapper objectMapper) {
            this.sessionId = sessionId;
            this.resumeText = resumeText;
            this.resumeId = resumeId;
            this.knowledgeBaseId = knowledgeBaseId;
            this.interviewCategory = interviewCategory;
            this.currentIndex = currentIndex;
            this.status = status;
            try {
                this.questionsJson = objectMapper.writeValueAsString(questions);
            } catch (JacksonException e) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "序列化问题列表失败", e);
            }
        }

        public List<InterviewQuestionDTO> getQuestions(ObjectMapper objectMapper) {
            try {
                return objectMapper.readValue(questionsJson, new TypeReference<>() {});
            } catch (JacksonException e) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "反序列化问题列表失败");
            }
        }
    }

    /**
     * 保存会话到缓存
     */
    public CachedSession saveSession(Long userId, String sessionId, String resumeText, Long resumeId, Long knowledgeBaseId,
                           String interviewCategory,
                           List<InterviewQuestionDTO> questions, int currentIndex,
                           SessionStatus status) {
        CachedSession cachedSession = new CachedSession(
            sessionId, resumeText, resumeId, knowledgeBaseId, interviewCategory,
            questions, currentIndex, status, objectMapper
        );
        redisService.set(buildSessionKey(userId, sessionId), cachedSession, SESSION_TTL);

        // 如果有 resumeId，建立映射关系（用于查找未完成会话）
        if (resumeId != null && isUnfinishedStatus(status)) {
            saveResumeSessionMapping(userId, resumeId, sessionId);
        }

        log.debug("会话已缓存: sessionId={}, resumeId={}, kbId={}, status={}",
            sessionId, resumeId, knowledgeBaseId, status);
        return cachedSession;
    }

    /**
     * 获取缓存的会话
     */
    public Optional<CachedSession> getSession(Long userId, String sessionId) {
        String key = buildSessionKey(userId, sessionId);
        CachedSession session = redisService.get(key);
        if (session != null) {
            log.debug("从缓存获取会话: sessionId={}", sessionId);
            return Optional.of(session);
        }
        return Optional.empty();
    }

    /**
     * 更新会话状态
     */
    public void updateSessionStatus(Long userId, String sessionId, SessionStatus status) {
        getSession(userId, sessionId).ifPresent(session -> {
            session.setStatus(status);
            String key = buildSessionKey(userId, sessionId);
            redisService.set(key, session, SESSION_TTL);

            // 如果会话已完成，移除映射
            if (!isUnfinishedStatus(status) && session.getResumeId() != null) {
                removeResumeSessionMapping(userId, session.getResumeId(), sessionId);
            }

            log.debug("更新会话状态: sessionId={}, status={}", sessionId, status);
        });
    }

    /**
     * 一次写入本次答题后的完整会话，避免读者看到不同步的题号、答案和状态。
     */
    public void saveProgress(Long userId, CachedSession session, List<InterviewQuestionDTO> questions,
                             int index, SessionStatus status) {
        session.setQuestionsJson(objectMapper.writeValueAsString(questions));
        session.setCurrentIndex(index);
        session.setStatus(status);
        redisService.set(buildSessionKey(userId, session.getSessionId()), session, SESSION_TTL);
        if (!isUnfinishedStatus(status) && session.getResumeId() != null) {
            removeResumeSessionMapping(userId, session.getResumeId(), session.getSessionId());
        }
    }

    public void invalidateProgress(Long userId, String sessionId) {
        redisService.delete(buildSessionKey(userId, sessionId));
    }

    /**
     * 删除会话缓存
     */
    public void deleteSession(Long userId, String sessionId) {
        getSession(userId, sessionId).ifPresent(session -> {
            if (session.getResumeId() != null) {
                removeResumeSessionMapping(userId, session.getResumeId(), sessionId);
            }
        });

        String key = buildSessionKey(userId, sessionId);
        redisService.delete(key);
        log.debug("删除会话缓存: sessionId={}", sessionId);
    }

    /**
     * 根据简历ID查找未完成的会话
     */
    public Optional<CachedSession> findUnfinishedSession(Long userId, Long resumeId) {
        String key = buildResumeSessionKey(userId, resumeId);
        String sessionId = redisService.get(key);
        if (sessionId != null) {
            // 验证会话是否仍然存在且未完成
            Optional<CachedSession> sessionOpt = getSession(userId, sessionId);
            if (sessionOpt.isPresent() && isUnfinishedStatus(sessionOpt.get().getStatus())) {
                return sessionOpt;
            } else {
                // 会话已不存在或已完成，清理映射
                redisService.delete(key);
            }
        }
        return Optional.empty();
    }

    /**
     * 刷新会话过期时间
     */
    public void refreshSessionTTL(Long userId, String sessionId) {
        String key = buildSessionKey(userId, sessionId);
        redisService.expire(key, SESSION_TTL);
    }

    /**
     * 检查会话是否在缓存中
     */
    public boolean exists(Long userId, String sessionId) {
        String key = buildSessionKey(userId, sessionId);
        return redisService.exists(key);
    }

    // ==================== 私有方法 ====================

    private String buildSessionKey(Long userId, String sessionId) {
        return SESSION_KEY_PREFIX + userId + ":" + sessionId;
    }

    private String buildResumeSessionKey(Long userId, Long resumeId) {
        return RESUME_SESSION_KEY_PREFIX + userId + ":" + resumeId;
    }

    private void saveResumeSessionMapping(Long userId, Long resumeId, String sessionId) {
        String key = buildResumeSessionKey(userId, resumeId);
        redisService.set(key, sessionId, SESSION_TTL);
    }

    private void removeResumeSessionMapping(Long userId, Long resumeId, String sessionId) {
        String key = buildResumeSessionKey(userId, resumeId);
        String currentSessionId = redisService.get(key);
        // 只有当前映射的是这个 sessionId 时才删除
        if (sessionId.equals(currentSessionId)) {
            redisService.delete(key);
        }
    }

    private boolean isUnfinishedStatus(SessionStatus status) {
        return status == SessionStatus.CREATED || status == SessionStatus.IN_PROGRESS;
    }
}
