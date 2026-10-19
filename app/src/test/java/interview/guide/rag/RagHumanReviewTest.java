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

@DisplayName("阶段 D 分阶段复核材料、绑定与质量分母")
@SuppressWarnings("unchecked")
class RagHumanReviewTest {
  private static final ObjectMapper MAPPER = new ObjectMapper();
  @TempDir Path directory;

  static Map<String, Object> report() throws IOException {
    return MAPPER.readValue(RagRetrievalDiagnostics.resource(RagRetrievalDiagnostics.V3), Map.class);
  }

  static List<Map<String, Object>> dataset() throws IOException {
    return RagEvalDataset.load("rag-eval/dataset-v2.jsonl");
  }

  static List<Map<String, Object>> cases(Map<String, Object> queue) {
    return (List<Map<String, Object>>) queue.get("cases");
  }

  static Map<String, Object> annotation(Map<String, Object> item, String key) {
    return (Map<String, Object>) item.get(key);
  }

  static void reviewed(Map<String, Object> review) {
    review.put("status", "REVIEWED");
    review.put("reviewerType", "HUMAN");
    review.put("reviewer", "synthetic-test-reviewer");
    review.put("reviewedAt", "2026-10-19T10:00:00Z");
    review.put("reason", "仅测试校验流程的虚构标签，不是人工验收结果");
  }

  @Test
  @DisplayName("18 条语义首轮隐藏 ID、预期和业务状态，10 条质量材料独立导出完整上下文")
  void blindMaterialsAndPendingCounts() throws IOException {
    var source = report();
    var semantic = RagHumanReview.queue(source, dataset(), "semantic");
    var quality = RagHumanReview.queue(source, dataset(), "quality");
    assertThat(cases(semantic)).hasSize(18);
    assertThat(cases(quality)).hasSize(10);
    assertThat(MAPPER.writeValueAsString(semantic)).doesNotContain("shouldReject", "outcome",
        "expectedEvidence", "answerability", "keyPoints", "sampleId", "evaluateGeneration", "hitEvidenceIds");
    for (var item : cases(semantic)) {
      assertThat(item.get("caseId")).asString().startsWith("case-");
      var materials = annotation(item, "materials");
      assertThat(materials).containsOnlyKeys("question", "history", "answer", "contexts");
      var actual = RagRejectionReview.samples(source).stream()
          .filter(s -> s.get("question").equals(materials.get("question"))).findFirst().orElseThrow();
      assertThat(materials.get("answer")).isEqualTo(actual.get("answer"));
      assertThat(((List<Map<String, Object>>) materials.get("contexts")).stream().map(c -> c.get("text")).toList())
          .isEqualTo(((List<Map<String, Object>>) actual.get("retrievedDocs")).stream().map(c -> c.get("text")).toList());
      assertThat(item.get("answerSha256")).isEqualTo(RagRejectionReview.pending(actual).get("answerSha256"));
      assertThat(annotation(item, "semantic")).containsEntry("status", "PENDING").containsEntry("rejected", null);
    }
    for (var item : cases(quality)) {
      assertThat(annotation(item, "materials")).containsEntry("keyPointDefinitionStatus", "PENDING");
      assertThat(annotation(item, "faithfulness")).containsEntry("faithful", null);
      assertThat(annotation(item, "completeness")).containsEntry("keyPointsConfirmed", null);
    }
  }

  @Test
  @DisplayName("全 PENDING 合并导入不创造人工标签，两个质量分数均未定义且覆盖率为零")
  void pendingImportDoesNotPretendAcceptance() throws IOException {
    var source = report();
    String before = MAPPER.writeValueAsString(source);
    var data = dataset();
    var updated = RagHumanReview.applyBoth(source, data,
        RagHumanReview.queue(source, data, "semantic"), RagHumanReview.queue(source, data, "quality"));
    assertThat(MAPPER.writeValueAsString(source)).isEqualTo(before);
    assertThat((Map<String, Object>) updated.get("semanticRejection"))
        .containsEntry("pendingSamples", 18).containsEntry("samples", 0).containsEntry("coverage", 0.0);
    for (String dimension : List.of("faithfulness", "completeness")) {
      assertThat((Map<String, Object>) ((Map<?, ?>) updated.get("qualityReviewMetrics")).get(dimension))
          .containsEntry("eligibleSamples", 10).containsEntry("scoredSamples", 0)
          .containsEntry("pendingSamples", 10).containsEntry("score", null).containsEntry("coverage", 0.0);
    }
  }

