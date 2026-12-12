package interview.guide.modules.knowledgebase.service;

import interview.guide.common.exception.BusinessException;
import interview.guide.common.transaction.TransactionalExecutor;
import interview.guide.infrastructure.file.FileStorageService;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseEntity;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseQuestionEntity;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseQuestionStatus;
import interview.guide.modules.knowledgebase.model.RagChatMessageEntity;
import interview.guide.modules.knowledgebase.model.RagChatSessionEntity;
import interview.guide.modules.knowledgebase.repository.KnowledgeBaseQuestionRepository;
import interview.guide.modules.knowledgebase.repository.KnowledgeBaseRepository;
import interview.guide.modules.knowledgebase.repository.RagChatMessageRepository;
import interview.guide.modules.knowledgebase.repository.RagChatSessionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.sql.DataSource;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@SpringBootTest(classes = KnowledgeBaseDeleteServiceTest.Config.class,
    properties = "spring.datasource.url=jdbc:h2:mem:kb-delete;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@DisplayName("知识库删除事务")
class KnowledgeBaseDeleteServiceTest {
  @ImportAutoConfiguration({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
  @EnableTransactionManagement
  @EntityScan(basePackageClasses = KnowledgeBaseEntity.class)
  @EnableJpaRepositories(basePackageClasses = KnowledgeBaseRepository.class)
  @Import({KnowledgeBaseDeleteService.class, TransactionalExecutor.class})
  static class Config {
  }

  @Autowired private KnowledgeBaseDeleteService service;
  @Autowired private KnowledgeBaseRepository libraries;
  @Autowired private KnowledgeBaseQuestionRepository questions;
  @Autowired private RagChatSessionRepository sessions;
  @Autowired private RagChatMessageRepository messages;
  @MockitoBean private KnowledgeBaseVectorService vectors;
  @MockitoBean private FileStorageService storage;

  @Test
  @DisplayName("删除本库各状态题目及会话关联，保留其他库、共享会话和原消息")
  void removesOnlyOwnedQuestionsAndLinks() {
    var target = library("target");
    var other = library("other");
    questions.saveAll(List.of(
        question(target, KnowledgeBaseQuestionStatus.DRAFT),
        question(target, KnowledgeBaseQuestionStatus.ACTIVE),
        question(target, KnowledgeBaseQuestionStatus.ARCHIVED),
        question(target, KnowledgeBaseQuestionStatus.STALE),
        question(other, KnowledgeBaseQuestionStatus.DRAFT)));
    var shared = session(target, other);
    var single = session(target);
    doAnswer(invocation -> {
      assertThat(TransactionSynchronizationManager.isActualTransactionActive()).isFalse();
      assertThat(libraries.existsById(target.getId())).isFalse();
      return null;
    }).when(vectors).deleteByKnowledgeBaseId(target.getId());

    service.deleteKnowledgeBase(target.getId());

    assertThat(questions.findByKnowledgeBase_IdOrderByUpdatedAtDesc(target.getId())).isEmpty();
    assertThat(questions.findByKnowledgeBase_IdOrderByUpdatedAtDesc(other.getId())).hasSize(1);
    assertThat(sessions.findByIdWithKnowledgeBases(shared.getId()).orElseThrow()
        .getKnowledgeBaseIds()).containsExactly(other.getId());
    assertThat(sessions.findByIdWithKnowledgeBases(single.getId()).orElseThrow()
        .getKnowledgeBaseIds()).isEmpty();
    assertThat(messages.findBySessionIdOrderByMessageOrderAsc(single.getId()))
        .extracting(RagChatMessageEntity::getContent).containsExactly("历史提问");
    verify(vectors).deleteByKnowledgeBaseId(target.getId());
    verify(storage).deleteKnowledgeBase(target.getStorageKey());
    verifyNoMoreInteractions(vectors, storage);
  }

  @Test
  @DisplayName("外键阻止删除时回滚题目和会话关联，跳过向量与文件清理")
  void failedCommitRestoresQuestionsAndLinks(@Autowired DataSource dataSource) {
    var target = library("blocked");
    questions.save(question(target, KnowledgeBaseQuestionStatus.ACTIVE));
    var chat = session(target);
    // 仅在本测试的 H2 库中模拟另一个业务表仍引用该知识库。
    var jdbc = new JdbcTemplate(dataSource);
    jdbc.execute("CREATE TABLE deletion_guard (kb_id BIGINT REFERENCES knowledge_bases(id))");
    try {
      jdbc.update("INSERT INTO deletion_guard (kb_id) VALUES (?)", target.getId());
      assertThatThrownBy(() -> service.deleteKnowledgeBase(target.getId()))
          .isInstanceOf(DataIntegrityViolationException.class);
      assertThat(libraries.existsById(target.getId())).isTrue();
      assertThat(questions.findByKnowledgeBase_IdOrderByUpdatedAtDesc(target.getId())).hasSize(1);
      assertThat(sessions.findByIdWithKnowledgeBases(chat.getId()).orElseThrow()
          .getKnowledgeBaseIds()).containsExactly(target.getId());
      verifyNoInteractions(vectors, storage);
    } finally {
      jdbc.execute("DROP TABLE deletion_guard");
    }
  }

  @Test
  @DisplayName("知识库不存在时不会清理外部资源")
  void missingLibrarySkipsCleanup() {
    assertThatThrownBy(() -> service.deleteKnowledgeBase(-1L))
        .isInstanceOf(BusinessException.class).hasMessageContaining("知识库不存在");
    verifyNoInteractions(vectors, storage);
  }

  private KnowledgeBaseEntity library(String name) {
    var kb = new KnowledgeBaseEntity();
    kb.setName(name);
    kb.setFileHash(name);
    kb.setOriginalFilename(name + ".txt");
    kb.setStorageKey("kb/" + name);
    return libraries.save(kb);
  }

  private KnowledgeBaseQuestionEntity question(KnowledgeBaseEntity kb, KnowledgeBaseQuestionStatus status) {
    var question = new KnowledgeBaseQuestionEntity();
    question.setKnowledgeBase(kb);
    question.setStatus(status);
    question.setQuestion("测试题");
    return question;
  }

  private RagChatSessionEntity session(KnowledgeBaseEntity... sources) {
    var chat = new RagChatSessionEntity();
    chat.setTitle("历史对话");
    chat.getKnowledgeBases().addAll(List.of(sources));
    var message = new RagChatMessageEntity();
    message.setType(RagChatMessageEntity.MessageType.USER);
    message.setMessageOrder(1);
    message.setContent("历史提问");
    chat.addMessage(message);
    return sessions.save(chat);
  }
}
