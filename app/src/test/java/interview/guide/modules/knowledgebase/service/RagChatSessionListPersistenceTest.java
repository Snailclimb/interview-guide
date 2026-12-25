package interview.guide.modules.knowledgebase.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;
import static org.mockito.Mockito.verifyNoInteractions;

import interview.guide.infrastructure.mapper.KnowledgeBaseMapper;
import interview.guide.infrastructure.mapper.RagChatMapper;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseEntity;
import interview.guide.modules.knowledgebase.model.RagChatDTO.SessionListItemDTO;
import interview.guide.modules.knowledgebase.model.RagChatSessionEntity;
import interview.guide.modules.knowledgebase.model.RagChatSessionEntity.SessionStatus;
import interview.guide.modules.knowledgebase.repository.KnowledgeBaseRepository;
import interview.guide.modules.knowledgebase.repository.RagChatSessionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(classes = RagChatSessionListPersistenceTest.Config.class,
    properties = "spring.datasource.url=jdbc:h2:mem:rag-chat-session-list;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@Transactional
@DisplayName("RAG 会话列表查询（H2 实际执行 SQL）")
class RagChatSessionListPersistenceTest {
  @ImportAutoConfiguration({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
  @EnableTransactionManagement
  @EntityScan(basePackageClasses = KnowledgeBaseEntity.class)
  @EnableJpaRepositories(basePackageClasses = RagChatSessionRepository.class)
  @Import(RagChatSessionService.class)
  static class Config {
  }

  @Autowired private RagChatSessionService service;
  @Autowired private RagChatSessionRepository sessions;
  @Autowired private KnowledgeBaseRepository libraries;
  @Autowired private EntityManagerFactory entityManagerFactory;
  @PersistenceContext private EntityManager entityManager;

  @MockitoBean private KnowledgeBaseQueryService queryService;
  @MockitoBean private RagChatMapper ragChatMapper;
  @MockitoBean private KnowledgeBaseMapper knowledgeBaseMapper;
  @MockitoBean private KnowledgeBaseQueryProperties queryProperties;

  private static final LocalDateTime BASE = LocalDateTime.of(2026, 12, 1, 10, 0);
  private int librarySeq;

  @Test
  @DisplayName("空表返回空列表")
  void emptyTableReturnsEmptyList() {
    assertThat(listSessions()).isEmpty();
  }

  @Test
  @DisplayName("同会话多知识库按ID合并名称，保留同名重复与逗号，归档、无库会话及消息计数不丢失")
  void aggregatesKnowledgeBaseNamesAndKeepsAllSessions() {
    var first = library("Java");
    var second = library("Java");
    var comma = library("Java,并发");
    var archived = session("归档会话", SessionStatus.ARCHIVED, false,
        BASE.minusDays(1), 3, first, second, comma);
    var activeWithoutLibrary = session("无库会话", SessionStatus.ACTIVE, false,
        BASE.minusDays(2), 0);

    assertThat(listSessions()).containsExactly(
        new SessionListItemDTO(archived.getId(), "归档会话", 3,
            List.of("Java", "Java", "Java,并发"), BASE.minusDays(1), false),
        new SessionListItemDTO(activeWithoutLibrary.getId(), "无库会话", 0,
            List.of(), BASE.minusDays(2), false));
  }

  @Test
  @DisplayName("置顶优先，其余按更新时间倒序且null最后，时间相同按会话ID倒序，旧置顶null视为false")
  void ordersPinnedThenUpdatedAtThenId() {
    var pinned = session("置顶", SessionStatus.ACTIVE, true, BASE, 0);
    var pinnedWithoutTime = session("置顶无时间", SessionStatus.ACTIVE, true, null, 0);
    var tiedOlderId = session("并列旧ID", SessionStatus.ACTIVE, false, BASE.minusHours(1), 0);
    var tiedNewerId = session("并列新ID", SessionStatus.ARCHIVED, false, BASE.minusHours(1), 0);
    var legacyNullPinned = session("旧置顶null", SessionStatus.ACTIVE, null, BASE.plusDays(1), 0);
    var withoutTime = session("无更新时间", SessionStatus.ACTIVE, false, null, 0);

    assertThat(listSessions())
        .extracting(SessionListItemDTO::id, SessionListItemDTO::isPinned)
        .containsExactly(
            tuple(pinned.getId(), true),
            tuple(pinnedWithoutTime.getId(), true),
            tuple(legacyNullPinned.getId(), false),
            tuple(tiedNewerId.getId(), false),
            tuple(tiedOlderId.getId(), false),
            tuple(withoutTime.getId(), false));
  }

  /**
   * 清空一级缓存后调用一次列表服务：断言只执行一条 SQL 且不加载实体，返回列表供继续断言内容。
   */
  private List<SessionListItemDTO> listSessions() {
    entityManager.flush();
    entityManager.clear();
    Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    statistics.setStatisticsEnabled(true);
    statistics.clear();

    List<SessionListItemDTO> items = service.listSessions();

    assertThat(statistics.getPrepareStatementCount()).isOne();
    assertThat(statistics.getEntityLoadCount()).isZero();
    verifyNoInteractions(queryService, ragChatMapper, knowledgeBaseMapper, queryProperties);
    return items;
  }

  private KnowledgeBaseEntity library(String name) {
    var kb = new KnowledgeBaseEntity();
    kb.setName(name);
    kb.setFileHash("hash-" + (++librarySeq));
    kb.setOriginalFilename(name + ".txt");
    return libraries.save(kb);
  }

  private RagChatSessionEntity session(String title, SessionStatus status, Boolean isPinned,
                                       LocalDateTime updatedAt, int messageCount,
                                       KnowledgeBaseEntity... knowledgeBases) {
    var conversation = new RagChatSessionEntity();
    conversation.setTitle(title);
    conversation.setStatus(status);
    conversation.setIsPinned(isPinned);
    conversation.setMessageCount(messageCount);
    conversation.setKnowledgeBases(new HashSet<>(List.of(knowledgeBases)));
    var saved = sessions.save(conversation);
    entityManager.flush();
    // @PrePersist/@PreUpdate 会写当前时间，用 JPQL 覆盖为固定时间（不触发回调）
    entityManager.createQuery(
            "UPDATE RagChatSessionEntity s SET s.updatedAt = :updatedAt WHERE s.id = :id")
        .setParameter("updatedAt", updatedAt)
        .setParameter("id", saved.getId())
        .executeUpdate();
    return saved;
  }
}
