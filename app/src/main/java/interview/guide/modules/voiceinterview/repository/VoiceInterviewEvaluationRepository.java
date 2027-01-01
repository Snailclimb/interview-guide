package interview.guide.modules.voiceinterview.repository;

import interview.guide.modules.voiceinterview.model.VoiceInterviewEvaluationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 语音面试评估Repository
 */
@Repository
public interface VoiceInterviewEvaluationRepository extends JpaRepository<VoiceInterviewEvaluationEntity, Long> {

    record SessionScore(Long sessionId, Integer overallScore) {}

    @Query("""
        SELECT e.sessionId, e.overallScore FROM VoiceInterviewEvaluationEntity e
        WHERE e.sessionId IN :ids AND e.overallScore IS NOT NULL
        """)
    List<SessionScore> findScores(@Param("ids") List<Long> ids);

    @Modifying
    @Query("DELETE FROM VoiceInterviewEvaluationEntity e WHERE e.sessionId IN :ids")
    void deleteBySessionIds(@Param("ids") List<Long> ids);

    /**
     * 根据会话ID查找评估结果（一对一关系）
     */
    Optional<VoiceInterviewEvaluationEntity> findBySessionId(Long sessionId);
}
