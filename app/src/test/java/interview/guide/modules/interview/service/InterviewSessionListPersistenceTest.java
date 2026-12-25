package interview.guide.modules.interview.service;

import interview.guide.common.model.AsyncTaskStatus;
import interview.guide.modules.interview.model.InterviewSessionEntity;
import interview.guide.modules.interview.model.InterviewSessionEntity.SessionStatus;
import interview.guide.modules.interview.model.SessionListItemDTO;
import interview.guide.modules.interview.repository.InterviewSessionRepository;
import interview.guide.modules.resume.model.ResumeEntity;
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

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = InterviewSessionListPersistenceTest.Config.class,
    properties = "spring.datasource.url=jdbc:h2:mem:interview-session-list-items;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@Transactional
@DisplayName("面试会话列表查询（H2 实际执行 SQL）")
class InterviewSessionListPersistenceTest {
  @ImportAutoConfiguration({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
  @EnableTransactionManagement
  @EntityScan(basePackageClasses = {InterviewSessionEntity.class, ResumeEntity.class})
  @EnableJpaRepositories(basePackageClasses = {InterviewSessionRepository.class, ResumeRepository.class})
  @Import(InterviewPersistenceService.class)
  static class Config {
  }

  @Autowired private InterviewPersistenceService service;
  @Autowired private InterviewSessionRepository sessions;
  @Autowired private ResumeRepository resumes;
  @Autowired private EntityManagerFactory entityManagerFactory;
  @PersistenceContext private EntityManager entityManager;

  @MockitoBean private ObjectMapper objectMapper;

  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 6, 1, 10, 0);

  @Nested
  @DisplayName("列表内容")
  class ListItems {

    @Test
    @DisplayName("空表返回空列表")
    void emptyTableReturnsEmptyList() {
      assertThat(listItems()).isEmpty();
    }

    @Test
    @DisplayName("多条记录按创建时间倒序，时间并列时 id 更大者在前")
    void ordersByCreatedAtDescThenIdDesc() {
      InterviewSessionEntity first = session("first", null, 1, CREATED_AT);
      InterviewSessionEntity second = session("second", null, 1, CREATED_AT);
      InterviewSessionEntity newest = session("newest", null, 1, CREATED_AT.plusMinutes(1));
      session("oldest", null, 1, CREATED_AT.minusMinutes(1));

      assertThat(listItems())
          .extracting(SessionListItemDTO::sessionId)
          .containsExactly(
              newest.getSessionId(),
              second.getSessionId(),
              first.getSessionId(),
              "oldest");
    }

    @Test
    @DisplayName("普通与知识库面试的全部字段原样返回，简历可空、题数为空转 0")
    void returnsAllFieldsForNormalAndKnowledgeBaseSessions() {
      LocalDateTime normalCreatedAt = LocalDateTime.of(2026, 6, 2, 9, 0);
      LocalDateTime kbCreatedAt = LocalDateTime.of(2026, 6, 1, 9, 0);
      LocalDateTime kbCompletedAt = LocalDateTime.of(2026, 6, 1, 9, 30);
      ResumeEntity resume = resume("resume.pdf");

      InterviewSessionEntity normal = session("normal-1", resume, 5, normalCreatedAt);
      normal.setSkillId("java-backend");
      normal.setDifficulty("mid");
      normal.setStatus(SessionStatus.CREATED);
      normal.setEvaluateStatus(null);
      normal.setEvaluateError(null);
      normal.setOverallScore(null);
      normal.setSourceType("NORMAL");
      normal.setKnowledgeBaseId(null);
      normal.setInterviewCategory(null);
      normal.setCompletedAt(null);
      sessions.save(normal);

      InterviewSessionEntity kb = session("kb-1", null, null, kbCreatedAt);
      kb.setSkillId("knowledge-base");
      kb.setDifficulty("senior");
      kb.setStatus(SessionStatus.EVALUATED);
      kb.setEvaluateStatus(AsyncTaskStatus.FAILED);
      kb.setEvaluateError("模型调用超时");
      kb.setOverallScore(82);
      kb.setSourceType("KNOWLEDGE_BASE");
      kb.setKnowledgeBaseId(7L);
      kb.setInterviewCategory("MySQL");
      kb.setCompletedAt(kbCompletedAt);
      sessions.save(kb);

      assertThat(listItems()).containsExactly(
          new SessionListItemDTO("normal-1", "java-backend", "mid", resume.getId(), 5,
              SessionStatus.CREATED, null, null, null, "NORMAL", null, null,
              normalCreatedAt, null),
          new SessionListItemDTO("kb-1", "knowledge-base", "senior", null, 0,
              SessionStatus.EVALUATED, AsyncTaskStatus.FAILED, "模型调用超时", 82,
              "KNOWLEDGE_BASE", 7L, "MySQL", kbCreatedAt, kbCompletedAt));
    }

    @Test
    @DisplayName("题数为空时返回 0，简历为空时 resumeId 为 null")
    void nullTotalQuestionsBecomesZeroAndResumeIdStaysNull() {
      session("nullable", null, null, CREATED_AT);

      assertThat(listItems()).singleElement().satisfies(item -> {
        assertThat(item.totalQuestions()).isZero();
        assertThat(item.resumeId()).isNull();
      });
    }
  }

  /**
   * 清空一级缓存后调用一次列表服务：断言只执行一条 SQL 且不加载实体，返回列表供继续断言内容。
   */
  private List<SessionListItemDTO> listItems() {
    entityManager.flush();
    entityManager.clear();
    Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    statistics.setStatisticsEnabled(true);
    statistics.clear();

    List<SessionListItemDTO> items = service.findAllListItems();

    assertThat(statistics.getPrepareStatementCount()).isOne();
    assertThat(statistics.getEntityLoadCount()).isZero();
    return items;
  }

  private ResumeEntity resume(String filename) {
    ResumeEntity resume = new ResumeEntity();
    resume.setUserId(1L);
    resume.setFileHash(filename);
    resume.setOriginalFilename(filename);
    return resumes.save(resume);
  }

  private InterviewSessionEntity session(String sessionId, ResumeEntity resume, Integer totalQuestions,
                                        LocalDateTime createdAt) {
    InterviewSessionEntity session = new InterviewSessionEntity();
    session.setSessionId(sessionId);
    session.setSkillId("java-backend");
    session.setDifficulty("mid");
    session.setResume(resume);
    session.setTotalQuestions(totalQuestions);
    session.setStatus(SessionStatus.CREATED);
    session.setSourceType("NORMAL");
    InterviewSessionEntity saved = sessions.save(session);
    saved.setCreatedAt(createdAt);
    return sessions.save(saved);
  }
}
