package interview.guide.modules.knowledgebase.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.ObjectMapper;

@DisplayName("完整回答业务拒答识别")
class RagRefusalDetectorTest {

  @Test
  @DisplayName("第一版基线八条自然语言拒答均可识别，原归档保持不变")
  void historicalRefusals() throws Exception {
    var resource = new ClassPathResource(
        "rag-eval/baselines/rag-eval-baseline-1788403462034.json");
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

  @ParameterizedTest
  @ValueSource(strings = {
      "抱歉，我无法回答这个问题。请补充相关文档。",
      "## 回答\n\n根据提供的知识库内容，**无法提供** Netty 的线程模型说明。",
      "当前知识库中没有 RabbitMQ 配置资料，无法回答。",
      "未检索到相关信息。请换一个更具体的关键词或补充上下文后再试。",
      "信息不足",
      "文档并未包含 CMS 移除版本的具体信息。因此，无法回答该问题。"
  })
  @DisplayName("支持 Markdown、资料缺失及直接无法作答表达")
  void detectsNaturalRefusals(String answer) {
    assertThat(RagRefusalDetector.isRefusal(answer)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "信息不足时，应扩大检索范围。",
      "知识库中信息不足时，请补充资料。",
      "如果无法回答问题，请返回错误。",
      "根据知识库内容，Redis 无法提供跨节点强一致性。",
      "基于文档，Redis 不包含关系型数据库的完整事务语义。",
      "无法提供原子性的是 volatile。",
      "系统返回“未检索到相关信息”时，可降低阈值。",
      "文档中的提示语是“无法回答”。",
      "没有找到相关信息并不代表资料不存在。",
      "信息不足，但 Redis 的默认端口是 6379。",
      "无法回答配置问题，Redis 默认端口是 6379。",
      "根据知识库内容，无法回答配置问题。Redis 默认端口是 6379。",
      "根据知识库内容，无法回答配置问题。不过可以先设置端口为 6379。",
      "Redis 默认端口是 6379。其他配置的信息不足。",
      "```java\nString message = \"信息不足\";\n```",
      "请查阅官方文档。",
      "",
      "正常回答 [S1]"
  })
  @DisplayName("条件句、引述、部分作答和实质回答不因出现拒答词而被拒答")
  void preservesAnswers(String answer) {
    assertThat(RagRefusalDetector.isRefusal(answer)).isFalse();
  }
}
