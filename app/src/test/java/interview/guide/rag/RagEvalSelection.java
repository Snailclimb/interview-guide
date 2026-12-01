package interview.guide.rag;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import tools.jackson.databind.ObjectMapper;

/** 先验证全量家族，再筛选；历史 holdout 已暴露，只能作为开发回归。 */
public record RagEvalSelection(List<Map<String, Object>> rows, Map<String, Object> snapshot) {
  private static final ObjectMapper MAPPER = new ObjectMapper();
  public static final String DEFAULT_MANIFEST = "rag-eval/evaluation-e/splits-v1.json";

  public static RagEvalSelection fromEnvironment(String dataset) throws IOException {
    var env = System.getenv();
    return select(RagEvalDataset.load(dataset), MAPPER.readValue(RagEvalDataset.read(
        env.getOrDefault("RAG_EVAL_MANIFEST", DEFAULT_MANIFEST)), Map.class),
        env.getOrDefault("RAG_EVAL_SPLIT", "dev"), env.getOrDefault("RAG_EVAL_GENERATION", "dataset"));
  }

  @SuppressWarnings("unchecked")
  public static RagEvalSelection select(List<Map<String, Object>> data, Map<String, Object> manifest,
      String split, String generation) {
    if (!Set.of("dev", "holdout", "all").contains(split)
        || !Set.of("dataset", "all", "none").contains(generation)) {
      throw new IllegalArgumentException("split=dev/holdout/all；generation=dataset/all/none");
    }
    if (!"rag-splits-v1".equals(manifest.get("schemaVersion"))
        || !(manifest.get("samples") instanceof List<?> entries)) {
      throw new IllegalArgumentException("缺少题目家族清单");
    }
    Map<String, Map<String, Object>> byId = new LinkedHashMap<>();
    Map<String, String> familySplits = new HashMap<>();
    for (Object raw : entries) {
      Map<String, Object> entry = (Map<String, Object>) raw;
      String id = RagEvalDataset.text(entry, "id");
      String family = RagEvalDataset.text(entry, "family");
      String side = RagEvalDataset.text(entry, "split");
      if (!Set.of("dev", "holdout").contains(side) || byId.putIfAbsent(id, entry) != null) {
        throw new IllegalArgumentException("清单 split 非法或 ID 重复: " + id);
      }
      String previous = familySplits.putIfAbsent(family, side);
      if (previous != null && !previous.equals(side)) {
        throw new IllegalArgumentException("同一题目家族泄漏到多个 split: " + family);
      }
    }
    List<Map<String, Object>> selected = new ArrayList<>();
    Set<String> seen = new HashSet<>();
    for (Map<String, Object> row : data) {
      String id = RagEvalDataset.text(row, "id");
      var entry = byId.get(id);
      if (!seen.add(id) || entry == null || !identity(row).equals(entry.get("identitySha256"))) {
        throw new IllegalArgumentException("样本重复、未登记或题目/历史/fixture 已改变: " + id);
      }
      if (!(row.get("evaluateGeneration") instanceof Boolean)) {
        throw new IllegalArgumentException("evaluateGeneration 必须显式为布尔值");
      }
      if (!split.equals("all") && !split.equals(entry.get("split"))) {
        continue;
      }
      Map<String, Object> copy = new LinkedHashMap<>(row);
      copy.put("split", entry.get("split"));
      copy.put("family", entry.get("family"));
      if (!generation.equals("dataset")) {
        copy.put("evaluateGeneration", generation.equals("all"));
      }
      selected.add(copy);
    }
    if (selected.isEmpty()) {
      throw new IllegalArgumentException("筛选后没有样本");
    }
    Map<String, Object> snapshot = new LinkedHashMap<>();
    snapshot.put("schemaVersion", "rag-selection-v1");
    snapshot.put("manifestSha256", RagHumanReview.hash(manifest));
    snapshot.put("split", split);
    snapshot.put("generation", generation);
    snapshot.put("expectedSampleIds", selected.stream().map(r -> r.get("id")).toList());
    snapshot.put("exposures", selected.stream().map(r -> byId.get(r.get("id")).get("exposure")).distinct().toList());
    snapshot.put("selectedInputsSha256", RagHumanReview.hash(selected));
    snapshot.put("independence", manifest.getOrDefault("independence", Map.of("status", "PENDING")));
    return new RagEvalSelection(List.copyOf(selected), snapshot);
  }

  static String identity(Map<String, Object> row) {
    return RagHumanReview.hash(Map.of("question", RagEvalDataset.text(row, "question"),
        "history", row.getOrDefault("history", List.of()), "fixture", RagEvalDataset.text(row, "fixture")));
  }
}
