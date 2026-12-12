package interview.guide.rag;

import interview.guide.modules.knowledgebase.service.KnowledgeBaseQueryService;
import interview.guide.modules.knowledgebase.service.KnowledgeBaseQueryProperties;
import interview.guide.modules.knowledgebase.service.KnowledgeBaseVectorProperties;
import interview.guide.modules.knowledgebase.service.RagQueryExecution;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("RAG 逐样本评测（模拟检索，不调用模型）")
class RagEvaluationSampleTest {

  @Test
  @DisplayName("快照保存已绑定的分块、检索和历史配置，不猜测环境变量默认值")
  void snapshotsEffectiveConfiguration() {
    KnowledgeBaseQueryProperties query = new KnowledgeBaseQueryProperties();
    query.getRewrite().setEnabled(false);
    query.getSearch().setMergeOriginalQuery(true);
    query.getSearch().setTopkLong(6);
    query.getHistory().setMaxMessages(4);
    KnowledgeBaseVectorProperties vector = new KnowledgeBaseVectorProperties();
    vector.setChunkSize(400);
    vector.setPunctuationMarks(List.of("。", "；"));
    RagEvaluationTest evaluator = new RagEvaluationTest();
    ReflectionTestUtils.setField(evaluator, "queryProperties", query);
    ReflectionTestUtils.setField(evaluator, "vectorProperties", vector);

    Map<String, Object> snapshot = ReflectionTestUtils.invokeMethod(
        evaluator, "configurationSnapshot");

    assertThat(snapshot).containsEntry("rewriteEnabled", false)
        .containsEntry("mergeOriginalQuery", true).containsEntry("chunkSize", 400);
    Map<?, ?> vectorization = (Map<?, ?>) snapshot.get("vectorization");
    assertThat(vectorization.get("chunkSize")).isEqualTo(400);
    assertThat(vectorization.get("punctuationMarks")).isEqualTo(List.of("。", "；"));
    assertThat(((Map<?, ?>) snapshot.get("search")).get("topkLong")).isEqualTo(6);
    assertThat(((Map<?, ?>) snapshot.get("history")).get("maxMessages")).isEqualTo(4);
  }

  @Test
  @DisplayName("首命中取所有证据的最小排名，不受证据标注顺序影响")
  void firstHitRankIsIndependentOfEvidenceOrder() {
    RagEvalSample.Evidence first = new RagEvalSample.Evidence("first", "排名靠前的证据");
    RagEvalSample.Evidence later = new RagEvalSample.Evidence("later", "排名靠后的证据");
    KnowledgeBaseQueryService service = mock(KnowledgeBaseQueryService.class);
    when(service.retrieveOnly(List.of(1L), "测试问题", List.of())).thenReturn(
        new RagQueryExecution("测试问题", "测试问题", List.of("测试问题"), 8, 0.28,
            List.of(
                new RagQueryExecution.RetrievedDoc(1, first.text(), 0.9, Map.of()),
                new RagQueryExecution.RetrievedDoc(2, "无关内容", 0.8, Map.of()),
                new RagQueryExecution.RetrievedDoc(3, later.text(), 0.7, Map.of())),
            0, 100, 0, "", "RETRIEVED"));
    RagEvaluationTest evaluator = new RagEvaluationTest();
    ReflectionTestUtils.setField(evaluator, "queryService", service);
    ReflectionTestUtils.setField(evaluator, "fixtureKbIds", Map.of("test.md", 1L));

    for (List<RagEvalSample.Evidence> evidence : List.of(List.of(later, first), List.of(first, later))) {
      RagEvalSample sample = new RagEvalSample("chunk-test", "测试问题", List.of(),
          "test.md", evidence, false, List.of("跨段题"), "dev", false);
      Map<String, Object> result = ReflectionTestUtils.invokeMethod(
          evaluator, "evaluateSample", sample, new ArrayList<>(), new ArrayList<>());

      assertThat(result).containsEntry("outcome", "RETRIEVED")
          .containsEntry("hit", true)
          .containsEntry("firstHitRank", 1)
          .containsEntry("evidenceRecall", 1.0);
      assertThat(RagEvalMetrics.metricsOf(List.of(result))).containsEntry("MRR", 1.0);
    }
  }

