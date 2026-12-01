package interview.guide.modules.knowledgebase.service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 完整回答上的保守业务规则，不替代独立语义评测。
 *
 * <p>规则先清理展示格式、区分引用与正文，再识别“助手无法回答该请求”或
 * “所给资料缺少请求信息”的声明，最后聚合：只要出现明确实质回答就保留为
 * ANSWER_OR_PARTIAL；只有纯拒答声明才返回 REFUSAL。UNKNOWN 只表示业务识别
 * 不确定，不代表语义通过，也不会映射成 NO_RESULT。
 */
public final class RagRefusalDetector {

  public static final String VERSION = "full-answer-rules-v6";

  public enum Decision {
    REFUSAL,
    ANSWER_OR_PARTIAL,
    UNKNOWN
  }

  /** 低基数原因，便于日志聚合；不把回答正文当标签。 */
  public enum ReasonCode {
    DIRECT_REFUSAL,
    MISSING_EVIDENCE,
    SCOPE_LIMITATION,
    SUBSTANTIVE_ANSWER,
    MIXED_ANSWER,
    CODE_ONLY,
    GUIDANCE_ONLY,
    EMPTY_ANSWER,
    UNCERTAIN
  }

  public record Result(Decision decision, ReasonCode reasonCode) {
    public boolean refusal() {
      return decision == Decision.REFUSAL;
    }
  }

  private enum ClauseKind {
    REFUSAL,
    SUBSTANTIVE,
    NEUTRAL
  }

  private static final Pattern HEADING = Pattern.compile("(?m)^\\s{0,3}#{1,6}\\s+");
  private static final Pattern FENCED_CODE = Pattern.compile("(?s)```.*?```");
  private static final Pattern INLINE_CODE = Pattern.compile("`([^`\\n]*)`");
  private static final Pattern QUOTED = Pattern.compile("“[^”]*”|「[^」]*」|『[^』]*』|\"[^\"]*\"");
  private static final String QUOTE_PLACEHOLDER = "引文";
  private static final Pattern SENTENCE_BOUNDARY = Pattern.compile("[。！？!?；;\\r\\n]");
  private static final Pattern ANSWER_ATTRIBUTION = Pattern.compile("(?:答案|结论|结果)(?:是|为)[：:\\s]*$");
  private static final Pattern REQUEST_RESTATEMENT = Pattern.compile(
      "^(?:你|您)(?:所)?(?:问|询问|提问|提到|关心)的?(?:问题|内容|主题)?(?:是|为)"
          + "|^(?:所问|该|这个)(?:问题|主题)(?:是|为)");
  private static final Pattern SOURCE_FOOTER = Pattern.compile(
      "(?s)\\n\\s*---\\s*\\n\\s*参考片段（本次检索提供）：.*$");
  private static final Pattern LIST_MARKER = Pattern.compile("(?m)^\\s{0,3}(?:[-+*]|\\d+[.)])\\s+");
  private static final Pattern BLOCKQUOTE = Pattern.compile("(?m)^\\s{0,3}>\\s?");
  private static final Pattern HORIZONTAL_RULE = Pattern.compile("(?m)^\\s*---\\s*$");
  private static final Pattern SOURCE_MARKER = Pattern.compile("\\[S\\d+]");
  private static final Pattern HAN_SPACE = Pattern.compile(
      "(?<=\\p{IsHan})[ \\t\\u3000]+(?=\\p{IsHan})"
          + "|(?<=\\p{IsHan})\\n(?=\\p{IsHan})");
  private static final Pattern SENTENCE_SPLIT = Pattern.compile("[。！？!?；;\\r\\n：]+|:(?=\\s|$)");
  private static final Pattern LEADING_DISCOURSE = Pattern.compile(
      "^(?:因此|所以|因为|由于|但是|但|不过|然而|此外|另外|综上|综上所述|总的来说|同时|而且|并且|且|其中|"
          + "即|则|故|可见|也就是说|换言之|具体来说|首先|其次|最后|第一|第二|第三|至于|"
          + "当然|显然|事实上|实际上|例如|比如|以及|如)[，,、\\s]*");

