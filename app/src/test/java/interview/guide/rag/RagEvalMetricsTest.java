package interview.guide.rag;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * RAG 测评指标计算单元测试（不调用模型）。
 */
@DisplayName("RAG 测评指标计算")
class RagEvalMetricsTest {

  private Map<String, Object> sample(String outcome, boolean shouldReject, boolean evaluateGeneration,
                                     Boolean hit, Integer firstHitRank, double evidenceRecall,
                                     boolean predictedReject) {
    Map<String, Object> m = new HashMap<>();
    m.put("outcome", outcome);
    m.put("shouldReject", shouldReject);
    m.put("evaluateGeneration", evaluateGeneration);
    m.put("hit", hit);
    m.put("firstHitRank", firstHitRank);
    m.put("evidenceRecall", evidenceRecall);
    m.put("businessRejected", predictedReject);
    m.put("id", "sample");
    m.put("answer", "测试回答");
    m.put("retrievalMs", 100L);
    m.put("rewriteMs", 50L);
    m.put("generationMs", 5000L);
    m.put("totalMs", 5200L);
    return m;
  }

  @Test
  @DisplayName("MRR 中未命中样本贡献 0，而不是被剔除")
  void mrrCountsMissAsZero() {
    // 3 个站内样本：排名 1、未命中、排名 5 → MRR = (1 + 0 + 0.2) / 3
    List<Map<String, Object>> results = List.of(
        sample("RETRIEVED", false, false, true, 1, 1.0, false),
        sample("RETRIEVED", false, false, false, null, 0.0, false),
        sample("RETRIEVED", false, false, true, 5, 1.0, false));

    Map<String, Object> metrics = RagEvalMetrics.metricsOf(results);

    assertThat(metrics.get("MRR")).isEqualTo(0.4);
    assertThat(metrics.get("Hit@K(%)")).isEqualTo(66.6667);
  }

  @Test
  @DisplayName("拒答混淆矩阵统计全部生成样本，含误拒答")
  void rejectionMatrixCoversAllGenerationSamples() {
    List<Map<String, Object>> results = List.of(
        sample("NO_RESULT", true, true, false, null, 1.0, true),     // tp
        sample("ANSWERED", true, true, false, null, 1.0, false),    // fn
        sample("NO_RESULT", false, true, true, 1, 1.0, true),       // fp（站内误拒答）
        sample("ANSWERED", false, true, true, 1, 1.0, false),       // tn
        sample("RETRIEVED", false, false, true, 1, 1.0, false));    // 非生成样本不计入

    Map<String, Object> rejection = RagEvalMetrics.businessRejectionMetrics(results);

    assertThat(rejection.get("tp")).isEqualTo(1);
    assertThat(rejection.get("fn")).isEqualTo(1);
    assertThat(rejection.get("fp")).isEqualTo(1);
    assertThat(rejection.get("tn")).isEqualTo(1);
    assertThat((Double) rejection.get("accuracy")).isEqualTo(0.5);
    assertThat((Double) rejection.get("f1")).isEqualTo(0.5);
  }

  @Test
  @DisplayName("HARNESS_ERROR 样本被排除并单独计数")
  void harnessErrorsExcluded() {
    List<Map<String, Object>> results = List.of(
        sample("RETRIEVED", false, false, true, 1, 1.0, false),
        sample("HARNESS_ERROR", false, true, null, null, 0.0, false));

    Map<String, Object> metrics = RagEvalMetrics.metricsOf(results);

    assertThat(metrics.get("harnessErrorCount")).isEqualTo(1);
    assertThat(metrics.get("samples")).isEqualTo(2);
    assertThat(metrics.get("MRR")).isEqualTo(1.0);
  }

  @Test
  @DisplayName("分阶段耗时按生成子集与检索子集分别输出")
  void stagePercentilesSplit() {
    Map<String, Object> retrieval = sample("RETRIEVED", false, false, true, 1, 1.0, false);
    retrieval.put("generationMs", 90000L);
    retrieval.put("totalMs", 100000L);
    List<Map<String, Object>> results = List.of(
        retrieval,
        sample("ANSWERED", false, true, true, 1, 1.0, false));

    Map<String, Object> metrics = RagEvalMetrics.metricsOf(results);

    // 检索耗时在两个样本上都输出；生成与端到端只在生成子集上输出
    assertThat(metrics).containsKeys("retrievalMsP50", "retrievalMsP95", "rewriteMsP50");
    assertThat(metrics).containsEntry("retrievalSamples", 2)
        .containsEntry("rewriteSamples", 2)
        .containsEntry("generationSamples", 1)
        .containsEntry("endToEndSamples", 1)
        .containsEntry("generationMsP50", 5000L)
        .containsEntry("endToEndMsP50", 5200L);
  }

