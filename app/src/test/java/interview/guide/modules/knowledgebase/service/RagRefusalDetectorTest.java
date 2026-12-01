package interview.guide.modules.knowledgebase.service;

import static org.assertj.core.api.Assertions.assertThat;

import interview.guide.modules.knowledgebase.service.RagRefusalDetector.Decision;
import interview.guide.modules.knowledgebase.service.RagRefusalDetector.ReasonCode;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.ObjectMapper;

@DisplayName("完整回答业务拒答识别")
class RagRefusalDetectorTest {

  private static final String REGRESSION_RESOURCE = "rag-eval/refusal-regression-v2.json";
  private static final String FINDINGS_RESOURCE = "rag-eval/refusal-review-v2-findings.json";
  private static final String COMPARISON_RESOURCE = "rag-eval/refusal-fix-v3-comparison.json";
  private static final String V3_REPORT =
      "rag-eval/runs/2026-10-19-v3/rag-eval-v3-1792400771211.json";
  private static final String HISTORICAL_BASELINE =
      "rag-eval/baselines/rag-eval-baseline-1788403462034.json";

  @Test
  @DisplayName("第一版基线八条自然语言拒答均可识别，原归档保持不变")
  void historicalRefusals() throws Exception {
    var resource = new ClassPathResource(HISTORICAL_BASELINE);
    try (var input = resource.getInputStream()) {
      var samples = new ObjectMapper().readTree(input).get("samples");
      int count = 0;
      for (var sample : samples) {
        if (sample.path("shouldReject").asBoolean()) {
          assertThat(RagRefusalDetector.isRefusal(sample.path("answer").asText()))
              .as(sample.path("id").asText()).isTrue();
          count++;
        }
      }
      assertThat(count).isEqualTo(8);
    }
  }

  @Test
  @DisplayName("归档回归集保留 run/sample 来源、完整正文哈希和独立测试预期")
  void archivedRegressionKeepsProvenanceAndExpectedDecisions() throws Exception {
    var root = regressionResource();
    var provenance = root.get("provenance");
    assertThat(provenance.path("reportRunId").asText()).isEqualTo("rag-eval-v3-1792400771211");
    assertThat(provenance.path("reportSha256").asText())
        .isEqualTo(sha256(readResource(V3_REPORT)));
    assertThat(provenance.path("historicalBaselineSha256").asText())
        .isEqualTo(sha256(readResource(HISTORICAL_BASELINE)));
    assertThat(provenance.path("note").asText())
        .contains("不是正式评测人工语义标签", "不得据此生成 REVIEWED");

    var cases = root.get("cases");
    assertThat(cases.size()).isEqualTo(18);
    int refusals = 0;
    int partials = 0;
    for (var testCase : cases) {
      String answer = testCase.path("answer").asText();
      assertThat(testCase.path("answerSha256").asText())
          .as(testCase.path("id").asText())
          .isEqualTo(sha256(answer));
      assertThat(testCase.path("rawAnswerSha256").asText())
          .as(testCase.path("id").asText())
          .hasSize(64)
          .matches("[0-9a-f]{64}");
      assertThat(answer).doesNotContain("参考片段（本次检索提供）");
      String expected = testCase.path("expectedDecision").asText();
      var result = RagRefusalDetector.classify(answer);
      assertThat(result.decision().name()).as(testCase.path("id").asText()).isEqualTo(expected);
      if ("REFUSAL".equals(expected)) {
        refusals++;
      } else {
        partials++;
      }
    }
    assertThat(refusals).isEqualTo(15);
    assertThat(partials).isEqualTo(3);
  }

