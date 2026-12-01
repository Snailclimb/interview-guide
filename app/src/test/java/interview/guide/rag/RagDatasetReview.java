package interview.guide.rag;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import tools.jackson.databind.ObjectMapper;

/** 数据 v2 的独立人工确认入口；新的标签和证据始终另存，不回填 v1 或旧运行。 */
public final class RagDatasetReview {
  private static final ObjectMapper MAPPER = new ObjectMapper();

  private RagDatasetReview() {
  }

  public static Map<String, Object> template(List<Map<String, Object>> dataset) {
    List<Map<String, Object>> reviews = dataset.stream().map(row -> {
      RagEvalDataset.validateAssessment(row.get("assessment"));
      return Map.of("id", row.get("id"), "sampleSha256", RagHumanReview.hash(row),
          "question", row.get("question"), "history", row.get("history"), "fixture", row.get("fixture"),
          "fixtureSha256", row.get("fixtureSha256"),
          "expectedEvidence", row.get("expectedEvidence"), "assessment", row.get("assessment"));
    }).toList();
    return MAPPER.readValue(MAPPER.writeValueAsString(Map.of("rubricVersion", RagEvalDataset.RUBRIC,
        "sourceDatasetSha256", RagHumanReview.hash(dataset), "reviews", reviews)), Map.class);
  }

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> apply(List<Map<String, Object>> dataset,
      Map<String, Object> annotations) throws IOException {
    for (var row : dataset) {
      RagEvalDataset.validateAssessment(row.get("assessment"));
    }
    if (!RagEvalDataset.RUBRIC.equals(annotations.get("rubricVersion"))
        || !RagHumanReview.hash(dataset).equals(annotations.get("sourceDatasetSha256"))
        || !(annotations.get("reviews") instanceof List<?> reviews) || reviews.size() != dataset.size()) {
      throw new IllegalArgumentException("数据复核来源、版本或数量不匹配");
    }
    Map<String, Map<?, ?>> entries = new LinkedHashMap<>();
    for (Object raw : reviews) {
      if (!(raw instanceof Map<?, ?> row)
          || entries.putIfAbsent(RagEvalDataset.text(row, "id"), row) != null) {
        throw new IllegalArgumentException("数据复核样本无效或重复");
      }
    }
    List<Map<String, Object>> result = new ArrayList<>();
    for (var original : dataset) {
      Map<?, ?> entry = entries.get(original.get("id"));
      if (entry == null || !RagHumanReview.hash(original).equals(entry.get("sampleSha256"))) {
        throw new IllegalArgumentException("数据复核样本哈希不匹配");
      }
      for (String key : List.of("question", "history", "fixture", "fixtureSha256")) {
        if (!RagHumanReview.hash(original.get(key)).equals(RagHumanReview.hash(entry.get(key)))) {
          throw new IllegalArgumentException("问题/历史/fixture 不可通过标签导入修改");
        }
      }
      RagEvalDataset.validateAssessment(entry.get("assessment"));
      Map<?, ?> a = (Map<?, ?>) entry.get("assessment");
      if ("PENDING".equals(a.get("status"))
          && (!RagHumanReview.hash(a).equals(RagHumanReview.hash(original.get("assessment")))
          || !RagHumanReview.hash(entry.get("expectedEvidence")).equals(RagHumanReview.hash(original.get("expectedEvidence"))))) {
        throw new IllegalArgumentException("修改预期或要点必须经过人工复核，不能伪装成未处理条目");
      }
      String fixture = RagEvalDataset.read("rag-eval/fixtures/" + original.get("fixture"));
      Map<String, Object> row = new LinkedHashMap<>(original);
      row.put("assessment", a);
      row.put("datasetReviewSourceSha256", RagHumanReview.hash(dataset));
      row.put("expectedEvidence", entry.get("expectedEvidence"));
      RagEvalDataset.validateSource(row, fixture);
      result.add(row);
    }
    return MAPPER.readValue(MAPPER.writeValueAsString(result), List.class);
  }

  @SuppressWarnings("unchecked")
  public static void main(String[] args) throws IOException {
    if (args.length < 3) {
      throw new IllegalArgumentException("参数: export <dataset> <输出目录> 或 import <dataset> <annotations> <输出目录>");
    }
    List<Map<String, Object>> dataset = RagEvalDataset.load(args[1]);
    String content;
    String suffix;
    if (args[0].equals("export") && args.length == 3) {
      content = MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(template(dataset));
      suffix = ".json";
    } else if (args[0].equals("import") && args.length == 4) {
      Map<String, Object> annotations = MAPPER.readValue(Path.of(args[2]).toFile(), Map.class);
      List<Map<String, Object>> updated = apply(dataset, annotations);
      content = String.join("\n", updated.stream().map(MAPPER::writeValueAsString).toList()) + "\n";
      suffix = ".jsonl";
    } else {
      throw new IllegalArgumentException("不支持的命令或参数数量");
    }
    Path output = Path.of(args[args.length - 1]).toAbsolutePath().normalize();
    Files.createDirectories(output);
    Path file = output.resolve("dataset-v2-review-" + UUID.randomUUID() + suffix);
    Files.writeString(file, content, StandardOpenOption.CREATE_NEW);
    System.out.println("数据复核材料已另存: " + file);
  }
}