  /** 条件、假设、方法说明：不是当前回答的拒答声明。 */
  private static final Pattern CONDITIONAL = Pattern.compile(
      "^(?:如果|若|假如|倘若|一旦|当(?!前)|如需|如想|要想|想要了解|需要了解)"
          + "|(?:时|的话)[，,]?(?:应|请|需要|可以|可|就|则|会|将)"
          + "|(?:不代表|不意味着|并不意味着|并不代表|不能说明|说明不了)");

  /** 助手直接表示无法作答；要求出现在分句开头，避免把技术能力否定句当成拒答。 */
  private static final Pattern DIRECT_REFUSAL = Pattern.compile(
      "^(?:(?:这个|这|该问题|问题)?\\s*(?:我|我们|本助手|本回答|助手)?\\s*)?"
          + "(?:目前|现在|暂时|这里|这边)?\\s*"
          + "(?:无法|不能|没法|不能够|未能|没能)(?:直接|准确|具体|完整|明确|确定地)?"
          + "(?:回答|作答|回复|给出答案|提供答案|回答不了|答不了|答不上来)"
          + "|^(?:(?:这个|这|该问题|问题)?\\s*(?:我|我们)?\\s*)?(?:目前|现在|暂时)?\\s*"
          + "(?:答不了|回答不了|答不上来|说不上来|给不出|说不出)"
          + "|^(?:(?:我|我们)\\s*)?(?:无法|不能|没法|未能|没能)"
          + "(?:(?:从|根据|基于)[^，。]{0,40}(?:确认|确定|判断|回答|作答|给出|提供|得出|得知|找到|获取)"
          + "|(?:确定|确认|判断|查询|查询到|找到|获取|得知|检索到|定位))"
          + "|^(?:(?:我|我们)\\s*)?(?:无法|不能|没法|未能|没能)(?:提供|给出|透露|告知)"
          + "[^，。]{0,60}?(?:的)?(?:信息|资料|内容|答案|说明|细节|步骤|参数|数据|版本|版本号|方法|"
          + "配置|联系方式|手机号|邮箱|原理|流程|清单|结论|结果|工作原理|配置方法)"
          + "|^(?:(?:我|我们)\\s*)?(?:无法|不能|没法|未能|没能)(?:提供|给出|透露|告知)$"
          + "|^无法(?:基于|根据|依据)[^，。]{0,30}(?:回答|作答|提供|给出)"
          + "|^(?:不知道|不清楚|不了解)(?:[，,]|$)");

  private static final String MATERIAL_SUBJECT =
      "(?:(?:提供的|所提供的|当前|现有|检索到的|选定的|上述|这些|其他|全部|所有|各|本|该)\\s*)*"
          + "(?:知识库|资料|文档|内容|上下文|信息|手册|检索结果|检索片段|片段|章节|原文|文本|语料|材料)";

  private static final String MISSING_PREFIX =
      "^(?:(?:其中|" + MATERIAL_SUBJECT + "[^，。]{0,30})?)";

