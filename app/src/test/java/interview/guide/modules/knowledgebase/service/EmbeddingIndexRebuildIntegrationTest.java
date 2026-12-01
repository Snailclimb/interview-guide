package interview.guide.modules.knowledgebase.service;

import interview.guide.common.ai.LlmProviderRegistry;
import interview.guide.common.config.LlmEmbeddingConfig;
import interview.guide.common.transaction.TransactionalExecutor;
import interview.guide.modules.knowledgebase.repository.EmbeddingIndexRepository;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Testcontainers(disabledWithoutDocker = true)
class EmbeddingIndexRebuildIntegrationTest {
  @Container
  static final GenericContainer<?> POSTGRES = new GenericContainer<>("pgvector/pgvector:pg16")
      .withEnv("POSTGRES_PASSWORD", "test-only").withExposedPorts(5432)
      .waitingFor(Wait.forLogMessage(".*database system is ready to accept connections.*", 2));

  @Test
  @DisplayName("存量索引升级后可恢复失败任务，补算并发新增分块，并原子切换及回滚")
  void rebuildAndRollback() {
    var source = new DriverManagerDataSource("jdbc:postgresql://" + POSTGRES.getHost() + ":"
        + POSTGRES.getMappedPort(5432) + "/postgres", "postgres", "test-only");
    Flyway.configure().dataSource(source).target("20261130").load().migrate();
    var jdbc = new JdbcTemplate(source);
    jdbc.update("""
        INSERT INTO llm_provider_config
          (id,base_url,api_key_ciphertext,api_key_nonce,model,embedding_model,embedding_dimensions,
           supports_embedding,enabled,builtin,created_at,updated_at)
        SELECT id,'https://example.invalid','test','test','chat',id,1024,true,true,false,now(),now()
        FROM (VALUES ('old'), ('new')) p(id)
        """);
    jdbc.update("INSERT INTO llm_global_setting VALUES (1,now(),'old','old',now())");
    float[] oldVector = new float[1024];
    oldVector[0] = 1;
    float[] newVector = new float[1024];
    newVector[1] = 1;
    String insert = "INSERT INTO vector_store(content,metadata,embedding) VALUES (?,?::json,?::vector)";
    jdbc.update(insert, "first", "{\"kb_id\":\"1\"}", Arrays.toString(oldVector));
    Flyway.configure().dataSource(source).target("20261130.1").load().migrate();
    String invalidCopy = """
        INSERT INTO embedding_index_copy(profile,chunk_id,embedding)
        SELECT embedding_profile(p), v.id, array_fill(0::real, array[1024])::vector
        FROM vector_store v CROSS JOIN llm_provider_config p WHERE p.id='new'
        """;
    jdbc.update(invalidCopy);
    Flyway.configure().dataSource(source).load().migrate();
    assertThat(jdbc.queryForObject("SELECT count(*) FROM embedding_index_copy", Integer.class)).isZero();
    assertThatThrownBy(() -> jdbc.update(invalidCopy)).isInstanceOf(DataAccessException.class)
        .hasMessageContaining("embedding_index_copy_nonzero");

    String metadata = jdbc.queryForObject("SELECT metadata::text FROM vector_store", String.class);
    var registry = mock(LlmProviderRegistry.class);
    var model = mock(EmbeddingModel.class);
    when(registry.getEmbeddingModel("new")).thenReturn(model);
    float[] nonFinite = newVector.clone();
    nonFinite[12] = Float.NaN;
    when(model.embed(anyList())).thenReturn(List.of(new float[1024]), List.of(nonFinite),
        List.of(new float[128]), List.of(newVector));
    var template = new TransactionTemplate(new DataSourceTransactionManager(source));
    var transactions = new TransactionalExecutor() {
      @Override public void run(Runnable action) {
        template.executeWithoutResult(status -> action.run());
      }
    };
    var indexes = new EmbeddingIndexRepository(jdbc);
    var worker = new EmbeddingIndexRebuildService(indexes, registry, transactions);
    String selected = "SELECT default_embedding_provider_id FROM llm_global_setting";
    String request = "UPDATE llm_global_setting SET pending_embedding_provider=?, embedding_rebuild_failed=false";
    for (int attempt = 0; attempt < 3; attempt++) {
      jdbc.update(request, "new");
      worker.rebuildBatch();
      assertThat(jdbc.queryForObject("SELECT embedding_rebuild_failed FROM llm_global_setting", Boolean.class)).isTrue();
      assertThat(jdbc.queryForObject(selected, String.class)).isEqualTo("old");
      assertThat(jdbc.queryForObject("SELECT count(*) FROM embedding_index_copy", Integer.class)).isZero();
    }
    jdbc.update(request, "new");

    var expired = indexes.claim(UUID.randomUUID());
    assertThat(indexes.claim(UUID.randomUUID())).isNull();
    jdbc.update("UPDATE llm_global_setting SET embedding_lease_until=now()-interval '1 second'");
    worker.rebuildBatch();
    assertThat(indexes.lockLease(expired)).isFalse();
    // Exercise the same provider delegate and PgVectorStore insertion as a document upload.
    var oldModel = mock(EmbeddingModel.class);
    when(oldModel.embed(anyList(), any(), any())).thenReturn(List.of(oldVector));
    when(registry.getDefaultEmbeddingTarget()).thenReturn(new LlmProviderRegistry.EmbeddingTarget(
        Map.of("provider", "old", "model", "old", "dimensions", 1024, "endpoint", "https://example.invalid"), oldModel));
    var store = PgVectorStore.builder(jdbc, new LlmEmbeddingConfig().embeddingModel(registry))
        .dimensions(1024).initializeSchema(false).build();
    store.add(List.of(new Document("second", Map.of("kb_id", "1"))));
    worker.rebuildBatch();
    assertThat(jdbc.queryForObject(selected, String.class)).isEqualTo("old");
    worker.rebuildBatch();
    assertThat(jdbc.queryForObject(selected, String.class)).isEqualTo("new");
    assertThat(jdbc.queryForList("SELECT (embedding::real[])[2] FROM vector_store", Float.class))
        .containsExactly(1f, 1f);
    assertThatThrownBy(() -> jdbc.update(insert, "stale", metadata, Arrays.toString(oldVector)))
        .isInstanceOf(DataAccessException.class).hasMessageContaining("profile changed");

    jdbc.update(request, "old");
    worker.rebuildBatch();
    assertThat(jdbc.queryForObject(selected, String.class)).isEqualTo("old");
    assertThat(jdbc.queryForList("SELECT (embedding::real[])[1] FROM vector_store", Float.class))
        .containsExactly(1f, 1f);
    assertThat(jdbc.queryForObject("SELECT embedding_epoch FROM llm_global_setting", Long.class)).isEqualTo(2);
    verify(registry, never()).getEmbeddingModel("old");
  }
}
