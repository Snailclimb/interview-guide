package interview.guide.rag;

import interview.guide.modules.knowledgebase.service.KnowledgeBaseVectorProperties;
import java.util.List;
import java.util.Set;

/** 单变量分块实验，仅在测试配置注入旧反斜杠行为，生产 parser 保持修复状态。 */
public final class RagEvalSplitter {
  private RagEvalSplitter() {
  }

  public static String validate(String mode) {
    if (!Set.of("production", "legacy-backslash").contains(mode)) {
      throw new IllegalArgumentException("RAG_EVAL_SPLITTER 仅支持 production/legacy-backslash");
    }
    return mode;
  }

  public static KnowledgeBaseVectorProperties configure(KnowledgeBaseVectorProperties base, String mode) {
    validate(mode);
    if (mode.equals("production")) {
      return base;
    }
    KnowledgeBaseVectorProperties replay = new KnowledgeBaseVectorProperties() {
      @Override
      public String getStrategyVersion() {
        // Spring 会再次绑定 @ConfigurationProperties，标识必须由最终绑定值派生。
        return super.getStrategyVersion() + "-legacy-backslash-replay";
      }

      @Override
      public List<Character> toPunctuationCharacters() {
        return super.toPunctuationCharacters().stream().map(c -> c == '\n' ? '\\' : c).toList();
      }
    };
    replay.setSplitter(base.getSplitter());
    replay.setChunkSize(base.getChunkSize());
    replay.setMinChunkSizeChars(base.getMinChunkSizeChars());
    replay.setMinChunkLengthToEmbed(base.getMinChunkLengthToEmbed());
    replay.setMaxNumChunks(base.getMaxNumChunks());
    replay.setKeepSeparator(base.isKeepSeparator());
    replay.setPunctuationMarks(List.copyOf(base.getPunctuationMarks()));
    replay.setStrategyVersion(base.getStrategyVersion());
    return replay;
  }
}