  /** 资料/知识库缺少所问信息；对象必须是信息类名词，避免“Redis 不提供某保证”被误判。 */
  private static final Pattern MISSING_EVIDENCE = Pattern.compile(
      MISSING_PREFIX
          + "(?:没有|未|并未|未曾|不曾|不|缺乏|缺少|无法)"
          + "(?:包含|包括|涵盖|涉及|提及|提到|记录|收录|提供|找到|检索到|查询到|获取到|展开|覆盖|"
          + "说明|给出|写明|写|介绍)"
          + "[^，。]{0,50}?(?:信息|资料|内容|细节|数据|参数|步骤|说明|版本|版本号|方法|答案|配置|"
          + "联系方式|手机号|邮箱|流程|原理|范围|结论|结果|进展|主题|区别)"
          + "|" + MISSING_PREFIX
          + "(?:没有|未|并未|并无)[^，。]{0,20}(?:涉及|提及|包含|提供|记录|说明)"
          + "[^，。]{0,40}(?:信息|资料|内容|细节|数据|参数|步骤|说明|版本|版本号|方法|答案|配置|"
          + "联系方式|流程|原理|范围|结论|结果)"
          + "|" + MISSING_PREFIX
          + "(?:没有|未|并未|缺乏|缺少)[^，。]{0,15}(?:关于|有关)"
          + "[^，。]{0,30}(?:信息|资料|内容|说明|细节|数据|答案)"
          + "|" + MISSING_PREFIX
          + "(?:没有|未|并未)(?:提及|提到|涉及|记录|收录)[^，。]{0,30}$"
          + "|" + MISSING_PREFIX
          + "(?:没有找到|未找到|未检索到|没有检索到|未查询到|未获取到|查无|查不到|找不到|看不到)"
          + "(?:相关|该|任何|这项|这部分)?(?:信息|资料|内容|数据|答案|说明|细节|结果)"
          + "|" + MISSING_PREFIX
          + "(?:信息|资料|内容|证据|数据|上下文)不足"
          + "|^(?:(?:目前|当前|现有|手头|提供的|检索到的|上述|这些)\\s*)*"
          + "(?:资料|信息|内容|证据|数据|上下文|材料)[^，。]{0,10}(?:不足|不够)"
          + "[^，。]{0,20}(?:回答|作答|支撑|支持|判断|确定|给出|提供|说明|覆盖)"
          + "|^(?:所需|相关|现有|当前)?(?:资料|信息|材料|上下文)"
          + "(?:尚未|未|没有)(?:提供|给出|收录)$"
          + "|(?:未|没有|并未)[^，。]{0,15}在[^，。]{0,10}(?:知识库|文档|资料|内容)"
          + "[^，。]{0,10}(?:提供|包含|提及|记录|找到|检索到|说明)"
          + "|" + MISSING_PREFIX
          + "(?:没有|没|未|并未|并无)[^，。]{0,12}(?:写|写明|说明|描述)(?:[^，。]{0,20})?"
          + "|" + MISSING_PREFIX
          + "(?:缺乏|缺少)[^，。]{0,30}(?:信息|资料|细节|数据|说明|参数|步骤)"
          + "|^(?:没有|没|未|并无)\\s*(?:相关|具体|任何|该|这方面|那方面|其他|更多)"
          + "[^，。]{0,15}(?:信息|资料|内容|细节|数据|参数|步骤|说明|版本|答案|配置|"
          + "联系方式|流程|原理|结论|结果)"
          + "|(?:资料|文档|材料|知识库|内容|信息)[^，。]{0,12}(?:确实|都|也|并|还)?"
          + "(?:没有|没)(?:相关|该|任何)?(?:信息|资料|内容|说明|细节|答案|版本|参数|步骤|配置)?\\s*$"
          + "|(?:文档|资料|材料|知识库|内容)[^，。]{0,15}"
          + "(?:回答不了|答不了|无法回答|不能回答|给不出|说不出)"
          + "|(?:覆盖不到|未覆盖|没有覆盖|覆盖不了)[^，。]{0,30}"
          + "(?:细节|内容|信息|资料|范围|版本|参数|步骤)");

  /** 资料/手册明确声明的覆盖范围限制；“不属于技术分类”不是拒答。 */
  private static final Pattern SCOPE_LIMITATION = Pattern.compile(
      "(?:知识库|资料|文档|手册|内容|上下文|检索结果|片段|章节|本文|本手册|本文档|当前资料|现有资料)"
          + "[^，。]{0,20}(?:不在|超出|未纳入|没有纳入)[^，。]{0,20}(?:范围|范畴)"
          + "|(?:不在|超出)[^，。]{0,15}(?:当前|现有|本文|本手册|本文档|本知识库|知识库|资料|文档)"
          + "[^，。]{0,10}(?:范围|范畴)"
          + "|(?:本|该|这份|上述)?(?:手册|文档|资料|知识库)"
          + "[^，。]{0,20}(?:不展开|未展开|不涉及|未涉及|不覆盖|未覆盖|未收录|没有收录)");

