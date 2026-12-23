package interview.guide.rag;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** 离线评测统计：执行覆盖率、业务拒答和独立语义拒答使用不同口径。 */
public final class RagEvalMetrics {

  public static final String EVALUATOR_VERSION = "rag-eval-v3";

  private RagEvalMetrics() {
  }

  /** 只接受该执行模式下的成功终态，未知或缺失状态不能当作成功。 */
  public static boolean isSuccessful(Map<String, Object> sample) {
    Object outcome = sample.get("outcome");
    return "NO_RESULT".equals(outcome)
        || (Boolean.TRUE.equals(sample.get("evaluateGeneration"))
            ? "ANSWERED".equals(outcome) : "RETRIEVED".equals(outcome));
  }

  public static boolean isGenerated(Map<String, Object> sample) {
    return Boolean.TRUE.equals(sample.get("evaluateGeneration")) && isSuccessful(sample);
  }

  /** 保存报告后由付费任务调用；不把执行失败伪装成完成了一轮质量评测。 */
  public static void requireSuccessfulExecution(List<Map<String, Object>> samples) {
    long failures = samples.stream().filter(s -> !isSuccessful(s)).count();
    if (failures > 0 || samples.isEmpty()) {
      throw new AssertionError("RAG 测评执行不完整：" + failures + "/" + samples.size()
          + " 条失败或无有效终态；请查看已保存的报告");
    }
  }

  public static Map<String, Object> metricsOf(List<Map<String, Object>> results) {
    Map<String, Object> m = new LinkedHashMap<>();
    List<Map<String, Object>> valid = results.stream().filter(RagEvalMetrics::isSuccessful).toList();
    List<Map<String, Object>> failed = results.stream().filter(s -> !isSuccessful(s)).toList();
    m.put("samples", results.size());
    m.put("validSamples", valid.size());
    m.put("executionFailureCount", failed.size());
    m.put("executionSuccessRate", ratio(valid.size(), results.size()));
    m.put("harnessErrorCount", countOutcome(failed, "HARNESS_ERROR"));
    m.put("errorCount", countOutcome(failed, "ERROR"));
    int cancelled = countOutcome(failed, "CANCEL") + countOutcome(failed, "CANCELLED");
    m.put("cancelledCount", cancelled);
    m.put("invalidOutcomeCount", failed.size() - countOutcome(failed, "HARNESS_ERROR")
        - countOutcome(failed, "ERROR") - cancelled);
    m.put("rewriteChangedSamples", valid.stream()
        .filter(r -> r.get("question") instanceof String original
            && r.get("rewrittenQuestion") instanceof String rewritten
            && !original.equals(rewritten)).count());
    m.put("multiQuerySamples", valid.stream()
        .filter(r -> r.get("attemptedQueries") instanceof List<?> queries
            && queries.size() > 1).count());
    List<Map<String, Object>> inScope = valid.stream()
        .filter(RagEvalDataset::confirmed)
        .filter(r -> !RagEvalDataset.expectedReject(r)).toList();
    m.put("inScope", inScope.size());
    if (results.stream().anyMatch(r -> r.containsKey("assessment"))) {
      m.put("unconfirmedExpectedLabels", results.stream().filter(r -> !RagEvalDataset.confirmed(r)).count());
    }
    m.put("Hit@K(%)", inScope.isEmpty() ? null : round(100.0 * inScope.stream()
        .filter(r -> Boolean.TRUE.equals(r.get("hit"))).count() / inScope.size()));
    m.put("MRR", inScope.isEmpty() ? null : round(inScope.stream()
        .mapToDouble(r -> r.get("firstHitRank") instanceof Number rank
            && rank.intValue() > 0 ? 1.0 / rank.intValue() : 0.0).average().orElse(0)));
    m.put("EvidenceRecall@K", inScope.isEmpty() ? null : round(inScope.stream()
        .mapToDouble(r -> r.get("evidenceRecall") instanceof Number n ? n.doubleValue() : 0)
        .average().orElse(0)));
    putStagePercentiles(m, "retrieval", valid, "retrievalMs");
    putStagePercentiles(m, "rewrite", valid, "rewriteMs");
    List<Map<String, Object>> completedAnswers = valid.stream()
        .filter(RagEvalMetrics::isGenerated).toList();
    List<Map<String, Object>> modelCalls = completedAnswers.stream()
        .filter(RagEvalMetrics::reachedGeneration).toList();
    putStagePercentiles(m, "generation", modelCalls, "generationMs");
    putStagePercentiles(m, "endToEnd", completedAnswers, "totalMs");
    // 失败耗时保留为独立分布，不进入成功样本的耗时分位数。
    putStagePercentiles(m, "failedExecution", failed, "totalMs");
    return m;
  }

  public static Map<String, Object> businessRejectionMetrics(List<Map<String, Object>> results) {
    ConfusionMatrix matrix = new ConfusionMatrix();
    List<Map<String, Object>> eligible = results.stream().filter(RagEvalMetrics::isGenerated).toList();
    eligible.stream().filter(RagEvalDataset::binaryEligible)
        .forEach(s -> matrix.add(RagEvalDataset.expectedReject(s),
        "NO_RESULT".equals(s.get("outcome"))));
    Map<String, Object> metrics = matrix.metrics();
    metrics.putAll(coverage(results, eligible.size(), matrix.size()));
    return metrics;
  }

