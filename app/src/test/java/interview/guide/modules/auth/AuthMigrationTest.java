package interview.guide.modules.auth;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthMigrationTest {
  @Test
  @DisplayName("从上游 20261212 升级后旧简历归属管理员，文件哈希只在同一账号内唯一")
  void upgradesExistingDatabase(@TempDir Path migrations) throws IOException {
    try (var db = new SingleConnectionDataSource(
        "jdbc:h2:mem:upgrade-" + UUID.randomUUID() + ";MODE=PostgreSQL", "sa", "", true)) {
      var jdbc = new JdbcTemplate(db);
      jdbc.execute("CREATE TABLE knowledge_bases (id BIGINT PRIMARY KEY)");
      jdbc.execute("""
          CREATE TABLE resumes (
            id BIGINT PRIMARY KEY, file_hash VARCHAR(64) NOT NULL,
            CONSTRAINT idx_resume_hash UNIQUE (file_hash)
          )
          """);
      jdbc.update("INSERT INTO resumes VALUES (1, 'same-file')");

      // 先只提供上游脚本，确保第二次 migrate 面对的是已升级的存量库。
      copyMigration(migrations, "V20261203__question_generation_attempt.sql");
      copyMigration(migrations, "V20261212__question_generation_retry_count.sql");
      var config = Flyway.configure().dataSource(db)
          .locations("filesystem:" + migrations)
          .baselineOnMigrate(true).baselineVersion("20261130.2");
      assertThat(config.load().migrate().targetSchemaVersion).isEqualTo("20261212");

      copyMigration(migrations, "V20261213__create_app_users.sql");
      copyMigration(migrations, "V20261214__isolate_resumes.sql");
      assertThat(config.load().migrate().migrationsExecuted).isEqualTo(2);
      assertThat(jdbc.queryForObject("SELECT user_id FROM resumes WHERE id = 1", Long.class))
          .isEqualTo(1L);
      jdbc.update("INSERT INTO app_users (username, role) VALUES ('alice', 'USER')");
      String insert = "INSERT INTO resumes (id, file_hash, user_id) VALUES (?, 'same-file', 2)";
      jdbc.update(insert, 2);
      assertThatThrownBy(() -> jdbc.update(insert, 3)).isInstanceOf(DuplicateKeyException.class);
    }
  }

  private static void copyMigration(Path directory, String filename) throws IOException {
    try (var sql = new ClassPathResource("db/migration/" + filename).getInputStream()) {
      Files.copy(sql, directory.resolve(filename));
    }
  }
}