  /** 所问信息本身无法确定；不能跨过工具/依据短语去匹配技术推断的局限。 */
  private static final Pattern SCOPED_INABILITY = Pattern.compile(
      "^(?:(?:该|这个|此|上述)(?:问题)?(?:涉及的|所需的|的)?)?"
          + "(?:问题|信息|内容|参数|版本号?|答案|结果|数据|细节|结论)"
          + "(?:目前|当前|暂时|仍然|仍|还|尚)?(?:无法|不能|没法)"
          + "(?:确定|确认|判断|给出|提供|回答|说明)(?:清楚|准确)?$");

  /** 随拒答出现的隐私、虚构或引用范围说明，本身不构成实质回答。 */
  private static final Pattern FICTION_OR_PRIVACY = Pattern.compile(
      "虚构|杜撰|个人隐私|隐私保护|隐私信息|个人信息保护"
          + "|不采集[^，。]{0,20}(?:个人|隐私)"
          + "|避免[^，。]{0,20}个人信息");

  /** 面向提问者的外部查阅/补充建议；不吞掉客户端、接口等主体的操作要求。 */
  private static final Pattern GUIDANCE = Pattern.compile(
      "^(?:(?:这个|该|此)(?:问题|请求)(?:还|仍|也)?|你|您)?"
          + "(?:请|建议您|建议你|建议|可以|可|推荐|不妨|最好|需要|应当|应)"
          + "[^，。]{0,20}?(?:查阅|查看|咨询|联系|换一个|更换|参考|搜索|检索)"
          + "|^(?:(?:这个|该|此)(?:问题|请求)|你|您)?"
          + "(?:请|建议您|建议你|建议|可以|可|需要|应当|应)?"
          + "(?:补充|提供)[^，。]{0,12}(?:资料|文档|上下文|信息|说明|问题)");

  /** 句首只/主要等限定词，用于跳过资料归属解析。 */
  private static final Pattern HEDGE_PREFIX = Pattern.compile(
      "^(?:仅|只|只是|主要|其中|以及|并且|此外|另外|同时|综上|一方面|另一方面)");

  /** “仅提及/仅提供结论”等范围说明，不能被算成实质回答。 */
  private static final Pattern HEDGED_BACKGROUND = Pattern.compile(
      "^(?:仅|只|只是|主要)(?:提及|提到|提供|给出|列举|列出|介绍|涵盖|覆盖)(?:了|过)?"
          + "[^，。]{0,30}?(?:结论|名称|背景|概览|主题|列表|范围|摘要|概述|方向|信息|内容)\\s*$"
          + "|^(?:仅|只|只是|主要)(?:在|于)[^，。]{0,30}"
          + "(?:提及|提到|介绍|说明|给出|提供|涵盖|覆盖)");

  /** 资料/知识库为主语的句子：默认不作为实质回答，先看是否表达缺失。 */
  private static final Pattern MATERIAL_START = Pattern.compile(
      "^(?:虽然|尽管)?(?:根据|基于|据|在|从|对于|关于)?\\s*" + MATERIAL_SUBJECT
          + "(?:内容|中|里|内|片段|章节|的)*");

  /** 只在主语明确是资料时识别省略句，不用宾语词表猜测缺的是哪种信息。 */
  private static final Pattern MATERIAL_ABSENCE = Pattern.compile(
      "^(?:均|都|也|仍|尚|还)*(?:并未|没有|未|不)"
          + "(?:包含|包括|涵盖|涉及|提及|提到|记录|收录|提供|说明|描述|给出|列出|写明|"
          + "找到|检索到|查询到|获取到)");

