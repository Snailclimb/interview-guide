package interview.guide.common.evaluation;

import interview.guide.common.ai.StructuredOutputInvoker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.DefaultResourceLoader;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("统一评估服务分组装批测试")
class UnifiedEvaluationServiceTest {

  @Mock
  private StructuredOutputInvoker structuredOutputInvoker;
  @Mock
  private ChatClient chatClient;
  private final org.springframework.core.io.DefaultResourceLoader resourceLoader =
      new org.springframework.core.io.DefaultResourceLoader();

  private UnifiedEvaluationService service;
  private final List<String> batchPrompts = new ArrayList<>();
  private int batchInvokeCount = 0;

  @BeforeEach
  void setUp() throws Exception {
    InterviewEvaluationProperties properties = new InterviewEvaluationProperties();
    service = new UnifiedEvaluationService(
        structuredOutputInvoker, new DefaultResourceLoader(), properties);
    batchPrompts.clear();
  }

  /**
   * 按批调用结构化输出：从 userPrompt 中解析本批 questionIndex，
   * 可定制每批返回的索引集合与分数
   */
  private void stubInvoker(java.util.function.IntFunction<Integer> scoreByIndex) {
    when(structuredOutputInvoker.invoke(
        any(), anyString(), anyString(), any(), any(), anyString(), anyString(), any(Logger.class)))
    .thenAnswer(invocation -> {
      String userPrompt = invocation.getArgument(2);
      Object converter = invocation.getArgument(3);
      if (!userPrompt.contains("问答记录开始")) {
        return new Object(); // 汇总调用不会被读取，报告使用兜底
      }
      batchPrompts.add(extractQaSection(userPrompt));
      List<Integer> indexes = extractQuestionIndexes(userPrompt);
      List<UnifiedEvaluationService.QuestionEvalDTO> evals = indexes.stream()
          .filter(idx -> scoreByIndex.apply(idx) != null)
          .map(idx -> eval(
              idx, scoreByIndex.apply(idx)))
          .collect(Collectors.toList());
      return report(evals);
    });
  }

  private static UnifiedEvaluationService.QuestionEvalDTO eval(int index, int score) {
    return new UnifiedEvaluationService.QuestionEvalDTO(index, score, "反馈" + index, "参考" + index, List.of());
  }

  private static UnifiedEvaluationService.BatchReportDTO report(
      List<UnifiedEvaluationService.QuestionEvalDTO> evals) {
    return new UnifiedEvaluationService.BatchReportDTO(80, "批次评语", List.of(), List.of(), evals);
  }

  private static String extractQaSection(String prompt) {
    int start = prompt.indexOf("---问答记录开始---");
    int end = prompt.indexOf("---问答记录结束---");
    return start >= 0 && end > start ? prompt.substring(start, end) : prompt;
  }

  private static List<Integer> extractQuestionIndexes(String prompt) {
    Matcher matcher = Pattern.compile("(?m)^问题 questionIndex=(\\d+)").matcher(prompt);
    List<Integer> indexes = new ArrayList<>();
    while (matcher.find()) {
      int idx = Integer.parseInt(matcher.group(1));
      if (!indexes.contains(idx)) {
        indexes.add(idx);
      }
    }
    return indexes;
  }

  private List<Integer> batchSizes() {
    return batchPrompts.stream()
        .map(p -> extractQuestionIndexes(p).size())
        .toList();
  }

  private static interview.guide.common.evaluation.QaRecord question(int index, String category) {
    return new interview.guide.common.evaluation.QaRecord(index, "问题" + index, category, "回答" + index);
  }

  private static interview.guide.common.evaluation.QaRecord followUp(int index, int parent) {
    return new interview.guide.common.evaluation.QaRecord(index, "追问" + index, "Java 基础",
        "追问回答" + index, true, parent);
  }

  private static String feedbackOf(EvaluationReport report, int questionIndex) {
    return report.questionDetails().stream()
        .filter(q -> q.questionIndex() == questionIndex)
        .findFirst().orElseThrow().feedback();
  }

  private static int scoreOf(EvaluationReport report, int questionIndex) {
    return report.questionDetails().stream()
        .filter(q -> q.questionIndex() == questionIndex)
        .findFirst().orElseThrow().score();
  }

  @Nested
  @DisplayName("分组与装批")
  class GroupingAndBatching {

