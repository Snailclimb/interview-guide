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
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("语义拒答独立人工复核")
class RagRejectionReviewTest {

  @TempDir
  Path directory;

  @Test
  @DisplayName("业务 ANSWERED 可在复核后判语义拒答，两个矩阵互不替代")
  void reviewedNaturalRefusalSeparatesBusinessAndSemanticMatrices() {
    Map<String, Object> sample = sample("oos", "ANSWERED", true);
    sample.put("answer", "根据知识库内容，无法回答 RabbitMQ 镜像队列的配置方法。");
    sample.put("semanticRejectionReview", RagRejectionReview.pending(sample));
    Map<String, Object> report = report(List.of(sample));
    Map<String, Object> review = review(sample, "REVIEWED", true);

    Map<String, Object> updated = RagRejectionReview.apply(report, reviewFile(List.of(review)));

    assertThat(RagEvalMetrics.businessRejectionMetrics(RagRejectionReview.samples(updated)))
        .containsEntry("fn", 1).containsEntry("f1", 0.0);
    assertThat(RagEvalMetrics.semanticRejectionMetrics(RagRejectionReview.samples(updated)))
        .containsEntry("tp", 1).containsEntry("fn", 0).containsEntry("f1", 1.0)
        .containsEntry("coverage", 1.0).containsEntry("businessMismatchCount", 1)
        .containsEntry("businessMismatchSampleIds", List.of("oos"));
    assertThat(((Map<?, ?>) sample.get("semanticRejectionReview")).get("status"))
        .isEqualTo("PENDING");
    assertThat(report).doesNotContainKey("semanticRejection");
  }

  @Test
  @DisplayName("语义混淆矩阵覆盖四种结果，待复核、存疑、无效与失败各有分母")
  void semanticCoverageDoesNotTreatMissingReviewsAsNonRefusals() {
    List<Map<String, Object>> samples = new ArrayList<>();
    for (Map<String, Object> sample : List.of(
        sample("tp", "ANSWERED", true), sample("fn", "NO_RESULT", true),
        sample("fp", "ANSWERED", false), sample("tn", "ANSWERED", false))) {
      sample.put("semanticRejectionReview", review(sample, "REVIEWED",
          List.of("tp", "fp").contains(sample.get("id"))));
      samples.add(sample);
    }
    Map<String, Object> pending = sample("pending", "NO_RESULT", true);
    pending.put("semanticRejectionReview", RagRejectionReview.pending(pending));
    samples.add(pending);
    Map<String, Object> unsure = sample("unsure", "ANSWERED", true);
    unsure.put("semanticRejectionReview", review(unsure, "UNSURE", null));
    samples.add(unsure);
    Map<String, Object> stale = sample("stale", "ANSWERED", false);
    stale.put("semanticRejectionReview", review(stale, "REVIEWED", false));
    stale.put("answer", "答案已经改变，旧标签不再适用");
    samples.add(stale);
    Map<String, Object> error = sample("error", "ERROR", false);
    // 即使错误样本上错误地附了标签，也不能进入语义分母。
    error.put("semanticRejectionReview", Map.of("status", "REVIEWED", "rejected", false));
    samples.add(error);

    assertThat(RagEvalMetrics.semanticRejectionMetrics(samples))
        .containsEntry("tp", 1).containsEntry("fn", 1).containsEntry("fp", 1)
        .containsEntry("tn", 1).containsEntry("accuracy", 0.5).containsEntry("f1", 0.5)
        .containsEntry("samples", 4).containsEntry("eligibleSamples", 7)
        .containsEntry("requestedSamples", 8).containsEntry("excludedExecutionSamples", 1)
        .containsEntry("coverage", 0.5714).containsEntry("overallCoverage", 0.5)
        .containsEntry("pendingSamples", 1).containsEntry("unsureSamples", 1)
        .containsEntry("invalidReviewSamples", 1).containsEntry("businessMismatchCount", 3);
  }