  /** 延续资料主语的主题介绍；“主要使用 Redis”等技术陈述不在此列。 */
  private static final Pattern MATERIAL_TOPIC = Pattern.compile(
      "^(?:主要|仅|只)(?:记录|涵盖|涉及|介绍|讲述|聚焦于?)");

  private static final Pattern MENTION_QUALIFIER = Pattern.compile("虽|尽管|仅|只");

  /** “资料说明/指出……”后若接技术陈述，属于回答内容。 */
  private static final Pattern ATTRIBUTION_VERB = Pattern.compile(
      "(?:明确|详细|进一步)?(?:说明|指出|提到|提及|记载|描述|表示|显示|标注|强调|认为|写道|"
          + "所述|要求)(?:了|过)?[：:，,]?");

  /** 技术陈述的弱线索，用于识别“有实质内容”的分句。 */
  private static final Pattern SUBSTANTIVE_CUE = Pattern.compile(
      "(?:是|为|包括|包含|分为|采用|使用|支持|提供|返回|保证|实现|基于|依赖|通过|位于|拥有|"
          + "具备|属于|称为|叫做|表示|意味着|需要|要求|允许|禁止|默认|版本|端口|线程|内存|容量|"
          + "重试|超时|阈值|流程|步骤|参数|配置|机制|模型|架构|算法|回收器|索引|队列|锁|缓存|"
          + "数据库|服务|接口|系统|代码|方法|函数|类|对象|请求|响应|连接|节点|分区|副本|事务|"
          + "一致性|原理|运行|触发|消费|生产|注册|监听|调度|扩容|降级|移除|废弃|标记)"
          + "|(?:无法|不能)(?:说明|判断|确定)");

  /** 引用必须包含陈述，单独的“线程模型/持久化原理”等题目名不构成答案。 */
  private static final Pattern FACT_PREDICATE = Pattern.compile(
      "是|为|采用|使用|支持|提供|保证|实现|依赖|通过|位于|具备|属于|包括|包含|"
          + "需要|要求|允许|禁止|负责|默认|无法|不能");

  /** 标题式短名词，如“架构模式”“IO 模型背景”；含谓词的分句不是标题。 */
  private static final Pattern LABEL = Pattern.compile(
      "^(?:关于|对于)?[^，。不未是则有为没无能否会要需支提使包属采实拥存返调执确]{0,12}"
          + "(?:说明|背景|概览|如下|结论|区别|对比|列表|清单|明细|章节|小节|标题|段落|附录|目录|"
          + "模式|方法|步骤|信息|内容|细节|原因|要点|小贴士|注意|建议)"
          + "(?:[（(][^）)]*[）)])?\\s*$");

  private RagRefusalDetector() {
  }

  public static boolean isRefusal(String answer) {
    return classify(answer).refusal();
  }

