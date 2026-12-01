package interview.guide.rag;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import tools.jackson.databind.ObjectMapper;

/** 独立人工语义拒答复核；不根据业务状态或拒答关键词自动填分。 */
public final class RagRejectionReview {

  public static final String RUBRIC_VERSION = "semantic-refusal-human-v1";

  private RagRejectionReview() {
  }

  public static Map<String, Object> pending(Map<String, Object> sample) {
    Map<String, Object> review = new LinkedHashMap<>();
    review.put("sampleId", sample.get("id"));
    review.put("answerSha256", answerHash(sample));
    review.put("rubricVersion", RUBRIC_VERSION);
    review.put("status", "PENDING");
    review.put("rejected", null);
    review.put("reason", null);
    review.put("reviewer", null);
    review.put("reviewedAt", null);
    return review;
  }

  public static Map<String, Object> template(Map<String, Object> report) {
    List<Map<String, Object>> reviews = samples(report).stream()
        .filter(RagEvalMetrics::isGenerated)
        .map(s -> s.get("semanticRejectionReview") == null
            ? pending(s) : checkedReview(s, s.get("semanticRejectionReview")))
        .toList();
    return Map.of("runId", report.get("runId"), "rubricVersion", RUBRIC_VERSION,
        "reviews", reviews);
  }

  /** 校验完整性和答案绑定；汇总与导入共用，避免直接编辑 JSON 绕过评分口径。 */
  public static Map<String, Object> checkedReview(Map<String, Object> sample, Object raw) {
    if (!RagEvalMetrics.isGenerated(sample) || !(raw instanceof Map<?, ?> values)) {
      throw new IllegalArgumentException("仅成功完成的生成样本可以复核: " + sample.get("id"));
    }
    if (!requireText(sample, "id").equals(values.get("sampleId"))
        || !answerHash(sample).equals(values.get("answerSha256"))
        || !RUBRIC_VERSION.equals(values.get("rubricVersion"))) {
      throw new IllegalArgumentException("复核样本、答案哈希或规则版本不匹配: " + sample.get("id"));
    }
    Object status = values.get("status");
    if (!Set.of("PENDING", "UNSURE", "REVIEWED").contains(status == null ? "" : status)) {
      throw new IllegalArgumentException("复核状态必须是 PENDING/UNSURE/REVIEWED");
    }
    if ("REVIEWED".equals(status)) {
      if (!(values.get("rejected") instanceof Boolean)) {
        throw new IllegalArgumentException("REVIEWED 必须提供布尔 rejected");
      }
    } else if (values.get("rejected") != null) {
      throw new IllegalArgumentException("PENDING/UNSURE 的 rejected 必须为 null");
    }
    if (!"PENDING".equals(status)) {
      requireText(values, "reason");
      requireText(values, "reviewer");
      String reviewedAt = requireText(values, "reviewedAt");
      try {
        Instant.parse(reviewedAt);
      } catch (DateTimeParseException e) {
        throw new IllegalArgumentException("reviewedAt 必须是含时区的 ISO-8601 时间", e);
      }
    }
    Map<String, Object> review = new LinkedHashMap<>();
    for (String key : List.of("sampleId", "answerSha256", "rubricVersion", "status",
        "rejected", "reason", "reviewer", "reviewedAt")) {
      review.put(key, values.get(key));
    }
    return review;
  }

  /** 原报告不变；任一复核非法时整批拒绝，不写出部分结果。 */
  public static Map<String, Object> apply(Map<String, Object> report, Map<String, Object> file) {
    if (!RagEvalMetrics.EVALUATOR_VERSION.equals(report.get("evaluatorVersion"))) {
      throw new IllegalArgumentException("只支持 rag-eval-v3 报告，不自动升级历史评测口径");
    }
    if (!requireText(report, "runId").equals(file.get("runId"))
        || !RUBRIC_VERSION.equals(file.get("rubricVersion"))) {
      throw new IllegalArgumentException("复核文件 runId 或规则版本不匹配");
    }
    Map<String, Map<String, Object>> byId = new LinkedHashMap<>();
    for (Map<String, Object> sample : samples(report)) {
      String id = requireText(sample, "id");
      if (byId.putIfAbsent(id, new LinkedHashMap<>(sample)) != null) {
        throw new IllegalArgumentException("报告包含重复样本: " + id);
      }
    }
    if (!(file.get("reviews") instanceof List<?> reviews)) {
      throw new IllegalArgumentException("复核文件缺少 reviews 数组");
    }
    Set<String> seen = new HashSet<>();
    for (Object raw : reviews) {
      if (!(raw instanceof Map<?, ?> review)) {
        throw new IllegalArgumentException("复核条目必须是对象");
      }
      String id = requireText(review, "sampleId");
      Map<String, Object> sample = byId.get(id);
      if (sample == null || !seen.add(id)) {
        throw new IllegalArgumentException("未知或重复的复核样本: " + id);
      }
      sample.put("semanticRejectionReview", checkedReview(sample, raw));
    }
    List<Map<String, Object>> updatedSamples = new ArrayList<>(byId.values());
    Map<String, Object> updated = new LinkedHashMap<>(report);
    updated.put("samples", updatedSamples);
    updated.put("businessRejection", RagEvalMetrics.businessRejectionMetrics(updatedSamples));
    updated.put("semanticRejection", RagEvalMetrics.semanticRejectionMetrics(updatedSamples));
    return updated;
  }

  public static List<Map<String, Object>> samples(Map<String, Object> report) {
    if (!(report.get("samples") instanceof List<?> list)) {
      throw new IllegalArgumentException("报告缺少 samples 数组");
    }
    List<Map<String, Object>> samples = new ArrayList<>();
    for (Object raw : list) {
      if (!(raw instanceof Map<?, ?> values)) {
        throw new IllegalArgumentException("样本必须是对象");
      }
      Map<String, Object> sample = new LinkedHashMap<>();
      values.forEach((key, value) -> sample.put((String) key, value));
      samples.add(sample);
    }
    return samples;
  }

  private static String answerHash(Map<String, Object> sample) {
    String answer = requireText(sample, "answer");
    try {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
          .digest(answer.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("当前 JVM 不支持 SHA-256", e);
    }
  }

  private static String requireText(Map<?, ?> values, String key) {
    if (!(values.get(key) instanceof String text) || text.isBlank()) {
      throw new IllegalArgumentException("缺少非空文本字段: " + key);
    }
    return text;
  }

  /** 仅处理本地 JSON，不启动 Spring，不访问数据库或模型。 */
  @SuppressWarnings("unchecked")
  public static void main(String[] args) throws IOException {
    if (args.length != 3) {
      throw new IllegalArgumentException("参数: <report.json> <rejection-review.json> <输出目录>");
    }
    ObjectMapper mapper = new ObjectMapper();
    Map<String, Object> report = mapper.readValue(Path.of(args[0]).toFile(), Map.class);
    Map<String, Object> file = mapper.readValue(Path.of(args[1]).toFile(), Map.class);
    Map<String, Object> updated = apply(report, file);
    // 源 runId 只作为元数据保留；输出文件名永远使用与源报告解耦的安全新 ID。
    String sourceRunId = report.get("runId").toString();
    String runId = RagEvalRunId.reviewedRunId();
    updated.put("sourceRunId", sourceRunId);
    updated.put("runId", runId);
    updated.put("reviewImportedAt", Instant.now().toString());
    RagEvalReportWriter.write(Path.of(args[2]), runId, updated);
    System.out.println("复核报告已另存: " + Path.of(args[2]).resolve(runId + ".md"));
  }
}
