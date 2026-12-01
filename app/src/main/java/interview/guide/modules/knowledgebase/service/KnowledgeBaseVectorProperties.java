package interview.guide.modules.knowledgebase.service;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

/**
 * 知识库向量化 Chunk 策略配置。
 *
 * <p>只暴露 Spring AI 2.0 TokenTextSplitter 原生支持的参数，不虚构 overlap 能力；
 * 是否开发自定义重叠分块器由边界题测评结果决定（P1-03 记录结论）。
 */
@Data
@Component
@Validated
@ConfigurationProperties(prefix = "app.ai.rag.vectorization")
public class KnowledgeBaseVectorProperties {

  /**
   * 分块器类型，当前仅支持 token。
   */
  @NotBlank(message = "splitter 不能为空")
  @Pattern(regexp = "token", message = "splitter 当前仅支持 token")
  private String splitter = "token";

  /**
   * 每块目标 token 数。
   */
  @Min(value = 1, message = "chunkSize 必须大于 0")
  private int chunkSize = 800;

  /**
   * 允许回退到标点边界的最小字符位置；不是短块自动合并阈值。
   */
  @Min(value = 1, message = "minChunkSizeChars 必须大于 0")
  private int minChunkSizeChars = 350;

  /**
   * 字符长度不超过该值的块不参与 Embedding。
   */
  @Min(value = 0, message = "minChunkLengthToEmbed 不能为负数")
  private int minChunkLengthToEmbed = 5;

  /**
   * 单文档最大块数，超出截断。
   */
  @Min(value = 1, message = "maxNumChunks 必须大于 0")
  private int maxNumChunks = 10000;

  /**
   * 是否保留片段内部换行；分块器仍会清理片段首尾空白。
   */
  private boolean keepSeparator = true;

  /**
   * 句末标点集合，YAML 普通标量中用单反斜杠加 n 表示换行符。
   */
  @NotEmpty(message = "punctuationMarks 不能为空")
  private List<String> punctuationMarks = List.of(".", "?", "!", "\\n", "。", "？", "！", "；");

  /**
   * 策略版本标识，写入向量 metadata 与知识库配置快照，排查混用问题。
   */
  @NotBlank(message = "strategyVersion 不能为空")
  private String strategyVersion = "token-v2";

  /**
   * 按当前配置构造生产使用的分块器，测试与运行时必须复用该入口。
   */
  public TextSplitter createTextSplitter() {
    return TokenTextSplitter.builder()
        .withChunkSize(chunkSize)
        .withMinChunkSizeChars(minChunkSizeChars)
        .withMinChunkLengthToEmbed(minChunkLengthToEmbed)
        .withMaxNumChunks(maxNumChunks)
        .withKeepSeparator(keepSeparator)
        .withPunctuationMarks(toPunctuationCharacters())
        .build();
  }

  /**
   * YAML 普通标量和环境变量规范写法为单反斜杠加 n；兼容旧双反斜杠写法。
   * 不支持的多字符项必须失败，避免静默产生错误的分块边界。
   */
  public List<Character> toPunctuationCharacters() {
    if (punctuationMarks == null || punctuationMarks.isEmpty()) {
      throw new IllegalArgumentException("punctuationMarks 不能为空");
    }
    List<Character> characters = new ArrayList<>();
    for (String mark : punctuationMarks) {
      if ("\\n".equals(mark) || "\\\\n".equals(mark) || "\n".equals(mark)) {
        characters.add('\n');
      } else if (mark != null && mark.length() == 1
          && !Character.isSurrogate(mark.charAt(0))
          && !Character.isWhitespace(mark.charAt(0))) {
        characters.add(mark.charAt(0));
      } else {
        throw new IllegalArgumentException("punctuationMarks 仅支持单字符标点或明确的换行转义");
      }
    }
    return List.copyOf(characters);
  }

  /** 有效分隔符与原始配置同时写入快照，真实 LF 在 JSON 中显示为转义。 */
  public List<String> getEffectivePunctuationMarks() {
    return toPunctuationCharacters().stream().map(String::valueOf).toList();
  }

  @JsonIgnore
  @AssertTrue(message = "punctuationMarks 包含空值或不支持的多字符分隔符")
  public boolean isPunctuationMarksValid() {
    try {
      toPunctuationCharacters();
      return true;
    } catch (IllegalArgumentException e) {
      return false;
    }
  }
}
