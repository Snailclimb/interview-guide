package interview.guide.rag;

import interview.guide.modules.knowledgebase.service.EmbeddingIndexRebuildService;
import java.sql.DriverManager;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
class RagEvalProviderSetupTest {
  @Container
  static final GenericContainer<?> POSTGRES = new GenericContainer<>("pgvector/pgvector:pg16")
      .withEnv("POSTGRES_PASSWORD", "test-only").withExposedPorts(5432)
      .waitingFor(Wait.forLogMessage(".*database system is ready to accept connections.*", 2));

  @Test
  @DisplayName("评测快照只复制已生效的模型，丢弃任务、租约和失败状态")
  void copiesActiveModelsOnly() throws Exception {
    String url = "jdbc:postgresql://" + POSTGRES.getHost() + ":" + POSTGRES.getMappedPort(5432) + "/postgres";
    Flyway.configure().dataSource(url, "postgres", "test-only").load().migrate();
    try (var source = DriverManager.getConnection(url, "postgres", "test-only");
        var target = DriverManager.getConnection(url, "postgres", "test-only")) {
      var src = new JdbcTemplate(new SingleConnectionDataSource(source, true));
      var dst = new JdbcTemplate(new SingleConnectionDataSource(target, true));
      src.execute("CREATE SCHEMA evaluation");
      for (String table : new String[]{"llm_global_setting", "llm_provider_config"}) {
        src.execute("CREATE TABLE evaluation." + table + " (LIKE " + table + " INCLUDING ALL)");
      }
      target.setSchema("evaluation");
      src.update("""
          INSERT INTO llm_provider_config
            (id, base_url, api_key_ciphertext, api_key_nonce, model, enabled, builtin, supports_embedding, created_at, updated_at)
          SELECT id, 'https://example.invalid', 'test', 'test', 'model-''v1', true, false, true, now(), now()
          FROM (VALUES ('chat'), ('vector'), ('pending')) p(id)
          """);
      src.update("""
          INSERT INTO llm_global_setting (id, created_at, updated_at, default_chat_provider_id,
            default_embedding_provider_id, pending_embedding_provider, embedding_epoch, embedding_lease,
            embedding_lease_until, embedding_rebuild_failed)
          VALUES (1, now(), now(), 'chat', 'vector', 'pending', 17, gen_random_uuid(), now(), true)
          """);

      RagEvalProviderSetup.copyActive(source, target);
      try (var writer = DriverManager.getConnection(url, "postgres", "test-only");
          var update = writer.createStatement()) {
        update.executeUpdate("UPDATE llm_provider_config SET model='model-v2' WHERE id='chat'");
        update.executeUpdate("UPDATE llm_global_setting SET default_embedding_provider_id='pending'");
      }
      assertThat(dst.queryForList("SELECT id FROM llm_provider_config ORDER BY id", String.class))
          .containsExactly("chat", "vector");
      assertThat(dst.queryForObject("SELECT model FROM llm_provider_config WHERE id='chat'", String.class))
          .isEqualTo("model-'v1");
      assertThat(dst.queryForObject("""
          SELECT default_chat_provider_id='chat' AND default_embedding_provider_id='vector'
            AND pending_embedding_provider IS NULL AND embedding_lease IS NULL AND embedding_lease_until IS NULL
            AND NOT embedding_rebuild_failed AND embedding_epoch=0 FROM llm_global_setting
          """, Boolean.class)).isTrue();
    }
  }

  @Test
  @DisplayName("评测环境不注册向量重建调度任务")
  void excludesIndexWorker() {
    try (var context = new AnnotationConfigApplicationContext()) {
      context.getEnvironment().setActiveProfiles("rag-eval");
      context.register(EmbeddingIndexRebuildService.class);
      context.refresh();
      assertThat(context.getBeansOfType(EmbeddingIndexRebuildService.class)).isEmpty();
    }
  }
}
