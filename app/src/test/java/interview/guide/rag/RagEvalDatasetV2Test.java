package interview.guide.rag;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("数据 v2 的可答性、人工确认与 v1 兼容")
@SuppressWarnings("unchecked")
class RagEvalDatasetV2Test {
  private static final ObjectMapper MAPPER = new ObjectMapper();
  @TempDir Path directory;

  @Test
  @DisplayName("v2 保留原 40 题与分组，32 FULL、1 PARTIAL、7 NONE 都是待人工确认的草案")
  void migrationAndDraftProvenance() throws IOException {
    var v1 = RagEvalDataset.load("rag-eval/dataset-v1.jsonl");
    var v2 = RagHumanReviewTest.dataset();
    assertThat(v2).hasSize(40);
    assertThat(v2.stream().filter(s -> "FULL".equals(RagEvalDataset.answerability(s)))).hasSize(32);
    assertThat(v2.stream().filter(s -> "PARTIAL".equals(RagEvalDataset.answerability(s)))).hasSize(1);
    assertThat(v2.stream().filter(s -> "NONE".equals(RagEvalDataset.answerability(s)))).hasSize(7);
    for (int i = 0; i < v1.size(); i++) {
      for (String key : List.of("id", "question", "history", "fixture", "split", "shouldReject", "evaluateGeneration")) {
        assertThat(v2.get(i).get(key)).as("%s/%s", v1.get(i).get("id"), key).isEqualTo(v1.get(i).get(key));
      }
      var assessment = (Map<String, Object>) v2.get(i).get("assessment");
      assertThat(assessment).containsEntry("status", "PENDING").containsEntry("authorType", "AI_DRAFT")
          .containsEntry("reviewer", null).containsEntry("reviewedAt", null);
      assertThat(RagEvalDataset.confirmed(v2.get(i))).isFalse();
      String fixture = RagEvalSample.normalize(RagEvalDataset.read("rag-eval/fixtures/" + v2.get(i).get("fixture")));
      for (var point : (List<Map<String, Object>>) assessment.get("keyPoints")) {
        assertThat(fixture).contains(RagEvalSample.normalize((String) point.get("sourceQuote")));
      }
    }
    var netty = v2.stream().filter(s -> "oos-04".equals(s.get("id"))).findFirst().orElseThrow();
    assertThat((List<?>) netty.get("expectedEvidence")).hasSize(1);
    assertThat(v1.get(35).get("expectedEvidence")).isEqualTo(List.of());
  }

  @Test
  @DisplayName("v2 待确认标签不进入检索或二元拒答质量，失败仍单列")
  void pendingLabelsDoNotBecomeQualityGroundTruth() throws IOException {
    var rows = results();
    assertThat(RagEvalMetrics.metricsOf(rows)).containsEntry("inScope", 0)
        .containsEntry("Hit@K(%)", null).containsEntry("MRR", null)
        .containsEntry("unconfirmedExpectedLabels", 40L);
    assertThat(RagEvalMetrics.businessRejectionMetrics(rows)).containsEntry("samples", 0)
        .containsEntry("unconfirmedExpectedLabels", 18L);
    assertThat(RagEvalDataset.groups(rows)).containsOnlyKeys("FULL", "PARTIAL", "NONE");
    var group = (Map<String, Object>) RagEvalDataset.groups(rows).get("PARTIAL");
    assertThat(group).containsEntry("proposedSamples", 1).containsEntry("confirmedSamples", 0L);
  }

  @Test
  @DisplayName("人工确认后 FULL/NONE 可入二元矩阵，PARTIAL 单列；ERROR 仍排除")
  void confirmedPartialDoesNotBecomeBinaryRefusal() throws IOException {
    var rows = results();
    for (var row : rows) {
      var a = (Map<String, Object>) row.get("assessment");
      a.put("status", "REVIEWED");
      a.put("reviewerType", "HUMAN");
      a.put("reviewer", "synthetic-test-reviewer");
      a.put("reviewedAt", "2026-10-19T10:00:00Z");
    }
    assertThat(RagEvalMetrics.businessRejectionMetrics(rows)).containsEntry("samples", 17)
        .containsEntry("partialExcludedFromBinary", 1L);
    assertThat(RagEvalMetrics.metricsOf(rows)).containsEntry("inScope", 33);
    rows.getFirst().put("outcome", "ERROR");
    assertThat(RagEvalMetrics.metricsOf(rows)).containsEntry("inScope", 32).containsEntry("executionFailureCount", 1);
    assertThat(RagEvalMetrics.businessRejectionMetrics(rows)).containsEntry("samples", 16);
  }

  @ParameterizedTest
  @ValueSource(strings = {"status", "answerability", "rubricVersion", "rationale", "keyPoints"})
  @DisplayName("非法数据字段不能进入真实评测入口")
  void invalidSchema(String key) throws IOException {
    var data = RagHumanReviewTest.dataset();
    ((Map<String, Object>) data.getFirst().get("assessment")).put(key, "");
    Path path = writeDataset(data, "invalid.jsonl");
    assertThatThrownBy(() -> RagEvalDataset.load(path.toString())).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("重复 ID、混用版本或删除 v2 复核状态明确失败")
  void duplicateAndMixedVersions() throws IOException {
    var data = RagHumanReviewTest.dataset();
    data.set(1, data.getFirst());
    Path duplicates = writeDataset(data, "duplicates.jsonl");
    assertThatThrownBy(() -> RagEvalDataset.load(duplicates.toString())).isInstanceOf(IllegalArgumentException.class);
    data = RagHumanReviewTest.dataset();
    data.getFirst().remove("assessment");
    Path mixed = writeDataset(data, "mixed.jsonl");
    assertThatThrownBy(() -> RagEvalDataset.load(mixed.toString())).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> RagEvalDataset.resourceName("../v2")).isInstanceOf(IllegalArgumentException.class);
    assertThat(RagEvalDataset.resourceName("v1")).isEqualTo("rag-eval/dataset-v1.jsonl");
    assertThat(RagEvalDataset.resourceName("v2")).isEqualTo("rag-eval/dataset-v2.jsonl");
  }

