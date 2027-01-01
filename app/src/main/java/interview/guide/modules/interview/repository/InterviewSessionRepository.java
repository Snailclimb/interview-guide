package interview.guide.modules.interview.repository;

import interview.guide.common.model.AsyncTaskStatus;
import interview.guide.modules.interview.model.InterviewSessionEntity;
import interview.guide.modules.interview.model.SessionListItemDTO;
import interview.guide.modules.interview.model.InterviewSessionEntity.SessionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 面试会话Repository
 */
@Repository
public interface InterviewSessionRepository extends JpaRepository<InterviewSessionEntity, Long> {

    /**
     * 根据会话ID查找
     */
    Optional<InterviewSessionEntity> findBySessionId(String sessionId);

    boolean existsByUserIdAndSessionId(Long userId, String sessionId);

    Optional<InterviewSessionEntity> findByUserIdAndSessionId(Long userId, String sessionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM InterviewSessionEntity s WHERE s.userId = :userId AND s.sessionId = :sessionId")
    Optional<InterviewSessionEntity> findByUserIdAndSessionIdForUpdate(@Param("userId") Long userId, @Param("sessionId") String sessionId);

    @EntityGraph(attributePaths = "resume")
    Optional<InterviewSessionEntity> findWithResumeByUserIdAndSessionId(Long userId, String sessionId);

    @EntityGraph(attributePaths = "answers")
    Optional<InterviewSessionEntity> findWithAnswersByUserIdAndSessionId(Long userId, String sessionId);

    Optional<InterviewSessionEntity> findByUserIdAndRequestId(Long userId, String requestId);

    @Query("SELECT s.userId FROM InterviewSessionEntity s WHERE s.sessionId = :sessionId")
    Optional<Long> findOwnerIdBySessionId(@Param("sessionId") String sessionId);

    // 只更新已交卷且尚未生成报告的会话。迟到的消费、重试或入队失败不能覆盖已保存的报告。
    @Modifying
    @Query("""
        UPDATE InterviewSessionEntity s SET s.evaluateStatus = :status, s.evaluateError = :error
        WHERE s.sessionId = :sessionId AND s.status = COMPLETED
        """)
    int updatePendingEvaluation(@Param("sessionId") String sessionId,
                                @Param("status") AsyncTaskStatus status, @Param("error") String error);
    
    /**
     * 根据简历ID查找所有面试记录
     */
    List<InterviewSessionEntity> findByUserIdAndResumeIdOrderByCreatedAtDesc(Long userId, Long resumeId);

    /**
     * 查找简历的未完成面试（CREATED或IN_PROGRESS状态）
     */
    @EntityGraph(attributePaths = "resume")
    Optional<InterviewSessionEntity> findFirstByUserIdAndResumeIdAndStatusInOrderByCreatedAtDesc(
        Long userId, Long resumeId,
        List<SessionStatus> statuses
    );
    
  /**
   * 查询当前账号的面试列表项（单条投影查询，不加载实体与题目/反馈等大字段）
   */
  @Query("""
      SELECT new interview.guide.modules.interview.model.SessionListItemDTO(
          s.sessionId,
          s.skillId,
          s.difficulty,
          s.resumeId,
          coalesce(s.totalQuestions, 0),
          s.status,
          s.evaluateStatus,
          s.evaluateError,
          s.overallScore,
          s.sourceType,
          s.knowledgeBaseId,
          s.interviewCategory,
          s.createdAt,
          s.completedAt)
      FROM InterviewSessionEntity s
      WHERE s.userId = :userId
      ORDER BY s.createdAt DESC, s.id DESC
      """)
  List<SessionListItemDTO> findAllListItems(@Param("userId") Long userId);

    /**
     * 根据 skillId 查找最近的面试记录（用于通用模式历史题去重）
     */
    List<InterviewSessionEntity> findTop10ByUserIdAndSkillIdOrderByCreatedAtDesc(Long userId, String skillId);

    /**
     * 根据 resumeId + skillId 查找最近的面试记录（精确匹配）
     */
    List<InterviewSessionEntity> findTop10ByUserIdAndResumeIdAndSkillIdOrderByCreatedAtDesc(
        Long userId, Long resumeId, String skillId);
}