  public static Result classify(String answer) {
    if (answer == null || answer.isBlank()) {
      return new Result(Decision.UNKNOWN, ReasonCode.EMPTY_ANSWER);
    }
    Prepared prepared = prepare(answer);
    boolean refusal = false;
    boolean substantive = false;
    boolean guidance = false;
    ReasonCode refusalReason = null;

    List<String> units = new ArrayList<>();
    for (String sentence : SENTENCE_SPLIT.split(prepared.text())) {
      if (!sentence.isBlank()) {
        units.add(sentence);
      }
    }
    for (String sentence : units) {
      if (isConditional(sentence)) {
        continue;
      }
      boolean materialSubject = false;
      for (String clause : clauses(sentence)) {
        String value = stripLeadingDiscourse(clause.strip());
        // 省略主语的资料谓词可承接前句；出现新的陈述主体时结束继承。
        materialSubject = isMaterial(value) || (materialSubject
            && (MATERIAL_ABSENCE.matcher(value).find() || MATERIAL_TOPIC.matcher(value).find()));
        ClauseKind kind = classifyClause(value, 0, materialSubject);
        if (kind == ClauseKind.REFUSAL) {
          refusal = true;
          if (refusalReason == null) {
            refusalReason = refusalReason(stripLeadingDiscourse(clause.strip()));
          }
        } else if (kind == ClauseKind.SUBSTANTIVE) {
          substantive = true;
        } else if (isGuidance(stripLeadingDiscourse(clause.strip()))) {
          guidance = true;
        }
      }
    }
    // 引用中的技术事实可以作为回答内容，但引用中的拒答提示语不能。
    for (QuotedText quote : prepared.quotes()) {
      if (quote.answerContext() && classifyQuoted(quote.text()) == ClauseKind.SUBSTANTIVE) {
        substantive = true;
      }
    }

    if (prepared.hasCode() && (refusal || substantive)) {
      substantive = true;
    }
    if (substantive) {
      return new Result(Decision.ANSWER_OR_PARTIAL,
          refusal ? ReasonCode.MIXED_ANSWER : ReasonCode.SUBSTANTIVE_ANSWER);
    }
    if (refusal) {
      return new Result(Decision.REFUSAL,
          refusalReason == null ? ReasonCode.MISSING_EVIDENCE : refusalReason);
    }
    if (prepared.hasCode()) {
      return new Result(Decision.ANSWER_OR_PARTIAL, ReasonCode.CODE_ONLY);
    }
    if (guidance) {
      return new Result(Decision.UNKNOWN, ReasonCode.GUIDANCE_ONLY);
    }
    return new Result(Decision.UNKNOWN, ReasonCode.UNCERTAIN);
  }

  private static List<String> clauses(String sentence) {
    List<String> clauses = new ArrayList<>();
    int start = 0;
    int parentheses = 0;
    for (int i = 0; i < sentence.length(); i++) {
      switch (sentence.charAt(i)) {
        case '（', '(' -> parentheses++;
        case '）', ')' -> parentheses = Math.max(0, parentheses - 1);
        case '，', ',' -> {
          if (parentheses == 0) {
            clauses.add(sentence.substring(start, i));
            start = i + 1;
          }
        }
        default -> { }
      }
    }
    clauses.add(sentence.substring(start));
    return clauses;
  }

  private static Prepared prepare(String answer) {
    String text = answer;
    boolean hasCode = false;
    Matcher fenced = FENCED_CODE.matcher(text);
    if (fenced.find()) {
      hasCode = true;
      text = fenced.replaceAll("\n");
    }
    text = SOURCE_FOOTER.matcher(text).replaceAll("");
    // 保留标题正文，只去掉 # 标记；插入句界，避免标题与下一行粘连。
    text = HEADING.matcher(text).replaceAll("。");
    text = HORIZONTAL_RULE.matcher(text).replaceAll("\n");
    text = BLOCKQUOTE.matcher(text).replaceAll("");
    text = LIST_MARKER.matcher(text).replaceAll("");
    text = SOURCE_MARKER.matcher(text).replaceAll("");
    text = text.replace("**", "").replace("__", "");
    text = INLINE_CODE.matcher(text).replaceAll("$1");

    List<QuotedText> quotes = new ArrayList<>();
    Matcher quoted = QUOTED.matcher(text);
    StringBuilder withoutQuotes = new StringBuilder();
    while (quoted.find()) {
      String token = quoted.group();
      String inner = token.length() >= 2 ? token.substring(1, token.length() - 1) : "";
      if (!inner.isBlank()) {
        quotes.add(new QuotedText(inner, isAnswerQuoteContext(text, quoted.start(), quoted.end())));
      }
      // 保留外层分句：知识库未包含“某主题”的信息仍是一条完整的缺失声明。
      String replacement = QUOTE_PLACEHOLDER;
      if (!inner.isBlank() && SENTENCE_BOUNDARY.matcher(inner.substring(inner.length() - 1)).find()) {
        // 句号在引号内时也必须保留句界，不能把下一句拼到占位词后。
        replacement += "。";
      }
      quoted.appendReplacement(withoutQuotes, replacement);
    }
    quoted.appendTail(withoutQuotes);
    text = HAN_SPACE.matcher(withoutQuotes.toString()).replaceAll("");
    text = text.replaceAll("[ \\t\\x0B\\f]+", " ");
    return new Prepared(text, quotes, hasCode);
  }

