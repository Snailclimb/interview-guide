package interview.guide.rag;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/** 发布入口失败前落盘；诊断入口仅报告，不将零覆盖率误当通过。 */
public final class RagQualityGate {
  public static final String POLICY = "rag-eval/evaluation-e/gate-policy-v1.json";

  private RagQualityGate() {
  }

  public static void main(String[] args) throws IOException {
    if (args.length < 8 || args.length > 9 || !List.of("diagnostic", "release").contains(args[0])) {
      throw new IllegalArgumentException("用法: diagnostic|release report baseline dataset manifest regression-evidence|- policy outdir [experiment]");
    }
    Map<String, Object> report = RagEvalComparison.read(args[1]);
    Map<?, ?> selection = report.get("selection") instanceof Map<?, ?> map ? map : Map.of();
    var expected = RagEvalSelection.select(RagEvalDataset.load(args[3]), RagEvalComparison.read(args[4]),
        selection.get("split") == null ? "dev" : selection.get("split").toString(),
        selection.get("generation") == null ? "dataset" : selection.get("generation").toString());
    Map<String, Object> gate = evaluate(report, RagEvalComparison.read(args[2]), expected,
        args[5].equals("-") ? Map.of() : RagEvalComparison.read(args[5]), RagEvalComparison.read(args[6]),
        args.length == 9 ? RagEvalComparison.read(args[8]) : Map.of());
    saveAndRequire(Path.of(args[7]), gate, args[0].equals("release"));
  }

  static Path saveAndRequire(Path directory, Map<String, Object> gate, boolean release) throws IOException {
    Path output = RagEvalComparison.write(directory, "gate", gate);
    System.out.println(output);
    if (release && (!Boolean.TRUE.equals(gate.get("executionPassed")) || !"PASS".equals(gate.get("qualityStatus")))) {
      throw new IllegalStateException("发布质量门禁未通过；报告已保存: " + output);
    }
    return output;
  }

