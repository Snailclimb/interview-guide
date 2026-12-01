package interview.guide.rag;

import interview.guide.modules.knowledgebase.service.RagQueryExecution;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("同一查询向量的全量参考排名与归因边界")
@SuppressWarnings("unchecked")
class RagCandidateAuditTest {
  private static RagQueryExecution execution(List<String> queries, double threshold, int topK) {
    return new RagQueryExecution("q", "q", queries, topK, threshold,
        List.of(new RagQueryExecution.RetrievedDoc(1, "目标事实", 1.0, Map.of())), 0, 1, 2, "回答", "ANSWERED");
  }

  @Test
  @DisplayName("包含负相似度和 Top K 外证据，不把全量参考排序冒充 HNSW 排序")
  void allCandidates() {
    var corpus = List.of(new RagCandidateAudit.Chunk("a", 0, "目标事实", new float[]{1, 0}),
        new RagCandidateAudit.Chunk("b", 1, "第二条证据", new float[]{0.8f, 0.6f}),
        new RagCandidateAudit.Chunk("c", 2, "反向资料", new float[]{-1, 0}));
    var audit = RagCandidateAudit.analyze(corpus, List.of(new RagCandidateAudit.Query("q", new float[]{1, 0})),
        execution(List.of("q"), 0.5, 1), List.of(new RagEvalSample.Evidence("e", "第二条证据")));
    var attempts = (List<Map<String, Object>>) audit.get("attempts");
    var rows = (List<Map<String, Object>>) attempts.getFirst().get("candidates");
    assertThat(rows).hasSize(3);
    assertThat(rows.get(1)).containsEntry("observation", "OUTSIDE_REFERENCE_TOP_K").containsEntry("evidenceIds", List.of("e"));
    assertThat(rows.get(2)).containsEntry("similarity", -1.0).containsEntry("observation", "BELOW_THRESHOLD");
    assertThat(audit).containsEntry("additionalEmbeddingCalls", 0).containsEntry("status", "COMPLETE");
  }

  @Test
  @DisplayName("同分与阈值边界保留歧义，参考候选够格但没选中不能归咎 Top K")
  void uncertainBoundary() {
    var corpus = List.of(new RagCandidateAudit.Chunk("a", 0, "未选中", new float[]{1, 0}),
        new RagCandidateAudit.Chunk("b", 1, "也未选中", new float[]{1, 0}));
    var audit = RagCandidateAudit.analyze(corpus, List.of(new RagCandidateAudit.Query("q", new float[]{1, 0})),
        execution(List.of("q"), 1, 1), List.of());
    var rows = (List<Map<String, Object>>) ((List<Map<String, Object>>) audit.get("attempts")).getFirst().get("candidates");
    assertThat(rows).allMatch(r -> r.get("observation").equals("TIE_OR_THRESHOLD_BOUNDARY"));
    audit = RagCandidateAudit.analyze(List.of(corpus.getFirst()), List.of(new RagCandidateAudit.Query("q", new float[]{1, 0})),
        execution(List.of("q"), 0.5, 1), List.of());
    rows = (List<Map<String, Object>>) ((List<Map<String, Object>>) audit.get("attempts")).getFirst().get("candidates");
    assertThat(rows.getFirst()).containsEntry("observation", "NOT_SELECTED_DESPITE_REFERENCE_ELIGIBILITY");
  }

  @Test
  @DisplayName("多个查询按实际尝试顺序绑定，错配的向量不能用于归因")
  void queryBinding() {
    var corpus = List.of(new RagCandidateAudit.Chunk("a", 0, "x", new float[]{1, 0}));
    assertThatThrownBy(() -> RagCandidateAudit.analyze(corpus, List.of(new RagCandidateAudit.Query("other", new float[]{1, 0})),
        execution(List.of("q"), 0, 2), List.of())).hasMessageContaining("不一致");
    var queries = List.of(new RagCandidateAudit.Query("q", new float[]{1, 0}), new RagCandidateAudit.Query("rewrite", new float[]{0, 1}));
    var result = RagCandidateAudit.analyze(corpus, queries, execution(List.of("q", "rewrite"), 0, 2), List.of());
    assertThat((List<?>) result.get("attempts")).hasSize(2);
  }

  @Test
  @DisplayName("作用域外不捕获，结束后清空，捕获值不受调用方修改影响")
  void captureScope() {
    var audit = new RagCandidateAudit();
    audit.capture("ignored", new float[]{1, 0});
    audit.begin();
    assertThatThrownBy(audit::begin).isInstanceOf(IllegalStateException.class);
    float[] vector = {1, 0};
    audit.capture("q", vector);
    vector[0] = 9;
    assertThat(audit.end().getFirst().embedding()).containsExactly(1, 0);
    assertThat(audit.end()).isEmpty();
  }

  @Test
  @DisplayName("零向量、非有限值、维度错配和重复 ID 都拒绝计分")
  void invalidVectors() {
    assertThatThrownBy(() -> RagCandidateAudit.parseVector("[0,0]")).hasMessageContaining("零向量");
    assertThatThrownBy(() -> RagCandidateAudit.parseVector("[NaN,1]")).hasMessageContaining("非有限");
    assertThatThrownBy(() -> RagCandidateAudit.cosine(new float[]{1}, new float[]{1, 0})).hasMessageContaining("维度");
    var c = new RagCandidateAudit.Chunk("same", 0, "x", new float[]{1, 0});
    assertThatThrownBy(() -> RagCandidateAudit.analyze(List.of(c, c), List.of(), execution(List.of(), 0, 1), List.of()))
        .hasMessageContaining("重复");
    assertThat(RagCandidateAudit.parseVector("[1.0, -0.5]")).containsExactly(1, -0.5f);
  }
}
