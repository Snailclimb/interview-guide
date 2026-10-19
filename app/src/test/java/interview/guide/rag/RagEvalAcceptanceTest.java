package interview.guide.rag;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("阶段 E 比较和分级门禁；所有 REVIEWED 均为内存中的虚构测试标签")
@SuppressWarnings("unchecked")
class RagEvalAcceptanceTest {
  private static final ObjectMapper MAPPER = new ObjectMapper();
  @TempDir Path directory;

  private record Fixture(RagEvalSelection selection, Map<String, Object> report, Map<String, Object> regression) {
  }

  private static Map<String, Object> copy(Map<String, Object> value) {
    return MAPPER.readValue(MAPPER.writeValueAsString(value), Map.class);
  }

  private static List<Map<String, Object>> rows(Map<String, Object> report) {
    return (List<Map<String, Object>>) report.get("samples");
  }

  private static Map<String, Object> map(Map<String, Object> object, String key) {
    return (Map<String, Object>) object.get(key);
  }

  private Fixture fixture(boolean reviewed) throws IOException {
    var data = RagEvalDataset.load(RagEvalSelectionTest.CANDIDATES);
    if (reviewed) {
      data.forEach(s -> RagHumanReviewTest.reviewed(map(s, "assessment")));
    }
    var manifest = RagEvalSelectionTest.manifest();
    ((List<Map<String, Object>>) manifest.get("samples")).stream().filter(s -> s.get("split").equals("holdout"))
        .forEach(s -> s.put("exposure", "INDEPENDENT_HELDOUT"));
    var first = RagEvalSelection.select(data, manifest, "holdout", "all");
    Map<String, Object> independence = new LinkedHashMap<>();
    RagHumanReviewTest.reviewed(independence);
    independence.put("authorType", "HUMAN");
    independence.put("heldOutFromTuning", true);
    independence.put("datasetSha256", RagHumanReview.hash(first.rows()));
    manifest.put("independence", independence);
    var selection = RagEvalSelection.select(data, manifest, "holdout", "all");
    Map<String, Object> report = new LinkedHashMap<>();
    report.put("runId", "rag-eval-synthetic");
    report.put("evaluatorVersion", RagEvalMetrics.EVALUATOR_VERSION);
    report.put("runKind", "END_TO_END");
    report.put("startedAt", "2026-10-20T01:00:00Z");
    report.put("selection", selection.snapshot());
    Map<String, Object> env = new LinkedHashMap<>();
    env.put("gitSha", "synthetic-commit");
    env.put("gitDirty", false);
    env.put("sourceSha256", "synthetic-source");
    env.put("sourceStable", true);
    env.put("datasetSha256", RagHumanReview.hash(data));
    for (String fixture : List.of("java-guide.md", "project-guide.md")) {
      env.put("fixtureSha256:" + fixture, RagEvalDataset.sha256(RagEvalDataset.read("rag-eval/fixtures/" + fixture)));
    }
    for (String prompt : List.of("knowledgebase-query-system.st", "knowledgebase-query-user.st", "knowledgebase-query-rewrite.st")) {
      env.put("promptSha256:" + prompt, "synthetic-prompt");
    }
    env.put("vectorization", Map.of("effectiveSeparator", "\n", "chunkSize", 800));
    env.put("search", Map.of("topK", 5));
    env.put("history", Map.of("maxMessages", 6));
    env.put("rewriteEnabled", false);
    env.put("mergeOriginalQuery", false);
    env.put("refusalDetectorVersion", "full-answer-rules-v4");
    env.put("modelParameters", Map.of("chat", "synthetic-model", "embedding", "synthetic-embedding", "temperature", 0.2,
        "topP", 1.0, "maxTokens", 1024, "seed", 123));
    report.put("environment", env);
    List<Map<String, Object>> results = new ArrayList<>();
    for (var input : selection.rows()) {
      var row = new LinkedHashMap<>(input);
      boolean rejected = RagEvalDataset.expectedReject(row);
      row.put("answer", rejected ? "现有资料无法回答。" : "用于工具测试的虚构回答。");
      row.put("outcome", rejected ? "NO_RESULT" : "ANSWERED");
      row.put("hit", !rejected);
      row.put("firstHitRank", rejected ? 0 : 1);
      row.put("evidenceRecall", rejected ? 0.0 : 1.0);
      String context = rejected ? "无相关资料" : ((List<Map<String, Object>>) row.get("expectedEvidence")).stream()
          .map(e -> e.get("text").toString()).collect(Collectors.joining("\n"));
      row.put("retrievedDocs", List.of(Map.of("rank", 1, "text", context)));
      row.put("totalMs", 100);
      row.put("retrievalMs", 20);
      row.put("generationMs", 80);
      row.put("semanticRejectionReview", RagRejectionReview.pending(row));
      results.add(row);
    }
    report.put("samples", results);
    if (reviewed) {
      var semantic = RagHumanReview.queue(report, data, "semantic");
      for (var item : RagHumanReviewTest.cases(semantic)) {
        var review = map(item, "semantic");
        RagHumanReviewTest.reviewed(review);
        review.put("rejected", "现有资料无法回答。".equals(map(item, "materials").get("answer")));
      }
      var quality = RagHumanReview.queue(report, data, "quality");
      for (var item : RagHumanReviewTest.cases(quality)) {
        var faith = map(item, "faithfulness");
        RagHumanReviewTest.reviewed(faith);
        faith.put("faithful", true);
        var complete = map(item, "completeness");
        RagHumanReviewTest.reviewed(complete);
        complete.put("keyPointsConfirmed", true);
        complete.put("coveredKeyPointIds", ((List<Map<String, Object>>) map(item, "materials").get("keyPoints")).stream().map(p -> p.get("id")).toList());
      }
      report = RagHumanReview.applyBoth(report, data, semantic, quality);
    }
    Map<String, Object> regression = new LinkedHashMap<>();
    regression.put("schemaVersion", "rag-regression-evidence-v1");
    regression.put("sourceSha256", "synthetic-source");
    regression.put("sourceStable", true);
    regression.put("status", "PASS");
    regression.put("suiteResults", List.of("RagRefusalDetectorTest", "KnowledgeBaseQueryServiceTest").stream()
        .map(name -> Map.of("suite", name, "tests", 1, "failures", 0, "skipped", 0, "fresh", true,
            "passed", true, "xmlSha256", Map.of("synthetic.xml", "synthetic-hash"))).toList());
    return new Fixture(selection, report, regression);
  }

