package interview.guide.rag;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** 显式启用的真实 PostgreSQL 隔离探针；只重建固定评测库，不调用模型。 */
public final class RagIsolationLiveProbe {
  private RagIsolationLiveProbe() {
  }

  public static void main(String[] args) throws Exception {
    if (args.length != 1 || !"true".equals(System.getenv("RUN_RAG_EVAL_ISOLATION"))) {
      throw new IllegalArgumentException("需 RUN_RAG_EVAL_ISOLATION=true，参数为报告目录");
    }
    var target = RagEvalIsolation.target(System.getenv());
    String user = System.getenv("POSTGRES_USER");
    String password = System.getenv("POSTGRES_PASSWORD");
    Map<String, Object> report = new LinkedHashMap<>();
    report.put("target", target.snapshot());
    report.put("modelCalls", 0);
    try (Connection observer = DriverManager.getConnection(target.databaseUrl("postgres"), user, password)) {
      require(exists(observer, target.sourceDatabase()), "源库不存在");
      try (var owner = RagEvalIsolation.open(target, user, password)) {
        owner.recreate();
        require(exists(observer, RagEvalIsolation.DATABASE), "评测库未创建");
        boolean blocked = false;
        try (var contender = RagEvalIsolation.open(target, user, password)) {
          throw new IllegalStateException("并发连接不应取得同一把锁");
        } catch (SQLException e) {
          if (!e.getMessage().contains("另一个评测")) {
            throw e;
          }
          blocked = true;
        }
        require(blocked && exists(observer, RagEvalIsolation.DATABASE), "竞争者影响了持锁任务");
        report.put("concurrentRecreationBlocked", true);
      }
      require(!exists(observer, RagEvalIsolation.DATABASE), "关闭后评测库未清理");
      try (var next = RagEvalIsolation.open(target, user, password)) {
        next.recreate();
      }
      require(!exists(observer, RagEvalIsolation.DATABASE), "重获锁后的清理失败");
      require(exists(observer, target.sourceDatabase()), "源库被错误删除");
      report.put("lockReacquired", true);
      report.put("evaluationDatabaseCleaned", true);
      report.put("sourceDatabasePreserved", true);
      report.put("status", "PASS");
    } catch (Exception e) {
      report.put("status", "FAIL");
      report.put("errorType", e.getClass().getSimpleName());
      System.out.println(RagEvalComparison.write(Path.of(args[0]), "isolation", report));
      throw e;
    }
    System.out.println(RagEvalComparison.write(Path.of(args[0]), "isolation", report));
  }

  private static boolean exists(Connection connection, String name) throws SQLException {
    try (var query = connection.prepareStatement("SELECT EXISTS (SELECT 1 FROM pg_database WHERE datname=?)")) {
      query.setString(1, name);
      try (var result = query.executeQuery()) {
        result.next();
        return result.getBoolean(1);
      }
    }
  }

  private static void require(boolean condition, String message) {
    if (!condition) {
      throw new IllegalStateException(message);
    }
  }
}
