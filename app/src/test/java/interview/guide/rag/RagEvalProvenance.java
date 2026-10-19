package interview.guide.rag;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** 只哈希代码、配置模板和评测资源，绝不读取 .env 或模型凭证。 */
public final class RagEvalProvenance {
  private RagEvalProvenance() {
  }

  static Path root() {
    Path current = Path.of("").toAbsolutePath();
    while (current != null && !Files.exists(current.resolve("settings.gradle"))) {
      current = current.getParent();
    }
    if (current == null) {
      throw new IllegalArgumentException("找不到仓库根目录");
    }
    return current;
  }

  public static Map<String, Object> snapshot() throws IOException {
    Path root = root();
    Map<String, String> hashes = new LinkedHashMap<>();
    for (String dir : List.of("app/src/main", "app/src/test", "gradle")) {
      try (var paths = Files.walk(root.resolve(dir))) {
        for (Path file : paths.filter(Files::isRegularFile).sorted().toList()) {
          hashes.put(root.relativize(file).toString(), fileHash(file));
        }
      }
    }
    for (String file : List.of("app/build.gradle", "build.gradle", "settings.gradle")) {
      hashes.put(file, Files.exists(root.resolve(file)) ? fileHash(root.resolve(file)) : "MISSING");
    }
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("sourceSha256", RagHumanReview.hash(hashes));
    result.put("gitSha", git(root, "rev-parse", "HEAD").trim());
    result.put("gitDirty", !git(root, "status", "--porcelain", "--untracked-files=all").isBlank());
    return result;
  }

  private static String fileHash(Path file) throws IOException {
    try {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("JDK 缺少 SHA-256", e);
    }
  }

  private static String git(Path root, String... args) throws IOException {
    var command = new ArrayList<>(List.of("git"));
    command.addAll(List.of(args));
    Process process = new ProcessBuilder(command).directory(root.toFile()).redirectErrorStream(true).start();
    try {
      if (!process.waitFor(10, TimeUnit.SECONDS)) {
        process.destroyForcibly();
        throw new IOException("git 快照超时");
      }
      String result = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
      if (process.exitValue() != 0) {
        throw new IOException("git 快照失败");
      }
      return result;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IOException("git 快照中断", e);
    }
  }
}