  @Test
  @DisplayName("没有期望证据时逐题覆盖率为空，并排除在检索汇总之外")
  void evidenceRecallIsUndefinedWithoutAnchors() {
    var service = mock(KnowledgeBaseQueryService.class);
    when(service.retrieveOnly(List.of(1L), "库外问题", List.of())).thenReturn(
        new RagQueryExecution("库外问题", "库外问题", List.of("库外问题"), 8, 0.28,
            List.of(), 0, 10, 0, "", "NO_RESULT"));
    var evaluator = new RagEvaluationTest();
    ReflectionTestUtils.setField(evaluator, "queryService", service);
    ReflectionTestUtils.setField(evaluator, "fixtureKbIds", Map.of("test.md", 1L));
    var sample = new RagEvalSample("oos", "库外问题", List.of(), "test.md",
        List.of(), true, List.of(), "dev", false);
    Map<String, Object> result = ReflectionTestUtils.invokeMethod(
        evaluator, "evaluateSample", sample, new ArrayList<>(), new ArrayList<>());

    assertThat(result).containsEntry("outcome", "NO_RESULT").containsEntry("evidenceRecall", null);
    assertThat(RagEvalMetrics.metricsOf(List.of(result)))
        .containsEntry("inScope", 0).containsEntry("EvidenceRecall@K", null);
  }

  @Test
  @DisplayName("自然语言拒答仍记录原业务状态，语义复核保持 PENDING 并保留完整上下文")
  void naturalRefusalIsNotAutomaticallyScoredFromBusinessStatus() {
    String answer = "根据知识库内容，无法回答 RabbitMQ 镜像队列的配置方法。";
    RagQueryExecution execution = new RagQueryExecution("测试问题", "测试问题",
        List.of("测试问题"), 8, 0.28,
        List.of(new RagQueryExecution.RetrievedDoc(1, "上下文".repeat(100), 0.9, Map.of())),
        1, 2, 3, answer, "ANSWERED");
    List<Map<String, Object>> bad = new ArrayList<>();
    Map<String, Object> result = evaluateStream(execution, true, true, new ArrayList<>(), bad);

    assertThat(result).containsEntry("businessRejected", false)
        .doesNotContainKey("predictedReject");
    Map<?, ?> review = (Map<?, ?>) result.get("semanticRejectionReview");
    assertThat(review.get("status")).isEqualTo("PENDING");
    assertThat(review.get("rejected")).isNull();
    assertThat((String) review.get("answerSha256")).hasSize(64);
    Map<?, ?> doc = (Map<?, ?>) ((List<?>) result.get("retrievedDocs")).getFirst();
    assertThat(doc.get("text")).isEqualTo("上下文".repeat(100));
    assertThat(bad.getFirst()).containsEntry("reason", "BUSINESS_OOS_NOT_REJECTED");
    assertThat(RagEvalMetrics.semanticRejectionMetrics(List.of(result)))
        .containsEntry("samples", 0).containsEntry("pendingSamples", 1);
  }

  @Test
  @DisplayName("服务错误保留失败轨迹，不进入检索评分、拒答预测或忠实度复核")
  void errorTraceIsNotScoredAsAnAnswer() {
    for (String outcome : List.of("ERROR", "CANCELLED", "UNEXPECTED")) {
      RagQueryExecution execution = new RagQueryExecution("测试问题", "改写问题",
          List.of("改写问题"), 8, 0.28,
          List.of(new RagQueryExecution.RetrievedDoc(1, "正确证据", 0.9, Map.of())),
          10, 20, 30, "服务失败", outcome);
      List<Map<String, Object>> faith = new ArrayList<>();
      List<Map<String, Object>> bad = new ArrayList<>();
      Map<String, Object> result = evaluateStream(execution, false, true, faith, bad);

      assertThat(result).containsEntry("outcome", outcome)
          .containsEntry("hit", null).containsEntry("evidenceRecall", null)
          .containsEntry("businessRejected", null).containsEntry("semanticRejectionReview", null)
          .containsEntry("generationMs", 30L);
      assertThat(faith).isEmpty();
      assertThat(bad.getFirst()).containsEntry("reason", "EXECUTION_FAILURE");
      assertThat(RagEvalMetrics.businessRejectionMetrics(List.of(result)))
          .containsEntry("tn", 0).containsEntry("samples", 0);
    }
  }

