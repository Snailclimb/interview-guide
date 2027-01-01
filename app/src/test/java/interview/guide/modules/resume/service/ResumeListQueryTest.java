package interview.guide.modules.resume.service;

import interview.guide.common.model.AsyncTaskStatus;
import interview.guide.infrastructure.export.PdfExportService;
import interview.guide.infrastructure.mapper.InterviewMapperImpl;
import interview.guide.infrastructure.mapper.ResumeMapperImpl;
import interview.guide.modules.interview.model.InterviewSessionEntity;
import interview.guide.modules.interview.repository.InterviewSessionRepository;
import interview.guide.modules.interview.service.InterviewPersistenceService;
import interview.guide.modules.resume.model.ResumeEntity;
import interview.guide.modules.resume.model.ResumeListItemDTO;
import interview.guide.modules.resume.model.ResumeStatsDTO;
import interview.guide.modules.resume.repository.ResumeRepository;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import java.util.stream.IntStream;
import javax.sql.DataSource;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = ResumeListQueryTest.Config.class, properties = {
    "spring.datasource.url=jdbc:h2:mem:resume-list;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.jpa.properties.hibernate.generate_statistics=true"
})
@ActiveProfiles("test")
class ResumeListQueryTest {
  @ImportAutoConfiguration({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
  @EnableTransactionManagement
  @EntityScan(basePackageClasses = {ResumeEntity.class, InterviewSessionEntity.class})
  @EnableJpaRepositories(basePackageClasses = {ResumeRepository.class, InterviewSessionRepository.class})
  @Import({ResumeHistoryService.class, ResumePersistenceService.class,
      InterviewPersistenceService.class, ResumeMapperImpl.class, InterviewMapperImpl.class})
  static class Config {
    @Bean
    ObjectMapper objectMapper() {
      return new ObjectMapper();
    }
  }

  @MockitoBean private PdfExportService pdfExportService;
  @Autowired private ResumeHistoryService history;
  @Autowired private EntityManagerFactory factory;
  @Autowired private DataSource db;

  @Test
  @DisplayName("账号没有简历时一次查询返回空列表")
  void returnsEmptyListInOneQuery() {
    assertThat(loadInOneQuery(99L)).isEmpty();
    assertThat(history.getStatistics(99L)).isEqualTo(new ResumeStatsDTO(0, 0, 0));
  }

  @Test
  @DisplayName("简历统计一次查询，只统计双方同属当前账号的面试且不重复累加访问次数")
  void aggregatesOwnedResumesAndInterviews() {
    var jdbc = new JdbcTemplate(db);
    jdbc.update("""
        INSERT INTO resumes (id, user_id, file_hash, original_filename, uploaded_at,
                             analyze_recovery_count, access_count)
        VALUES (11, 11, 'a', 'a.txt', CURRENT_TIMESTAMP, 0, 5),
               (12, 11, 'b', 'b.txt', CURRENT_TIMESTAMP, 0, NULL),
               (13, 12, 'a', 'a.txt', CURRENT_TIMESTAMP, 0, 3)
        """);
    jdbc.update("""
        INSERT INTO interview_sessions (session_id, resume_id, user_id, created_at)
        VALUES ('first', 11, 11, CURRENT_TIMESTAMP), ('second', 11, 11, CURRENT_TIMESTAMP),
               ('other', 13, 12, CURRENT_TIMESTAMP), ('unlinked', NULL, 11, CURRENT_TIMESTAMP),
               ('mismatch', 11, 12, CURRENT_TIMESTAMP)
        """);

    var stats = factory.unwrap(SessionFactory.class).getStatistics();
    long before = stats.getPrepareStatementCount();
    assertThat(history.getStatistics(11L)).isEqualTo(new ResumeStatsDTO(2, 2, 5));
    assertThat(stats.getPrepareStatementCount() - before).isOne();
    assertThat(history.getStatistics(12L)).isEqualTo(new ResumeStatsDTO(1, 1, 3));
  }

  @Test
  @DisplayName("同一账号有 100 份简历时仍然只执行一次查询")
  void queryCountIsIndependentOfResumeCount() {
    var rows = IntStream.rangeClosed(101, 200)
        .mapToObj(id -> new Object[]{id, "hash-" + id, id + ".txt"})
        .toList();
    new JdbcTemplate(db).batchUpdate("""
        INSERT INTO resumes (id, user_id, file_hash, original_filename, uploaded_at,
                             analyze_recovery_count)
        VALUES (?, 3, ?, ?, CURRENT_TIMESTAMP, 0)
        """, rows);

    assertThat(loadInOneQuery(3L)).hasSize(100);
  }

  @Test
  @DisplayName("一次查询按账号返回简历，按时间和 ID 取最新评分，面试次数独立统计")
  void loadsOwnedResumeSummariesInOneQuery() {
    var jdbc = new JdbcTemplate(db);
    jdbc.update("""
        INSERT INTO resumes (id, user_id, file_hash, original_filename, uploaded_at,
                             analyze_status, analyze_recovery_count, access_count)
        VALUES (1, 1, 'a', 'first.txt', '2026-12-01 08:00:00', 'COMPLETED', 0, 2),
               (2, 1, 'b', 'second.txt', '2026-12-02 08:00:00', 'PENDING', 0, 1),
               (3, 2, 'a', 'other.txt', '2026-12-03 08:00:00', 'COMPLETED', 0, 1)
        """);
    jdbc.update("""
        INSERT INTO resume_analyses (resume_id, analyzed_at, overall_score)
        VALUES (1, '2026-12-02 08:00:00', 70), (1, '2026-12-02 08:00:00', 80),
               (1, '2026-12-01 08:00:00', 99), (3, '2026-12-03 08:00:00', 55)
        """);
    jdbc.update("""
        INSERT INTO interview_sessions (session_id, resume_id, user_id, created_at)
        VALUES ('a', 1, 1, CURRENT_TIMESTAMP), ('b', 1, 1, CURRENT_TIMESTAMP), ('c', 3, 2, CURRENT_TIMESTAMP)
        """);

    var items = loadInOneQuery(1L);
    assertThat(items).extracting(ResumeListItemDTO::filename)
        .containsExactly("second.txt", "first.txt");
    var second = items.getFirst();
    assertThat(second.latestScore()).isNull();
    assertThat(second.lastAnalyzedAt()).isNull();
    assertThat(second.interviewCount()).isZero();
    var first = items.getLast();
    assertThat(first.latestScore()).isEqualTo(80);
    assertThat(first.lastAnalyzedAt()).isEqualTo("2026-12-02T08:00:00");
    assertThat(first.interviewCount()).isEqualTo(2);
    assertThat(first.analyzeStatus()).isEqualTo(AsyncTaskStatus.COMPLETED);
    assertThat(first.accessCount()).isEqualTo(2);
    assertThat(loadInOneQuery(2L)).singleElement().satisfies(item -> {
      assertThat(item.filename()).isEqualTo("other.txt");
      assertThat(item.latestScore()).isEqualTo(55);
      assertThat(item.interviewCount()).isEqualTo(1);
    });
  }

  private List<ResumeListItemDTO> loadInOneQuery(long userId) {
    var stats = factory.unwrap(SessionFactory.class).getStatistics();
    long before = stats.getPrepareStatementCount();
    var items = history.getAllResumes(userId);
    assertThat(stats.getPrepareStatementCount() - before).isOne();
    return items;
  }
}
