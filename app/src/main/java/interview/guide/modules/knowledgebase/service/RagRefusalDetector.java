package interview.guide.modules.knowledgebase.service;

import java.util.regex.Pattern;

/**
 * 完整回答上的保守业务规则，不替代独立语义评测。
 * 只有拒答声明及资料缺失说明组成的回答才判拒答；含无法解释的正文时保留回答。
 */
public final class RagRefusalDetector {

  public static final String VERSION = "full-answer-rules-v1";

  private static final Pattern HEADINGS = Pattern.compile("(?m)^\\s{0,3}#{1,6}\\s+[^\\n]*$");
  private static final Pattern QUOTES = Pattern.compile("“[^”]*”|「[^」]*」|\"[^\"]*\"|`[^`]*`");
  private static final Pattern PREFIX = Pattern.compile(
      "^(?:(?:抱歉|很抱歉|对不起|因此|所以|因为|遗憾的是)[，,:：\\s]*)*");
  private static final Pattern SCOPE = Pattern.compile(
      "^(?:(?:根据|基于|在|从)\\s*)?(?:(?:当前|目前|现有|提供的|所提供的|检索到的|选定的|这些|本|该)\\s*)*"
          + "(?:知识库|资料|文档|内容|上下文|信息|手册|检索结果|章节)");
  private static final Pattern INABILITY = Pattern.compile(
      "^(?:(?:我|我们)\\s*)?(?:无法|不能|没法|不能够)(?:直接|准确|具体|完整|仅凭这些内容|根据提供内容)?"
          + "(?:回答|提供|查询到?|找到|确定|确认|给出)");
  private static final Pattern MISSING = Pattern.compile(
      "(?:无法|不能|没法)(?:回答|提供|查询|找到|确定|确认|给出)"
          + "|(?:没有|并未|未曾|未|不)(?:包含|包括|涵盖|涉及|提及|记录|提供|找到|检索到|展开)"
          + "|没有[^，,。]{0,60}(?:信息|资料|说明|内容|细节)"
          + "|(?:不在|超出).{0,24}范围|(?:信息|资料|内容|证据)不足|缺乏.{0,24}(?:信息|资料|细节)");
  private static final Pattern DIRECT_MISSING = Pattern.compile(
      "^(?:没有找到相关信息|未检索到相关信息|信息不足|超出(?:当前)?知识库范围|无法根据提供内容回答)[，,：:].*"
          + "|^(?:没有找到相关信息|未检索到相关信息|信息不足|超出(?:当前)?知识库范围|无法根据提供内容回答)$");
  private static final Pattern GUIDANCE = Pattern.compile(
      "^(?:请|建议您?|你可以)(?:换一个|补充|提供|查阅|查看|咨询|联系).*");
  private static final Pattern CONTINUATION = Pattern.compile("(?:但是|不过|然而|但|[，,])[，,\\s]*");
  private static final Pattern FICTIONAL_CONTEXT = Pattern.compile("^且(?:该|本).*为虚构.*$");
  private static final Pattern CONDITIONAL = Pattern.compile(
      "^(?:如果|若|当(?!前))|(?:不足|范围|回答|提供|查询|找到|确定|确认)(?:时|的话)"
          + "|不代表|不意味着|的是|的原因");

  private RagRefusalDetector() {
  }

  public static boolean isRefusal(String answer) {
    if (answer == null || answer.isBlank() || answer.contains("```")) {
      return false;
    }
    String text = HEADINGS.matcher(answer).replaceAll("").replace("**", "");
    boolean refusal = false;
    for (String sentence : text.split("[。！？!?；;\\r\\n]+")) {
      String value = PREFIX.matcher(sentence.strip()).replaceFirst("");
      if (value.isBlank()) {
        continue;
      }
      // 不把引述中的拒答短语当成当前回答的拒答声明。
      String unquoted = QUOTES.matcher(value).replaceAll("");
      if (CONDITIONAL.matcher(unquoted).find()) {
        return false;
      }
      boolean scoped = SCOPE.matcher(unquoted).find();
      // “根据文档，Redis 无法提供……”是在陈述技术事实，并非助手无法作答。
      if (unquoted.startsWith("根据") || unquoted.startsWith("基于")
          || unquoted.startsWith("从")) {
        int comma = unquoted.indexOf('，');
        if (comma < 0) {
          comma = unquoted.indexOf(',');
        }
        if (comma >= 0) {
          String statement = unquoted.substring(comma + 1).strip();
          scoped = scoped && (SCOPE.matcher(statement).find()
              || INABILITY.matcher(statement).find() || statement.startsWith("其中"));
        }
      }
      boolean missing = MISSING.matcher(unquoted).find();
      boolean direct = INABILITY.matcher(unquoted).find()
          || DIRECT_MISSING.matcher(unquoted).matches();
      // “资料不足，但可以回答 X”保留为部分回答，不能提前截断。
      var continuation = CONTINUATION.matcher(unquoted);
      while (continuation.find()) {
        String remainder = unquoted.substring(continuation.end()).strip();
        if (!MISSING.matcher(remainder).find() && !GUIDANCE.matcher(remainder).matches()
            && !FICTIONAL_CONTEXT.matcher(remainder).matches()) {
          return false;
        }
      }
      if (direct || (scoped && missing)) {
        refusal = true;
      } else if (!(scoped && MISSING.matcher(value).find())
          && !GUIDANCE.matcher(unquoted).matches()) {
        return false;
      }
    }
    return refusal;
  }
}