  @Test
  @DisplayName("无检索结果的拒答仅计入端到端耗时，模型实际拒答仍计入生成耗时")
  void generationLatencyCountsOnlyActualModelCalls() {
    var noHit = sample("NO_RESULT", true, true, false, null, 1.0, true);
    noHit.put("retrievedDocs", List.of());
    noHit.put("generationMs", 0L);
    var modelRefusal = sample("NO_RESULT", true, true, false, null, 1.0, true);
    modelRefusal.put("retrievedDocs", List.of(Map.of("rank", 1)));
    modelRefusal.put("generationMs", 0L); // 毫秒取整后为零，模型仍然执行过
    var answered = sample("ANSWERED", false, true, true, 1, 1.0, false);
    var rows = List.of(noHit, modelRefusal, answered);

    assertThat(RagEvalMetrics.metricsOf(rows))
        .containsEntry("generationSamples", 2)
        .containsEntry("generationMsP50", 5000L)
        .containsEntry("endToEndSamples", 3);
    assertThat(RagEvalMetrics.metricsOf(List.of(noHit)))
        .containsEntry("generationSamples", 0)
        .doesNotContainKey("generationMsP50");
    assertThat(RagEvalMetrics.businessRejectionMetrics(rows)).containsEntry("tp", 2);
  }

  @Test
  @DisplayName("改写与多次查询独立计数，环境失败不进入有效统计")
  void countsRewriteAndMultipleQueriesFromSampleFields() {
    Map<String, Object> changed = sample("ANSWERED", false, true, true, 1, 1.0, false);
    changed.put("question", "原问题");
    changed.put("rewrittenQuestion", "改写问题");
    changed.put("attemptedQueries", List.of("改写问题", "原问题"));
    Map<String, Object> unchanged = sample("RETRIEVED", false, false, true, 1, 1.0, false);
    unchanged.put("question", "原问题");
    unchanged.put("rewrittenQuestion", "原问题");
    unchanged.put("attemptedQueries", List.of("原问题"));
    Map<String, Object> failed = sample("HARNESS_ERROR", true, true, null, null, 0, false);
    failed.put("question", "失败问题");
    failed.put("rewrittenQuestion", "失败改写");
    failed.put("attemptedQueries", List.of("失败改写", "失败问题"));
    List<Map<String, Object>> results = List.of(changed, unchanged, failed);

    assertThat(RagEvalMetrics.metricsOf(results))
        .containsEntry("samples", 3)
        .containsEntry("validSamples", 2)
        .containsEntry("inScope", 2)
        .containsEntry("harnessErrorCount", 1)
        .containsEntry("rewriteChangedSamples", 1L)
        .containsEntry("multiQuerySamples", 1L)
        .containsEntry("generationSamples", 1);
    assertThat(RagEvalMetrics.businessRejectionMetrics(results)).containsEntry("samples", 1);
  }

  @Test
  @DisplayName("没有生成样本时报告零样本数，不伪造生成耗时")
  void noGenerationLatencyWithoutGenerationSamples() {
    Map<String, Object> metrics = RagEvalMetrics.metricsOf(List.of(
        sample("RETRIEVED", false, false, true, 1, 1.0, false)));

    assertThat(metrics).containsEntry("generationSamples", 0)
        .containsEntry("endToEndSamples", 0)
        .doesNotContainKeys("generationMsP50", "generationMsP95", "endToEndMsP50");
  }