  public static Map<String, Object> semanticRejectionMetrics(List<Map<String, Object>> results) {
    ConfusionMatrix matrix = new ConfusionMatrix();
    int eligible = 0;
    int pending = 0;
    int unsure = 0;
    int invalid = 0;
    int reviewed = 0;
    List<String> mismatches = new ArrayList<>();
    for (Map<String, Object> sample : results) {
      if (!isGenerated(sample)) {
        continue;
      }
      eligible++;
      Object raw = sample.get("semanticRejectionReview");
      if (raw == null) {
        pending++;
        continue;
      }
      try {
        Map<String, Object> review = RagRejectionReview.checkedReview(sample, raw);
        switch ((String) review.get("status")) {
          case "PENDING" -> pending++;
          case "UNSURE" -> unsure++;
          case "REVIEWED" -> {
            reviewed++;
            boolean rejected = (Boolean) review.get("rejected");
            if (RagEvalDataset.binaryEligible(sample)) {
              matrix.add(RagEvalDataset.expectedReject(sample), rejected);
            }
            if (rejected != "NO_RESULT".equals(sample.get("outcome"))) {
              mismatches.add((String) sample.get("id"));
            }
          }
          default -> throw new IllegalArgumentException("未知语义复核状态");
        }
      } catch (IllegalArgumentException e) {
        // 损坏/过期的复核不作质量判断，独立计数；导入入口会给出具体校验错误。
        invalid++;
      }
    }
    Map<String, Object> metrics = matrix.metrics();
    metrics.putAll(coverage(results, eligible, matrix.size()));
    metrics.put("pendingSamples", pending);
    metrics.put("unsureSamples", unsure);
    metrics.put("invalidReviewSamples", invalid);
    metrics.put("reviewedSemanticSamples", reviewed);
    metrics.put("businessMismatchCount", mismatches.size());
    metrics.put("businessMismatchSampleIds", mismatches);
    return metrics;
  }

  private static Map<String, Object> coverage(List<Map<String, Object>> results,
                                              int eligible, int scored) {
    int requested = (int) results.stream()
        .filter(s -> Boolean.TRUE.equals(s.get("evaluateGeneration"))).count();
    Map<String, Object> metrics = new LinkedHashMap<>();
    metrics.put("requestedSamples", requested);
    metrics.put("eligibleSamples", eligible);
    metrics.put("excludedExecutionSamples", requested - eligible);
    metrics.put("coverage", ratio(scored, eligible));
    metrics.put("overallCoverage", ratio(scored, requested));
    if (results.stream().anyMatch(s -> s.containsKey("assessment"))) {
      metrics.put("unconfirmedExpectedLabels", results.stream().filter(RagEvalMetrics::isGenerated)
          .filter(s -> !RagEvalDataset.confirmed(s)).count());
      metrics.put("partialExcludedFromBinary", results.stream().filter(RagEvalMetrics::isGenerated)
          .filter(RagEvalDataset::confirmed).filter(s -> "PARTIAL".equals(RagEvalDataset.answerability(s))).count());
    }
    return metrics;
  }

  private static int countOutcome(List<Map<String, Object>> results, String outcome) {
    return (int) results.stream().filter(s -> outcome.equals(s.get("outcome"))).count();
  }

  private static final class ConfusionMatrix {
    private int tp;
    private int fn;
    private int fp;
    private int tn;

    void add(boolean actual, boolean predicted) {
      if (actual && predicted) {
        tp++;
      } else if (actual) {
        fn++;
      } else if (predicted) {
        fp++;
      } else {
        tn++;
      }
    }

    int size() {
      return tp + fn + fp + tn;
    }

    Map<String, Object> metrics() {
      Map<String, Object> metrics = new LinkedHashMap<>();
      metrics.put("tp", tp);
      metrics.put("fn", fn);
      metrics.put("fp", fp);
      metrics.put("tn", tn);
      metrics.put("samples", size());
      metrics.put("accuracy", ratio(tp + tn, size()));
      metrics.put("precision", ratio(tp, tp + fp));
      metrics.put("recall", ratio(tp, tp + fn));
      metrics.put("f1", ratio(2 * tp, 2 * tp + fp + fn));
      return metrics;
    }
  }

  private static Double ratio(int numerator, int denominator) {
    return denominator == 0 ? null : round((double) numerator / denominator);
  }

  private static boolean reachedGeneration(Map<String, Object> sample) {
    if ("ANSWERED".equals(sample.get("outcome"))) {
      return true;
    }
    // NO_RESULT 同时用于检索为空时直接返回，以及有上下文时模型作出的拒答。
    if (sample.get("retrievedDocs") instanceof List<?> docs) {
      return !docs.isEmpty();
    }
    // 旧记录可能缺少片段列表，正耗时仍可确认进入过生成阶段。
    return sample.get("generationMs") instanceof Number ms && ms.longValue() > 0;
  }

  private static void putStagePercentiles(Map<String, Object> m, String stage,
                                          List<Map<String, Object>> results, String field) {
    List<Long> values = results.stream().map(r -> r.get(field)).filter(Objects::nonNull)
        .map(v -> ((Number) v).longValue()).sorted().toList();
    m.put(stage + "Samples", values.size());
    if (!values.isEmpty()) {
      m.put(stage + "MsP50", percentile(values, 0.50));
      m.put(stage + "MsP95", percentile(values, 0.95));
    }
  }

  private static long percentile(List<Long> sorted, double p) {
    int index = (int) Math.min(sorted.size() - 1L, Math.round(p * (sorted.size() - 1)));
    return sorted.get(index);
  }

  private static double round(double value) {
    return Math.round(value * 10000) / 10000.0;
  }
}
