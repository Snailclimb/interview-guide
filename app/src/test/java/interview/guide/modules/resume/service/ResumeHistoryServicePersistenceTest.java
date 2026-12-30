package interview.guide.modules.resume.service;

import interview.guide.common.model.AsyncTaskStatus;
import interview.guide.infrastructure.export.PdfExportService;
import interview.guide.infrastructure.mapper.InterviewMapper;
import interview.guide.infrastructure.mapper.ResumeMapper;
import interview.guide.modules.interview.model.InterviewSessionEntity;
import interview.guide.modules.interview.model.InterviewSessionEntity.SessionStatus;
import interview.guide.modules.interview.repository.InterviewSessionRepository;
import interview.guide.modules.interview.service.InterviewPersistenceService;
import interview.guide.modules.resume.model.ResumeAnalysisEntity;
import interview.guide.modules.resume.model.ResumeEntity;
import interview.guide.modules.resume.model.ResumeListItemDTO;
import interview.guide.modules.resume.repository.ResumeAnalysisRepository;
import interview.guide.modules.resume.repository.ResumeRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;
import static org.mockito.Mockito.verifyNoInteractions;

@SpringBootTest(classes = ResumeHistoryServicePersistenceTest.Config.class,
    properties = "spring.datasource.url=jdbc:h2:mem:resume-list-items;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@Transactional
@DisplayName("简历列表查询（H2 实际执行 SQL）")
class ResumeHistoryServicePersistenceTest {
  @ImportAutoConfiguration({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
  @EnableTransactionManagement
  @EntityScan(basePackageClasses = {ResumeEntity.class, InterviewSessionEntity.class})
  @EnableJpaRepositories(basePackageClasses = {ResumeRepository.class, InterviewSessionRepository.class})
  @Import({ResumeHistoryService.class, ResumePersistenceService.class})
  static class Config {
  }

  @Autowired private ResumeHistoryService service;
  @Autowired private ResumePersistenceService persistenceService;
  @Autowired private ResumeRepository resumes;
  @Autowired private ResumeAnalysisRepository analyses;
  @Autowired private InterviewSessionRepository sessions;
  @Autowired private EntityManagerFactory entityManagerFactory;
  @PersistenceContext private EntityManager entityManager;

  // 列表链路不应触达的依赖
  @MockitoBean private InterviewPersistenceService interviewPersistenceService;
  @MockitoBean private PdfExportService pdfExportService;
  @MockitoBean private ObjectMapper objectMapper;
  @MockitoBean private ResumeMapper resumeMapper;
  @MockitoBean private InterviewMapper interviewMapper;

  private static final Long USER_ID = 2L;
  private static final LocalDateTime ANALYZED_AT = LocalDateTime.of(2026, 12, 1, 10, 0);

  @Nested
  @DisplayName("列表内容")
  class ListItems {

    @Test
    @DisplayName("空表返回空列表")
    void emptyTableReturnsEmptyList() {
      assertThat(listItems()).isEmpty();
    }

    @Test
    @DisplayName("每份简历一行，全部字段原样返回，无分析无面试时分数与时间为 null、面试次数为 0")
    void returnsOneRowPerResumeWithAllFields() {
      LocalDateTime firstUploadedAt = LocalDateTime.of(2026, 1, 1, 9, 0);
      LocalDateTime secondUploadedAt = LocalDateTime.of(2026, 2, 2, 9, 0);
      ResumeEntity first = resume("a.pdf", 1200L, firstUploadedAt, 4, AsyncTaskStatus.COMPLETED, null);
      ResumeEntity second = resume("b.docx", 3400L, secondUploadedAt, 1, AsyncTaskStatus.PENDING, null);

      assertThat(listItems()).containsExactly(
          new ResumeListItemDTO(second.getId(), "b.docx", 3400L, secondUploadedAt, 1,
              null, null, 0, AsyncTaskStatus.PENDING, null),
          new ResumeListItemDTO(first.getId(), "a.pdf", 1200L, firstUploadedAt, 4,
              null, null, 0, AsyncTaskStatus.COMPLETED, null));
    }

    @Test
    @DisplayName("多轮分析取 analyzedAt 最新的一条，时间并列取 id 更大者；时间优先于 id")
    void picksLatestAnalysisAndBreaksTiesById() {
      ResumeEntity resume = resume("tie.pdf", 100L, LocalDateTime.of(2026, 3, 1, 9, 0), 1,
          AsyncTaskStatus.COMPLETED, null);
      // 三条时间并列：id 更大者胜出
      analysis(resume, 60, ANALYZED_AT);
      analysis(resume, 70, ANALYZED_AT);
      analysis(resume, 80, ANALYZED_AT);
      // 最后插入、id 最大但时间更早：时间优先，落败
      analysis(resume, 95, ANALYZED_AT.minusHours(1));

      assertThat(listItems()).singleElement().satisfies(item -> {
        assertThat(item.latestScore()).isEqualTo(80);
        assertThat(item.lastAnalyzedAt()).isEqualTo(ANALYZED_AT);
      });

      // 最新分析、分析历史的取法与列表保持一致
      ResumeAnalysisEntity latest = persistenceService.getLatestAnalysis(resume.getId()).orElseThrow();
      assertThat(latest.getOverallScore()).isEqualTo(80);
      assertThat(latest.getAnalyzedAt()).isEqualTo(ANALYZED_AT);
      assertThat(persistenceService.findAnalysesByResumeId(resume.getId()))
          .extracting(ResumeAnalysisEntity::getOverallScore, ResumeAnalysisEntity::getAnalyzedAt)
          .containsExactly(
              tuple(80, ANALYZED_AT),
              tuple(70, ANALYZED_AT),
              tuple(60, ANALYZED_AT),
              tuple(95, ANALYZED_AT.minusHours(1)));
    }

    @Test
    @DisplayName("各简历的分析互不串行，分别取到自己的最新分数与时间")
    void picksLatestAnalysisPerResume() {
      ResumeEntity first = resume("first.pdf", 100L, LocalDateTime.of(2026, 3, 2, 9, 0), 1,
          AsyncTaskStatus.COMPLETED, null);
      ResumeEntity second = resume("second.pdf", 100L, LocalDateTime.of(2026, 3, 2, 9, 1), 1,
          AsyncTaskStatus.COMPLETED, null);
      analysis(first, 61, ANALYZED_AT.minusDays(2));
      analysis(first, 72, ANALYZED_AT.minusDays(1));
      analysis(second, 83, ANALYZED_AT.minusDays(3));

      assertThat(listItems())
          .extracting(ResumeListItemDTO::latestScore, ResumeListItemDTO::lastAnalyzedAt)
          .containsExactly(
              tuple(83, ANALYZED_AT.minusDays(3)),
              tuple(72, ANALYZED_AT.minusDays(1)));
    }

    @Test
    @DisplayName("所有关联的文本面试都计数，各状态与来源一视同仁，无简历的通用会话不计入")
    void countsEveryLinkedInterviewAndIgnoresGenericSessions() {
      ResumeEntity one = resume("one.pdf", 100L, LocalDateTime.of(2026, 4, 1, 9, 0), 1,
          AsyncTaskStatus.COMPLETED, null);
      ResumeEntity three = resume("three.pdf", 100L, LocalDateTime.of(2026, 4, 1, 9, 1), 1,
          AsyncTaskStatus.COMPLETED, null);
      interview(one, SessionStatus.EVALUATED, "NORMAL");
      interview(three, SessionStatus.CREATED, "NORMAL");
      interview(three, SessionStatus.IN_PROGRESS, "KNOWLEDGE_BASE");
      interview(three, SessionStatus.COMPLETED, "NORMAL");
      // 通用面试没有简历，不归到任何简历上
      interview(null, SessionStatus.EVALUATED, "NORMAL");
      interview(null, SessionStatus.CREATED, "KNOWLEDGE_BASE");

      assertThat(listItems()).extracting(ResumeListItemDTO::id, ResumeListItemDTO::interviewCount)
          .containsExactly(tuple(three.getId(), 3), tuple(one.getId(), 1));
    }

    @Test
    @DisplayName("只有通用会话时，没有分析和关联面试的简历分数与时间为 null、面试次数为 0")
    void returnsNullScoreAndZeroCountWithoutAssociations() {
      interview(null, SessionStatus.COMPLETED, "NORMAL");
      resume("plain.pdf", 100L, LocalDateTime.of(2026, 5, 1, 9, 0), 2,
          AsyncTaskStatus.PENDING, null);

      assertThat(listItems()).singleElement().satisfies(item -> {
        assertThat(item.latestScore()).isNull();
        assertThat(item.lastAnalyzedAt()).isNull();
        assertThat(item.interviewCount()).isZero();
      });
    }

    @Test
    @DisplayName("分析状态与错误信息逐份保留，失败简历仍展示此前的最新分析分数")
    void keepsAnalyzeStatusAndError() {
      LocalDateTime uploadedAt = LocalDateTime.of(2026, 6, 1, 9, 0);
      resume("pending.pdf", 100L, uploadedAt, 1, AsyncTaskStatus.PENDING, null);
      resume("processing.pdf", 100L, uploadedAt, 1, AsyncTaskStatus.PROCESSING, null);
      resume("completed.pdf", 100L, uploadedAt, 1, AsyncTaskStatus.COMPLETED, null);
      ResumeEntity failed = resume("failed.pdf", 100L, uploadedAt, 1,
          AsyncTaskStatus.FAILED, "模型调用超时");
      analysis(failed, 40, ANALYZED_AT);

      List<ResumeListItemDTO> items = listItems();

      assertThat(items).extracting(ResumeListItemDTO::analyzeStatus, ResumeListItemDTO::analyzeError)
          .containsExactly(
              tuple(AsyncTaskStatus.FAILED, "模型调用超时"),
              tuple(AsyncTaskStatus.COMPLETED, null),
              tuple(AsyncTaskStatus.PROCESSING, null),
              tuple(AsyncTaskStatus.PENDING, null));
      assertThat(items.getFirst().latestScore()).isEqualTo(40);
      assertThat(items.getFirst().lastAnalyzedAt()).isEqualTo(ANALYZED_AT);
    }
  }

  @Nested
  @DisplayName("查询次数")
  class QueryCount {

    @Test
    @DisplayName("简历、分析、面试从无到有再到成倍增加，每次都只执行一条 SQL，不随数据量增长")
    void queryCountStaysFixedAsDataGrows() {
      assertThat(listItems()).isEmpty();

      ResumeEntity first = resume("first.pdf", 100L, LocalDateTime.of(2026, 7, 1, 9, 0), 1,
          AsyncTaskStatus.COMPLETED, null);
      analysis(first, 70, ANALYZED_AT);
      analysis(first, 75, ANALYZED_AT.plusHours(1));
      interview(first, SessionStatus.COMPLETED, "NORMAL");
      interview(first, SessionStatus.CREATED, "NORMAL");
      assertThat(listItems()).hasSize(1);

      for (int i = 0; i < 8; i++) {
        ResumeEntity extra = resume("extra-" + i + ".pdf", 100L, LocalDateTime.of(2026, 7, 2, 9, i), 1,
            AsyncTaskStatus.FAILED, "解析失败");
        analysis(extra, 60 + i, ANALYZED_AT.plusDays(i));
        analysis(extra, 65 + i, ANALYZED_AT.plusDays(i));
        interview(extra, SessionStatus.EVALUATED, "NORMAL");
        interview(null, SessionStatus.CREATED, "NORMAL");
      }
      assertThat(listItems()).hasSize(9);
    }
  }

  /**
   * 清空一级缓存后调用一次列表服务：断言只执行一条 SQL 且不加载实体，返回列表供继续断言内容。
   */
  private List<ResumeListItemDTO> listItems() {
    entityManager.flush();
    entityManager.clear();
    Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    statistics.setStatisticsEnabled(true);
    statistics.clear();

    List<ResumeListItemDTO> items = service.getAllResumes(USER_ID);

    assertThat(statistics.getPrepareStatementCount()).isOne();
    assertThat(statistics.getEntityLoadCount()).isZero();
    verifyNoInteractions(interviewPersistenceService);
    return items;
  }

  private ResumeEntity resume(String filename, long fileSize, LocalDateTime uploadedAt,
                              int accessCount, AsyncTaskStatus status, String analyzeError) {
    ResumeEntity resume = new ResumeEntity();
    resume.setUserId(USER_ID);
    resume.setFileHash(filename);
    resume.setOriginalFilename(filename);
    resume.setFileSize(fileSize);
    resume.setAnalyzeStatus(status);
    resume.setAnalyzeError(analyzeError);
    // @PrePersist 会把上传时间和访问次数写成当前时间与 1，保存后再覆盖成期望值
    ResumeEntity saved = resumes.save(resume);
    saved.setUploadedAt(uploadedAt);
    saved.setAccessCount(accessCount);
    return resumes.save(saved);
  }

  private ResumeAnalysisEntity analysis(ResumeEntity resume, int score, LocalDateTime analyzedAt) {
    ResumeAnalysisEntity analysis = new ResumeAnalysisEntity();
    analysis.setResume(resume);
    analysis.setOverallScore(score);
    // @PrePersist 会把分析时间写成当前时间，保存后再覆盖成期望值
    ResumeAnalysisEntity saved = analyses.save(analysis);
    saved.setAnalyzedAt(analyzedAt);
    return analyses.save(saved);
  }

  private InterviewSessionEntity interview(ResumeEntity resume, SessionStatus status, String sourceType) {
    InterviewSessionEntity session = new InterviewSessionEntity();
    session.setUserId(resume == null ? 1L : resume.getUserId());
    session.setSessionId(UUID.randomUUID().toString());
    session.setResume(resume);
    session.setStatus(status);
    session.setSourceType(sourceType);
    return sessions.save(session);
  }
}