  @Test
  @DisplayName("忠实度与完整性独立评分，UNSURE 保留空结论并退出质量分母")
  void independentScoresAndUnsure() throws IOException {
    var source = report();
    var data = dataset();
    var queue = RagHumanReview.queue(source, data, "quality");
    var item = cases(queue).stream().filter(c -> annotation(c, "materials").get("question").toString()
        .contains("默认初始容量")).findFirst().orElseThrow();
    var faith = annotation(item, "faithfulness");
    reviewed(faith);
    faith.put("faithful", true);
    var complete = annotation(item, "completeness");
    reviewed(complete);
    complete.put("keyPointsConfirmed", true);
    var points = (List<Map<String, Object>>) annotation(item, "materials").get("keyPoints");
    assertThat(points).hasSize(2); // 扩容规则独立于旧容量锚点。
    complete.put("coveredKeyPointIds", List.of(points.getFirst().get("id")));
    var other = cases(queue).stream().filter(c -> c != item).findFirst().orElseThrow();
    for (String dimension : List.of("faithfulness", "completeness")) {
      reviewed(annotation(other, dimension));
      annotation(other, dimension).put("status", "UNSURE");
    }
    var metrics = (Map<String, Map<String, Object>>) RagHumanReview.apply(source, data, queue).get("qualityReviewMetrics");
    assertThat(metrics.get("faithfulness")).containsEntry("score", 1.0).containsEntry("coverage", 0.1)
        .containsEntry("unsureSamples", 1).containsEntry("pendingSamples", 8);
    assertThat(metrics.get("completeness")).containsEntry("score", 0.5).containsEntry("coverage", 0.1);
  }

  @ParameterizedTest
  @ValueSource(strings = {"runId", "schemaVersion", "sourceReportSha256", "sourceDatasetSha256"})
  @DisplayName("不同来源或工具版本的复核不能串用")
  void wrongSource(String key) throws IOException {
    var source = report();
    var data = dataset();
    var queue = RagHumanReview.queue(source, data, "semantic");
    queue.put(key, "wrong");
    assertThatThrownBy(() -> RagHumanReview.apply(source, data, queue)).isInstanceOf(IllegalArgumentException.class);
  }