  private Map<String, Object> gate(Fixture f, Map<String, Object> candidate) throws IOException {
    return RagQualityGate.evaluate(candidate, f.report(), f.selection(), f.regression(), RagEvalComparison.read(RagQualityGate.POLICY), Map.of());
  }

  private static String status(Map<String, Object> gate, String key) {
    return (String) map(map(gate, "checks"), key).get("status");
  }

  @Test
  @DisplayName("合成完整条件可通过，但全 PENDING 的执行成功只能是 INCOMPLETE")
  void completeVersusPending() throws IOException {
    var full = fixture(true);
    assertThat(gate(full, full.report())).containsEntry("executionPassed", true).containsEntry("qualityStatus", "PASS");
    var pending = fixture(false);
    var result = gate(pending, pending.report());
    assertThat(result).containsEntry("executionPassed", true).containsEntry("qualityStatus", "INCOMPLETE");
    assertThat(map(map(result, "checks"), "businessSemanticConsistency").get("evidence"))
        .isEqualTo(Map.of("status", "UNEVALUATED", "mismatches", 0));
  }

  @Test
  @DisplayName("候选取证缺失不改业务执行成功，且不能凭顶层 COMPLETE 通过质量门禁")
  void missingCandidateAudit() throws IOException {
    var f = fixture(true);
    var candidate = copy(f.report());
    candidate.put("candidateAuditRequired", true);
    candidate.put("candidateAuditStatus", "COMPLETE");
    for (var row : rows(candidate)) {
      row.put("candidateAudit", Map.of("status", "COMPLETE"));
    }
    var result = gate(f, candidate);
    assertThat(result).containsEntry("executionPassed", true).containsEntry("qualityStatus", "INCOMPLETE");
    assertThat(status(result, "candidateAudit")).isEqualTo("INCOMPLETE");
    Map<String, Object> corpus = new LinkedHashMap<>();
    for (var row : rows(candidate)) {
      corpus.put((String) row.get("fixture"), List.of(Map.of("id", "synthetic")));
      row.put("attemptedQueries", List.of("q"));
      row.put("candidateAudit", Map.of("status", "COMPLETE", "attempts", List.of(
          Map.of("query", "q", "candidateCount", 1, "candidates", List.of(Map.of("id", "synthetic"))))));
    }
    candidate.put("retrievalCorpus", corpus);
    assertThat(status(gate(f, candidate), "candidateAudit")).isEqualTo("PASS");
    rows(candidate).getFirst().put("attemptedQueries", List.of("different query"));
    assertThat(status(gate(f, candidate), "candidateAudit")).isEqualTo("INCOMPLETE");
  }

