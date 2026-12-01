package interview.guide.rag;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("RAG 评测报告统计口径")
class RagEvalReportWriterTest {

  @TempDir
  Path directory;

  @Test
  @DisplayName("JSON 与 Markdown 均保留评测器版本和样本数，Markdown 解释统计范围")
  void reportExplainsDifferentSamplePopulations() throws IOException {
    Map<String, Object> report = Map.of(
        "runId", "test-run",
        "evaluatorVersion", "evidence-rank-v2",
        "environment", Map.of("chunkSize", 400),
        "metrics", Map.of("overall", Map.of("samples", 40, "inScope", 32,
            "generationSamples", 18, "rewriteChangedSamples", 23)),
        "rejection", Map.of("samples", 18, "tp", 0, "fn", 8, "fp", 0, "tn", 10),
        "samples", List.of());

    RagEvalReportWriter.write(directory, "test-run", report);

    assertThat(Files.readString(directory.resolve("test-run.md")))
        .contains("evaluatorVersion: evidence-rank-v2", "generationSamples: 18",
            "rewriteChangedSamples: 23", "P50 不能直接相加", "tp + fn + fp + tn");
    Map<?, ?> json = new ObjectMapper().readValue(directory.resolve("test-run.json").toFile(), Map.class);
    assertThat(json.get("evaluatorVersion")).isEqualTo("evidence-rank-v2");
    assertThat(json.get("rejection")).isEqualTo(report.get("rejection"));
  }
  @Test
  @DisplayName("非法 runId 在写文件前被拒绝，不产生目录穿越或半成品")
  void invalidRunIdWritesNothing() {
    Map<String, Object> report = Map.of("runId", "../escape", "evaluatorVersion", "rag-eval-v3",
        "environment", Map.of(), "metrics", Map.of(), "samples", List.of());
    Path output = directory.resolve("out");

    assertThatThrownBy(() -> RagEvalReportWriter.write(output, "../escape", report))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("路径");
    assertThat(output).doesNotExist();
    assertThat(directory.resolve("escape.json")).doesNotExist();
    assertThat(directory.resolve("escape.md")).doesNotExist();
  }

  @Test
  @DisplayName("输出目录是普通文件时拒绝覆盖，且不写任何报告")
  void outputPathThatIsAFileIsRejected() throws IOException {
    Path file = Files.writeString(directory.resolve("not-a-directory"), "x");
    Map<String, Object> report = Map.of("runId", "safe-run", "evaluatorVersion", "rag-eval-v3",
        "environment", Map.of(), "metrics", Map.of(), "samples", List.of());

    assertThatThrownBy(() -> RagEvalReportWriter.write(file, "safe-run", report))
        .isInstanceOf(IOException.class)
        .hasMessageContaining("不是目录");
    assertThat(Files.readString(file)).isEqualTo("x");
  }

  @Test
  @DisplayName("HARNESS_ERROR 的非法 runId 也不产生越界文件")
  void harnessErrorWithInvalidRunIdWritesNothing() {
    Path output = directory.resolve("harness");
    RagEvalReportWriter.writeHarnessError(output, "../escape", "X", "boom");
    assertThat(output).doesNotExist();
    assertThat(directory.resolve("escape.json")).doesNotExist();
  }

}