  @Test
  @DisplayName("ERROR、环境错误、取消和未知终态不污染质量、拒答及成功耗时")
  void failedExecutionsAreExcludedFromEveryQualityDenominator() {
    Map<String, Object> success = sample("ANSWERED", false, true, true, 1, 1, false);
    List<Map<String, Object>> failures = List.of(
        sample("ERROR", false, true, false, null, 0, false),
        sample("HARNESS_ERROR", true, true, false, null, 0, false),
        sample("CANCELLED", true, true, false, null, 0, true),
        sample("UNKNOWN", false, true, false, null, 0, false));
    failures.forEach(s -> {
      s.put("retrievalMs", 90000L);
      s.put("generationMs", 90000L);
      s.put("totalMs", 100000L);
    });
    List<Map<String, Object>> results = new ArrayList<>(failures);
    results.add(success);

    assertThat(RagEvalMetrics.metricsOf(results))
        .containsEntry("samples", 5).containsEntry("validSamples", 1)
        .containsEntry("executionSuccessRate", 0.2)
        .containsEntry("executionFailureCount", 4)
        .containsEntry("errorCount", 1).containsEntry("harnessErrorCount", 1)
        .containsEntry("cancelledCount", 1).containsEntry("invalidOutcomeCount", 1)
        .containsEntry("Hit@K(%)", 100.0).containsEntry("MRR", 1.0)
        .containsEntry("EvidenceRecall@K", 1.0)
        .containsEntry("retrievalMsP95", 100L).containsEntry("generationMsP95", 5000L)
        .containsEntry("failedExecutionSamples", 4)
        .containsEntry("failedExecutionMsP95", 100000L);
    assertThat(RagEvalMetrics.businessRejectionMetrics(results))
        .containsEntry("tn", 1).containsEntry("fn", 0).containsEntry("fp", 0)
        .containsEntry("samples", 1).containsEntry("requestedSamples", 5)
        .containsEntry("excludedExecutionSamples", 4).containsEntry("overallCoverage", 0.2);
    assertThat(RagEvalMetrics.semanticRejectionMetrics(results))
        .containsEntry("samples", 0).containsEntry("pendingSamples", 1)
        .containsEntry("excludedExecutionSamples", 4).containsEntry("accuracy", null);
    assertThatThrownBy(() -> RagEvalMetrics.requireSuccessfulExecution(results))
        .isInstanceOf(AssertionError.class).hasMessageContaining("4/5");
  }

  @Test
  @DisplayName("全部失败或零样本时质量未定义，不产生 TN 或伪造零分")
  void allFailuresAndEmptyPopulationHaveNoQualityScore() {
    for (List<Map<String, Object>> results : List.of(
        List.of(sample("ERROR", false, true, false, null, 0, false)),
        List.<Map<String, Object>>of())) {
      assertThat(RagEvalMetrics.metricsOf(results))
          .containsEntry("validSamples", 0).containsEntry("inScope", 0)
          .containsEntry("Hit@K(%)", null).containsEntry("MRR", null)
          .containsEntry("EvidenceRecall@K", null)
          .doesNotContainKeys("generationMsP50", "retrievalMsP95");
      assertThat(RagEvalMetrics.businessRejectionMetrics(results))
          .containsEntry("samples", 0).containsEntry("tn", 0)
          .containsEntry("accuracy", null).containsEntry("precision", null)
          .containsEntry("recall", null).containsEntry("f1", null);
      assertThatThrownBy(() -> RagEvalMetrics.requireSuccessfulExecution(results))
          .isInstanceOf(AssertionError.class);
    }
  }

  @Test
  @DisplayName("按执行模式校验终态，业务拒答不能从旧 predictedReject 字段推断")
  void terminalStatusIsValidatedForTheExecutionMode() {
    Map<String, Object> wrongMode = sample("RETRIEVED", false, true, true, 1, 1, false);
    Map<String, Object> missing = sample(null, false, true, true, 1, 1, false);
    Map<String, Object> answered = sample("ANSWERED", true, true, true, 1, 1, false);
    answered.put("predictedReject", true);
    assertThat(RagEvalMetrics.isSuccessful(wrongMode)).isFalse();
    assertThat(RagEvalMetrics.isSuccessful(missing)).isFalse();
    assertThat(RagEvalMetrics.businessRejectionMetrics(List.of(answered)))
        .containsEntry("fn", 1).containsEntry("tp", 0).containsEntry("precision", null)
        .containsEntry("f1", 0.0);
    RagEvalMetrics.requireSuccessfulExecution(List.of(answered));
  }
}
