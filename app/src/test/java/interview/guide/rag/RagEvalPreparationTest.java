package interview.guide.rag;

import interview.guide.modules.knowledgebase.service.KnowledgeBaseVectorProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import reactor.core.publisher.Flux;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("阶段 F 离线准备、模型请求选项和单变量分块")
class RagEvalPreparationTest {
  @TempDir Path directory;

  @Test
  @DisplayName("准备检查不连接服务，不把未确认标签当验收；不输出环境密钥")
  void offlinePreparation() throws Exception {
    var env = RagEvalIsolationTest.environment();
    env.put("RAG_EVAL_DATASET", "v2");
    env.put("POSTGRES_PASSWORD", "DO_NOT_EXPOSE_TEST_SECRET");
    Path options = directory.resolve("options.json");
    Files.writeString(options, "{\"temperature\":0,\"topP\":1,\"maxTokens\":1024,\"seed\":42}");
    env.put("RAG_EVAL_MODEL_OPTIONS_FILE", options.toString());
    var report = RagEvalPreflight.inspect(env);
    assertThat(report).containsEntry("configurationValid", true).containsEntry("unconfirmedExpectedLabels", 40L)
        .containsEntry("paidCalls", 0).containsEntry("databaseMutations", 0)
        .containsEntry("generationTimeoutSeconds", 120L);
    assertThat(report.toString()).doesNotContain("DO_NOT_EXPOSE_TEST_SECRET").contains("NOT_CHECKED", "UNEVALUATED");
    Files.writeString(options, "{DO_NOT_EXPOSE_TEST_SECRET");
    report = RagEvalPreflight.inspect(env);
    assertThat(report).containsEntry("configurationValid", false);
    assertThat(report.toString()).doesNotContain("DO_NOT_EXPOSE_TEST_SECRET");
  }

  @Test
  @DisplayName("默认环境及非法分块模式不能通过配置预检查")
  void invalidPreparation() {
    assertThat(RagEvalPreflight.inspect(Map.of())).containsEntry("configurationValid", false);
    var env = RagEvalIsolationTest.environment();
    env.put("RAG_EVAL_SPLITTER", "bad");
    assertThat(RagEvalPreflight.inspect(env)).containsEntry("configurationValid", false);
  }

  @Test
  @DisplayName("生成时限进入预检查，非法值在连接服务前失败")
  void generationDeadlinePreflight() {
    var env = RagEvalIsolationTest.environment();
    env.put("RAG_EVAL_GENERATION_TIMEOUT_SECONDS", "30");
    assertThat(RagEvalPreflight.inspect(env))
        .containsEntry("configurationValid", true).containsEntry("generationTimeoutSeconds", 30L);
    env.put("RAG_EVAL_GENERATION_TIMEOUT_SECONDS", "0");
    assertThat(RagEvalPreflight.inspect(env))
        .containsEntry("configurationValid", false).containsEntry("paidCalls", 0)
        .containsEntry("databaseMutations", 0);
  }

  @ParameterizedTest
  @ValueSource(strings = {"temperature", "topP", "maxTokens", "seed"})
  @DisplayName("模型选项拒绝负数、缺项、字符串与分数形式整数")
  void invalidOptions(String key) {
    Map<String, Object> options = new LinkedHashMap<>(Map.of("temperature", 0, "topP", 1, "maxTokens", 1024, "seed", 42));
    options.put(key, -1);
    assertThatThrownBy(() -> RagEvalModelOptions.from(options)).isInstanceOf(IllegalArgumentException.class);
    options.remove(key);
    assertThatThrownBy(() -> RagEvalModelOptions.from(options)).isInstanceOf(IllegalArgumentException.class);
    options.put(key, "1");
    assertThatThrownBy(() -> RagEvalModelOptions.from(options)).isInstanceOf(IllegalArgumentException.class);
    options.put(key, Double.NaN);
    assertThatThrownBy(() -> RagEvalModelOptions.from(options)).isInstanceOf(IllegalArgumentException.class);
    if (key.equals("maxTokens") || key.equals("seed")) {
      options.put(key, 1.5);
      assertThatThrownBy(() -> RagEvalModelOptions.from(options)).isInstanceOf(IllegalArgumentException.class);
    }
  }