  private static boolean isAnswerQuoteContext(String text, int start, int end) {
    int sentenceStart = 0;
    Matcher before = SENTENCE_BOUNDARY.matcher(text.substring(0, start));
    while (before.find()) {
      sentenceStart = before.end();
    }
    Matcher after = SENTENCE_BOUNDARY.matcher(text.substring(end));
    int sentenceEnd = after.find() ? end + after.start() : text.length();
    String prefix = text.substring(sentenceStart, start).strip();
    String suffix = text.substring(end, sentenceEnd).strip();
    String context = QUOTED.matcher(prefix + QUOTE_PLACEHOLDER + suffix)
        .replaceAll(QUOTE_PLACEHOLDER);
    // 引用题目、无法回答的对象或条件句不能独立提升为回答。
    if (isConditional(context) || refusalKind(context) == ClauseKind.REFUSAL
        || REQUEST_RESTATEMENT.matcher(context).find()) {
      return false;
    }
    return (prefix.isBlank() && suffix.isBlank())
        || (isMaterial(prefix) && attributionRemainder(prefix) != null)
        || ANSWER_ATTRIBUTION.matcher(prefix).find();
  }

  private static ClauseKind classifyClause(String raw, int depth, boolean materialSubject) {
    if (depth > 4) {
      return ClauseKind.NEUTRAL;
    }
    String value = stripLeadingDiscourse(raw);
    if (value.isBlank() || isConditional(value)) {
      return ClauseKind.NEUTRAL;
    }
    String attribution = attributionRemainder(value);
    if (isMaterial(value) && attribution != null && isAttributionPlaceholder(attribution)) {
      return ClauseKind.NEUTRAL;
    }
    Matcher material = MATERIAL_START.matcher(value);
    String materialRemainder = material.find() ? value.substring(material.end()).strip() : value;
    if (materialSubject && MATERIAL_ABSENCE.matcher(materialRemainder).find()) {
      return ClauseKind.REFUSAL;
    }
    if (materialSubject && MATERIAL_TOPIC.matcher(materialRemainder).find()
        && !FACT_PREDICATE.matcher(materialRemainder).find()) {
      return ClauseKind.NEUTRAL;
    }
    if (isMaterial(value) && !HEDGE_PREFIX.matcher(value).find()
        && !value.contains("虽然") && !value.contains("尽管")) {
      // 资料归属句先取出后面的实际陈述，避免“知识库说明该接口不提供…”被当成资料缺失。
      if (attribution != null) {
        if (attribution.isBlank()) {
          return ClauseKind.NEUTRAL;
        }
        // “仅提及线程池配置”是主题；“仅提及默认端口为 6379”仍是具体事实。
        String prefix = value.substring(0, value.length() - attribution.length());
        if (MENTION_QUALIFIER.matcher(prefix).find()
            && !FACT_PREDICATE.matcher(attribution).find()) {
          return ClauseKind.NEUTRAL;
        }
        return classifyClause(attribution, depth + 1, false);
      }
    }
    if (refusalKind(value) == ClauseKind.REFUSAL) {
      return ClauseKind.REFUSAL;
    }
    if (attribution != null && isAttributionPlaceholder(attribution)) {
      return ClauseKind.NEUTRAL;
    }
    if (FICTION_OR_PRIVACY.matcher(value).find() || isGuidance(value)
        || REQUEST_RESTATEMENT.matcher(value).find()
        || HEDGED_BACKGROUND.matcher(value).find() || isLabel(value)) {
      return ClauseKind.NEUTRAL;
    }
    if (isMaterial(value)) {
      return ClauseKind.NEUTRAL;
    }
    if (SUBSTANTIVE_CUE.matcher(value).find()) {
      return ClauseKind.SUBSTANTIVE;
    }
    return ClauseKind.NEUTRAL;
  }

