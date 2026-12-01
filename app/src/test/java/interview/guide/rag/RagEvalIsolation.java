package interview.guide.rag;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;

/** 仅供真实评测：在任何 DROP 之前取得同一 PostgreSQL 实例上的会话锁。 */
public final class RagEvalIsolation implements AutoCloseable {
  public static final String DATABASE = "interview_guide_rag_eval";
  private static final long LOCK_KEY = 0x5241474556414cL;
  private final Connection admin;
  private boolean created;

  private RagEvalIsolation(Connection admin) {
    this.admin = admin;
  }

  public record Target(String host, int port, String sourceDatabase, String redisHost,
      int redisPort, int redisDatabase) {
    String databaseUrl(String database) {
      return "jdbc:postgresql://" + host + ":" + port + "/" + database;
    }

    public Map<String, Object> snapshot() {
      return Map.of("postgresHost", host, "postgresPort", port, "sourceDatabase", sourceDatabase,
          "evaluationDatabase", DATABASE, "redisHost", redisHost, "redisPort", redisPort,
          "redisDatabase", redisDatabase);
    }
  }

  public static Target target(Map<String, String> env) {
    String host = local(env.getOrDefault("POSTGRES_HOST", "127.0.0.1"));
    String redisHost = local(env.getOrDefault("REDIS_HOST", "127.0.0.1"));
    int port = number(env, "POSTGRES_PORT", 1, 65535);
    int redisPort = number(env, "REDIS_PORT", 1, 65535);
    int redisDatabase = number(env, "REDIS_DATABASE", 1, 15);
    if (port == 5432 || redisPort == 6379) {
      throw new IllegalArgumentException("真实评测必须使用独立端口，禁止默认 5432/6379");
    }
    String source = env.getOrDefault("POSTGRES_DB", "interview_guide");
    if (!source.matches("[a-z][a-z0-9_]{0,62}")
        || Set.of(DATABASE, "postgres", "template0", "template1").contains(source)) {
      throw new IllegalArgumentException("源库必须与评测库、管理库分离，且名称合法");
    }
    return new Target(host, port, source, redisHost, redisPort, redisDatabase);
  }

  private static String local(String value) {
    if (!Set.of("localhost", "127.0.0.1").contains(value)) {
      throw new IllegalArgumentException("评测工具仅允许明确的本机隔离实例");
    }
    return "127.0.0.1";
  }

  private static int number(Map<String, String> env, String key, int min, int max) {
    String raw = env.get(key);
    if (raw == null || !raw.matches("[1-9][0-9]*")) {
      throw new IllegalArgumentException(key + " 必须显式提供规范正整数");
    }
    try {
      int value = Integer.parseInt(raw);
      if (value < min || value > max) {
        throw new IllegalArgumentException(key + " 超出范围");
      }
      return value;
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException(key + " 超出整数范围", e);
    }
  }

  public static RagEvalIsolation open(Target target, String user, String password) throws SQLException {
    Connection connection = DriverManager.getConnection(target.databaseUrl("postgres") + "?connectTimeout=5", user, password);
    return acquire(connection);
  }

  static RagEvalIsolation acquire(Connection connection) throws SQLException {
    try {
      try (var statement = connection.prepareStatement("SELECT pg_try_advisory_lock(?)")) {
        statement.setLong(1, LOCK_KEY);
        try (var result = statement.executeQuery()) {
          if (!result.next() || !result.getBoolean(1)) {
            throw new SQLException("另一个评测正在使用该实例；未执行任何 DROP");
          }
        }
      }
      return new RagEvalIsolation(connection);
    } catch (SQLException | RuntimeException e) {
      connection.close();
      throw e;
    }
  }

  public void recreate() throws SQLException {
    if (created || admin.isClosed()) {
      throw new IllegalStateException("评测库会话不可重复初始化或已失去锁");
    }
    try (var statement = admin.createStatement()) {
      statement.execute("DROP DATABASE IF EXISTS " + DATABASE);
      statement.execute("CREATE DATABASE " + DATABASE);
      created = true;
    }
  }

  @Override
  public void close() throws SQLException {
    // 同一持锁连接清理；连接失效时绝不另开无锁连接删除其他任务的库。
    try {
      if (created && !admin.isClosed()) {
        try (var statement = admin.createStatement()) {
          statement.execute("DROP DATABASE IF EXISTS " + DATABASE + " WITH (FORCE)");
        }
      }
    } finally {
      created = false;
      admin.close();
    }
  }
}