  @Test
  @DisplayName("请求中的参数确实生效，同步与流式共用；原 ChatClient 默认选项不变")
  void actualChatOptions() {
    var observed = new ArrayList<Prompt>();
    ChatModel model = new ChatModel() {
      @Override
      public OpenAiChatOptions getOptions() {
        return OpenAiChatOptions.builder().temperature(0.9).build();
      }
      @Override
      public ChatResponse call(Prompt prompt) {
        observed.add(prompt);
        return new ChatResponse(List.of(new Generation(new AssistantMessage("synthetic"))));
      }
      @Override
      public Flux<ChatResponse> stream(Prompt prompt) {
        return Flux.just(call(prompt));
      }
    };
    var original = ChatClient.builder(model).defaultOptions(OpenAiChatOptions.builder().temperature(0.9)).build();
    var options = RagEvalModelOptions.from(Map.of("temperature", 0.2, "topP", 0.8, "maxTokens", 512, "seed", 7));
    var changed = options.apply(original);
    changed.prompt().user("q").call().content();
    changed.prompt().user("q").stream().content().collectList().block();
    original.prompt().user("q").call().content();
    for (int i = 0; i < 2; i++) {
      OpenAiChatOptions applied = (OpenAiChatOptions) observed.get(i).getOptions();
      assertThat(applied.getTemperature()).isEqualTo(0.2);
      assertThat(applied.getTopP()).isEqualTo(0.8);
      assertThat(applied.getMaxTokens()).isEqualTo(512);
      assertThat(applied.getSeed()).isEqualTo(7);
    }
    assertThat(observed.get(2).getOptions().getTemperature()).isEqualTo(0.9);
  }

  @ParameterizedTest
  @ValueSource(strings = {"production", "legacy-backslash"})
  @DisplayName("真实评测配置可注入主分块 Bean，Spring 绑定后快照与实际分隔符一致")
  void splitterBean(String mode) {
    new ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(ConfigurationPropertiesAutoConfiguration.class))
        .withUserConfiguration(RagEvaluationTest.ExperimentConfiguration.class)
        .withBean("knowledgeBaseVectorProperties", KnowledgeBaseVectorProperties.class)
        .withPropertyValues("RAG_EVAL_SPLITTER=" + mode,
            "app.ai.rag.vectorization.chunk-size=640", "app.ai.rag.vectorization.strategy-version=custom")
        .run(context -> {
          assertThat(context).hasNotFailed();
          var selected = context.getBean(KnowledgeBaseVectorProperties.class);
          assertThat(selected.getChunkSize()).isEqualTo(640);
          assertThat(selected.getEffectivePunctuationMarks())
              .contains(mode.equals("production") ? "\n" : "\\")
              .doesNotContain(mode.equals("production") ? "\\" : "\n");
          assertThat(selected.getStrategyVersion()).isEqualTo(mode.equals("production")
              ? "custom" : "custom-legacy-backslash-replay");
        });
  }

  @Test
  @DisplayName("代理与非代理配置快照一致，禁止 AOP 内部字段污染受控比较")
  void proxySnapshot() throws Exception {
    var properties = RagVectorConfiguration.defaults();
    var factory = new ProxyFactory(properties);
    factory.setProxyTargetClass(true);
    var proxy = (KnowledgeBaseVectorProperties) factory.getProxy();
    var snapshot = RagVectorConfiguration.snapshot(proxy);
    assertThat(snapshot).isEqualTo(RagVectorConfiguration.snapshot(properties));
    assertThat(snapshot).hasSize(9).doesNotContainKeys("targetSource", "advisors", "targetClass");
    assertThat(snapshot.get("effectivePunctuationMarks")).isEqualTo(properties.getEffectivePunctuationMarks());
  }

  @Test
  @DisplayName("旧分隔符仅在评测对象替换 LF，其他配置和生产对象不变")
  void splitterReplay() throws Exception {
    var production = RagVectorConfiguration.defaults();
    var replay = RagEvalSplitter.configure(production, "legacy-backslash");
    assertThat(production.toPunctuationCharacters()).contains('\n').doesNotContain('\\');
    assertThat(replay.toPunctuationCharacters()).contains('\\').doesNotContain('\n');
    assertThat(replay.getChunkSize()).isEqualTo(production.getChunkSize());
    assertThat(replay.getPunctuationMarks()).isEqualTo(production.getPunctuationMarks());
    assertThat(replay.getStrategyVersion()).endsWith("-legacy-backslash-replay");
    assertThat(RagEvalSplitter.configure(production, "production")).isSameAs(production);
    assertThatThrownBy(() -> RagEvalSplitter.configure(production, "unknown")).isInstanceOf(IllegalArgumentException.class);
  }
}