  /** 引用只用于判断其中是否包含技术事实；引用中的拒答/建议不能当成当前助手声明。 */
  private static ClauseKind classifyQuoted(String raw) {
    String value = stripLeadingDiscourse(raw);
    if (value.isBlank() || isConditional(value)) {
      return ClauseKind.NEUTRAL;
    }
    String attribution = attributionRemainder(value);
    if (isMaterial(value) && attribution != null && !attribution.isBlank()) {
      value = stripLeadingDiscourse(attribution);
    }
    if (refusalKind(value) == ClauseKind.REFUSAL || isGuidance(value)
        || HEDGED_BACKGROUND.matcher(value).find() || FICTION_OR_PRIVACY.matcher(value).find()) {
      return ClauseKind.NEUTRAL;
    }
    if (isLabel(value) || isMaterial(value)) {
      return ClauseKind.NEUTRAL;
    }
    if (FACT_PREDICATE.matcher(value).find()) {
      return ClauseKind.SUBSTANTIVE;
    }
    return ClauseKind.NEUTRAL;
  }

  private static ClauseKind refusalKind(String value) {
    if (DIRECT_REFUSAL.matcher(value).find()
        || MISSING_EVIDENCE.matcher(value).find()
        || SCOPED_INABILITY.matcher(value).find()
        || SCOPE_LIMITATION.matcher(value).find()) {
      return ClauseKind.REFUSAL;
    }
    return ClauseKind.NEUTRAL;
  }

  private static ReasonCode refusalReason(String value) {
    if (SCOPE_LIMITATION.matcher(value).find()) {
      return ReasonCode.SCOPE_LIMITATION;
    }
    if (DIRECT_REFUSAL.matcher(value).find() || SCOPED_INABILITY.matcher(value).find()) {
      return ReasonCode.DIRECT_REFUSAL;
    }
    return ReasonCode.MISSING_EVIDENCE;
  }

  private static boolean isConditional(String value) {
    return CONDITIONAL.matcher(value).find();
  }

  private static boolean isMaterial(String value) {
    return MATERIAL_START.matcher(value).find();
  }

  private static boolean isGuidance(String value) {
    return GUIDANCE.matcher(value).find();
  }

  private static boolean isLabel(String value) {
    return value.length() <= 32 && LABEL.matcher(value).matches();
  }

  private static String stripLeadingDiscourse(String value) {
    String result = value;
    for (int i = 0; i < 3; i++) {
      String stripped = LEADING_DISCOURSE.matcher(result).replaceFirst("");
      if (stripped.equals(result)) {
        break;
      }
      result = stripped;
    }
    return result.strip();
  }

  private static String attributionRemainder(String value) {
    Matcher matcher = ATTRIBUTION_VERB.matcher(value);
    if (!matcher.find() || matcher.start() > 40) {
      return null;
    }
    String prefix = value.substring(0, matcher.start());
    // “文档中没有提及…”是缺失声明，不是“文档说明”式资料归属。
    if (prefix.matches(".*(?:没有|未|并未|未曾|不曾|不|缺乏|缺少|无法).*")) {
      return null;
    }
    return value.substring(matcher.end()).strip();
  }

  /** 引用被移除后仅剩“说明/指出”的归属句，不是实质回答。 */
  private static boolean isAttributionPlaceholder(String value) {
    String remainder = value.replace(QUOTE_PLACEHOLDER, "").replace("引用", "")
        .replaceAll("[，,。.!！？?；;：:\\s]", "").replaceFirst("^(?:为|是)", "");
    return remainder.isEmpty();
  }

  private record QuotedText(String text, boolean answerContext) {
  }

  private record Prepared(String text, List<QuotedText> quotes, boolean hasCode) {
  }
}
