package interview.guide.rag;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("阶段 C 真实分块与历史检索归因回归")
@SuppressWarnings("unchecked")
class RagRetrievalDiagnosticsTest {
  private static Map<String, Object> report;

  @BeforeAll
  static void reconstruct() throws IOException {
    report = RagRetrievalDiagnostics.buildReport();
  }

  @Test
  @DisplayName("全部历史召回哈希均可唯一重建，冻结取证材料可从生产分块器重放")
  void reconstructFrozenEvidence() throws IOException {
    var mapper = new ObjectMapper();
    assertThat(mapper.readTree(mapper.writeValueAsString(report))).isEqualTo(mapper.readTree(
        RagRetrievalDiagnostics.resource("retrieval-c/retrieval-diagnostics.json")));
    assertThat(rows().stream().mapToInt(row -> List.of("baseline", "v3").stream()
        .mapToInt(run -> ((List<?>) ((Map<?, ?>) row.get(run)).get("retrieved")).size()).sum()).sum())
        .isEqualTo(656);
  }

  @Test
  @DisplayName("旧基线按当前 MRR 公式重算，不能将历史公式差异当收益")
  void comparableMetrics() {
    assertThat((Map<String, Object>) report.get("baselineRescoredMetrics"))
        .containsEntry("Hit@K(%)", 96.875).containsEntry("MRR", 0.7026)
        .containsEntry("EvidenceRecall@K", 0.9531);
    assertThat((Map<String, Object>) report.get("v3RescoredMetrics"))
        .containsEntry("Hit@K(%)", 87.5).containsEntry("MRR", 0.7066)
        .containsEntry("EvidenceRecall@K", 0.8281);
  }

  @Test
  @DisplayName("六组关注样本的丢失证据完整存在于 chunk，归因为未召回而非断锚点")
  void missingAnchorsAreNotSplit() {
    for (String id : List.of("fact-03", "para-02", "ctx-04", "fact-09", "chunk-03", "chunk-04")) {
      var row = rows().stream().filter(s -> id.equals(s.get("id"))).findFirst().orElseThrow();
      var evidence = (List<Map<String, Object>>) ((Map<?, ?>) row.get("v3")).get("evidence");
      assertThat(evidence).anySatisfy(e -> assertThat(e).containsEntry("classification", "COMPLETE_CHUNK_NOT_RETRIEVED"));
      for (var anchor : evidence) {
        assertThat(anchor).containsEntry("normalizedSourceContains", true);
        assertThat((List<?>) anchor.get("completeChunkIndexes")).isNotEmpty();
        assertThat((List<?>) anchor.get("spanningChunkIndexes")).isEmpty();
      }
    }
  }

  @Test
  @DisplayName("固定当前语料只修换行，全部 43 个锚点仍完整存在但不能据此预测召回指标")
  void fixedSplitterRetainsAllAnchors() {
    int count = 0;
    for (var row : rows()) {
      for (var anchor : (List<Map<String, Object>>) row.get("newlineFixedCoverage")) {
        assertThat((List<?>) anchor.get("completeChunkIndexes")).as("%s", anchor.get("id")).isNotEmpty();
        count++;
      }
    }
    assertThat(count).isEqualTo(43);
    assertThat(report).doesNotContainKey("newlineFixedRetrievalMetrics");
    var scenarios = (Map<String, Map<String, Object>>) report.get("scenarios");
    assertThat((List<Integer>) scenarios.get("v3").get("effectiveCodePoints")).contains(92).doesNotContain(10);
    assertThat((List<Integer>) scenarios.get("newline-fixed").get("effectiveCodePoints")).contains(10).doesNotContain(92);
    assertThat(scenarios.get("v3").get("fixtures"))
        .isNotEqualTo(scenarios.get("newline-fixed").get("fixtures"));
  }

  @Test
  @DisplayName("归一化匹配、跨块锚点与源文缺失分别记录，不跨块拼接偷改 v1 得分")
  void boundaryAndNormalizationEvidence() {
    var sample = new RagEvalSample("test", "q", List.of(), "fixture",
        List.of(new RagEvalSample.Evidence("boundary", "甲乙丙丁"),
            new RagEvalSample.Evidence("markdown", "Redis缓存"),
            new RagEvalSample.Evidence("missing", "缺失")), false, List.of(), "dev", false);
    var rows = RagRetrievalDiagnostics.coverage(sample,
        new RagRetrievalDiagnostics.Corpus("甲乙丙丁 **Redis** 缓存", List.of("甲乙", "丙丁 **Redis** 缓存")));
    assertThat(rows.getFirst()).containsEntry("normalizedSourceContains", true)
        .containsEntry("completeChunkIndexes", List.of()).containsEntry("spanningChunkIndexes", List.of(0, 1));
    assertThat(rows.get(1)).containsEntry("rawSourceContains", false)
        .containsEntry("normalizedSourceContains", true).containsEntry("completeChunkIndexes", List.of(1));
    assertThat(rows.get(2)).containsEntry("normalizedSourceContains", false)
        .containsEntry("completeChunkIndexes", List.of()).containsEntry("spanningChunkIndexes", List.of());
  }

  private static List<Map<String, Object>> rows() {
    return (List<Map<String, Object>>) report.get("samples");
  }
}