    @Test
    @DisplayName("7 道独立题 + 1 主问题 + 2 追问：最后 3 题进入同一批")
    void shouldKeepFollowUpsWithParentInSameBatch() {
      stubInvoker(idx -> 80);
      List<interview.guide.common.evaluation.QaRecord> records = new ArrayList<>();
      for (int i = 0; i < 7; i++) {
        records.add(question(i, "Java 基础"));
      }
      records.add(question(7, "Redis"));
      records.add(followUp(8, 7));
      records.add(followUp(9, 7));

      service.evaluate(chatClient, "s1", records, null);

      assertThat(batchSizes()).containsExactly(7, 3);
      assertThat(batchPrompts.get(1)).contains("questionIndex=7");
      assertThat(batchPrompts.get(1)).contains("questionIndex=8");
      assertThat(batchPrompts.get(1)).contains("questionIndex=9");
      assertThat(batchPrompts.get(1)).contains("（追问，针对 questionIndex=7）");
      assertThat(batchPrompts.get(0)).doesNotContain("追问");
    }

    @Test
    @DisplayName("包含 10 道题的问答组独占一个超限批次")
    void shouldKeepOversizedGroupInSingleBatch() {
      stubInvoker(idx -> 80);
      List<interview.guide.common.evaluation.QaRecord> records = new ArrayList<>();
      records.add(question(0, "Java 基础"));
      for (int i = 1; i <= 9; i++) {
        records.add(followUp(i, 0));
      }

      service.evaluate(chatClient, "s2", records, null);

      // 10 题的组不可拆分，独占一个超限批次
      assertThat(batchSizes()).containsExactly(10);
    }

    @Test
    @DisplayName("追问父索引不存在时独立成组且不抛异常")
    void shouldDegradeFollowUpWithMissingParent() {
      stubInvoker(idx -> 80);
      List<interview.guide.common.evaluation.QaRecord> records = new ArrayList<>();
      for (int i = 0; i < 7; i++) {
        records.add(question(i, "Java 基础"));
      }
      records.add(followUp(7, 99));

      service.evaluate(chatClient, "s3", records, null);

      assertThat(batchSizes()).containsExactly(8);
    }

    @Test
    @DisplayName("两个主问题各自带追问时保持输入顺序")
    void shouldPreserveInputOrderForTwoGroups() {
      stubInvoker(idx -> 80);
      List<interview.guide.common.evaluation.QaRecord> records = List.of(
          question(0, "MySQL"), followUp(1, 0),
          question(2, "Redis"), followUp(3, 2));

      service.evaluate(chatClient, "s4", records, null);

      assertThat(batchSizes()).containsExactly(4);
      String prompt = batchPrompts.get(0);
      int idx0 = prompt.indexOf("questionIndex=0");
      int idx1 = prompt.indexOf("questionIndex=1");
      int idx2 = prompt.indexOf("questionIndex=2");
      int idx3 = prompt.indexOf("questionIndex=3");
      assertThat(idx0).isLessThan(idx1).isLessThan(idx2).isLessThan(idx3);
    }

    @Test
    @DisplayName("无关系字段时与固定分批行为兼容")
    void shouldBehaveLikeFixedBatchingWithoutRelations() {
      stubInvoker(idx -> 80);
      List<interview.guide.common.evaluation.QaRecord> records = new ArrayList<>();
      for (int i = 0; i < 17; i++) {
        records.add(question(i, "Java 基础"));
      }

      service.evaluate(chatClient, "s5", records, null);

      assertThat(batchSizes()).containsExactly(8, 8, 1);
    }
  }

  @Nested
  @DisplayName("批次失败按组二分恢复（P1-05）")
  class FallbackRecovery {

    private java.util.function.Predicate<List<Integer>> failPredicate;

    /**
     * 按批内题目索引决定成败：failPredicate 为 true 时返回 null（模拟结构化输出失败）。
     * 统计批次级 invoke 次数（含"问答记录开始"的调用），汇总调用不计。
     */
    private void stubBatchOutcome(java.util.function.Predicate<List<Integer>> shouldFail) {
      batchPrompts.clear();
      when(structuredOutputInvoker.invoke(
          any(), anyString(), anyString(), any(), any(), anyString(), anyString(), any(Logger.class)))
      .thenAnswer(invocation -> {
        String userPrompt = invocation.getArgument(2);
        if (!userPrompt.contains("问答记录开始")) {
          return new Object();
        }
        List<Integer> indexes = extractQuestionIndexes(userPrompt);
        batchInvokeCount++;
        if (shouldFail.test(indexes)) {
          return null;
        }
        batchPrompts.add(extractQaSection(userPrompt));
        return report(indexes.stream().map(i -> eval(i, 80)).toList());
      });
    }