  @Test
  @DisplayName("数据复核导入绑定源哈希、拒绝模型身份，另存 JSONL 可直接由评测入口加载")
  void humanDatasetImport() throws IOException {
    var data = RagHumanReviewTest.dataset();
    String before = MAPPER.writeValueAsString(data);
    var annotations = RagDatasetReview.template(data);
    var reviews = (List<Map<String, Object>>) annotations.get("reviews");
    var a = (Map<String, Object>) reviews.getFirst().get("assessment");
    a.put("status", "REVIEWED");
    a.put("reviewerType", "AI_DRAFT");
    a.put("reviewer", "model");
    a.put("reviewedAt", "2026-10-19T10:00:00Z");
    assertThatThrownBy(() -> RagDatasetReview.apply(data, annotations)).isInstanceOf(IllegalArgumentException.class);
    a.put("reviewerType", "HUMAN");
    a.put("reviewer", "synthetic-test-reviewer");
    var updated = RagDatasetReview.apply(data, annotations);
    assertThat(RagEvalDataset.confirmed(updated.getFirst())).isTrue();
    assertThat(updated.stream().filter(RagEvalDataset::confirmed)).hasSize(1);
    assertThat(MAPPER.writeValueAsString(data)).isEqualTo(before);
    Path file = directory.resolve("annotations.json");
    MAPPER.writeValue(file.toFile(), annotations);
    Path output = directory.resolve("output");
    RagDatasetReview.main(new String[]{"import", "rag-eval/dataset-v2.jsonl", file.toString(), output.toString()});
    try (var files = Files.list(output)) {
      var written = files.toList();
      assertThat(written).hasSize(1);
      assertThat(RagEvalDataset.load(written.getFirst().toString())).hasSize(40);
    }
  }

  @Test
  @DisplayName("数据标签过期、证据虚构、PENDING 偷改草稿时整批失败且不写文件")
  void invalidDatasetAnnotationsLeaveNoOutput() throws IOException {
    var data = RagHumanReviewTest.dataset();
    var annotations = RagDatasetReview.template(data);
    var review = ((List<Map<String, Object>>) annotations.get("reviews")).getFirst();
    review.put("sampleSha256", "wrong");
    Path file = directory.resolve("bad.json");
    MAPPER.writeValue(file.toFile(), annotations);
    Path output = directory.resolve("output");
    assertThatThrownBy(() -> RagDatasetReview.main(new String[]{"import", "rag-eval/dataset-v2.jsonl", file.toString(), output.toString()}))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(output).doesNotExist();
    review.put("sampleSha256", RagHumanReview.hash(data.getFirst()));
    var a = (Map<String, Object>) review.get("assessment");
    a.put("rationale", "未经过人类确认的改变");
    assertThatThrownBy(() -> RagDatasetReview.apply(data, annotations)).isInstanceOf(IllegalArgumentException.class);
    a.put("status", "REVIEWED");
    a.put("reviewerType", "HUMAN");
    a.put("reviewer", "synthetic-test-reviewer");
    a.put("reviewedAt", "2026-10-19T10:00:00Z");
    ((List<Map<String, Object>>) a.get("keyPoints")).getFirst().put("sourceQuote", "fixture 中没有的证据");
    assertThatThrownBy(() -> RagDatasetReview.apply(data, annotations)).isInstanceOf(IllegalArgumentException.class);
  }

  @ParameterizedTest
  @ValueSource(strings = {"quote", "evidence", "fixtureSha256"})
  @DisplayName("直接加载文件不能绕过 fixture 版本或证据出处校验")
  void directFileCannotBypassSourceValidation(String field) throws IOException {
    var data = RagHumanReviewTest.dataset();
    var row = data.getFirst();
    if (field.equals("quote")) {
      var points = (List<Map<String, Object>>) ((Map<?, ?>) row.get("assessment")).get("keyPoints");
      points.getFirst().put("sourceQuote", "不存在的依据");
    } else if (field.equals("evidence")) {
      ((List<Map<String, Object>>) row.get("expectedEvidence")).getFirst().put("text", "不存在的依据");
    } else {
      row.put("fixtureSha256", "stale");
    }
    Path file = writeDataset(data, "direct.jsonl");
    assertThatThrownBy(() -> RagEvalDataset.load(file.toString())).isInstanceOf(IllegalArgumentException.class);
  }

  private List<Map<String, Object>> results() throws IOException {
    List<Map<String, Object>> results = new ArrayList<>();
    for (var row : RagHumanReviewTest.dataset()) {
      var result = new LinkedHashMap<>(row);
      result.put("outcome", Boolean.TRUE.equals(row.get("evaluateGeneration")) ? "ANSWERED" : "RETRIEVED");
      result.put("hit", true);
      result.put("firstHitRank", 1);
      result.put("evidenceRecall", 1.0);
      result.put("answer", "测试用答案");
      result.put("semanticRejectionReview", Boolean.TRUE.equals(row.get("evaluateGeneration"))
          ? RagRejectionReview.pending(result) : null);
      results.add(result);
    }
    return results;
  }

  private Path writeDataset(List<Map<String, Object>> rows, String file) throws IOException {
    Path path = directory.resolve(file);
    Files.writeString(path, String.join("\n", rows.stream().map(MAPPER::writeValueAsString).toList()));
    return path;
  }
}