  @SuppressWarnings("unchecked")
  public static Map<String, Object> evaluate(Map<String, Object> report, Map<String, Object> baseline,
      RagEvalSelection expected, Map<String, Object> regression, Map<String, Object> policy,
      Map<String, Object> experiment) throws IOException {
    if (!RagHumanReview.hash(RagEvalComparison.read(POLICY)).equals(RagHumanReview.hash(policy))
        || !"initial-project-v1".equals(policy.get("version"))
        || !threshold(policy, "minSuccessRate", 1) || !threshold(policy, "maxBusinessSemanticMismatches", 0)
        || !threshold(policy, "minFaithfulness", 1) || !threshold(policy, "retrievalMaxDrop", 0)
        || !Boolean.TRUE.equals(policy.get("requireIndependentHoldout"))
        || !"INCOMPLETE".equals(policy.get("unsurePolicy")) || policy.get("performanceSlo") != null) {
      throw new IllegalArgumentException("不支持的门禁策略；阈值变更须新增版本及对应验证");
    }
    var actual = RagEvalComparison.index(report);
    List<Map<String, Object>> rows = new ArrayList<>(actual.values());
    Map<String, Object> checks = new LinkedHashMap<>();
    List<String> expectedIds = expected.rows().stream().map(r -> (String) r.get("id")).toList();
    List<String> missing = expectedIds.stream().filter(id -> !actual.containsKey(id)).toList();
    List<String> extra = actual.keySet().stream().filter(id -> !expectedIds.contains(id)).toList();
    List<String> failed = rows.stream().filter(r -> !RagEvalMetrics.isSuccessful(r)).map(r -> (String) r.get("id")).toList();
    List<String> changed = new ArrayList<>();
    for (var input : expected.rows()) {
      var output = actual.get(input.get("id"));
      if (output == null) {
        continue;
      }
      for (String key : List.of("question", "history", "fixture", "evaluateGeneration", "expectedEvidence", "assessment", "shouldReject", "split")) {
        Object value = input.get(key);
        if (!RagHumanReview.hash(value).equals(RagHumanReview.hash(output.get(key)))) {
          changed.add(input.get("id") + ":" + key);
        }
      }
    }
    boolean execution = missing.isEmpty() && extra.isEmpty() && failed.isEmpty() && changed.isEmpty() && !rows.isEmpty();
    checks.put("execution", check(execution ? "PASS" : "FAIL", Map.of(
        "missing", missing, "extra", extra, "failed", failed, "changedInputs", changed)));
    boolean selected = RagHumanReview.hash(expected.snapshot()).equals(RagHumanReview.hash(report.get("selection")));
    checks.put("selectionBinding", check(selected ? "PASS" : "INCOMPLETE", "独立读取 dataset/manifest，不能只信报告自报的样本数"));

    if (Boolean.TRUE.equals(report.get("candidateAuditRequired"))) {
      List<String> auditMissing = rows.stream().filter(row -> !candidateAuditComplete(report, row))
          .map(row -> (String) row.get("id")).toList();
      checks.put("candidateAudit", check(!rows.isEmpty() && auditMissing.isEmpty() ? "PASS" : "INCOMPLETE",
          Map.of("incompleteSamples", auditMissing, "scope", "全量余弦参考排名，非 HNSW 实际候选轨迹")));
    }

    long unconfirmed = rows.stream().filter(r -> !r.containsKey("assessment") || !RagEvalDataset.confirmed(r)).count();
    checks.put("datasetReview", check(unconfirmed == 0 ? "PASS" : "INCOMPLETE", Map.of("unconfirmed", unconfirmed)));
    var semantic = RagEvalMetrics.semanticRejectionMetrics(rows);
    long generated = rows.stream().filter(r -> Boolean.TRUE.equals(r.get("evaluateGeneration"))).count();
    int reviewed = number(semantic, "reviewedSemanticSamples");
    int conflicts = number(semantic, "businessMismatchCount");
    long human = rows.stream().filter(RagEvalMetrics::isGenerated).filter(r -> {
      if (!(r.get("semanticRejectionReview") instanceof Map<?, ?> review)) {
        return false;
      }
      try {
        RagEvalDataset.humanProvenance(review);
        return "REVIEWED".equals(RagRejectionReview.checkedReview(r, review).get("status"));
      } catch (IllegalArgumentException e) {
        return false;
      }
    }).count();
    checks.put("semanticCoverage", check(generated > 0 && reviewed == generated && human == generated ? "PASS" : "INCOMPLETE", semantic));
    checks.put("businessSemanticConsistency", check(conflicts > 0 ? "FAIL" : reviewed == 0 ? "INCOMPLETE" : "PASS",
        Map.of("status", reviewed == 0 ? "UNEVALUATED" : "EVALUATED", "mismatches", conflicts)));
    // 旧 run 中确定的冲突不得被同一答案的新 UNSURE 标签掩盖。
    var old = RagEvalComparison.index(baseline);
    List<String> concealed = new ArrayList<>();
    for (var row : rows) {
      var prior = old.get(row.get("id"));
      if (prior != null && Objects.equals(prior.get("answer"), row.get("answer"))) {
        var before = RagEvalMetrics.semanticRejectionMetrics(List.of(prior));
        var after = RagEvalMetrics.semanticRejectionMetrics(List.of(row));
        if (number(before, "businessMismatchCount") > 0 && number(after, "reviewedSemanticSamples") == 0) {
          concealed.add((String) row.get("id"));
        }
      }
    }
    checks.put("unresolvedPriorConflicts", check(concealed.isEmpty() ? "PASS" : "FAIL", concealed));
    Map<String, Object> quality = RagHumanReview.qualityMetrics(rows);
    for (String dimension : List.of("faithfulness", "completeness")) {
      Map<String, Object> metric = (Map<String, Object>) quality.get(dimension);
      int requested = number(metric, "requestedSamples");
      String status = requested > 0 && number(metric, "scoredSamples") == requested ? "PASS" : "INCOMPLETE";
      if (dimension.equals("faithfulness") && metric.get("score") instanceof Number score && score.doubleValue() < 1) {
        status = "FAIL";
      }
      checks.put(dimension, check(status, metric));
    }
    var comparison = RagEvalComparison.compare(baseline, report, experiment);
    var scoredBefore = RagEvalRetrievalScoring.index(baseline);
    var scoredAfter = RagEvalRetrievalScoring.index(report);
    var before = RagEvalRetrievalScoring.metrics(new ArrayList<>(scoredBefore.values()));
    var after = RagEvalRetrievalScoring.metrics(new ArrayList<>(scoredAfter.values()));
    boolean retrievalData = Stream.concat(scoredAfter.values().stream(), scoredBefore.values().stream()).filter(RagEvalMetrics::isSuccessful).filter(RagEvalDataset::confirmed)
        .filter(r -> !RagEvalDataset.expectedReject(r))
        .allMatch(r -> r.get("hit") instanceof Boolean && r.get("evidenceRecall") instanceof Number);
    Map<?, ?> priorEnvironment = baseline.get("environment") instanceof Map<?, ?> map ? map : Map.of();
    Map<?, ?> currentEnvironment = report.get("environment") instanceof Map<?, ?> map ? map : Map.of();
    boolean frozenDataset = List.of("datasetSha256", "fixtureSha256:java-guide.md", "fixtureSha256:project-guide.md")
        .stream().allMatch(key -> currentEnvironment.get(key) != null
            && Objects.equals(currentEnvironment.get(key), priorEnvironment.get(key)));
    String retrieval = "CONTROLLED".equals(comparison.get("comparisonStatus")) && retrievalData && frozenDataset
        && before.get("Hit@K(%)") instanceof Number && after.get("Hit@K(%)") instanceof Number
        && before.get("EvidenceRecall@K") instanceof Number && after.get("EvidenceRecall@K") instanceof Number
            ? "PASS" : "INCOMPLETE";
    if (retrieval.equals("PASS") && (((Number) after.get("Hit@K(%)")).doubleValue() < ((Number) before.get("Hit@K(%)")).doubleValue()
        || ((Number) after.get("EvidenceRecall@K")).doubleValue() < ((Number) before.get("EvidenceRecall@K")).doubleValue())) {
      retrieval = "FAIL";
    }
    checks.put("retrieval", check(retrieval, comparison));
    Map<?, ?> environment = report.get("environment") instanceof Map<?, ?> map ? map : Map.of();
    boolean proven = RagRegressionEvidence.valid(regression, environment.get("sourceSha256"));
    checks.put("fixedRefusalRegression", check(proven ? "PASS" : "INCOMPLETE", regression));
    checks.put("independentHoldout", check(independent(expected, report) ? "PASS" : "INCOMPLETE", expected.snapshot().get("independence")));
    checks.put("runKind", check("END_TO_END".equals(report.get("runKind")) ? "PASS" : "INCOMPLETE", "冻结答案重放不能代替发布前真实生成"));
    checks.put("performanceAndCost", check("REPORT_ONLY", Map.of("metrics", after,
        "modelParameters", environment.get("modelParameters") == null ? Map.of() : environment.get("modelParameters"),
        "usage", RagEvalComparison.summary(rows).get("tokenUsageAvailability"), "slo", "尚未设定")));
    boolean anyFail = checks.values().stream().anyMatch(c -> "FAIL".equals(((Map<?, ?>) c).get("status")));
    boolean incomplete = checks.values().stream().anyMatch(c -> "INCOMPLETE".equals(((Map<?, ?>) c).get("status")));
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("schemaVersion", "rag-quality-gate-v1");
    result.put("reportSha256", RagHumanReview.hash(report));
    result.put("policy", policy);
    result.put("policySha256", RagHumanReview.hash(policy));
    result.put("executionPassed", execution);
    result.put("qualityStatus", anyFail ? "FAIL" : incomplete ? "INCOMPLETE" : "PASS");
    result.put("checks", checks);
    return result;
  }

