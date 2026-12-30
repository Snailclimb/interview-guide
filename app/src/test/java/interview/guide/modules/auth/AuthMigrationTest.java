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

      copyMigration(migrations, "V20261223__create_app_users.sql");
      copyMigration(migrations, "V20261224__isolate_resumes.sql");
      assertThat(config.load().migrate().migrationsExecuted).isEqualTo(2);
      assertThat(jdbc.queryForObject("SELECT user_id FROM resumes WHERE id = 1", Long.class))
          .isEqualTo(1L);
      jdbc.update("INSERT INTO app_users (username, role) VALUES ('alice', 'USER')");
      String insert = "INSERT INTO resumes (id, file_hash, user_id) VALUES (?, 'same-file', 2)";
      jdbc.update(insert, 2);
      assertThatThrownBy(() -> jdbc.update(insert, 3)).isInstanceOf(DuplicateKeyException.class);
    }
  }

  @Test
  @DisplayName("升级后面试跟随简历归属，旧日程和无简历面试归管理员，幂等键按账号唯一")
  void migratesInterviewOwnership(@TempDir Path migrations) throws IOException {
    try (var db = new SingleConnectionDataSource(
        "jdbc:h2:mem:interviews-" + UUID.randomUUID() + ";MODE=PostgreSQL", "sa", "", true)) {
      var jdbc = new JdbcTemplate(db);
      jdbc.execute("CREATE TABLE app_users (id BIGINT PRIMARY KEY)");
      jdbc.execute("INSERT INTO app_users VALUES (1), (2)");
      jdbc.execute("CREATE TABLE resumes (id BIGINT PRIMARY KEY, user_id BIGINT)");
      jdbc.execute("INSERT INTO resumes VALUES (8, 2)");
      jdbc.execute("CREATE TABLE interview_schedule (interview_time TIMESTAMP)");
      jdbc.execute("INSERT INTO interview_schedule VALUES (CURRENT_TIMESTAMP)");
      jdbc.execute("""
          CREATE TABLE interview_sessions (
            resume_id BIGINT, request_id VARCHAR(64), created_at TIMESTAMP)
          """);
      jdbc.execute("CREATE UNIQUE INDEX uk_interview_sessions_request_id ON interview_sessions (request_id)");
      jdbc.execute("INSERT INTO interview_sessions (resume_id, request_id) VALUES (8, 'r'), (NULL, 's')");
      jdbc.execute("""
          CREATE TABLE voice_interview_sessions (
            resume_id BIGINT, user_id VARCHAR(255), updated_at TIMESTAMP)
          """);
      jdbc.execute("INSERT INTO voice_interview_sessions (resume_id, user_id) VALUES (8, 'old'), (NULL, '2')");
      copyMigration(migrations, "V20261226__isolate_interviews.sql");
      Flyway.configure().dataSource(db).locations("filesystem:" + migrations)
          .baselineOnMigrate(true).baselineVersion("20261225").load().migrate();

      assertThat(jdbc.queryForObject("SELECT user_id FROM interview_schedule", Long.class)).isEqualTo(1L);
      assertThat(jdbc.queryForList("SELECT user_id FROM interview_sessions ORDER BY request_id", Long.class))
          .containsExactly(2L, 1L);
      assertThat(jdbc.queryForList(
          "SELECT user_id FROM voice_interview_sessions ORDER BY resume_id NULLS LAST", Long.class))
          .containsExactly(2L, 1L);
      String insert = "INSERT INTO interview_sessions (request_id, user_id) VALUES ('r', 1)";
      jdbc.update(insert);
      assertThatThrownBy(() -> jdbc.update(insert)).isInstanceOf(DuplicateKeyException.class);
    }
  }

  private static void copyMigration(Path directory, String filename) throws IOException {
    try (var sql = new ClassPathResource("db/migration/" + filename).getInputStream()) {
      Files.copy(sql, directory.resolve(filename));
    }
  }
}
