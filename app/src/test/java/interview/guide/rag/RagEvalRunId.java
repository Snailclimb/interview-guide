package interview.guide.rag;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 评测 runId 与 fixture 文件摘要的边界校验。
 *
 * <p>runId 会直接成为报告文件名，必须在写文件前拒绝路径分隔符、路径穿越和超长值；
 * fixture 的临时 file_hash 使用完整 SHA-256（64 位十六进制），不截断冒充完整摘要。
 */
public final class RagEvalRunId {

  public static final int MAX_TAG_LENGTH = 40;
  public static final int MAX_RUN_ID_LENGTH = 80;
  public static final int SHA256_HEX_LENGTH = 64;

  private static final Pattern SAFE_COMPONENT =
      Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{N}._-]*");

  private RagEvalRunId() {
  }

  /** 由环境变量 tag 生成安全 runId；长 tag、路径分隔符和穿越值直接失败。 */
  public static String forTag(String tag) {
    String safeTag = validateTag(tag);
    return validateRunId("rag-eval-" + safeTag + "-" + System.currentTimeMillis());
  }

  public static String validateTag(String tag) {
    if (tag == null || tag.isBlank()) {
      throw new IllegalArgumentException("RAG_EVAL_RUN_TAG 不能为空");
    }
    if (!tag.equals(tag.strip())) {
      throw new IllegalArgumentException("RAG_EVAL_RUN_TAG 不能包含首尾空白");
    }
    if (tag.length() > MAX_TAG_LENGTH) {
      throw new IllegalArgumentException(
          "RAG_EVAL_RUN_TAG 最长 " + MAX_TAG_LENGTH + " 个字符: " + tag.length());
    }
    validateComponent(tag, "RAG_EVAL_RUN_TAG");
    return tag;
  }

  public static String validateRunId(String runId) {
    if (runId == null || runId.isBlank()) {
      throw new IllegalArgumentException("runId 不能为空");
    }
    if (runId.length() > MAX_RUN_ID_LENGTH) {
      throw new IllegalArgumentException(
          "runId 最长 " + MAX_RUN_ID_LENGTH + " 个字符: " + runId.length());
    }
    validateComponent(runId, "runId");
    return runId;
  }

  private static void validateComponent(String value, String field) {
    if (value.contains("/") || value.contains("\\") || value.contains("..")) {
      throw new IllegalArgumentException(field + " 不能包含路径分隔符或路径穿越: " + value);
    }
    if (!SAFE_COMPONENT.matcher(value).matches()) {
      throw new IllegalArgumentException(
          field + " 只能包含字母、数字、点、下划线和连字符: " + value);
    }
  }

  /** 人工复核导入的输出 ID 与源报告解耦，源 runId 仅作为 sourceRunId 元数据保留。 */
  public static String reviewedRunId() {
    return "rag-eval-reviewed-" + UUID.randomUUID();
  }

  /**
   * 临时 fixture file_hash：完整 SHA-256，输入包含固定域、fixture 名、runId 和正文。
   * 长度固定 64，可写入业务表 varchar(64)，不依赖截断的展示用摘要。
   */
  public static String fixtureFileHash(String fixture, String content, String runId) {
    if (fixture == null || fixture.isBlank() || content == null || runId == null) {
      throw new IllegalArgumentException("fixture、内容和 runId 均不能为空");
    }
    MessageDigest digest = sha256();
    updateField(digest, "rag-eval-fixture-file-hash-v1");
    updateField(digest, fixture);
    updateField(digest, runId);
    updateField(digest, content);
    return HexFormat.of().formatHex(digest.digest());
  }

  public static String fullSha256(String value) {
    MessageDigest digest = sha256();
    digest.update(value.getBytes(StandardCharsets.UTF_8));
    return HexFormat.of().formatHex(digest.digest());
  }

  private static void updateField(MessageDigest digest, String value) {
    byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
    digest.update(Integer.toString(bytes.length).getBytes(StandardCharsets.UTF_8));
    digest.update((byte) ':');
    digest.update(bytes);
    digest.update((byte) '\n');
  }

  private static MessageDigest sha256() {
    try {
      return MessageDigest.getInstance("SHA-256");
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("当前 JVM 不支持 SHA-256", e);
    }
  }
}