  @Test
  @DisplayName("执行成功但明确语义与业务状态冲突时质量失败")
  void mismatch() throws IOException {
    var f = fixture(true);
    var candidate = copy(f.report());
    rows(candidate).getFirst().put("outcome", "NO_RESULT");
    assertThat(gate(f, candidate)).containsEntry("executionPassed", true).containsEntry("qualityStatus", "FAIL");
  }

  @ParameterizedTest
  @ValueSource(strings = {"ERROR", "CANCEL", "UNKNOWN", "MISSING"})
  @DisplayName("失败、取消、无终态或缺少期望样本都不能通过执行门禁")
  void executionFailures(String outcome) throws IOException {
    var f = fixture(true);
    var candidate = copy(f.report());
    if (outcome.equals("MISSING")) {
      rows(candidate).removeFirst();
    } else {
      rows(candidate).getFirst().put("outcome", outcome);
    }
    assertThat(gate(f, candidate)).containsEntry("executionPassed", false).containsEntry("qualityStatus", "FAIL");
  }

  @Test
  @DisplayName("UNSURE 不计通过，已知冲突改成 UNSURE 不能消除未解决项")
  void unsureCannotConcealConflict() throws IOException {
    var f = fixture(true);
    var candidate = copy(f.report());
    var review = map(rows(candidate).getFirst(), "semanticRejectionReview");
    review.put("status", "UNSURE");
    review.put("rejected", null);
    assertThat(gate(f, candidate)).containsEntry("qualityStatus", "INCOMPLETE");
    rows(f.report()).getFirst().put("outcome", "NO_RESULT");
    assertThat(status(gate(f, candidate), "unresolvedPriorConflicts")).isEqualTo("FAIL");
  }

  @Test
  @DisplayName("忠实度 FAIL 即使其他复核完成也不能通过")
  void unfaithful() throws IOException {
    var f = fixture(true);
    var candidate = copy(f.report());
    var review = map(rows(candidate).getFirst(), "faithfulnessReview");
    review.put("faithful", false);
    review.put("unsupportedClaims", List.of(Map.of("claim", "虚构回答", "reason", "仅测试失败路径", "checkedContextRanks", List.of(1))));
    assertThat(status(gate(f, candidate), "faithfulness")).isEqualTo("FAIL");
  }

  @Test
  @DisplayName("确认检索退步会失败，逐题退步保留在报告")
  void retrievalRegression() throws IOException {
    var f = fixture(true);
    var candidate = copy(f.report());
    rows(candidate).getFirst().put("hit", false);
    rows(candidate).getFirst().put("evidenceRecall", 0.0);
    rows(candidate).getFirst().put("retrievedDocs", List.of());
    var gate = gate(f, candidate);
    assertThat(status(gate, "retrieval")).isEqualTo("FAIL");
    var comparison = map(map(map(gate, "checks"), "retrieval"), "evidence");
    assertThat(((List<Map<String, Object>>) comparison.get("perSample")).getFirst()).containsEntry("retrievalChange", "REGRESSION");
  }

  @Test
  @DisplayName("旧报告缺失条件、模型默认参数未固定或实验声明事后补写均降级")
  void comparability() throws IOException {
    var f = fixture(true);
    var candidate = copy(f.report());
    map(map(candidate, "environment"), "search").put("topK", 10);
    assertThat(RagEvalComparison.compare(f.report(), candidate, Map.of())).containsEntry("comparisonStatus", "DESCRIPTIVE_ONLY");
    Map<String, Object> experiment = new LinkedHashMap<>(Map.of("schemaVersion", "rag-experiment-v1",
        "baselineReportSha256", RagHumanReview.hash(f.report()), "createdAt", "2026-10-19T12:00:00Z",
        "changes", Map.of("environment.search.topK", Map.of("from", 5, "to", 10))));
    candidate.put("experimentSha256", RagHumanReview.hash(experiment));
    assertThat(RagEvalComparison.compare(f.report(), candidate, experiment)).containsEntry("comparisonStatus", "CONTROLLED");
    experiment.put("createdAt", "2026-10-21T00:00:00Z");
    candidate.put("experimentSha256", RagHumanReview.hash(experiment));
    assertThat(RagEvalComparison.compare(f.report(), candidate, experiment)).containsEntry("comparisonStatus", "DESCRIPTIVE_ONLY");
    candidate = copy(f.report());
    map(map(candidate, "environment"), "modelParameters").put("seed", "UNPINNED_PROVIDER_DEFAULT");
    assertThat(RagEvalComparison.compare(f.report(), candidate, Map.of())).containsEntry("comparisonStatus", "DESCRIPTIVE_ONLY");
    assertThat(RagEvalComparison.compare(RagHumanReviewTest.report(), f.report(), Map.of())).containsEntry("comparisonStatus", "DESCRIPTIVE_ONLY");
  }

