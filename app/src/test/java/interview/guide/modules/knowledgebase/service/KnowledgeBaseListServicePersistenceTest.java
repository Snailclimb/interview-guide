package interview.guide.modules.knowledgebase.service;

import interview.guide.infrastructure.file.FileStorageService;
import interview.guide.infrastructure.mapper.KnowledgeBaseMapper;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseEntity;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseStatsDTO;
import interview.guide.modules.knowledgebase.model.RagChatMessageEntity;
import interview.guide.modules.knowledgebase.model.RagChatMessageEntity.MessageType;
import interview.guide.modules.knowledgebase.model.RagChatSessionEntity;
import interview.guide.modules.knowledgebase.model.VectorStatus;
import interview.guide.modules.knowledgebase.repository.KnowledgeBaseRepository;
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
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = KnowledgeBaseListServicePersistenceTest.Config.class,
    properties = "spring.datasource.url=jdbc:h2:mem:kb-list-stats;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@Transactional
@DisplayName("知识库查询服务（H2 实际执行 SQL）")
class KnowledgeBaseListServicePersistenceTest {
  @ImportAutoConfiguration({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
  @EnableTransactionManagement
  @EntityScan(basePackageClasses = KnowledgeBaseEntity.class)
  @EnableJpaRepositories(basePackageClasses = KnowledgeBaseRepository.class)
  @Import(KnowledgeBaseListService.class)
  static class Config {
  }

  @Autowired private KnowledgeBaseListService service;
  @Autowired private KnowledgeBaseRepository libraries;
  @Autowired private RagChatSessionRepository sessions;
  @MockitoBean private KnowledgeBaseMapper knowledgeBaseMapper;
  @MockitoBean private FileStorageService fileStorageService;

  @Test
  @DisplayName("空表时各项统计为0，查不到的ID以未知知识库占位")
  void emptyTableAggregatesToZero() {
    assertThat(service.getStatistics()).isEqualTo(new KnowledgeBaseStatsDTO(0L, 0L, 0L, 0L, 0L));
    assertThat(service.getKnowledgeBaseNames(List.of(1L))).containsExactly("未知知识库");
  }

  @Test
  @DisplayName("混合状态分别计数，空访问量按0累加，提问次数只数用户消息且多知识库提问只算一次")
  void aggregatesMixedStatusesAndUserMessages() {
    var done = library("JVM", VectorStatus.COMPLETED, 3);
    var doneWithoutAccess = library("并发", VectorStatus.COMPLETED, null);
    library("Redis", VectorStatus.PROCESSING, 2);
    library("MySQL", VectorStatus.PENDING, 5);
    library("Dubbo", VectorStatus.FAILED, 0);
    // 同时关联两个知识库的一次提问只算一次，助手回答不计入
    chat(List.of(done, doneWithoutAccess), MessageType.USER, MessageType.ASSISTANT);
    chat(List.of(done), MessageType.USER, MessageType.ASSISTANT, MessageType.USER);

    assertThat(service.getStatistics())
        .isEqualTo(new KnowledgeBaseStatsDTO(5L, 3L, 10L, 2L, 1L));
  }

  @Test
  @DisplayName("名称按输入顺序返回，重复与缺失ID的处理不受数据库返回顺序影响")
  void restoresNamesInInputOrder() {
    var first = library("JVM", VectorStatus.COMPLETED, 1);
    var second = library("Redis", VectorStatus.COMPLETED, 1);
    var third = library("算法", VectorStatus.COMPLETED, 1);

    assertThat(service.getKnowledgeBaseNames(
        Arrays.asList(third.getId(), first.getId(), -1L, third.getId(), first.getId())))
        .containsExactly("算法", "JVM", "未知知识库", "算法", "JVM");
  }

  private KnowledgeBaseEntity library(String name, VectorStatus status, Integer accessCount) {
    var kb = new KnowledgeBaseEntity();
    kb.setName(name);
    kb.setFileHash(name);
    kb.setOriginalFilename(name + ".txt");
    kb.setVectorStatus(status);
    // @PrePersist 会把访问次数写成1，保存后再覆盖成期望值
    var saved = libraries.save(kb);
    saved.setAccessCount(accessCount);
    return libraries.save(saved);
  }

  private RagChatSessionEntity chat(List<KnowledgeBaseEntity> sources, MessageType... types) {
    var conversation = new RagChatSessionEntity();
    conversation.setTitle("历史对话");
    conversation.getKnowledgeBases().addAll(sources);
    int order = 1;
    for (MessageType type : types) {
      var message = new RagChatMessageEntity();
      message.setType(type);
      message.setMessageOrder(order++);
      message.setContent("消息" + order);
      conversation.addMessage(message);
    }
    return sessions.save(conversation);
  }
}
