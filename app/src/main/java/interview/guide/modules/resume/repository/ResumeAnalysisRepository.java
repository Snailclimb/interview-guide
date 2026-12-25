package interview.guide.modules.resume.repository;

import interview.guide.modules.resume.model.ResumeAnalysisEntity;
import interview.guide.modules.resume.model.ResumeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 简历评测Repository
 */
@Repository
public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysisEntity, Long> {
    
    /**
     * 根据简历查找所有评测记录
     */
    List<ResumeAnalysisEntity> findByResumeOrderByAnalyzedAtDesc(ResumeEntity resume);
    
    /**
     * 根据简历ID查找最新评测记录（analyzedAt 并列时取 id 更大者，与简历列表口径一致）
     */
    ResumeAnalysisEntity findFirstByResumeIdOrderByAnalyzedAtDescIdDesc(Long resumeId);
    
    /**
     * 根据简历ID查找所有评测记录（analyzedAt 并列时 id 降序，与简历列表口径一致）
     */
    List<ResumeAnalysisEntity> findByResumeIdOrderByAnalyzedAtDescIdDesc(Long resumeId);
}
