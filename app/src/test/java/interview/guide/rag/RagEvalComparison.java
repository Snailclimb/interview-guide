package interview.guide.rag;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import tools.jackson.databind.ObjectMapper;

/** 比较本地报告；缺少条件证据时只允许描述性对比。 */
public final class RagEvalComparison {
  private static final ObjectMapper MAPPER = new ObjectMapper();
  private static final List<String> REQUIRED = List.of("gitSha", "gitDirty", "sourceSha256",
      "datasetSha256", "fixtureSha256:java-guide.md", "fixtureSha256:project-guide.md",
      "promptSha256:knowledgebase-query-system.st", "promptSha256:knowledgebase-query-user.st",
      "promptSha256:knowledgebase-query-rewrite.st", "vectorization", "search", "history",
      "rewriteEnabled", "mergeOriginalQuery", "refusalDetectorVersion", "modelParameters", "sourceStable");

  private RagEvalComparison() {
  }

  public static void main(String[] args) throws IOException {
    if (args.length == 4 && args[0].equals("prepare")) {
      Map<String, Object> experiment = new LinkedHashMap<>();
      experiment.put("schemaVersion", "rag-experiment-v1");
      experiment.put("createdAt", Instant.now().toString());
      experiment.put("baselineReportSha256", RagHumanReview.hash(read(args[1])));
      Map<String, Object> changes = read(args[2]);
      for (var entry : changes.entrySet()) {
        if (!(entry.getValue() instanceof Map<?, ?> change) || !change.containsKey("from") || !change.containsKey("to")) {
          throw new IllegalArgumentException("changes 每项须提供 from/to: " + entry.getKey());
        }
      }
      experiment.put("changes", changes);
      System.out.println(write(Path.of(args[3]), "experiment", experiment));
      return;
    }
    if (args.length < 3 || args.length > 4) {
      throw new IllegalArgumentException("用法: baseline.json candidate.json outdir [experiment.json]");
    }
    Path output = write(Path.of(args[2]), "comparison", compare(read(args[0]), read(args[1]),
        args.length == 4 ? read(args[3]) : Map.of()));
    System.out.println(output);
  }