  @Test
  @DisplayName("拒绝错误 run、样本、答案、规则版本和不完整人工标注")
  void importValidatesIdentityAndReviewProvenance() {
    Map<String, Object> sample = sample("oos", "ANSWERED", true);
    Map<String, Object> report = report(List.of(sample));
    Map<String, Object> valid = review(sample, "REVIEWED", true);
    for (Map<String, Object> patch : List.<Map<String, Object>>of(
        Map.of("sampleId", "unknown"), Map.of("answerSha256", "wrong"),
        Map.of("rubricVersion", "wrong"), Map.of("reviewer", " "),
        Map.of("reason", ""), Map.of("reviewedAt", "yesterday"),
        Map.of("status", "PASS"), Map.of("status", "PENDING"),
        Map.of("rejected", "true"))) {
      Map<String, Object> invalid = new LinkedHashMap<>(valid);
      invalid.putAll(patch);
      assertThatThrownBy(() -> RagRejectionReview.apply(report, reviewFile(List.of(invalid))))
          .isInstanceOf(IllegalArgumentException.class);
    }
    Map<String, Object> wrongRun = reviewFile(List.of(valid));
    wrongRun.put("runId", "different-run");
    assertThatThrownBy(() -> RagRejectionReview.apply(report, wrongRun))
        .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("runId");
    assertThatThrownBy(() -> RagRejectionReview.apply(report, reviewFile(List.of(valid, valid))))
        .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("重复");
    Map<String, Object> legacy = new LinkedHashMap<>(report);
    legacy.put("evaluatorVersion", "evidence-rank-v2");
    assertThatThrownBy(() -> RagRejectionReview.apply(legacy, reviewFile(List.of(valid))))
        .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("不自动升级");
  }

  @Test
  @DisplayName("错误与纯检索样本不能复核，模板只包含成功生成样本")
  void nonGeneratedSamplesCannotReceiveSemanticLabels() {
    Map<String, Object> good = sample("good", "ANSWERED", false);
    Map<String, Object> error = sample("error", "ERROR", false);
    Map<String, Object> retrieved = sample("retrieved", "RETRIEVED", false);
    retrieved.put("evaluateGeneration", false);
    Map<String, Object> report = report(List.of(good, error, retrieved));
    assertThat((List<?>) RagRejectionReview.template(report).get("reviews")).hasSize(1);
    for (Map<String, Object> bad : List.of(error, retrieved)) {
      assertThatThrownBy(() -> RagRejectionReview.apply(report,
          reviewFile(List.of(review(bad, "REVIEWED", false)))))
          .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("成功完成");
    }
  }

  @Test
  @DisplayName("文件导入另存 JSON 和 Markdown，保留原文件并更新语义分数与复核模板")
  @SuppressWarnings("unchecked")
  void fileImportProducesNewConsistentReportsWithoutModelCalls() throws IOException {
    Map<String, Object> sample = sample("oos", "ANSWERED", true);
    sample.put("semanticRejectionReview", RagRejectionReview.pending(sample));
    Map<String, Object> report = report(List.of(sample));
    report.put("businessRejection", RagEvalMetrics.businessRejectionMetrics(List.of(sample)));
    report.put("semanticRejection", RagEvalMetrics.semanticRejectionMetrics(List.of(sample)));
    RagEvalReportWriter.write(directory, "run", report);
    Path source = directory.resolve("run.json");
    String original = Files.readString(source);
    Path annotations = directory.resolve("run-rejection-review.json");
    ObjectMapper mapper = new ObjectMapper();
    Map<String, Object> file = mapper.readValue(annotations.toFile(), Map.class);
    List<Map<String, Object>> entries = (List<Map<String, Object>>) file.get("reviews");
    entries.set(0, review(sample, "REVIEWED", true));
    mapper.writeValue(annotations.toFile(), file);
    Path output = directory.resolve("reviewed");

    RagRejectionReview.main(new String[]{source.toString(), annotations.toString(), output.toString()});

    assertThat(Files.readString(source)).isEqualTo(original);
    try (var files = Files.list(output)) {
      Path updatedPath = files.filter(p -> p.toString().endsWith(".json")
          && !p.toString().endsWith("-rejection-review.json")).findFirst().orElseThrow();
      Map<String, Object> updated = mapper.readValue(updatedPath.toFile(), Map.class);
      assertThat(updated.get("sourceRunId")).isEqualTo("run");
      assertThat(((Map<?, ?>) updated.get("semanticRejection")).get("tp")).isEqualTo(1);
      String runId = (String) updated.get("runId");
      assertThat(Files.readString(output.resolve(runId + ".md")))
          .contains("业务拒答矩阵（不是语义拒答）", "语义拒答矩阵（独立人工复核）",
              "businessMismatchCount: 1", "coverage: 1.0", "semantic-refusal-human-v1");
      assertThat(output.resolve(runId + "-rejection-review.json")).exists();
    }
  }

