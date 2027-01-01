package interview.guide.modules.resume.repository;

import interview.guide.modules.resume.model.ResumeEntity;
import interview.guide.modules.resume.model.ResumeListItemDTO;
import interview.guide.modules.resume.model.ResumeStatsDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import java.util.List;
import java.time.LocalDateTime;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import jakarta.persistence.LockModeType;

/**
 * 简历Repository
 */
@Repository
public interface ResumeRepository extends JpaRepository<ResumeEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM ResumeEntity r WHERE r.id = :id")
    Optional<ResumeEntity> findByIdForUpdate(@Param("id") Long id);
    
    /**
     * 根据账号和文件哈希查找简历（用于账号内去重）
     */
    Optional<ResumeEntity> findByUserIdAndFileHash(Long userId, String fileHash);

    Optional<ResumeEntity> findByIdAndUserId(Long id, Long userId);

  /**
   * 在当前账号范围内分别取最新分析、统计面试次数，避免一对多联表重复计数。
   * 只投影列表字段，分析时间相同时以较大的 ID 为准。
   */
  @Query("""
      WITH latest AS (
          SELECT a.resume.id AS resumeId, a.overallScore AS overallScore,
                 a.analyzedAt AS analyzedAt,
                 row_number() OVER (PARTITION BY a.resume.id ORDER BY a.analyzedAt DESC, a.id DESC) AS rn
          FROM ResumeAnalysisEntity a
          WHERE a.resume.userId = :userId
      ), counts AS (
          SELECT s.resumeId AS resumeId, count(s.id) AS interviewCount
          FROM InterviewSessionEntity s
          WHERE s.userId = :userId AND s.resume.userId = :userId
          GROUP BY s.resumeId
      )
      SELECT new interview.guide.modules.resume.model.ResumeListItemDTO(
          r.id, r.originalFilename, r.fileSize, r.uploadedAt, r.accessCount,
          la.overallScore, la.analyzedAt, cast(coalesce(c.interviewCount, 0) as Integer),
          r.analyzeStatus, r.analyzeError)
      FROM ResumeEntity r
      LEFT JOIN latest la ON la.resumeId = r.id AND la.rn = 1
      LEFT JOIN counts c ON c.resumeId = r.id
      WHERE r.userId = :userId
      ORDER BY r.uploadedAt DESC, r.id DESC
      """)
  List<ResumeListItemDTO> findAllListItems(@Param("userId") Long userId);

  // 面试单独计数，避免同一简历关联多场面试时重复累加访问次数。
  @Query("""
      SELECT new interview.guide.modules.resume.model.ResumeStatsDTO(
          count(r.id),
          (SELECT count(s.id) FROM InterviewSessionEntity s
           WHERE s.userId = :userId AND s.resume.userId = :userId),
          coalesce(sum(r.accessCount), 0L))
      FROM ResumeEntity r
      WHERE r.userId = :userId
      """)
  ResumeStatsDTO aggregateStatistics(@Param("userId") Long userId);

    @Modifying
    @Query("UPDATE ResumeEntity r SET r.accessCount = coalesce(r.accessCount, 0) + 1, r.lastAccessedAt = :now "
        + "WHERE r.id = :id AND r.userId = :userId")
    int recordDuplicateAccess(@Param("id") Long id, @Param("userId") Long userId,
                              @Param("now") LocalDateTime now);

    // ========== P1-07 条件状态更新（终态不被覆盖，多实例安全） ==========

    /** PENDING → PROCESSING 条件领取，返回是否领取成功 */
    @Transactional
    @Modifying
    @Query("UPDATE ResumeEntity r SET r.analyzeStatus = 'PROCESSING', "
        + "r.analyzeAttemptId = :attemptId, r.analyzeUpdatedAt = :now "
        + "WHERE r.id = :id AND r.analyzeStatus = 'PENDING'")
    int tryMarkAnalyzeProcessing(@Param("id") Long id, @Param("attemptId") String attemptId,
                                 @Param("now") LocalDateTime now);

    /** 心跳：仍为 PROCESSING 才推进进展时间 */
    @Transactional
    @Modifying
    @Query("UPDATE ResumeEntity r SET r.analyzeUpdatedAt = :now "
        + "WHERE r.id = :id AND r.analyzeStatus = 'PROCESSING' "
        + "AND r.analyzeAttemptId = :attemptId")
    int heartbeatAnalyzeProcessing(@Param("id") Long id, @Param("attemptId") String attemptId,
                                   @Param("now") LocalDateTime now);

    /** PROCESSING → COMPLETED（非 PROCESSING 时 no-op） */
    @Transactional
    @Modifying
    @Query("UPDATE ResumeEntity r SET r.analyzeStatus = 'COMPLETED', r.analyzeError = null, "
        + "r.analyzeAttemptId = null, r.analyzeUpdatedAt = :now "
        + "WHERE r.id = :id AND r.analyzeStatus = 'PROCESSING' "
        + "AND r.analyzeAttemptId = :attemptId")
    int completeAnalyzeIfProcessing(@Param("id") Long id, @Param("attemptId") String attemptId,
                                    @Param("now") LocalDateTime now);

    /** 当前执行代次 PROCESSING → FAILED。 */
    @Transactional
    @Modifying
    @Query("UPDATE ResumeEntity r SET r.analyzeStatus = 'FAILED', r.analyzeError = :error, "
        + "r.analyzeAttemptId = null, r.analyzeUpdatedAt = :now "
        + "WHERE r.id = :id AND r.analyzeStatus = 'PROCESSING' "
        + "AND r.analyzeAttemptId = :attemptId")
    int failAnalyzeIfProcessing(@Param("id") Long id, @Param("attemptId") String attemptId,
                                @Param("error") String error, @Param("now") LocalDateTime now);

    /** 尚未领取的 PENDING → FAILED，用于生产者或恢复补投失败。 */
    @Transactional
    @Modifying
    @Query("UPDATE ResumeEntity r SET r.analyzeStatus = 'FAILED', r.analyzeError = :error, "
        + "r.analyzeAttemptId = null, r.analyzeUpdatedAt = :now "
        + "WHERE r.id = :id AND r.analyzeStatus = 'PENDING'")
    int failAnalyzeIfPending(@Param("id") Long id, @Param("error") String error,
                             @Param("now") LocalDateTime now);

    /** PROCESSING → PENDING（重试重置） */
    @Transactional
    @Modifying
    @Query("UPDATE ResumeEntity r SET r.analyzeStatus = 'PENDING', r.analyzeAttemptId = null, "
        + "r.analyzeUpdatedAt = :now WHERE r.id = :id AND r.analyzeStatus = 'PROCESSING' "
        + "AND r.analyzeAttemptId = :attemptId")
    int resetAnalyzeToPending(@Param("id") Long id, @Param("attemptId") String attemptId,
                              @Param("now") LocalDateTime now);

    /** 恢复补投前原子推进时间（PENDING 且早于阈值） */
    @Transactional
    @Modifying
    @Query("UPDATE ResumeEntity r SET r.analyzeUpdatedAt = :now WHERE r.id = :id AND r.analyzeStatus = 'PENDING' AND r.analyzeUpdatedAt < :threshold")
    int touchQueuedAnalyzeForRecovery(@Param("id") Long id, @Param("threshold") LocalDateTime threshold, @Param("now") LocalDateTime now);

    /** PROCESSING 无进展超阈值 → PENDING */
    @Transactional
    @Modifying
    @Query("UPDATE ResumeEntity r SET r.analyzeStatus = 'PENDING', r.analyzeAttemptId = null, "
        + "r.analyzeUpdatedAt = :now WHERE r.id = :id AND r.analyzeStatus = 'PROCESSING' "
        + "AND r.analyzeUpdatedAt < :threshold")
    int resetStaleAnalyzeProcessing(@Param("id") Long id, @Param("threshold") LocalDateTime threshold, @Param("now") LocalDateTime now);

    /** 恢复计数 +1 */
    @Transactional
    @Modifying
    @Query("UPDATE ResumeEntity r SET r.analyzeRecoveryCount = r.analyzeRecoveryCount + 1 WHERE r.id = :id")
    int incrementAnalyzeRecoveryCount(@Param("id") Long id);

    /** 卡住任务扫描（带每轮上限） */
    @Query("SELECT r FROM ResumeEntity r WHERE r.analyzeStatus = :status AND r.analyzeUpdatedAt < :threshold ORDER BY r.analyzeUpdatedAt ASC")
    List<ResumeEntity> findStaleByAnalyzeStatus(@Param("status") interview.guide.common.model.AsyncTaskStatus status,
                                                @Param("threshold") LocalDateTime threshold,
                                                Pageable pageable);
}