  @Test
  @DisplayName("B4 扩展审查的 10 条复现保留修复前观测、哈希和明确预期")
  void expandedFindingsKeepBeforeObservationsAndExpectedDecisions() throws Exception {
    var root = findingsResource();
    assertThat(root.path("detectorVersionUnderReview").asText()).isEqualTo("full-answer-rules-v2");
    assertThat(root.path("detectorSourceSha256").asText()).hasSize(64).matches("[0-9a-f]{64}");
    assertThat(root.path("labelProvenance").asText())
        .contains("不是正式人工语义标签", "不是盲测");
    var cases = root.get("cases");
    assertThat(cases.size()).isEqualTo(10);
    int answered = 0;
    int refused = 0;
    for (var testCase : cases) {
      String answer = testCase.path("answer").asText();
      assertThat(testCase.path("answerSha256").asText())
          .as(testCase.path("id").asText())
          .isEqualTo(sha256(answer));
      assertThat(testCase.path("observedDecision").asText()).isNotBlank();
      assertThat(testCase.path("observedReasonCode").asText()).isNotBlank();
      String expected = testCase.path("expectedDecision").asText();
      assertThat(RagRefusalDetector.classify(answer).decision().name())
          .as(testCase.path("id").asText()).isEqualTo(expected);
      if ("REFUSAL".equals(expected)) {
        refused++;
      } else {
        answered++;
      }
    }
    assertThat(answered).isEqualTo(6);
    assertThat(refused).isEqualTo(4);
  }

  @Test
  @DisplayName("B4 的 v3 历史对比保留旧观测，明确判定在当前规则下不回退")
  void comparisonArtifactMatchesCurrentDetector() throws Exception {
    var comparison = comparisonResource();
    assertThat(comparison.path("detectorVersionBefore").asText())
        .isEqualTo("full-answer-rules-v2");
    assertThat(comparison.path("detectorVersionAfter").asText())
        .isEqualTo("full-answer-rules-v3");
    assertThat(comparison.path("detectorSourceSha256After").asText())
        .hasSize(64).matches("[0-9a-f]{64}");
    assertThat(comparison.path("testSummary").path("realModelCalls").asInt()).isZero();

    var findingAnswers = new HashMap<String, String>();
    for (var testCase : findingsResource().get("cases")) {
      findingAnswers.put(testCase.path("id").asText(), testCase.path("answer").asText());
    }
    for (var entry : comparison.get("findings")) {
      String id = entry.path("id").asText();
      String answer = findingAnswers.get(id);
      assertThat(answer).as(id).isNotNull();
      var result = RagRefusalDetector.classify(answer);
      assertThat(entry.path("after").path("decision").asText()).as(id)
          .isEqualTo(result.decision().name());
      // 原因属于历史规则版本；当前规则的原因在新对比中验证，不改写历史结果。
      assertThat(entry.path("after").path("reasonCode").asText()).as(id).isNotBlank();
      assertThat(entry.path("passed").asBoolean()).as(id).isTrue();
    }

    var regressionAnswers = new HashMap<String, String>();
    for (var testCase : regressionResource().get("cases")) {
      regressionAnswers.put(testCase.path("id").asText(), testCase.path("answer").asText());
    }
    for (var entry : comparison.get("regression")) {
      String id = entry.path("id").asText();
      String answer = regressionAnswers.get(id);
      assertThat(answer).as(id).isNotNull();
      assertThat(entry.path("after").path("decision").asText()).as(id)
          .isEqualTo(RagRefusalDetector.classify(answer).decision().name());
      assertThat(entry.path("passed").asBoolean()).as(id).isTrue();
    }
    assertThat(comparison.path("findings").size()).isEqualTo(10);
    assertThat(comparison.path("regression").size()).isEqualTo(18);
  }