  @Test
  @DisplayName("源报告 runId 含路径穿越时只作为元数据，输出使用安全新 ID")
  @SuppressWarnings("unchecked")
  void unsafeSourceRunIdIsKeptAsMetadataButOutputIsSafe() throws IOException {
    Map<String, Object> sample = sample("oos", "ANSWERED", true);
    sample.put("semanticRejectionReview", RagRejectionReview.pending(sample));
    Map<String, Object> report = report(List.of(sample));
    report.put("runId", "../escape");
    report.put("businessRejection", RagEvalMetrics.businessRejectionMetrics(List.of(sample)));
    report.put("semanticRejection", RagEvalMetrics.semanticRejectionMetrics(List.of(sample)));
    Path source = directory.resolve("source.json");
    ObjectMapper mapper = new ObjectMapper();
    mapper.writeValue(source.toFile(), report);
    Path annotations = directory.resolve("annotations.json");
    mapper.writeValue(annotations.toFile(),
        reviewFile(List.of(review(sample, "REVIEWED", true)), "../escape"));
    Path output = directory.resolve("reviewed");

    RagRejectionReview.main(new String[]{source.toString(), annotations.toString(), output.toString()});

    try (var files = Files.list(output)) {
      List<Path> written = files.toList();
      assertThat(written).isNotEmpty();
      assertThat(written).allSatisfy(path -> assertThat(path.getFileName().toString())
          .startsWith("rag-eval-reviewed-"));
      Path updatedPath = written.stream()
          .filter(path -> path.toString().endsWith(".json"))
          .filter(path -> !path.toString().endsWith("-rejection-review.json"))
          .findFirst().orElseThrow();
      Map<String, Object> updated = mapper.readValue(updatedPath.toFile(), Map.class);
      assertThat(updated.get("sourceRunId")).isEqualTo("../escape");
      assertThat(updated.get("runId")).isNotEqualTo("../escape");
      RagEvalRunId.validateRunId((String) updated.get("runId"));
    }
    assertThat(directory.resolve("escape.json")).doesNotExist();
    assertThat(directory.resolve("escape.md")).doesNotExist();
  }

  @Test
  @DisplayName("无效标注时整批不写新报告，原报告也不改")
  void invalidAnnotationWritesNoOutput() throws IOException {
    Map<String, Object> sample = sample("oos", "ANSWERED", true);
    Map<String, Object> report = report(List.of(sample));
    Path source = directory.resolve("source.json");
    ObjectMapper mapper = new ObjectMapper();
    mapper.writeValue(source.toFile(), report);
    String original = Files.readString(source);
    Path annotations = directory.resolve("annotations.json");
    Map<String, Object> invalid = review(sample, "REVIEWED", true);
    invalid.put("answerSha256", "wrong");
    mapper.writeValue(annotations.toFile(), reviewFile(List.of(invalid)));
    Path output = directory.resolve("reviewed");

    assertThatThrownBy(() -> RagRejectionReview.main(
        new String[]{source.toString(), annotations.toString(), output.toString()}))
        .isInstanceOf(IllegalArgumentException.class);

    assertThat(output).doesNotExist();
    assertThat(Files.readString(source)).isEqualTo(original);
  }

  private Map<String, Object> sample(String id, String outcome, boolean shouldReject) {
    Map<String, Object> sample = new LinkedHashMap<>();
    sample.put("id", id);
    sample.put("question", "测试问题");
    sample.put("answer", "测试回答");
    sample.put("outcome", outcome);
    sample.put("shouldReject", shouldReject);
    sample.put("evaluateGeneration", true);
    return sample;
  }

  private Map<String, Object> review(Map<String, Object> sample, String status, Boolean rejected) {
    Map<String, Object> review = RagRejectionReview.pending(sample);
    review.put("status", status);
    review.put("rejected", rejected);
    review.put("reason", "测试标注：逐条核对是否提供实质答案");
    review.put("reviewer", "test-reviewer");
    review.put("reviewedAt", "2026-10-19T08:00:00Z");
    return review;
  }

  private Map<String, Object> report(List<Map<String, Object>> samples) {
    Map<String, Object> report = new LinkedHashMap<>();
    report.put("runId", "run");
    report.put("evaluatorVersion", RagEvalMetrics.EVALUATOR_VERSION);
    report.put("environment", Map.of());
    report.put("metrics", Map.of("overall", RagEvalMetrics.metricsOf(samples)));
    report.put("samples", samples);
    return report;
  }

  private Map<String, Object> reviewFile(List<Map<String, Object>> reviews) {
    return reviewFile(reviews, "run");
  }

  private Map<String, Object> reviewFile(List<Map<String, Object>> reviews, String runId) {
    return new LinkedHashMap<>(Map.of("runId", runId,
        "rubricVersion", RagRejectionReview.RUBRIC_VERSION, "reviews", reviews));
  }
}
