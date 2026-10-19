package interview.guide.rag;

import java.util.Map;
import java.util.Set;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;

/** 仅包装评测取得的 ChatClient，不改 Provider 表和生产默认选项。 */
public record RagEvalModelOptions(double temperature, double topP, int maxTokens, int seed) {
  public static RagEvalModelOptions from(Map<String, Object> values) {
    if (!values.keySet().equals(Set.of("temperature", "topP", "maxTokens", "seed"))) {
      throw new IllegalArgumentException("显式选项必须且仅包含 temperature/topP/maxTokens/seed");
    }
    double temperature = real(values, "temperature", 0, 2);
    double topP = real(values, "topP", 0, 1);
    int maxTokens = integer(values, "maxTokens", 1, 32768);
    int seed = integer(values, "seed", 0, Integer.MAX_VALUE);
    return new RagEvalModelOptions(temperature, topP, maxTokens, seed);
  }

  private static double real(Map<String, Object> values, String key, double min, double max) {
    if (!(values.get(key) instanceof Number number) || !Double.isFinite(number.doubleValue())
        || number.doubleValue() < min || number.doubleValue() > max) {
      throw new IllegalArgumentException("非法模型选项: " + key);
    }
    return number.doubleValue();
  }

  private static int integer(Map<String, Object> values, String key, int min, int max) {
    double value = real(values, key, min, max);
    if (value != Math.rint(value)) {
      throw new IllegalArgumentException(key + " 必须为整数");
    }
    return (int) value;
  }

  public ChatClient apply(ChatClient original) {
    return original.mutate().defaultOptions(OpenAiChatOptions.builder()
        .temperature(temperature).topP(topP).maxTokens(maxTokens).seed(seed)).build();
  }

  public Map<String, Object> snapshot() {
    return Map.of("temperature", temperature, "topP", topP, "maxTokens", maxTokens, "seed", seed);
  }
}