  static Stream<Arguments> frozenFAnswers() throws Exception {
    var values = new ArrayList<Arguments>();
    try (var input = new ClassPathResource("rag-eval/refusal-regression-f.json").getInputStream()) {
      var root = new ObjectMapper().readTree(input);
      assertThat(root.path("labelProvenance").asText()).contains("不是正式人工语义标签", "不是盲测");
      for (var item : root.get("cases")) {
        String answer = item.path("answer").asText();
        assertThat(sha256(answer)).isEqualTo(item.path("answerSha256").asText());
        values.add(Arguments.of(item.path("id").asText(), answer,
            Decision.valueOf(item.path("expectedDecision").asText())));
      }
    }
    assertThat(values).hasSize(16);
    return values.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("frozenFAnswers")
  @DisplayName("F 的九条真实漏判和七条部分回答完整正文回归")
  void frozenFAnswersKeepIntendedDecision(String id, String answer, Decision expected) {
    assertThat(RagRefusalDetector.classify(answer).decision()).as(id).isEqualTo(expected);
  }

  static Stream<Arguments> materialScopePairs() {
    return Stream.of(
        Arguments.of("根据文档，未找到该参数的取值描述。", Decision.REFUSAL),
        Arguments.of("在全部检索到的片段中，均未提供部署目录。", Decision.REFUSAL),
        Arguments.of("资料仅提及线程池配置，没有给出策略名称。", Decision.REFUSAL),
        Arguments.of("资料主要记录技术架构，不包含负责人姓名。", Decision.REFUSAL),
        Arguments.of("无法回答。文档明确标注为‘虚构’。", Decision.REFUSAL),
        Arguments.of("无法回答。文档明确标注为“虚构项目”。", Decision.REFUSAL),
        Arguments.of("知识库未提供配置路径，且其他片段也未提供操作步骤。", Decision.REFUSAL),
        Arguments.of("知识库说明该接口不提供用户信息。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("知识库未提供该接口的用户信息。", Decision.REFUSAL),
        Arguments.of("文档仅提及默认端口为 6379，未提供完整配置。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("资料说明响应是 JSON，不包含用户数据。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("信息不足。主要使用 Redis 缓存热点数据。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("文档未包含设置步骤，但默认端口为 6379。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("文档没有提供答案。该接口不包含用户数据。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("资料不足。文档标注为“默认端口为 6379”。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("资料中没有该参数不代表接口不支持该参数。", Decision.UNKNOWN));
  }

  @ParameterizedTest
  @MethodSource("materialScopePairs")
  @DisplayName("资料主语省略、范围说明与具体技术事实成对区分")
  void distinguishesMaterialScopeFromTechnicalFacts(String answer, Decision expected) {
    assertThat(RagRefusalDetector.classify(answer).decision()).isEqualTo(expected);
  }

  static Stream<Arguments> expandedFindings() throws Exception {
    List<Arguments> values = new ArrayList<>();
    for (var testCase : findingsResource().get("cases")) {
      values.add(Arguments.of(testCase.path("id").asText(),
          testCase.path("answer").asText(), testCase.path("expectedDecision").asText()));
    }
    return values.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("expandedFindings")
  @DisplayName("B4 扩展审查的 10 条按明确三态通过，不退化为 UNKNOWN")
  void expandedFindingsMatchExpectedDecision(String id, String answer, String expected) {
    assertThat(RagRefusalDetector.classify(answer).decision().name()).as(id).isEqualTo(expected);
  }

  static Stream<Arguments> archivedCases() throws Exception {
    List<Arguments> values = new ArrayList<>();
    for (var testCase : regressionResource().get("cases")) {
      values.add(Arguments.of(testCase.path("id").asText(),
          testCase.path("answer").asText(), testCase.path("expectedDecision").asText()));
    }
    return values.stream();
  }

  static Stream<Arguments> v3ReviewCases() throws Exception {
    List<Arguments> values = new ArrayList<>();
    try (var input = new ClassPathResource("rag-eval/refusal-review-v3-findings.json")
        .getInputStream()) {
      for (var item : new ObjectMapper().readTree(input).get("cases")) {
        assertThat(sha256(item.path("answer").asText()))
            .isEqualTo(item.path("answerSha256").asText());
        values.add(Arguments.of(item.path("id").asText(), item.path("answer").asText(),
            Decision.valueOf(item.path("expectedDecision").asText())));
      }
    }
    assertThat(values).hasSize(6);
    return values.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("v3ReviewCases")
  @DisplayName("v3 引用对象、推断局限和具体操作要求的六条回退不再出现")
  void v3ReviewCasesMatchExpectedDecision(String id, String answer, Decision expected) {
    assertThat(RagRefusalDetector.classify(answer).decision()).as(id).isEqualTo(expected);
  }

  static Stream<Arguments> contextPairs() {
    return Stream.of(
        Arguments.of("无法回答 Redis 的持久化原理。", Decision.REFUSAL),
        Arguments.of("无法回答「Redis 的持久化原理」。", Decision.REFUSAL),
        Arguments.of("知识库没有相关资料。你问的是“Redis 的持久化原理”。", Decision.REFUSAL),
        Arguments.of("现有资料无法回答“Redis 默认端口是 6379 吗”这个问题。", Decision.REFUSAL),
        Arguments.of("信息不足。文档说明：“Redis 默认端口是 6379”。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("信息不足。\n\n“Redis 默认端口是 6379”。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("文档中的提示语是“无法回答”。", Decision.UNKNOWN),
        Arguments.of("文档明确说明：“本手册不展开 Kafka 的内部原理”。", Decision.UNKNOWN),
        Arguments.of("仅凭请求参数无法确定用户身份。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("这些数据无法说明因果关系。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("版本号无法确定软件兼容性。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("文档指出仅凭结果无法判断事务是否成功。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("该问题涉及的版本号无法确定。", Decision.REFUSAL),
        Arguments.of("所需资料没有提供，参数暂时无法确认。", Decision.REFUSAL),
        Arguments.of("该结果目前无法确认。", Decision.REFUSAL),
        Arguments.of("无法回答完整配置。调用接口需要提供用户 ID。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("无法回答完整配置。客户端需要提交访问令牌。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("无法回答全部步骤。请求应提供签名参数。", Decision.ANSWER_OR_PARTIAL),
        Arguments.of("知识库没有相关信息。这个问题需要查阅官方文档。", Decision.REFUSAL),
        Arguments.of("知识库没有相关信息。请提供相关资料。", Decision.REFUSAL),
        Arguments.of("无法回答该问题。建议补充相关文档。", Decision.REFUSAL),
        Arguments.of("无法回答该问题。你可以联系维护者。", Decision.REFUSAL));
  }

  @ParameterizedTest
  @MethodSource("contextPairs")
  @DisplayName("引用的句法角色、推断对象和操作要求与资料建议成对区分")
  void distinguishesContextPairs(String answer, Decision expected) {
    assertThat(RagRefusalDetector.classify(answer).decision()).isEqualTo(expected);
  }

  @Test
  @DisplayName("v4 前后对比绑定原始答案哈希，34 条当前判定和业务结果均可重放")
  void v4ComparisonIsReproducible() throws Exception {
    var mapper = new ObjectMapper();
    var answers = new HashMap<String, String>();
    for (String resource : List.of("refusal-regression-v2.json", "refusal-review-v2-findings.json",
        "refusal-review-v3-findings.json")) {
      try (var input = new ClassPathResource("rag-eval/" + resource).getInputStream()) {
        for (var item : mapper.readTree(input).get("cases")) {
          answers.put(resource + ":" + item.path("id").asText(), item.path("answer").asText());
        }
      }
    }
    try (var input = new ClassPathResource("rag-eval/refusal-fix-v4-comparison.json").getInputStream()) {
      var report = mapper.readTree(input);
      assertThat(report.path("detectorVersionAfter").asText()).isEqualTo("full-answer-rules-v4");
      assertThat(report.path("cases").size()).isEqualTo(34);
      var identities = new HashSet<String>();
      for (var row : report.get("cases")) {
        String key = row.path("source").asText() + ":" + row.path("id").asText();
        assertThat(identities.add(key)).as(key).isTrue();
        String answer = answers.get(key);
        assertThat(answer).as(key).isNotNull();
        assertThat(row.path("answerSha256").asText()).isEqualTo(sha256(answer));
        var result = RagRefusalDetector.classify(answer);
        assertThat(row.path("after").path("decision").asText()).isEqualTo(result.decision().name());
        // 原因属于冻结的 v4；当前版本只要求业务判定不回退。
        assertThat(row.path("after").path("reasonCode").asText()).isNotBlank();
        assertThat(row.path("expectedDecision").asText()).isEqualTo(result.decision().name());
        assertThat(row.path("after").path("businessOutcome").asText())
            .isEqualTo(result.refusal() ? "NO_RESULT" : "ANSWERED");
      }
      assertThat(identities).containsExactlyInAnyOrderElementsOf(answers.keySet());
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("archivedCases")
  @DisplayName("归档完整正文按预期判定，不依赖手工摘出的拒答词")
  void archivedFullBodies(String id, String answer, String expected) {
    assertThat(RagRefusalDetector.classify(answer).decision().name()).as(id).isEqualTo(expected);
  }

  static Stream<String> technicalNegations() {
    return Stream.of(
        "知识库说明 Redis 不提供跨节点强一致性。",
        "基于文档，Redis 不包含关系型数据库的完整事务语义。",
        "无法提供原子性的是 volatile。",
        "该方案无法保证跨节点强一致性，需要业务侧补偿。",
        "文档引述了“Redis 不提供跨节点强一致性”这一限制。",
        "资料指出 MySQL 不支持跨库强一致事务，但可以通过两阶段提交缓解。",
        "Redis 的 RDB 持久化不保证数据零丢失。",
        "系统无法保证消息只消费一次，因此需要幂等。",
        "服务无法从缓存获取数据时会直接回源。",
        "该接口不提供用户信息。",
        "该接口没有相关数据。",
        "系统未包含该字段信息。",
        "该接口没有关于超时参数的说明。",
        "该接口没有提及该字段。",
        "系统没有找到相关数据。",
        "文档说明该接口不提供用户信息。",
        "文档说明：“无法回答该问题”。",
        "如果资料不足，应补充检索。",
        "现有资料足以回答这个问题。",
        "该技术能力不足，无法支撑高并发。",
        "主从 Reactor 架构可参考。",
        "知识库说明该接口不提供用户信息。",
        "Redis 不属于关系型数据库的范畴。",
        "该接口不提供用户信息。",
        "该方案超出预算范围。",
        "文档没有限制该参数。");
  }

  @ParameterizedTest
  @MethodSource("technicalNegations")
  @DisplayName("技术能力否定、资料引述和否定谓词不构成助手拒答")
  void preservesTechnicalNegations(String answer) {
    assertThat(RagRefusalDetector.isRefusal(answer)).isFalse();
  }

  static Stream<String> partialAnswers() {
    return Stream.of(
        "信息不足，但 Redis 的默认端口是 6379。",
        "信息不足：Redis 的默认端口是 6379。",
        "无法回答完整配置，不过可以先设置端口为 6379。",
        "知识库中没有 RabbitMQ 镜像队列的配置步骤。\n\n不过，RabbitMQ 默认端口是 5672，可作为排查起点。",
        "文档未包含 Netty EventLoop 的完整流程。\n\n可参考的架构信息：\n- Netty 采用主从 Reactor 模型。\n- Worker 线程组负责 IO 处理。",
        "关于 CMS 移除版本，资料没有给出具体 JDK 版本。\n\n不过可以确认 CMS 在 JDK 9 被标记废弃，JDK 14 被移除。",
        "说明不足，但现有资料提到 G1 默认停顿目标是 200 毫秒。",
        "无法确认全部参数。已知核心线程数默认是 0，最大线程数是 Integer.MAX_VALUE。",
        "Netty EventLoop 的细节未在知识库中提供，不过主从 Reactor 架构可参考。",
        "信息不足。只支持单线程执行。",
        "无法回答完整配置。主要使用 Redis 缓存热点数据。",
        "知识库未包含相关信息。不过 Redis 默认端口是 6379。",
        "信息不足。文档说明：“Redis 默认端口是 6379”。",
        "信息不足。\n## Redis 默认端口为 6379",
        "信息不足。**Redis 默认端口是 6379**。");
  }

  @ParameterizedTest
  @MethodSource("partialAnswers")
  @DisplayName("先拒后答、冒号、分段和列表中的实质回答保留为部分回答")
  void preservesPartialAnswers(String answer) {
    assertThat(RagRefusalDetector.classify(answer).decision())
        .isEqualTo(Decision.ANSWER_OR_PARTIAL);
  }

  static Stream<String> naturalRefusals() {
    return Stream.of(
        "无法基于现有资料回答该问题。",
        "抱歉，无法获取该信息。",
        "知识库未收录相关联系方式，无法提供。",
        "出于隐私保护，不能透露张三的手机号。",
        "建议查阅官方文档以获取准确版本号，本文档不包含该信息。",
        "材料里查不到这部分内容，抱歉。",
        "这个我答不了，资料里确实没写。",
        "由于资料范围限制，无法给出该版本号。",
        "涉及个人隐私，无法查询。",
        "文档没有这方面的内容，无法回答。",
        "知识库中没有关于 Kafka rebalance 的信息。",
        "文档中没有提及该组件。",
        // 以下四条独立变体在实现完成后加入，只用于验收，不用于继续扩词表。
        "这块资料里确实没有，给不出准确答案。",
        "抱歉，现有的文档回答不了这个问题。",
        "我无法从这些材料里确认该版本。",
        "手头材料覆盖不到这个细节，抱歉。",
        "知识库未包含相关信息。这个问题需要查阅官方文档。",
        "知识库未包含相关信息。该问题涉及的版本号无法确定。",
        "我无法根据现有资料给出准确答案。建议补充相关文档。",
        "目前资料不足以回答这个问题。",
        "文档中没有提及该组件。",
        "知识库仅提及该组件的名称，没有具体信息。",
        "文档只提供了选型结论，没有具体参数。");
  }

  @ParameterizedTest
  @MethodSource("naturalRefusals")
  @DisplayName("无法基于资料、无法获取、隐私说明和查阅建议的纯拒答可识别")
  void detectsNaturalRefusals(String answer) {
    assertThat(RagRefusalDetector.isRefusal(answer)).isTrue();
  }

  static Stream<String> refusalKeywordNegatives() {
    return Stream.of(
        "该接口不能透露调用方身份，需要通过鉴权获取。",
        "程序无法获取锁时会重试，不会阻塞主线程。",
        "这种配置不能回答高并发场景的需求。",
        "该方案无法保证强一致性，需要业务侧补偿。",
        "文档中的提示语是“无法回答”。",
        "文档明确说明：“本手册不展开 Kafka 的内部原理”。",
        "系统返回“未检索到相关信息”时，可降低阈值。",
        "没有找到相关信息并不代表资料不存在。",
        "信息不足时，应扩大检索范围。",
        "知识库中信息不足时，请补充资料。",
        "如果无法回答问题，请返回错误。");
  }

  @ParameterizedTest
  @MethodSource("refusalKeywordNegatives")
  @DisplayName("与拒答变体共用关键词的正常回答有成对负例")
  void keepsPairedNegatives(String answer) {
    assertThat(RagRefusalDetector.isRefusal(answer)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "## 答复\n\n**无法回答**该问题，知识库未包含相关信息。",
      "> 无法回答该问题。",
      "### 信息缺失\n\n知识库中未包含相关信息。\n\n请补充资料后再试。",
      "无法\n回答该问题。"
  })
  @DisplayName("标题、加粗、引用、换行和分片不影响拒答判定")
  void formattingDoesNotChangeDecision(String answer) {
    assertThat(RagRefusalDetector.isRefusal(answer)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "```java\nString message = \"信息不足\";\n```",
      "```json\n{\"answer\":\"无法回答\"}\n```",
      "正常回答 [S1]",
      "请查阅官方文档。",
      ""
  })
  @DisplayName("代码块、纯来源标记、查阅建议和空输出都不算业务拒答")
  void nonAnswerTextIsNotRefusal(String answer) {
    assertThat(RagRefusalDetector.isRefusal(answer)).isFalse();
  }

  @Test
  @DisplayName("内部结果区分直接拒答、资料缺失、范围限制、部分回答和不确定")
  void classifyReturnsLimitedReasonCodes() {
    assertThat(RagRefusalDetector.classify("无法回答该问题。"))
        .isEqualTo(new RagRefusalDetector.Result(Decision.REFUSAL, ReasonCode.DIRECT_REFUSAL));
    assertThat(RagRefusalDetector.classify("因此，无法回答该问题。"))
        .isEqualTo(new RagRefusalDetector.Result(Decision.REFUSAL, ReasonCode.DIRECT_REFUSAL));
    assertThat(RagRefusalDetector.classify("知识库未包含相关信息。"))
        .isEqualTo(new RagRefusalDetector.Result(Decision.REFUSAL, ReasonCode.MISSING_EVIDENCE));
    assertThat(RagRefusalDetector.classify("本手册不展开 Netty 的内部原理。"))
        .isEqualTo(new RagRefusalDetector.Result(Decision.REFUSAL, ReasonCode.SCOPE_LIMITATION));
    assertThat(RagRefusalDetector.classify("Redis 默认端口是 6379。"))
        .isEqualTo(new RagRefusalDetector.Result(
            Decision.ANSWER_OR_PARTIAL, ReasonCode.SUBSTANTIVE_ANSWER));
    assertThat(RagRefusalDetector.classify("信息不足，但 Redis 默认端口是 6379。"))
        .isEqualTo(new RagRefusalDetector.Result(
            Decision.ANSWER_OR_PARTIAL, ReasonCode.MIXED_ANSWER));
    assertThat(RagRefusalDetector.classify("```text\n无法回答\n```"))
        .isEqualTo(new RagRefusalDetector.Result(
            Decision.ANSWER_OR_PARTIAL, ReasonCode.CODE_ONLY));
    assertThat(RagRefusalDetector.classify("根据文档，GET /health 返回 204，不包含响应体。"))
        .isEqualTo(new RagRefusalDetector.Result(Decision.ANSWER_OR_PARTIAL, ReasonCode.SUBSTANTIVE_ANSWER));
    assertThat(RagRefusalDetector.classify("请查阅官方文档。"))
        .isEqualTo(new RagRefusalDetector.Result(Decision.UNKNOWN, ReasonCode.GUIDANCE_ONLY));
    assertThat(RagRefusalDetector.classify(""))
        .isEqualTo(new RagRefusalDetector.Result(Decision.UNKNOWN, ReasonCode.EMPTY_ANSWER));
    assertThat(RagRefusalDetector.classify("正常回答"))
        .isEqualTo(new RagRefusalDetector.Result(Decision.UNKNOWN, ReasonCode.UNCERTAIN));
  }

  private static tools.jackson.databind.JsonNode comparisonResource() throws Exception {
    try (InputStream input = new ClassPathResource(COMPARISON_RESOURCE).getInputStream()) {
      return new ObjectMapper().readTree(input);
    }
  }

  private static tools.jackson.databind.JsonNode findingsResource() throws Exception {
    try (InputStream input = new ClassPathResource(FINDINGS_RESOURCE).getInputStream()) {
      return new ObjectMapper().readTree(input);
    }
  }

  private static tools.jackson.databind.JsonNode regressionResource() throws Exception {
    try (InputStream input = new ClassPathResource(REGRESSION_RESOURCE).getInputStream()) {
      return new ObjectMapper().readTree(input);
    }
  }

  private static byte[] readResource(String path) throws Exception {
    try (InputStream input = new ClassPathResource(path).getInputStream()) {
      return input.readAllBytes();
    }
  }

  private static String sha256(byte[] data) throws Exception {
    return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
  }

  private static String sha256(String text) throws Exception {
    return sha256(text.getBytes(StandardCharsets.UTF_8));
  }
}
