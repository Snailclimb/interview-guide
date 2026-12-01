package interview.guide.rag;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(RagQueryEmbeddingCaptureTest.Config.class)
@DisplayName("实际 Spring AI PgVectorStore 与 Spring Spy 的查询向量捕获契约，无网络调用")
class RagQueryEmbeddingCaptureTest {
  @Configuration(proxyBeanMethods = false)
  static class Config {
    @Bean
    EmbeddingModel embeddingModel() {
      return new EmbeddingModel() {
        @Override
        public EmbeddingResponse call(EmbeddingRequest request) {
          return new EmbeddingResponse(List.of(new Embedding(new float[]{1, 2}, 0)));
        }
        @Override
        public float[] embed(Document document) {
          throw new AssertionError("查询不应走 Document 入库路径");
        }
      };
    }
    @Bean
    @SuppressWarnings("unchecked")
    JdbcTemplate jdbcTemplate() {
      var jdbc = mock(JdbcTemplate.class);
      when(jdbc.query(anyString(), any(RowMapper.class), any(Object[].class)))
          .thenReturn(List.of(new Document("synthetic")));
      return jdbc;
    }
    @Bean
    PgVectorStore vectorStore(JdbcTemplate jdbc, EmbeddingModel embeddings) {
      return PgVectorStore.builder(jdbc, embeddings).dimensions(2)
          .vectorTableValidationsEnabled(false).initializeSchema(false).build();
    }
  }

  @MockitoSpyBean(name = "embeddingModel")
  EmbeddingModel model;
  @Autowired PgVectorStore store;

  @Test
  @DisplayName("生产向量库确实调用同一个捕获代理，诊断没有第二次 Embedding 请求")
  void actualHook() {
    var audit = new RagCandidateAudit();
    doAnswer(invocation -> {
      float[] vector = (float[]) invocation.callRealMethod();
      audit.capture(invocation.getArgument(0), vector);
      return vector;
    }).when(model).embed(anyString());
    audit.begin();
    assertThat(store.similaritySearch(SearchRequest.builder().query("q").topK(1).build())).hasSize(1);
    var queries = audit.end();
    assertThat(queries).hasSize(1);
    assertThat(queries.getFirst().text()).isEqualTo("q");
    assertThat(queries.getFirst().embedding()).containsExactly(1, 2);
    verify(model, times(1)).call(any(EmbeddingRequest.class));
  }
}
