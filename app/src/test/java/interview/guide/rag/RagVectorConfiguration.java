package interview.guide.rag;

import interview.guide.modules.knowledgebase.service.KnowledgeBaseVectorProperties;
import java.io.IOException;
import java.util.Map;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import org.springframework.core.io.ClassPathResource;

/** 只绑定实际 application.yml 的向量配置，不启动服务、不读取本机密钥或连接外部系统。 */
public final class RagVectorConfiguration {
  private RagVectorConfiguration() {
  }

  public static StandardEnvironment environment(Map<String, Object> overrides) throws IOException {
    StandardEnvironment environment = new StandardEnvironment();
    environment.getPropertySources().remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
    environment.getPropertySources().remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
    environment.getPropertySources().addFirst(new SystemEnvironmentPropertySource("eval-overrides", overrides));
    new YamlPropertySourceLoader().load("application", new ClassPathResource("application.yml"))
        .forEach(source -> environment.getPropertySources().addLast(source));
    return environment;
  }

  /** 显式白名单，避免 Spring AOP 的 targetSource/advisors 等内部字段污染实验条件。 */
  public static Map<String, Object> snapshot(KnowledgeBaseVectorProperties properties) {
    return Map.of("splitter", properties.getSplitter(), "chunkSize", properties.getChunkSize(),
        "minChunkSizeChars", properties.getMinChunkSizeChars(),
        "minChunkLengthToEmbed", properties.getMinChunkLengthToEmbed(),
        "maxNumChunks", properties.getMaxNumChunks(), "keepSeparator", properties.isKeepSeparator(),
        "punctuationMarks", properties.getPunctuationMarks(),
        "effectivePunctuationMarks", properties.getEffectivePunctuationMarks(),
        "strategyVersion", properties.getStrategyVersion());
  }

  public static KnowledgeBaseVectorProperties defaults() throws IOException {
    return bind(Map.of());
  }

  public static KnowledgeBaseVectorProperties bind(Map<String, Object> overrides) throws IOException {
    return Binder.get(environment(overrides))
        .bind("app.ai.rag.vectorization", KnowledgeBaseVectorProperties.class).get();
  }
}
