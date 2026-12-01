package interview.guide.rag;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;

/** Copies the effective model configuration between dedicated harness connections. */
final class RagEvalProviderSetup {
  private static final String SETTINGS = "id, created_at, default_chat_provider_id, default_embedding_provider_id, updated_at";
  private static final String PROVIDERS = "id, base_url, api_key_ciphertext, api_key_nonce, model, temperature, "
      + "embedding_model, embedding_dimensions, supports_embedding, enabled, builtin, created_at, updated_at";

  private RagEvalProviderSetup() {}

  static void copyActive(Connection source, Connection target) throws SQLException {
    source.setReadOnly(true);
    source.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
    source.setAutoCommit(false);
    target.setAutoCommit(false);
    try (var statement = target.createStatement()) {
      statement.executeUpdate("DELETE FROM llm_global_setting");
      statement.executeUpdate("DELETE FROM llm_provider_config");
      copyRows(source, target, "llm_provider_config", PROVIDERS, """
          WHERE id IN (SELECT default_chat_provider_id FROM llm_global_setting WHERE id=1
            UNION SELECT default_embedding_provider_id FROM llm_global_setting WHERE id=1)
          """);
      if (copyRows(source, target, "llm_global_setting", SETTINGS, """
          WHERE id=1 AND default_chat_provider_id IN (SELECT id FROM llm_provider_config)
            AND default_embedding_provider_id IN (SELECT id FROM llm_provider_config)
          """) != 1) {
        throw new SQLException("源数据库缺少默认模型设置或对应的 Provider");
      }
      target.commit();
    } catch (SQLException ex) {
      target.rollback();
      throw ex;
    }
  }

  private static int copyRows(Connection source, Connection target, String table, String columns,
                              String filter) throws SQLException {
    int count = columns.split(",").length;
    String placeholders = String.join(", ", Collections.nCopies(count, "?"));
    try (var query = source.createStatement();
        var rows = query.executeQuery("SELECT " + columns + " FROM " + table + " " + filter);
        var insert = target.prepareStatement("INSERT INTO " + table + " (" + columns + ") VALUES (" + placeholders + ")")) {
      int copied = 0;
      while (rows.next()) {
        for (int i = 1; i <= count; i++) {
          insert.setObject(i, rows.getObject(i));
        }
        copied += insert.executeUpdate();
      }
      return copied;
    }
  }
}
