package interview.guide.rag;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.ObjectMapper;

/** v2 的分类是待人工确认的预期；未确认或 PARTIAL 不能混入二元拒答矩阵。 */
public final class RagEvalDataset {
  public static final String RUBRIC = "answerability-keypoints-v2";
  private static final ObjectMapper MAPPER = new ObjectMapper();

  private RagEvalDataset() {
  }

  static String sha256(String text) {
    try {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
          .digest(text.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("JDK 不支持 SHA-256", e);
    }
  }

  public static String resourceName(String version) {
    if (!Set.of("v1", "v2").contains(version)) {
      throw new IllegalArgumentException("RAG_EVAL_DATASET 仅支持 v1/v2");
    }
    return "rag-eval/dataset-" + version + ".jsonl";
  }

  public static String read(String location) throws IOException {
    if (location.startsWith("rag-eval/")) {
      try (var input = new ClassPathResource(location).getInputStream()) {
        return new String(input.readAllBytes(), StandardCharsets.UTF_8);
      }
    }
    return Files.readString(Path.of(location), StandardCharsets.UTF_8);
  }

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> load(String location) throws IOException {
    List<Map<String, Object>> rows = new ArrayList<>();
    Set<String> ids = new HashSet<>();
    for (String line : read(location).lines().filter(l -> !l.isBlank()).toList()) {
      Map<String, Object> row = MAPPER.readValue(line, Map.class);
      String id = text(row, "id");
      if (!ids.add(id)) {
        throw new IllegalArgumentException("重复样本: " + id);
      }
      if (!Set.of("java-guide.md", "project-guide.md").contains(String.valueOf(row.get("fixture")))) {
        throw new IllegalArgumentException("不支持的 fixture: " + id);
      }
      if (row.containsKey("datasetSchema") && !"rag-dataset-v2".equals(row.get("datasetSchema"))) {
        throw new IllegalArgumentException("未知 datasetSchema");
      }
      if ("rag-dataset-v2".equals(row.get("datasetSchema")) != row.containsKey("assessment")) {
        throw new IllegalArgumentException("v2 schema 与 assessment 必须同时存在");
      }
      if (row.containsKey("assessment")) {
        validateAssessment(row.get("assessment"));
        String fixture = read("rag-eval/fixtures/" + row.get("fixture"));
        if (!sha256(fixture).equals(row.get("fixtureSha256"))) {
          throw new IllegalArgumentException("v2 fixture 内容哈希不匹配，必须另建数据版本");
        }
        validateSource(row, fixture);
      }
      rows.add(row);
    }
    if (rows.isEmpty()) {
      throw new IllegalArgumentException("数据集为空");
    }
    boolean v2 = rows.getFirst().containsKey("assessment");
    if (location.contains("dataset-v2") && !v2) {
      throw new IllegalArgumentException("v2 文件不能缺少人工复核状态");
    }
    if (rows.stream().anyMatch(r -> r.containsKey("assessment") != v2)) {
      throw new IllegalArgumentException("不能混用 v1/v2 样本");
    }
    return rows;
  }

  public static void validateAssessment(Object raw) {
    if (!(raw instanceof Map<?, ?> a) || !RUBRIC.equals(a.get("rubricVersion"))
        || !List.of("FULL", "PARTIAL", "NONE").contains(String.valueOf(a.get("answerability")))) {
      throw new IllegalArgumentException("v2 必须提供合法的 answerability 与 rubricVersion");
    }
    Object status = a.get("status");
    if (!List.of("PENDING", "UNSURE", "REVIEWED").contains(String.valueOf(status))) {
      throw new IllegalArgumentException("v2 标注状态无效");
    }
    text(a, "rationale");
    if (!"PENDING".equals(status)) {
      humanProvenance(a);
    } else if (a.get("reviewer") != null || a.get("reviewedAt") != null) {
      throw new IllegalArgumentException("PENDING 不能携带已复核人/时间");
    }
    if (!(a.get("keyPoints") instanceof List<?> points)) {
      throw new IllegalArgumentException("缺少 keyPoints");
    }
    Set<String> ids = new HashSet<>();
    for (Object point : points) {
      if (!(point instanceof Map<?, ?> p) || !ids.add(text(p, "id"))) {
        throw new IllegalArgumentException("要点必须是唯一 ID 的对象");
      }
      text(p, "text");
      text(p, "sourceQuote");
    }
    if (("NONE".equals(a.get("answerability"))) != points.isEmpty()) {
      throw new IllegalArgumentException("NONE 不含可答要点，FULL/PARTIAL 必须提供要点");
    }
  }

  /** 导入和直接选用数据文件共用，不能绕过资料引用校验。 */
  static void validateSource(Map<String, Object> row, String fixture) {
    validateAssessment(row.get("assessment"));
    Map<?, ?> assessment = (Map<?, ?>) row.get("assessment");
    String normalized = RagEvalSample.normalize(fixture);
    for (Object raw : (List<?>) assessment.get("keyPoints")) {
      Map<?, ?> point = (Map<?, ?>) raw;
      if (!normalized.contains(RagEvalSample.normalize(text(point, "sourceQuote")))) {
        throw new IllegalArgumentException("要点引用不在 fixture 中");
      }
    }
    if (!(row.get("expectedEvidence") instanceof List<?> evidence)) {
      throw new IllegalArgumentException("缺少 expectedEvidence");
    }
    if ("NONE".equals(assessment.get("answerability")) != evidence.isEmpty()) {
      throw new IllegalArgumentException("NONE 不应有证据，FULL/PARTIAL 必须有证据");
    }
    Set<String> ids = new HashSet<>();
    for (Object raw : evidence) {
      if (!(raw instanceof Map<?, ?> e) || !ids.add(text(e, "id"))
          || !normalized.contains(RagEvalSample.normalize(text(e, "text")))) {
        throw new IllegalArgumentException("证据 ID 重复或引用不在 fixture 中");
      }
    }
  }

  static void humanProvenance(Map<?, ?> values) {
    if (!"HUMAN".equals(values.get("reviewerType"))) {
      throw new IllegalArgumentException("正式复核必须由 HUMAN 提交，不能使用模型草稿");
    }
    text(values, "reviewer");
    try {
      Instant.parse(text(values, "reviewedAt"));
    } catch (RuntimeException e) {
      throw new IllegalArgumentException("reviewedAt 必须是含时区的 ISO-8601 时间", e);
    }
  }

  static String text(Map<?, ?> values, String key) {
    if (!(values.get(key) instanceof String value) || value.isBlank()) {
      throw new IllegalArgumentException("缺少非空字段: " + key);
    }
    return value;
  }

  public static boolean confirmed(Map<String, Object> sample) {
    if (!sample.containsKey("assessment")) {
      return true; // v1 口径保持原样。
    }
    try {
      validateAssessment(sample.get("assessment"));
      return "REVIEWED".equals(((Map<?, ?>) sample.get("assessment")).get("status"));
    } catch (IllegalArgumentException e) {
      return false;
    }
  }

  public static boolean binaryEligible(Map<String, Object> sample) {
    return confirmed(sample) && !"PARTIAL".equals(answerability(sample));
  }

  public static String answerability(Map<String, Object> sample) {
    if (sample.get("assessment") instanceof Map<?, ?> a) {
      return String.valueOf(a.get("answerability"));
    }
    return Boolean.TRUE.equals(sample.get("shouldReject")) ? "NONE" : "FULL";
  }

  public static boolean expectedReject(Map<String, Object> sample) {
    return "NONE".equals(answerability(sample));
  }

  public static Map<String, Object> groups(List<Map<String, Object>> samples) {
    Map<String, Object> result = new LinkedHashMap<>();
    for (String group : List.of("FULL", "PARTIAL", "NONE")) {
      List<Map<String, Object>> rows = samples.stream().filter(s -> group.equals(answerability(s))).toList();
      result.put(group, Map.of("proposedSamples", rows.size(),
          "confirmedSamples", rows.stream().filter(RagEvalDataset::confirmed).count(),
          "metrics", RagEvalMetrics.metricsOf(rows)));
    }
    return result;
  }
}