  @Test
  @DisplayName("缺少执行轨迹不再伪造成 NO_RESULT 拒答")
  void missingTraceIsAHarnessError() {
    List<Map<String, Object>> faith = new ArrayList<>();
    Map<String, Object> result = evaluateStream(null, true, false, faith, new ArrayList<>());
    assertThat(result).containsEntry("outcome", "HARNESS_ERROR")
        .containsEntry("businessRejected", null).containsEntry("semanticRejectionReview", null);
    assertThat(faith).isEmpty();
    assertThat(RagEvalMetrics.businessRejectionMetrics(List.of(result)))
        .containsEntry("tp", 0).containsEntry("samples", 0);
  }

  @Test
  @DisplayName("单题生成超时作为执行错误保留，不进入质量分母或自动重试")
  void generationTimeoutIsNotScored() {
    KnowledgeBaseQueryService service = mock(KnowledgeBaseQueryService.class);
    when(service.answerQuestionStream(anyList(), anyString(), anyList(), any()))
        .thenReturn(RagEvalGeneration.withinDeadline(Flux.never(), Duration.ofMillis(20)));
    RagEvaluationTest evaluator = new RagEvaluationTest();
    ReflectionTestUtils.setField(evaluator, "queryService", service);
    ReflectionTestUtils.setField(evaluator, "fixtureKbIds", Map.of("test.md", 1L));
    RagEvalSample sample = new RagEvalSample("timeout", "测试问题", List.of(), "test.md",
        List.of(), true, List.of(), "dev", true);
    List<Map<String, Object>> faith = new ArrayList<>();
    List<Map<String, Object>> bad = new ArrayList<>();
    Map<String, Object> result = ReflectionTestUtils.invokeMethod(
        evaluator, "evaluateSample", sample, faith, bad);
    assertThat(result).containsEntry("outcome", "HARNESS_ERROR")
        .containsEntry("hit", null).containsEntry("businessRejected", null)
        .containsEntry("semanticRejectionReview", null);
    assertThat(result.get("error").toString()).contains("TimeoutException");
    assertThat(faith).isEmpty();
    assertThat(bad).hasSize(1);
    assertThat(RagEvalMetrics.businessRejectionMetrics(List.of(result)))
        .containsEntry("samples", 0).containsEntry("excludedExecutionSamples", 1);
    verify(service).answerQuestionStream(anyList(), anyString(), anyList(), any());
  }

  private Map<String, Object> evaluateStream(RagQueryExecution execution, boolean shouldReject,
                                             boolean emitTrace,
                                             List<Map<String, Object>> faith,
                                             List<Map<String, Object>> bad) {
    KnowledgeBaseQueryService service = mock(KnowledgeBaseQueryService.class);
    when(service.answerQuestionStream(anyList(), anyString(), anyList(), any()))
        .thenAnswer(invocation -> {
          Consumer<RagQueryExecution> collector = invocation.getArgument(3);
          if (emitTrace) {
            collector.accept(execution);
          }
          return Flux.just("输出文本");
        });
    RagEvaluationTest evaluator = new RagEvaluationTest();
    ReflectionTestUtils.setField(evaluator, "queryService", service);
    ReflectionTestUtils.setField(evaluator, "fixtureKbIds", Map.of("test.md", 1L));
    RagEvalSample sample = new RagEvalSample("sample", "测试问题", List.of(), "test.md",
        List.of(new RagEvalSample.Evidence("evidence", "正确证据")),
        shouldReject, List.of("测试"), "dev", true);
    return ReflectionTestUtils.invokeMethod(evaluator, "evaluateSample", sample, faith, bad);
  }
}