  private static boolean candidateAuditComplete(Map<String, Object> report, Map<String, Object> row) {
    if (!(report.get("retrievalCorpus") instanceof Map<?, ?> corpus)
        || !(corpus.get(row.get("fixture")) instanceof List<?> chunks) || chunks.isEmpty()
        || !(row.get("candidateAudit") instanceof Map<?, ?> audit)
        || !"COMPLETE".equals(audit.get("status"))
        || !(audit.get("attempts") instanceof List<?> attempts) || attempts.isEmpty()
        || !(row.get("attemptedQueries") instanceof List<?> queries) || attempts.size() != queries.size()) {
      return false;
    }
    for (int i = 0; i < attempts.size(); i++) {
      if (!(attempts.get(i) instanceof Map<?, ?> attempt)
          || !Objects.equals(attempt.get("query"), queries.get(i))
          || !(attempt.get("candidateCount") instanceof Number count) || count.intValue() != chunks.size()
          || !(attempt.get("candidates") instanceof List<?> candidates) || candidates.size() != chunks.size()) {
        return false;
      }
    }
    return true;
  }

  private static boolean independent(RagEvalSelection selection, Map<String, Object> report) {
    try {
      Map<?, ?> record = (Map<?, ?>) selection.snapshot().get("independence");
      RagEvalDataset.humanProvenance(record);
      return "holdout".equals(selection.snapshot().get("split"))
          && List.of("INDEPENDENT_HELDOUT").equals(selection.snapshot().get("exposures"))
          && selection.rows().stream().allMatch(r -> Boolean.TRUE.equals(r.get("evaluateGeneration")))
          && selection.rows().stream().filter(r -> "FULL".equals(RagEvalDataset.answerability(r))).count() >= 10
          && selection.rows().stream().filter(r -> "PARTIAL".equals(RagEvalDataset.answerability(r))).count() >= 5
          && selection.rows().stream().filter(r -> "NONE".equals(RagEvalDataset.answerability(r))).count() >= 5
          && "REVIEWED".equals(record.get("status")) && Boolean.TRUE.equals(record.get("heldOutFromTuning"))
          && "HUMAN".equals(record.get("authorType"))
          && RagHumanReview.hash(selection.rows()).equals(record.get("datasetSha256"))
          && Instant.parse((String) record.get("reviewedAt")).isBefore(Instant.parse((String) report.get("startedAt")));
    } catch (IllegalArgumentException | NullPointerException | ClassCastException e) {
      return false;
    }
  }

  private static boolean threshold(Map<String, Object> policy, String field, double expected) {
    return policy.get(field) instanceof Number value && value.doubleValue() == expected;
  }

  private static int number(Map<String, Object> map, String key) {
    return ((Number) map.get(key)).intValue();
  }

  private static Map<String, Object> check(String status, Object evidence) {
    return Map.of("status", status, "evidence", evidence);
  }
}