  @ParameterizedTest
  @ValueSource(strings = {"answerSha256", "materialsSha256", "materials", "caseId"})
  @DisplayName("条目身份、答案或上下文被修改时整批拒绝")
  void tamperedCase(String key) throws IOException {
    var source = report();
    var data = dataset();
    var queue = RagHumanReview.queue(source, data, "semantic");
    cases(queue).getFirst().put(key, "wrong");
    assertThatThrownBy(() -> RagHumanReview.apply(source, data, queue)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("缺失、重复或仅有截断上下文的队列都不能导入或导出")
  void missingDuplicateAndExcerptOnly() throws IOException {
    var source = report();
    var data = dataset();
    var missing = RagHumanReview.queue(source, data, "semantic");
    cases(missing).removeLast();
    assertThatThrownBy(() -> RagHumanReview.apply(source, data, missing)).isInstanceOf(IllegalArgumentException.class);
    var duplicate = RagHumanReview.queue(source, data, "semantic");
    cases(duplicate).set(1, cases(duplicate).getFirst());
    assertThatThrownBy(() -> RagHumanReview.apply(source, data, duplicate)).isInstanceOf(IllegalArgumentException.class);
    var sample = ((List<Map<String, Object>>) source.get("samples")).stream()
        .filter(RagEvalMetrics::isGenerated).findFirst().orElseThrow();
    ((List<Map<String, Object>>) sample.get("retrievedDocs")).getFirst().remove("text");
    assertThatThrownBy(() -> RagHumanReview.queue(source, data, "semantic"))
        .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("完整 text");
  }

  @ParameterizedTest
  @ValueSource(strings = {"reviewerType", "reviewer", "reason", "reviewedAt", "rubricVersion", "status", "rejected"})
  @DisplayName("人工身份、理由、时间、规则和结论必须符合契约")
  void invalidSemanticProvenance(String key) throws IOException {
    var source = report();
    var data = dataset();
    var queue = RagHumanReview.queue(source, data, "semantic");
    var review = annotation(cases(queue).getFirst(), "semantic");
    reviewed(review);
    review.put("rejected", true);
    review.put(key, key.equals("reviewerType") ? "AI_DRAFT" : "");
    assertThatThrownBy(() -> RagHumanReview.apply(source, data, queue)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("不忠实结论须提供原答案片段、理由和实际核查上下文，不能引用不存在的 rank")
  void unsupportedClaims() throws IOException {
    var source = report();
    var data = dataset();
    var queue = RagHumanReview.queue(source, data, "quality");
    var item = cases(queue).getFirst();
    var faith = annotation(item, "faithfulness");
    reviewed(faith);
    faith.put("faithful", false);
    assertThatThrownBy(() -> RagHumanReview.apply(source, data, queue)).isInstanceOf(IllegalArgumentException.class);
    var claim = new LinkedHashMap<String, Object>();
    claim.put("claim", annotation(item, "materials").get("answer").toString().substring(0, 12));
    claim.put("reason", "虚构测试标注，不是实际质量判断");
    claim.put("checkedContextRanks", List.of(1));
    faith.put("unsupportedClaims", List.of(claim));
    var metrics = (Map<String, Map<String, Object>>) RagHumanReview.apply(source, data, queue).get("qualityReviewMetrics");
    assertThat(metrics.get("faithfulness")).containsEntry("score", 0.0).containsEntry("scoredSamples", 1);
    claim.put("checkedContextRanks", List.of(999));
    assertThatThrownBy(() -> RagHumanReview.apply(source, data, queue)).isInstanceOf(IllegalArgumentException.class);
    claim.put("checkedContextRanks", List.of(1));
    claim.put("claim", "原答案中不存在的虚构串");
    assertThatThrownBy(() -> RagHumanReview.apply(source, data, queue)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("要点必须由人确认，重复/未知 ID 不能抬高覆盖率")
  void completenessCannotBeFabricated() throws IOException {
    var source = report();
    var data = dataset();
    var queue = RagHumanReview.queue(source, data, "quality");
    var item = cases(queue).getFirst();
    var complete = annotation(item, "completeness");
    reviewed(complete);
    assertThatThrownBy(() -> RagHumanReview.apply(source, data, queue)).isInstanceOf(IllegalArgumentException.class);
    complete.put("keyPointsConfirmed", true);
    for (var ids : List.of(List.of("unknown"), List.of("unknown", "unknown"))) {
      complete.put("coveredKeyPointIds", ids);
      assertThatThrownBy(() -> RagHumanReview.apply(source, data, queue)).isInstanceOf(IllegalArgumentException.class);
    }
    complete.put("coveredKeyPointIds", List.of());
    var metrics = (Map<String, Map<String, Object>>) RagHumanReview.apply(source, data, queue).get("qualityReviewMetrics");
    assertThat(metrics.get("completeness")).containsEntry("score", 0.0).containsEntry("scoredSamples", 1);
  }

  @Test
  @DisplayName("失败、取消与纯检索不进入复核；已评分材料变更后按无效复核统计")
  void executionAndStaleReviewCoverage() throws IOException {
    var source = report();
    var data = dataset();
    var queue = RagHumanReview.queue(source, data, "quality");
    var faith = annotation(cases(queue).getFirst(), "faithfulness");
    reviewed(faith);
    faith.put("faithful", true);
    var updated = RagHumanReview.apply(source, data, queue);
    var samples = RagRejectionReview.samples(updated);
    var scored = samples.stream().filter(s -> s.get("faithfulnessReview") instanceof Map<?, ?> r
        && "REVIEWED".equals(r.get("status"))).findFirst().orElseThrow();
    scored.put("answer", "changed");
    var failed = new LinkedHashMap<>(scored);
    failed.put("id", "failed");
    failed.put("outcome", "ERROR");
    samples.add(failed);
    assertThat((Map<String, Object>) RagHumanReview.qualityMetrics(samples).get("faithfulness"))
        .containsEntry("invalidReviewSamples", 1).containsEntry("scoredSamples", 0)
        .containsEntry("score", null).containsEntry("excludedExecutionSamples", 1);
    for (String outcome : List.of("ERROR", "CANCELLED", "HARNESS_ERROR")) {
      var copy = report();
      ((List<Map<String, Object>>) copy.get("samples")).forEach(s -> s.put("outcome", outcome));
      assertThat(cases(RagHumanReview.queue(copy, data, "semantic"))).isEmpty();
    }
  }

  @Test
  @DisplayName("CLI 无效导入不产生半份文件，合并导入另存且原报告字节不变")
  void cliAtomicValidationAndNewFiles() throws IOException {
    var source = report();
    var data = dataset();
    Path original = directory.resolve("original.json");
    MAPPER.writeValue(original.toFile(), source);
    String bytes = Files.readString(original);
    Path semantic = directory.resolve("semantic.json");
    Path quality = directory.resolve("quality.json");
    var queue = RagHumanReview.queue(source, data, "semantic");
    MAPPER.writeValue(semantic.toFile(), queue);
    var qualityQueue = RagHumanReview.queue(source, data, "quality");
    annotation(cases(qualityQueue).getFirst(), "faithfulness").put("faithful", true);
    MAPPER.writeValue(quality.toFile(), qualityQueue);
    Path output = directory.resolve("output");
    String[] args = {"import-both", original.toString(), "rag-eval/dataset-v2.jsonl",
        semantic.toString(), quality.toString(), output.toString()};
    assertThatThrownBy(() -> RagHumanReview.main(args)).isInstanceOf(IllegalArgumentException.class);
    assertThat(output).doesNotExist();
    annotation(cases(qualityQueue).getFirst(), "faithfulness").put("faithful", null);
    MAPPER.writeValue(quality.toFile(), qualityQueue);
    RagHumanReview.main(args);
    assertThat(Files.readString(original)).isEqualTo(bytes);
    try (var files = Files.list(output)) {
      var written = files.toList();
      assertThat(written).hasSize(3).allSatisfy(p -> assertThat(p.getFileName().toString()).startsWith("rag-eval-reviewed-"));
      Path md = written.stream().filter(p -> p.toString().endsWith(".md")).findFirst().orElseThrow();
      assertThat(Files.readString(md)).contains("忠实度与必答要点", "score=null", "coverage=0.0");
    }
  }
}