  @Test
  @DisplayName("冻结答案重放不允许改答案或上下文，也不能替代真实生成验收")
  void replay() throws IOException {
    var f = fixture(true);
    f.report().put("runKind", "FROZEN_ANSWER_REPLAY");
    var candidate = copy(f.report());
    assertThat(status(gate(f, candidate), "runKind")).isEqualTo("INCOMPLETE");
    rows(candidate).getFirst().put("answer", "不同的答案");
    assertThat(RagEvalComparison.compare(f.report(), candidate, Map.of())).containsEntry("comparisonStatus", "DESCRIPTIVE_ONLY");
  }

  @Test
  @DisplayName("缺少回归证据、源码变化或未独立的候选集不能通过")
  void missingEvidence() throws IOException {
    var f = fixture(true);
    f.regression().put("sourceSha256", "stale");
    assertThat(status(gate(f, f.report()), "fixedRefusalRegression")).isEqualTo("INCOMPLETE");
    f.selection().snapshot().put("exposures", List.of("AI_DEVELOPMENT_DRAFT"));
    assertThat(status(gate(f, f.report()), "independentHoldout")).isEqualTo("INCOMPLETE");
  }

  @Test
  @DisplayName("发布模式先保存门禁报告再失败；诊断模式保留结果而不失败")
  void saveBeforeFail() throws IOException {
    var f = fixture(false);
    var result = gate(f, f.report());
    assertThatThrownBy(() -> RagQualityGate.saveAndRequire(directory, result, true)).isInstanceOf(IllegalStateException.class);
    try (var paths = Files.list(directory)) {
      var files = paths.toList();
      assertThat(files).hasSize(1);
      assertThat(RagEvalComparison.read(files.getFirst().toString())).containsEntry("qualityStatus", "INCOMPLETE");
    }
    assertThat(Files.exists(RagQualityGate.saveAndRequire(directory, result, false))).isTrue();
  }

  @Test
  @DisplayName("历史 MRR 用哈希绑定的完整 chunk 重算，未知的节选报告不伪造可评分结果")
  void historicalRescoring() throws IOException {
    var old = RagEvalComparison.read("rag-eval/" + RagRetrievalDiagnostics.BASELINE);
    var comparison = RagEvalComparison.compare(old, RagHumanReviewTest.report(), Map.of());
    assertThat(map(map(comparison, "baseline"), "metrics")).containsEntry("MRR", 0.7026);
    old.put("runId", "different-unknown-archive");
    var unknown = RagEvalComparison.compare(old, old, Map.of());
    assertThat(map(map(unknown, "baseline"), "metrics")).containsEntry("MRR", null)
        .containsEntry("retrievalScoringCoverage", 0.0);
  }

  @Test
  @DisplayName("相同 ID 下的问题被改写，不能只靠自报相同 dataset 哈希宣称受控")
  void changedInput() throws IOException {
    var f = fixture(true);
    var candidate = copy(f.report());
    rows(candidate).getFirst().put("question", "已经变了的问题");
    assertThat(RagEvalComparison.compare(f.report(), candidate, Map.of())).containsEntry("comparisonStatus", "DESCRIPTIVE_ONLY");
    assertThat(gate(f, candidate)).containsEntry("executionPassed", false);
  }

  @Test
  @DisplayName("重复样本拒绝比较，不信任缓存汇总与人为 passed 标记")
  void duplicateAndFakeSummary() throws IOException {
    var f = fixture(false);
    f.report().put("semanticRejection", Map.of("coverage", 1, "accuracy", 1));
    var comparison = RagEvalComparison.compare(f.report(), f.report(), Map.of());
    assertThat(map(comparison, "candidate")).containsEntry("consistencyStatus", "UNEVALUATED");
    rows(f.report()).add(rows(f.report()).getFirst());
    assertThatThrownBy(() -> RagEvalComparison.compare(f.report(), f.report(), Map.of())).hasMessageContaining("重复");
  }
}
