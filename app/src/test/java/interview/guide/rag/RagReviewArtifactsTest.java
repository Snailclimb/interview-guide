package interview.guide.rag;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("阶段 D 待复核归档与输入版本保护")
@SuppressWarnings("unchecked")
class RagReviewArtifactsTest {
  private static final ObjectMapper MAPPER = new ObjectMapper();

  @Test
  @DisplayName("18/10/40 份待复核材料可重放，归档没有人工通过标签")
  void archivedPendingQueuesAreReproducible() throws IOException {
    var source = RagHumanReviewTest.report();
    var data = RagHumanReviewTest.dataset();
    for (String kind : List.of("semantic", "quality", "dataset")) {
      String json = RagRetrievalDiagnostics.resource("review-d/" + kind + "-review-pending.json");
      Object expected = kind.equals("dataset") ? RagDatasetReview.template(data)
          : RagHumanReview.queue(source, data, kind);
      assertThat(MAPPER.readTree(MAPPER.writeValueAsString(expected))).isEqualTo(MAPPER.readTree(json));
      assertThat(json).doesNotContain("\"REVIEWED\"", "synthetic-test-reviewer");
    }
    assertThat(RagEvalDataset.sha256(RagEvalDataset.read("rag-eval/dataset-v1.jsonl")))
        .startsWith("ad3f88c2cb3f5015");
  }

  @Test
  @DisplayName("问题、历史、语料版本或完整上下文变化后旧队列不能串用")
  void changedInputsInvalidateReview() throws IOException {
    var data = RagHumanReviewTest.dataset();
    for (String key : List.of("question", "history", "retrievedDocs", "answer")) {
      var source = RagHumanReviewTest.report();
      var queue = RagHumanReview.queue(source, data, "semantic");
      var sample = ((List<Map<String, Object>>) source.get("samples")).stream()
          .filter(RagEvalMetrics::isGenerated).findFirst().orElseThrow();
      sample.put(key, key.equals("history") ? List.of(Map.of("role", "user", "content", "新增历史"))
          : key.equals("retrievedDocs") ? List.of() : "changed");
      assertThatThrownBy(() -> RagHumanReview.apply(source, data, queue))
          .isInstanceOf(IllegalArgumentException.class);
    }
    var source = RagHumanReviewTest.report();
    ((Map<String, Object>) source.get("environment")).put("fixtureSha256:java-guide.md", "wrong-fixture-hash");
    assertThatThrownBy(() -> RagHumanReview.queue(source, data, "semantic"))
        .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("fixture");
  }

  @Test
  @DisplayName("坏状态不能以 null 绕过校验，PENDING/UNSURE 不得夹带正式分数")
  void nullAndPendingScores() throws IOException {
    var source = RagHumanReviewTest.report();
    var data = RagHumanReviewTest.dataset();
    for (String dimension : List.of("faithfulness", "completeness")) {
      var queue = RagHumanReview.queue(source, data, "quality");
      var review = RagHumanReviewTest.annotation(RagHumanReviewTest.cases(queue).getFirst(), dimension);
      review.put("status", null);
      assertThatThrownBy(() -> RagHumanReview.apply(source, data, queue)).isInstanceOf(IllegalArgumentException.class);
      review.put("status", "PENDING");
      review.put(dimension.equals("faithfulness") ? "faithful" : "keyPointsConfirmed", true);
      assertThatThrownBy(() -> RagHumanReview.apply(source, data, queue)).isInstanceOf(IllegalArgumentException.class);
    }
  }
}
