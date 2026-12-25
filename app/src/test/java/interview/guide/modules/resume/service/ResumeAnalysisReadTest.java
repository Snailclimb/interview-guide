package interview.guide.modules.resume.service;

import interview.guide.common.config.AppConfigProperties;
import interview.guide.common.transaction.TransactionalExecutor;
import interview.guide.infrastructure.export.PdfExportService;
import interview.guide.infrastructure.file.FileHashService;
import interview.guide.infrastructure.file.FileStorageService;
import interview.guide.infrastructure.file.FileValidationService;
import interview.guide.infrastructure.mapper.InterviewMapper;
import interview.guide.infrastructure.mapper.ResumeMapperImpl;
import interview.guide.modules.interview.model.InterviewSessionEntity;
import interview.guide.modules.interview.model.ResumeAnalysisResponse;
import interview.guide.modules.interview.service.InterviewPersistenceService;
import interview.guide.modules.resume.listener.AnalyzeStreamProducer;
import interview.guide.modules.resume.model.ResumeAnalysisEntity;
import interview.guide.modules.resume.model.ResumeDetailDTO;
import interview.guide.modules.resume.model.ResumeEntity;
import interview.guide.modules.resume.repository.ResumeAnalysisRepository;
import interview.guide.modules.resume.repository.ResumeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = ResumeAnalysisReadTest.Config.class, properties = {
    "spring.datasource.url=jdbc:h2:mem:resume-analysis-read;DB_CLOSE_DELAY=-1",
    "spring.jpa.open-in-view=false"
})
@ActiveProfiles("test")
@DisplayName("关闭 OSIV 后读取历史简历分析")
class ResumeAnalysisReadTest {
  private static final Long USER_ID = 2L;

  @ImportAutoConfiguration({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
  @EnableTransactionManagement
  @EntityScan(basePackageClasses = {ResumeEntity.class, InterviewSessionEntity.class})
  @EnableJpaRepositories(basePackageClasses = ResumeRepository.class)
  @Import({ResumePersistenceService.class, ResumeHistoryService.class, ResumeUploadService.class,
      FileHashService.class, ResumeMapperImpl.class, JsonMapper.class})
  static class Config {}

  @Autowired private ResumeRepository resumes;
  @Autowired private ResumeAnalysisRepository analyses;
  @Autowired private ResumeUploadService upload;
  @Autowired private ResumeHistoryService history;
  @Autowired private FileHashService hashes;
  @MockitoBean private ResumeParseService parser;
  @MockitoBean private FileStorageService storage;
  @MockitoBean private FileValidationService validation;
  @MockitoBean private AppConfigProperties config;
  @MockitoBean private AnalyzeStreamProducer producer;
  @MockitoBean private TransactionalExecutor transactions;
  @MockitoBean private PdfExportService pdf;
  @MockitoBean private InterviewMapper interviews;
  @MockitoBean private InterviewPersistenceService interviewPersistence;

  private final MockMultipartFile file = new MockMultipartFile(
      "file", "resume.txt", "text/plain", new byte[]{1, 2, 3});
  private Long resumeId;

  @BeforeEach
  void prepareHistory() {
    // 让每次保存独立提交，避免测试事务掩盖懒加载问题。
    analyses.deleteAll();
    resumes.deleteAll();
    var resume = new ResumeEntity();
    resume.setUserId(USER_ID);
    resume.setFileHash(hashes.calculateHash(file));
    resume.setOriginalFilename(file.getOriginalFilename());
    resume.setResumeText("历史简历正文");
    resume = resumes.save(resume);
    resumeId = resume.getId();
    var first = new ResumeAnalysisEntity();
    first.setResume(resume);
    first.setOverallScore(70);
    analyses.save(first);
    var second = new ResumeAnalysisEntity();
    second.setResume(resume);
    second.setOverallScore(85);
    analyses.save(second);
    // @PrePersist 自动填入时间，保存后再设成同一时刻。
    second.setAnalyzedAt(first.getAnalyzedAt());
    analyses.save(second);
  }

  @Test
  @DisplayName("分析时间相同时，简历列表和详情都优先展示 ID 较大的分析")
  void tiedAnalysisTimes() {
    assertThat(history.getAllResumes(USER_ID).getFirst().latestScore()).isEqualTo(85);
    var entries = history.getResumeDetail(USER_ID, resumeId).analyses();
    assertThat(entries).extracting(ResumeDetailDTO.AnalysisHistoryDTO::overallScore)
        .containsExactly(85, 70);
    assertThat(entries.getFirst().analyzedAt()).isEqualTo(entries.getLast().analyzedAt());
  }

  @Test
  @DisplayName("分析时间相同时，重复上传返回 ID 较大的分析和原文")
  void duplicateUpload() {
    when(parser.detectContentType(file)).thenReturn("text/plain");
    var result = upload.uploadAndAnalyze(USER_ID, file);
    assertThat(result).containsEntry("duplicate", true);
    var analysis = (ResumeAnalysisResponse) result.get("analysis");
    assertThat(analysis.originalText()).isEqualTo("历史简历正文");
    assertThat(analysis.overallScore()).isEqualTo(85);
  }

  @Test
  @DisplayName("分析时间相同时，导出 PDF 使用 ID 较大的分析和完整正文")
  void exportPdf() {
    history.exportAnalysisPdf(USER_ID, resumeId);
    verify(pdf).exportResumeAnalysis(any(), argThat(analysis ->
        analysis.overallScore() == 85 && "历史简历正文".equals(analysis.originalText())));
  }
}
