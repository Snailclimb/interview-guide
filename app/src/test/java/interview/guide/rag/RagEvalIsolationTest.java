package interview.guide.rag;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("阶段 F 隔离与持锁清理")
class RagEvalIsolationTest {
  static Map<String, String> environment() {
    return new HashMap<>(Map.of("POSTGRES_HOST", "localhost", "POSTGRES_PORT", "15432",
        "POSTGRES_DB", "interview_guide", "REDIS_HOST", "127.0.0.1", "REDIS_PORT", "16379", "REDIS_DATABASE", "1"));
  }

  @Test
  @DisplayName("明确的本机独立端口可用，快照不携带密码")
  void explicitTarget() {
    var env = environment();
    env.put("POSTGRES_PASSWORD", "synthetic-secret");
    var target = RagEvalIsolation.target(env);
    assertThat(target.databaseUrl(RagEvalIsolation.DATABASE)).isEqualTo("jdbc:postgresql://127.0.0.1:15432/interview_guide_rag_eval");
    assertThat(target.snapshot().toString()).doesNotContain("synthetic-secret");
  }

  @ParameterizedTest
  @CsvSource({"REDIS_DATABASE,0", "REDIS_DATABASE,00", "REDIS_DATABASE,-1", "REDIS_DATABASE,16",
      "REDIS_DATABASE,1.0", "POSTGRES_PORT,5432", "REDIS_PORT,6379", "POSTGRES_HOST,remote.example.com",
      "POSTGRES_DB,interview_guide_rag_eval", "POSTGRES_DB,postgres", "POSTGRES_DB,db?sslmode=disable", "POSTGRES_PORT,9999999999999999"})
  @DisplayName("拒绝默认端口、共享库、非规范 Redis 编号和 JDBC 参数注入")
  void invalidTarget(String key, String value) {
    var env = environment();
    env.put(key, value);
    assertThatThrownBy(() -> RagEvalIsolation.target(env)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("未显式提供隔离端口不能启动")
  void noDefaults() {
    assertThatThrownBy(() -> RagEvalIsolation.target(Map.of())).isInstanceOf(IllegalArgumentException.class);
  }

  private Connection connection(boolean locked) throws SQLException {
    Connection connection = mock(Connection.class);
    PreparedStatement lock = mock(PreparedStatement.class);
    ResultSet rows = mock(ResultSet.class);
    when(connection.prepareStatement("SELECT pg_try_advisory_lock(?)")).thenReturn(lock);
    when(lock.executeQuery()).thenReturn(rows);
    when(rows.next()).thenReturn(true);
    when(rows.getBoolean(1)).thenReturn(locked);
    when(connection.createStatement()).thenReturn(mock(Statement.class));
    return connection;
  }

  @Test
  @DisplayName("拿不到锁即关闭连接，不能执行任何 DROP")
  void rejectedConcurrency() throws SQLException {
    var connection = connection(false);
    assertThatThrownBy(() -> RagEvalIsolation.acquire(connection)).hasMessageContaining("另一个评测");
    verify(connection, never()).createStatement();
    verify(connection).close();
  }

  @Test
  @DisplayName("同一连接从拿锁到重建再到清理，源库不在 DDL 中")
  void lifecycle() throws SQLException {
    var connection = connection(true);
    Statement ddl = connection.createStatement();
    var isolated = RagEvalIsolation.acquire(connection);
    isolated.recreate();
    assertThatThrownBy(isolated::recreate).isInstanceOf(IllegalStateException.class);
    isolated.close();
    var ordered = inOrder(ddl, connection);
    ordered.verify(ddl).execute("DROP DATABASE IF EXISTS interview_guide_rag_eval");
    ordered.verify(ddl).execute("CREATE DATABASE interview_guide_rag_eval");
    ordered.verify(ddl).execute("DROP DATABASE IF EXISTS interview_guide_rag_eval WITH (FORCE)");
    ordered.verify(connection).close();
  }

  @Test
  @DisplayName("初始化失败或清理失败也释放连接；不另开无锁连接删除")
  void failureCleanup() throws SQLException {
    var connection = connection(true);
    var isolated = RagEvalIsolation.acquire(connection);
    when(connection.createStatement().execute(anyString())).thenThrow(new SQLException("synthetic failure"));
    assertThatThrownBy(isolated::recreate).isInstanceOf(SQLException.class);
    isolated.close();
    verify(connection).close();
    connection = connection(true);
    isolated = RagEvalIsolation.acquire(connection);
    isolated.recreate();
    when(connection.createStatement().execute("DROP DATABASE IF EXISTS interview_guide_rag_eval WITH (FORCE)"))
        .thenThrow(new SQLException("synthetic cleanup"));
    assertThatThrownBy(isolated::close).isInstanceOf(SQLException.class);
    verify(connection).close();
  }
}
