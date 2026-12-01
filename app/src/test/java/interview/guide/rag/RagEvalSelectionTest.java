package interview.guide.rag;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("阶段 E 筛选及题目家族隔离")
@SuppressWarnings("unchecked")
class RagEvalSelectionTest {
  static final String CANDIDATES = "rag-eval/evaluation-e/holdout-candidates-v2.jsonl";

  static Map<String, Object> manifest() throws IOException {
    return RagEvalComparison.read(RagEvalSelection.DEFAULT_MANIFEST);
  }

  @Test
  @DisplayName("旧 40 题统一为开发回归，新 20 题均为未独立的人工待确认草案")
  void draftsAndLegacy() throws IOException {
    var old = RagEvalDataset.load("rag-eval/dataset-v2.jsonl");
    var selected = RagEvalSelection.select(old, manifest(), "dev", "dataset");
    assertThat(selected.rows()).hasSize(40).allMatch(s -> s.get("split").equals("dev"));
    assertThat(old.stream().filter(s -> s.get("split").equals("holdout"))).hasSize(10);
    var data = RagEvalDataset.load(CANDIDATES);
    assertThat(data).hasSize(20).allMatch(s -> !RagEvalDataset.confirmed(s));
    assertThat(data.stream().filter(s -> "FULL".equals(RagEvalDataset.answerability(s)))).hasSize(10);
    assertThat(data.stream().filter(s -> "PARTIAL".equals(RagEvalDataset.answerability(s)))).hasSize(5);
    assertThat(data.stream().filter(s -> "NONE".equals(RagEvalDataset.answerability(s)))).hasSize(5);
    assertThat(RagEvalSelection.select(data, manifest(), "holdout", "all").snapshot().get("independence"))
        .isEqualTo(manifest().get("independence"));
  }

  @ParameterizedTest
  @CsvSource({"all,true", "none,false"})
  @DisplayName("显式生成模式覆盖数据开关并保存预期样本清单")
  void generation(String mode, boolean expected) throws IOException {
    var selected = RagEvalSelection.select(RagEvalDataset.load("rag-eval/dataset-v1.jsonl"), manifest(), "all", mode);
    assertThat(selected.rows()).allMatch(s -> s.get("evaluateGeneration").equals(expected));
    assertThat((List<?>) selected.snapshot().get("expectedSampleIds")).hasSize(40);
  }

  @ParameterizedTest
  @CsvSource({"test,all", "dev,yes", "holdout,dataset"})
  @DisplayName("非法选择和空选择在运行前失败")
  void invalidOptions(String split, String mode) throws IOException {
    var data = RagEvalDataset.load("rag-eval/dataset-v1.jsonl");
    assertThatThrownBy(() -> RagEvalSelection.select(data, manifest(), split, mode))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("验证未选中的家族也能阻止跨 split 泄漏")
  void crossSplitLeak() throws IOException {
    var manifest = manifest();
    var entries = (List<Map<String, Object>>) manifest.get("samples");
    entries.getLast().put("family", entries.getFirst().get("family"));
    assertThatThrownBy(() -> RagEvalSelection.select(RagEvalDataset.load("rag-eval/dataset-v2.jsonl"), manifest, "dev", "none"))
        .hasMessageContaining("泄漏");
  }

  @Test
  @DisplayName("问题或历史改变需要重新登记，不能借用旧 ID")
  void identityBinding() throws IOException {
    var rows = RagEvalDataset.load(CANDIDATES);
    rows.getFirst().put("question", "被改写的问题");
    assertThatThrownBy(() -> RagEvalSelection.select(rows, manifest(), "holdout", "all"))
        .hasMessageContaining("已改变");
  }
}
