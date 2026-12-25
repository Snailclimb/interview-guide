package interview.guide.modules.resume.repository;

import interview.guide.modules.resume.model.ResumeAnalysisEntity;
import interview.guide.modules.resume.model.ResumeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 简历评测Repository
 */
@Repository
public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysisEntity, Long> {
    interface LatestAnalysis {
        Long getResumeId();
        Integer getLatestScore();
        LocalDateTime getLastAnalyzedAt();
    }

    // 同一简历按分析时间取最新一条，时间相同时取 ID 较大的一条。
    @Query("""
        select a.resume.id as resumeId, a.overallScore as latestScore, a.analyzedAt as lastAnalyzedAt
        from ResumeAnalysisEntity a
        where a.resume.id in :resumeIds and not exists (
          select 1 from ResumeAnalysisEntity newer
          where newer.resume = a.resume and (newer.analyzedAt, newer.id) > (a.analyzedAt, a.id)
        )
        """)
    List<LatestAnalysis> findLatestByResumeIds(@Param("resumeIds") List<Long> resumeIds);
    
    /**
     * 根据简历查找所有评测记录
     */
    List<ResumeAnalysisEntity> findByResumeOrderByAnalyzedAtDesc(ResumeEntity resume);
    
    /**
     * 根据简历ID查找最新评测记录
     */
    ResumeAnalysisEntity findFirstByResumeIdOrderByAnalyzedAtDesc(Long resumeId);
    
    /**
     * 根据简历ID查找所有评测记录
     */
    List<ResumeAnalysisEntity> findByResumeIdOrderByAnalyzedAtDesc(Long resumeId);
}
