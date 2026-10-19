package interview.guide.rag;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("评测 runId 与临时 file_hash 边界")
class RagEvalRunIdTest {

  @Test
  @DisplayName("fixture file_hash 使用完整 64 位 SHA-256，且同输入确定、不同输入区分")
  void fixtureFileHashIsFullAndDeterministic() {
    String content = "# 测评语料\n\nRedis 默认端口是 6379。\n";
    String first = RagEvalRunId.fixtureFileHash("java-guide.md", content, "rag-eval-v4-1");
    String second = RagEvalRunId.fixtureFileHash("java-guide.md", content, "rag-eval-v4-1");
    String otherFixture = RagEvalRunId.fixtureFileHash("project-guide.md", content, "rag-eval-v4-1");
    String otherRun = RagEvalRunId.fixtureFileHash("java-guide.md", content, "rag-eval-v4-2");
    String otherContent = RagEvalRunId.fixtureFileHash("java-guide.md", content + "x", "rag-eval-v4-1");

    assertThat(first).hasSize(RagEvalRunId.SHA256_HEX_LENGTH).matches("[0-9a-f]{64}");
    assertThat(first).isEqualTo(second);
    assertThat(first).isNotEqualTo(otherFixture)
        .isNotEqualTo(otherRun)
        .isNotEqualTo(otherContent);
    assertThat(RagEvalRunId.fullSha256(content)).hasSize(64).matches("[0-9a-f]{64}");
    assertThat(first).isNotEqualTo(RagEvalRunId.fullSha256(content));
  }

  @Test
  @DisplayName("run tag 只接受安全字符，长度上限保证 runId 仍是安全文件名")
  void runTagIsBoundedAndSafe() {
    String shortTag = RagEvalRunId.forTag("v4");
    assertThat(shortTag).startsWith("rag-eval-v4-").hasSizeLessThanOrEqualTo(80);
    assertThat(RagEvalRunId.validateRunId(shortTag)).isEqualTo(shortTag);

    String chineseTag = RagEvalRunId.forTag("拒答修复");
    assertThat(chineseTag).contains("拒答修复");
    assertThat(RagEvalRunId.validateTag("拒答修复")).isEqualTo("拒答修复");

    String maxTag = "a".repeat(RagEvalRunId.MAX_TAG_LENGTH);
    assertThat(RagEvalRunId.forTag(maxTag)).startsWith("rag-eval-" + maxTag + "-");
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "",
      " ",
      "../escape",
      "a/b",
      "a\\b",
      "tag with space",
      "tag:colon",
      "tag\nnewline"
  })
  @DisplayName("空、路径分隔符、穿越和未知字符的 run tag 被拒绝")
  void unsafeRunTagsAreRejected(String tag) {
    assertThatThrownBy(() -> RagEvalRunId.validateTag(tag))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("超长 tag 和超长 runId 在写文件前失败")
  void oversizedValuesAreRejected() {
    assertThatThrownBy(() -> RagEvalRunId.validateTag("a".repeat(RagEvalRunId.MAX_TAG_LENGTH + 1)))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("最长");
    assertThatThrownBy(() -> RagEvalRunId.validateRunId("a".repeat(RagEvalRunId.MAX_RUN_ID_LENGTH + 1)))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("最长");
  }

  @Test
  @DisplayName("复核输出 ID 与源 runId 解耦且始终安全")
  void reviewedRunIdIsSafeAndIndependent() {
    List<String> ids = List.of(RagEvalRunId.reviewedRunId(), RagEvalRunId.reviewedRunId());
    assertThat(ids).doesNotHaveDuplicates();
    for (String id : ids) {
      assertThat(RagEvalRunId.validateRunId(id)).isEqualTo(id);
      assertThat(id).startsWith("rag-eval-reviewed-")
          .hasSizeLessThanOrEqualTo(RagEvalRunId.MAX_RUN_ID_LENGTH)
          .doesNotContain("/", "\\", "..");
    }
  }
}