  public static Map<String, Object> compare(Map<String, Object> baseline, Map<String, Object> candidate,
      Map<String, Object> experiment) {
    Map<String, Map<String, Object>> left = RagEvalRetrievalScoring.index(baseline), right = RagEvalRetrievalScoring.index(candidate);
    List<String> missing = new ArrayList<>();
    if (left.isEmpty() || right.isEmpty()) {
      missing.add("空样本集合");
    }
    Map<String, Object> a = conditions(baseline, missing, "baseline");
    Map<String, Object> b = conditions(candidate, missing, "candidate");
    boolean planBound = experimentBound(baseline, candidate, experiment);
    Map<?, ?> declared = experiment.get("changes") instanceof Map<?, ?> map ? map : Map.of();
    if (!experiment.isEmpty() && !planBound) {
      missing.add("experiment 未在候选运行前绑定，或 baseline/时间/哈希不匹配");
    }
    Set<String> keys = new TreeSet<>(a.keySet());
    keys.addAll(b.keySet());
    List<Map<String, Object>> differences = new ArrayList<>();
    for (String key : keys) {
      if (!Objects.equals(a.get(key), b.get(key))) {
        Map<String, Object> diff = new LinkedHashMap<>();
        diff.put("path", key);
        diff.put("baseline", a.get(key));
        diff.put("candidate", b.get(key));
        Object expected = declared.get(key);
        boolean approved = planBound && expected instanceof Map<?, ?> values
            && values.containsKey("from") && values.containsKey("to")
            && Objects.equals(values.get("from"), a.get(key)) && Objects.equals(values.get("to"), b.get(key));
        diff.put("declared", approved);
        differences.add(diff);
      }
    }
    List<String> added = right.keySet().stream().filter(id -> !left.containsKey(id)).toList();
    List<String> removed = left.keySet().stream().filter(id -> !right.containsKey(id)).toList();
    if (!added.isEmpty() || !removed.isEmpty()) {
      missing.add("样本集合变化，不能作为同一冻结集的受控提升");
    }
    List<Map<String, Object>> rows = new ArrayList<>();
    for (String id : left.keySet()) {
      if (!right.containsKey(id)) {
        continue;
      }
      var old = left.get(id);
      var now = right.get(id);
      for (String field : List.of("question", "history", "fixture", "expectedEvidence", "evaluateGeneration", "assessment", "shouldReject")) {
        if (!RagHumanReview.hash(old.get(field)).equals(RagHumanReview.hash(now.get(field)))) {
          missing.add("同 ID 的输入或预期变化: " + id + ":" + field);
        }
      }
      Map<String, Object> delta = new LinkedHashMap<>();
      delta.put("id", id);
      delta.put("baselineScoringSource", old.get("retrievalScoringSource"));
      delta.put("candidateScoringSource", now.get("retrievalScoringSource"));
      delta.put("baselineOutcome", old.get("outcome"));
      delta.put("candidateOutcome", now.get("outcome"));
      boolean comparable = RagEvalMetrics.isSuccessful(old) && RagEvalMetrics.isSuccessful(now)
          && RagEvalDataset.confirmed(old) && RagEvalDataset.confirmed(now)
          && !RagEvalDataset.expectedReject(old) && !RagEvalDataset.expectedReject(now)
          && old.get("hit") instanceof Boolean && now.get("hit") instanceof Boolean
          && old.get("evidenceRecall") instanceof Number && now.get("evidenceRecall") instanceof Number;
      delta.put("hitDelta", comparable ? (Boolean.TRUE.equals(now.get("hit")) ? 1 : 0)
          - (Boolean.TRUE.equals(old.get("hit")) ? 1 : 0) : null);
      delta.put("evidenceRecallDelta", comparable ? ((Number) now.get("evidenceRecall")).doubleValue()
          - ((Number) old.get("evidenceRecall")).doubleValue() : null);
      delta.put("baselineSemantic", semanticStatus(old));
      delta.put("candidateSemantic", semanticStatus(now));
      delta.put("retrievalChange", !comparable ? "UNEVALUATED" :
          ((Number) delta.get("hitDelta")).doubleValue() < 0 || ((Number) delta.get("evidenceRecallDelta")).doubleValue() < 0
              ? "REGRESSION" : ((Number) delta.get("hitDelta")).doubleValue() > 0
              || ((Number) delta.get("evidenceRecallDelta")).doubleValue() > 0 ? "IMPROVEMENT" : "UNCHANGED");
      rows.add(delta);
      if ("FROZEN_ANSWER_REPLAY".equals(candidate.get("runKind"))
          && !RagHumanReview.hash(replayMaterial(old)).equals(RagHumanReview.hash(replayMaterial(now)))) {
        missing.add("冻结答案重放材料变化: " + id);
      }
    }
    boolean controlled = missing.isEmpty() && differences.stream().allMatch(d -> Boolean.TRUE.equals(d.get("declared")));
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("schemaVersion", "rag-comparison-v1");
    result.put("retrievalScoringVersion", "fulltext-evidence-v1; frozen baseline uses hash-bound C reconstruction");
    result.put("baselineReportSha256", RagHumanReview.hash(baseline));
    result.put("candidateReportSha256", RagHumanReview.hash(candidate));
    result.put("comparisonStatus", controlled ? "CONTROLLED" : "DESCRIPTIVE_ONLY");
    result.put("interpretation", controlled ? "条件检查通过；单轮观察不构成统计显著性证明" : "仅描述观测差异，不宣称受控提升");
    result.put("missingEvidence", missing);
    result.put("conditionDifferences", differences);
    result.put("declaredChanges", declared);
    result.put("addedSampleIds", added);
    result.put("removedSampleIds", removed);
    result.put("baseline", summary(new ArrayList<>(left.values())));
    result.put("candidate", summary(new ArrayList<>(right.values())));
    result.put("perSample", rows);
    return result;
  }

  private static Object semanticStatus(Map<String, Object> row) {
    if (!RagEvalMetrics.isGenerated(row)) {
      return "INELIGIBLE_EXECUTION";
    }
    try {
      return row.get("semanticRejectionReview") == null ? "PENDING"
          : RagRejectionReview.checkedReview(row, row.get("semanticRejectionReview")).get("status");
    } catch (IllegalArgumentException e) {
      return "INVALID";
    }
  }

  private static Map<String, Object> replayMaterial(Map<String, Object> row) {
    Map<String, Object> result = new LinkedHashMap<>();
    for (String key : List.of("question", "history", "answer", "retrievedDocs")) {
      result.put(key, row.get(key));
    }
    return result;
  }

  static Map<String, Object> summary(List<Map<String, Object>> rows) {
    Map<String, Object> result = new LinkedHashMap<>();
    var semantic = RagEvalMetrics.semanticRejectionMetrics(rows);
    result.put("metrics", RagEvalRetrievalScoring.metrics(rows));
    result.put("businessRejection", RagEvalMetrics.businessRejectionMetrics(rows));
    result.put("semanticRejection", semantic);
    result.put("consistencyStatus", ((Number) semantic.get("reviewedSemanticSamples")).intValue() == 0
        ? "UNEVALUATED" : ((Number) semantic.get("businessMismatchCount")).intValue() > 0 ? "FAIL" : "OBSERVED_MATCH");
    result.put("qualityReview", RagHumanReview.qualityMetrics(rows));
    result.put("tokenUsageAvailability", "UNAVAILABLE_UNLESS_RECORDED_PER_SAMPLE");
    result.put("usageRecordedSamples", rows.stream().filter(r -> r.get("tokenUsage") instanceof Map<?, ?>).count());
    return result;
  }

