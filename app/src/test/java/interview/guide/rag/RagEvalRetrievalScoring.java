package interview.guide.rag;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 从完整召回文本重算，不把旧 firstHitRank 或 excerpt 当作统一评分依据。 */
public final class RagEvalRetrievalScoring {
  private RagEvalRetrievalScoring() {
  }

  @SuppressWarnings("unchecked")
  static Map<String, Map<String, Object>> index(Map<String, Object> report) {
    Map<String, Map<String, Object>> rows = RagEvalComparison.index(report);
    try {
      String archivedText = RagEvalDataset.read("rag-eval/" + RagRetrievalDiagnostics.BASELINE);
      Map<String, Object> archived = RagEvalComparison.read("rag-eval/" + RagRetrievalDiagnostics.BASELINE);
      if (RagHumanReview.hash(report).equals(RagHumanReview.hash(archived))) {
        Map<String, Object> diagnostics = RagEvalComparison.read("rag-eval/retrieval-c/retrieval-diagnostics.json");
        if (!RagEvalDataset.sha256(archivedText).equals(diagnostics.get("baselineReportSha256"))) {
          throw new IllegalArgumentException("C 的重建证据与历史报告哈希不匹配");
        }
        Map<String, Object> scenarios = (Map<String, Object>) diagnostics.get("scenarios");
        Map<String, Object> fixtures = (Map<String, Object>) ((Map<?, ?>) scenarios.get("baseline")).get("fixtures");
        for (var definition : RagEvalDataset.load("rag-eval/dataset-v1.jsonl")) {
          var row = rows.get(definition.get("id"));
          definition.forEach(row::putIfAbsent);
          List<Map<String, Object>> chunks = (List<Map<String, Object>>) ((Map<?, ?>) fixtures.get(definition.get("fixture"))).get("chunks");
          List<Map<String, Object>> rebuilt = new ArrayList<>();
          for (var doc : (List<Map<String, Object>>) row.get("retrievedDocs")) {
            List<Map<String, Object>> matches = chunks.stream().filter(c -> RagEvalDataset.sha256((String) c.get("text"))
                .substring(0, 16).equals(doc.get("contentHash"))).toList();
            if (matches.size() != 1) {
              throw new IllegalArgumentException("不能唯一重建历史召回");
            }
            var copy = new LinkedHashMap<>(doc);
            copy.put("text", matches.getFirst().get("text"));
            rebuilt.add(copy);
          }
          row.put("retrievedDocs", rebuilt);
          row.put("retrievalScoringSource", "HASH_BOUND_STAGE_C_RECONSTRUCTION");
        }
      }
    } catch (IOException e) {
      throw new IllegalStateException("无法读取冻结检索证据", e);
    }
    for (var row : rows.values()) {
      row.putIfAbsent("retrievalScoringSource", "FULL_RETRIEVED_TEXT");
      row.put("hit", null);
      row.put("firstHitRank", null);
      row.put("evidenceRecall", null);
      row.put("retrievalScoringStatus", "UNEVALUATED");
      if (!RagEvalMetrics.isSuccessful(row)) {
        continue;
      }
      if (!(row.get("expectedEvidence") instanceof List<?> anchors) || anchors.isEmpty()) {
        continue;
      }
      if (!(row.get("retrievedDocs") instanceof List<?> docs)
          || docs.stream().anyMatch(d -> !(d instanceof Map<?, ?> m) || !(m.get("text") instanceof String)
              || !(m.get("rank") instanceof Number n) || n.intValue() < 1 || n.doubleValue() != n.intValue())
          || new HashSet<>(docs.stream().map(d -> ((Map<?, ?>) d).get("rank")).toList()).size() != docs.size()) {
        continue;
      }
      int hits = 0;
      Integer first = null;
      boolean valid = true;
      for (Object raw : anchors) {
        if (!(raw instanceof Map<?, ?> anchor) || !(anchor.get("text") instanceof String text) || text.isBlank()) {
          valid = false;
          break;
        }
        Integer rank = null;
        for (Object item : docs) {
          Map<?, ?> doc = (Map<?, ?>) item;
          if (RagEvalSample.normalize((String) doc.get("text")).contains(RagEvalSample.normalize(text))) {
            int value = ((Number) doc.get("rank")).intValue();
            rank = rank == null ? value : Math.min(rank, value);
          }
        }
        if (rank != null) {
          hits++;
          first = first == null ? rank : Math.min(first, rank);
        }
      }
      if (valid) {
        row.put("hit", hits > 0);
        row.put("firstHitRank", first);
        row.put("evidenceRecall", (double) hits / anchors.size());
        row.put("retrievalScoringStatus", "SCORED");
      }
    }
    return rows;
  }

  static Map<String, Object> metrics(List<Map<String, Object>> rows) {
    Map<String, Object> metrics = RagEvalMetrics.metricsOf(rows);
    long required = rows.stream().filter(RagEvalMetrics::isSuccessful).filter(RagEvalDataset::confirmed)
        .filter(s -> !RagEvalDataset.expectedReject(s)).count();
    long scored = rows.stream().filter(RagEvalMetrics::isSuccessful).filter(RagEvalDataset::confirmed)
        .filter(s -> !RagEvalDataset.expectedReject(s)).filter(s -> "SCORED".equals(s.get("retrievalScoringStatus"))).count();
    metrics.put("retrievalScoredSamples", scored);
    metrics.put("retrievalScoringCoverage", required == 0 ? null : (double) scored / required);
    if (scored < required) {
      metrics.put("Hit@K(%)", null);
      metrics.put("EvidenceRecall@K", null);
      metrics.put("MRR", null);
    }
    return metrics;
  }
}
