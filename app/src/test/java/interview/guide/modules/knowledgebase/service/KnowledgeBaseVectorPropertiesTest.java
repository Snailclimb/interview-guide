package interview.guide.modules.knowledgebase.service;

import interview.guide.rag.RagVectorConfiguration;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("分块分隔符的真实 YAML 绑定与环境覆盖")
class KnowledgeBaseVectorPropertiesTest {
  private static final String ENV_KEY = "APP_AI_RAG_VECTORIZATION_PUNCTUATION_MARKS";

  @Test
  @DisplayName("真实 YAML 默认与 Java 默认一致，换行不能变成反斜杠")
  void yamlDefaults() throws IOException {
    var bound = RagVectorConfiguration.defaults();
    assertThat(bound.toPunctuationCharacters())
        .containsExactly('.', '?', '!', '\n', '。', '？', '！', '；')
        .isEqualTo(new KnowledgeBaseVectorProperties().toPunctuationCharacters());
  }

  @ParameterizedTest
  @ValueSource(strings = {"\\n", "\\\\n"})
  @DisplayName("环境覆盖的单反斜杠和兼容双反斜杠写法均规范化为换行")
  void escapedEnvironmentOverride(String newline) throws IOException {
    var bound = RagVectorConfiguration.bind(Map.of(ENV_KEY, "。," + newline + ",；"));
    assertThat(bound.toPunctuationCharacters()).containsExactly('。', '\n', '；');
  }

  @ParameterizedTest
  @ValueSource(strings = {"\n", "\\n", "\\\\n"})
  @DisplayName("列表中的真实 LF 与两种显式转义等价")
  void literalLineFeed(String newline) {
    var properties = new KnowledgeBaseVectorProperties();
    properties.setPunctuationMarks(List.of(newline));
    assertThat(properties.toPunctuationCharacters()).containsExactly('\n');
  }

  @Test
  @DisplayName("YAML 双引号中的换行转义经 Spring 列表绑定保留真实 LF")
  void yamlLiteralLineFeed() throws IOException {
    String yaml = "app.ai.rag.vectorization.punctuation-marks: [\"\\n\", \"。\"]";
    var environment = RagVectorConfiguration.environment(Map.of());
    new YamlPropertySourceLoader().load("literal-lf",
        new ByteArrayResource(yaml.getBytes(StandardCharsets.UTF_8)))
        .forEach(source -> environment.getPropertySources().addFirst(source));
    var bound = Binder.get(environment).bind("app.ai.rag.vectorization", KnowledgeBaseVectorProperties.class).get();
    assertThat(bound.getPunctuationMarks()).containsExactly("\n", "。");
    assertThat(bound.toPunctuationCharacters()).containsExactly('\n', '。');
  }

  @ParameterizedTest
  @ValueSource(strings = {"abc", "\\t", "\\\\\\n", "😀", " "})
  @DisplayName("非法多字符或空白分隔符不静默截取首字符")
  void invalidSeparator(String mark) {
    var properties = new KnowledgeBaseVectorProperties();
    properties.setPunctuationMarks(List.of(mark));
    assertThatThrownBy(properties::createTextSplitter).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("空列表、空元素和 null 元素不能静默丢弃")
  void emptySeparators() {
    var properties = new KnowledgeBaseVectorProperties();
    for (List<String> invalid : List.of(List.<String>of(), List.of(""), Arrays.asList((String) null))) {
      properties.setPunctuationMarks(invalid);
      assertThatThrownBy(properties::createTextSplitter).isInstanceOf(IllegalArgumentException.class);
    }
    properties.setPunctuationMarks(null);
    assertThatThrownBy(properties::createTextSplitter).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("真实 YAML 环境覆盖的非法分隔符在配置启动阶段失败")
  void invalidEnvironmentFailsStartup() throws IOException {
    var environment = RagVectorConfiguration.environment(Map.of(ENV_KEY, "。,invalid"));
    new ApplicationContextRunner().withUserConfiguration(VectorConfiguration.class)
        .withInitializer(context -> context.setEnvironment(environment))
        .run(context -> assertThat(context).hasFailed());
  }

  @Configuration(proxyBeanMethods = false)
  @EnableConfigurationProperties(KnowledgeBaseVectorProperties.class)
  static class VectorConfiguration {
  }
}