  static Map<String, Map<String, Object>> index(Map<String, Object> report) {
    Map<String, Map<String, Object>> index = new LinkedHashMap<>();
    for (var row : RagRejectionReview.samples(report)) {
      String id = RagEvalDataset.text(row, "id");
      if (index.putIfAbsent(id, row) != null) {
        throw new IllegalArgumentException("重复 sample ID: " + id);
      }
    }
    return index;
  }

  private static Map<String, Object> conditions(Map<String, Object> report, List<String> missing, String side) {
    Map<String, Object> result = new LinkedHashMap<>();
    Map<?, ?> environment = report.get("environment") instanceof Map<?, ?> map ? map : Map.of();
    for (String key : REQUIRED) {
      if (!environment.containsKey(key) || environment.get(key) == null
          || environment.get(key) instanceof Map<?, ?> map && map.isEmpty()) {
        missing.add(side + ".environment." + key);
      }
    }
    if (!Boolean.TRUE.equals(environment.get("sourceStable"))) {
      missing.add(side + ".sourceStable 未确认运行过程中源码不变");
    }
    if (environment.get("modelParameters") instanceof Map<?, ?> models) {
      for (String key : List.of("chat", "embedding", "temperature", "topP", "maxTokens", "seed")) {
        Object value = models.get(key);
        if (value == null || String.valueOf(value).contains("UNPINNED") || String.valueOf(value).equals("unknown")) {
          missing.add(side + ".modelParameters." + key + " 未显式固定");
        }
      }
    }
    // 整个环境快照参与比较，仅排除运行时统计和非实验因素。
    environment.forEach((key, value) -> {
      String name = key.toString();
      if (!name.startsWith("chunkCount:") && !Set.of("tokenUsage", "redisDatabase", "evalDatabase").contains(name)) {
        flatten("environment." + name, value, result);
      }
    });
    for (String key : List.of("evaluatorVersion", "runKind", "selection")) {
      if (report.get(key) == null) {
        missing.add(side + "." + key);
      }
      flatten(key, report.get(key), result);
    }
    if (report.get("selection") instanceof Map<?, ?> selection) {
      Object ids = selection.get("expectedSampleIds");
      if (!(ids instanceof List<?> expected) || expected.isEmpty()
          || expected.size() != new HashSet<>(expected).size()
          || !new HashSet<>(expected).equals(index(report).keySet())) {
        missing.add(side + ".selection 与实际样本不匹配");
      }
    }
    if (!Set.of("END_TO_END", "FROZEN_ANSWER_REPLAY").contains(String.valueOf(report.get("runKind")))) {
      missing.add(side + ".runKind 未知");
    }
    return result;
  }

  private static void flatten(String path, Object value, Map<String, Object> target) {
    if (value instanceof Map<?, ?> map && !map.isEmpty()) {
      map.forEach((key, child) -> flatten(path + "." + key, child, target));
    } else {
      target.put(path, value);
    }
  }

  private static boolean experimentBound(Map<String, Object> baseline, Map<String, Object> candidate,
      Map<String, Object> experiment) {
    try {
      return "rag-experiment-v1".equals(experiment.get("schemaVersion"))
          && RagHumanReview.hash(baseline).equals(experiment.get("baselineReportSha256"))
          && RagHumanReview.hash(experiment).equals(candidate.get("experimentSha256"))
          && Instant.parse((String) experiment.get("createdAt"))
              .isBefore(Instant.parse((String) candidate.get("startedAt")))
          && experiment.get("changes") instanceof Map<?, ?>;
    } catch (IllegalArgumentException | NullPointerException e) {
      return false;
    }
  }

  @SuppressWarnings("unchecked")
  static Map<String, Object> read(String location) throws IOException {
    return MAPPER.readValue(RagEvalDataset.read(location), Map.class);
  }

  static Path write(Path directory, String kind, Map<String, Object> value) throws IOException {
    Files.createDirectories(directory);
    Path path = directory.resolve("rag-" + kind + "-" + UUID.randomUUID() + ".json");
    Files.writeString(path, MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(value) + "\n",
        StandardOpenOption.CREATE_NEW);
    return path;
  }
}