    private int batchCallCount() {
      return batchInvokeCount;
    }

    private UnifiedEvaluationService buildService(InterviewEvaluationProperties properties) throws Exception {
      return new UnifiedEvaluationService(structuredOutputInvoker, resourceLoader, properties);
    }

    @Test
    @DisplayName("正常批次只调用一次（不增加模型请求）")
    void singleCallOnSuccess() throws Exception {
      stubBatchOutcome(indexes -> false);
      List<interview.guide.common.evaluation.QaRecord> records = new ArrayList<>();
      for (int i = 0; i < 8; i++) {
        records.add(question(i, "Java 基础"));
      }

      service.evaluate(chatClient, "f1", records, null);

      assertThat(batchCallCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("8 组中 index=3 失败：其余组正常，坏组降级且额外调用受预算限制")
    void badGroupDegradesAlone() throws Exception {
      stubBatchOutcome(indexes -> indexes.contains(3));
      List<interview.guide.common.evaluation.QaRecord> records = new ArrayList<>();
      for (int i = 0; i < 8; i++) {
        records.add(question(i, "Java 基础"));
      }

      EvaluationReport report = service.evaluate(chatClient, "f2", records, null);

      // 含 3 的批全部失败；其余 7 题正常 80 分
      for (int i = 0; i < 8; i++) {
        if (i == 3) {
          assertThat(scoreOf(report, 3)).isZero();
          assertThat(feedbackOf(report, 3)).contains("模型评估失败后的系统降级");
        } else {
          assertThat(scoreOf(report, i)).isEqualTo(80);
        }
      }
      // 额外批次调用受预算限制（默认 6）：首轮 1 + 额外 ≤6
      assertThat(batchCallCount()).isLessThanOrEqualTo(7);
      assertThat(batchCallCount()).isGreaterThan(1);
    }

    @Test
    @DisplayName("主问题+追问构成的单组失败：不逐题拆开，只整体加试一次")
    void groupWithFollowUpsNotSplitByQuestion() throws Exception {
      stubBatchOutcome(indexes -> true);
      List<interview.guide.common.evaluation.QaRecord> records = List.of(
          question(0, "Redis"), followUp(1, 0), followUp(2, 0));

      EvaluationReport report = service.evaluate(chatClient, "f3", records, null);

      // 首轮 1 次 + 单组加试 1 次，绝不出现单题批次
      assertThat(batchCallCount()).isEqualTo(2);
      for (int i = 0; i <= 2; i++) {
        assertThat(feedbackOf(report, i)).contains("模型评估失败后的系统降级");
        assertThat(scoreOf(report, i)).isZero();
      }
    }

    @Test
    @DisplayName("17 题三批全部失败：额外调用不超过共享预算，结果完整")
    void allBatchesFailWithinSharedBudget() throws Exception {
      stubBatchOutcome(indexes -> true);
      List<interview.guide.common.evaluation.QaRecord> records = new ArrayList<>();
      for (int i = 0; i < 17; i++) {
        records.add(question(i, "Java 基础"));
      }

      EvaluationReport report = service.evaluate(chatClient, "f4", records, null);

      // 首轮 3 次 + 额外 ≤ 6 = 总批次调用 ≤ 9
      assertThat(batchCallCount()).isLessThanOrEqualTo(9);
      assertThat(report.questionDetails()).hasSize(17);
      for (int i = 0; i < 17; i++) {
        assertThat(scoreOf(report, i)).isZero();
      }
    }

    @Test
    @DisplayName("开关关闭：首轮失败后无额外调用，保持整批降级行为")
    void disabledKeepsLegacyDegrade() throws Exception {
      InterviewEvaluationProperties properties = new InterviewEvaluationProperties();
      properties.setFallbackSplitEnabled(false);
      service = buildService(properties);
      stubBatchOutcome(indexes -> true);
      List<interview.guide.common.evaluation.QaRecord> records = new ArrayList<>();
      for (int i = 0; i < 8; i++) {
        records.add(question(i, "Java 基础"));
      }

      EvaluationReport report = service.evaluate(chatClient, "f5", records, null);

      assertThat(batchCallCount()).isEqualTo(1);
      for (int i = 0; i < 8; i++) {
        assertThat(feedbackOf(report, i)).contains("该题未成功生成评估结果");
      }
    }
  }

  @Nested
  @DisplayName("结果归并")
  class Merging {
    @Test
    @DisplayName("报告拒绝越界分数，合法的百分制低分保持原值")
    void validatesIndividualScoreRange() {
      stubInvoker(idx -> List.of(-1, 101, 8, 100).get(idx));
      var report = service.evaluate(chatClient, "scale", List.of(question(0, "Java"),
          question(1, "Java"), question(2, "Java"), question(3, "Java")), null);
      assertThat(report.questionDetails()).extracting(item -> item.score())
          .containsExactly(0, 0, 8, 100);
      assertThat(feedbackOf(report, 1)).contains("超出");
      assertThat(report.overallScore()).isEqualTo(27);
    }


    @Test
    @DisplayName("模型返回条数少于输入条数时缺失项按原索引降级为 0 分")
    void shouldDegradeMissingIndexesToZero() {
      // 只返回索引 1 和 3（0-based），缺失 0 与 2
      stubInvoker(idx -> idx == 1 || idx == 3 ? 90 : null);
      List<interview.guide.common.evaluation.QaRecord> records = List.of(
          question(0, "Java 基础"), question(1, "Java 基础"),
          question(2, "MySQL"), question(3, "MySQL"));

      EvaluationReport report = service.evaluate(chatClient, "s6", records, null);

      assertThat(scoreOf(report, 0)).isZero();
      assertThat(scoreOf(report, 1)).isEqualTo(90);
      assertThat(scoreOf(report, 2)).isZero();
      assertThat(scoreOf(report, 3)).isEqualTo(90);
    }

    @Test
    @DisplayName("模型返回乱序、重复与越界索引时合法项按索引映射")
    void shouldMapByIndexForDisorderedResults() {
      // 模拟模型返回：重复返回索引 0、越界索引 99、乱序返回 2/0
      when(structuredOutputInvoker.invoke(
          any(), anyString(), anyString(), any(), any(), anyString(), anyString(), any(Logger.class)))
      .thenAnswer(invocation -> {
        String userPrompt = invocation.getArgument(2);
        if (!userPrompt.contains("问答记录开始")) {
          return new Object();
        }
        batchPrompts.add(extractQaSection(userPrompt));
        return report(List.of(
            eval(2, 70),
            eval(0, 60),
            eval(99, 100),
            eval(0, 55)));
      });

      List<interview.guide.common.evaluation.QaRecord> records = List.of(
          question(0, "Java 基础"), question(1, "Redis"), question(2, "MySQL"));

      EvaluationReport report = service.evaluate(chatClient, "s7", records, null);

      assertThat(scoreOf(report, 0)).isEqualTo(60);
      assertThat(scoreOf(report, 1)).isZero();
      assertThat(scoreOf(report, 2)).isEqualTo(70);
      assertThat(report.questionDetails()).hasSize(3);
    }

    @Test
    @DisplayName("模型从 1 编号且倒序返回时按题号还原评分")
    void shouldNormalizeOneBasedIndexesBeforeMapping() {
      // 同时覆盖题号偏移和乱序。
      when(structuredOutputInvoker.invoke(
          any(), anyString(), anyString(), any(), any(), anyString(), anyString(), any(Logger.class)))
      .thenAnswer(invocation -> {
        String userPrompt = invocation.getArgument(2);
        if (!userPrompt.contains("问答记录开始")) {
          return new Object();
        }
        batchPrompts.add(extractQaSection(userPrompt));
        return report(List.of(
            eval(2, 40),
            eval(1, 90)));
      });

      List<interview.guide.common.evaluation.QaRecord> records = List.of(
          question(0, "Java 基础"), question(1, "Redis"));

      EvaluationReport report = service.evaluate(chatClient, "s8", records, null);

      assertThat(scoreOf(report, 0)).isEqualTo(90);
      assertThat(scoreOf(report, 1)).isEqualTo(40);
      assertThat(report.questionDetails()).extracting(EvaluationReport.QuestionEvaluation::feedback)
          .containsExactly("反馈1", "反馈2");
      assertThat(report.referenceAnswers()).extracting(EvaluationReport.ReferenceAnswer::referenceAnswer)
          .containsExactly("参考1", "参考2");
    }
  }

  @Test
  @DisplayName("Prompt 渲染包含内部索引与追问标注")
  void shouldRenderInternalIndexesAndFollowUpMarkers() {
    stubInvoker(idx -> 80);
    service.evaluate(chatClient, "s9",
        List.of(question(5, "Redis"), followUp(6, 5)), null);

    String prompt = batchPrompts.get(0);
    assertThat(prompt).contains("问题 questionIndex=5 [Redis]: 问题5");
    assertThat(prompt).contains("问题 questionIndex=6 [Java 基础]（追问，针对 questionIndex=5）: 追问6");
  }
}
