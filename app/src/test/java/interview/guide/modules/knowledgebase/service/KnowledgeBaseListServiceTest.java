package interview.guide.modules.knowledgebase.service;

import interview.guide.infrastructure.file.FileStorageService;
import interview.guide.infrastructure.mapper.KnowledgeBaseMapper;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseNameDTO;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseStatsDTO;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseStatsSummaryDTO;
import interview.guide.modules.knowledgebase.model.RagChatMessageEntity.MessageType;
import interview.guide.modules.knowledgebase.repository.KnowledgeBaseRepository;
import interview.guide.modules.knowledgebase.repository.RagChatMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("知识库查询服务")
class KnowledgeBaseListServiceTest {

  @Mock
  private KnowledgeBaseRepository knowledgeBaseRepository;

  @Mock
  private RagChatMessageRepository ragChatMessageRepository;

  @Mock
  private KnowledgeBaseMapper knowledgeBaseMapper;

  @Mock
  private FileStorageService fileStorageService;

  private KnowledgeBaseListService service;

  @BeforeEach
  void setUp() {
    service = new KnowledgeBaseListService(
        knowledgeBaseRepository,
        ragChatMessageRepository,
        knowledgeBaseMapper,
        fileStorageService
    );
  }

  @Nested
  @DisplayName("根据ID列表获取知识库名称")
  class GetKnowledgeBaseNames {

    @Test
    @DisplayName("去重后的ID只批量查询一次，名称按输入顺序还原而不受返回顺序影响")
    void queriesOnceAndRestoresInputOrder() {
      when(knowledgeBaseRepository.findNamesByIdIn(List.of(2L, 1L, 3L)))
          .thenReturn(List.of(name(3L, "算法"), name(1L, "JVM"), name(2L, "Redis")));

      assertThat(service.getKnowledgeBaseNames(List.of(2L, 1L, 3L)))
          .containsExactly("Redis", "JVM", "算法");
      verify(knowledgeBaseRepository).findNamesByIdIn(List.of(2L, 1L, 3L));
      verifyNoMoreInteractions(knowledgeBaseRepository);
    }

    @Test
    @DisplayName("重复ID重复返回，缺失或为null的ID以未知知识库占位")
    void keepsDuplicatesAndPlaceholders() {
      when(knowledgeBaseRepository.findNamesByIdIn(List.of(1L, 99L)))
          .thenReturn(List.of(name(1L, "JVM")));

      assertThat(service.getKnowledgeBaseNames(Arrays.asList(1L, 99L, null, 1L)))
          .containsExactly("JVM", "未知知识库", "未知知识库", "JVM");
      verify(knowledgeBaseRepository).findNamesByIdIn(List.of(1L, 99L));
      verifyNoMoreInteractions(knowledgeBaseRepository);
    }

    @Test
    @DisplayName("空输入不访问数据库")
    void emptyInputSkipsDatabase() {
      assertThat(service.getKnowledgeBaseNames(List.of())).isEmpty();
      assertThat(service.getKnowledgeBaseNames(null)).isEmpty();

      verifyNoInteractions(knowledgeBaseRepository, ragChatMessageRepository);
    }
  }

  @Nested
  @DisplayName("知识库统计")
  class GetStatistics {

    @Test
    @DisplayName("知识库侧指标由一条聚合查询取出，提问次数只数用户消息，总共两次查询")
    void aggregatesOnceAndCountsUserMessagesOnly() {
      when(knowledgeBaseRepository.aggregateStatistics())
          .thenReturn(new KnowledgeBaseStatsSummaryDTO(5L, 12L, 3L, 1L));
      when(ragChatMessageRepository.countByType(MessageType.USER)).thenReturn(7L);

      assertThat(service.getStatistics()).isEqualTo(new KnowledgeBaseStatsDTO(5L, 7L, 12L, 3L, 1L));

      verify(knowledgeBaseRepository).aggregateStatistics();
      verifyNoMoreInteractions(knowledgeBaseRepository);
      verify(ragChatMessageRepository).countByType(MessageType.USER);
      verifyNoMoreInteractions(ragChatMessageRepository);
    }
  }

  private KnowledgeBaseNameDTO name(Long id, String name) {
    return new KnowledgeBaseNameDTO(id, name);
  }
}
