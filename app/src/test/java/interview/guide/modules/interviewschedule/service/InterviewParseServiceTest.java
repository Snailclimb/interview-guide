package interview.guide.modules.interviewschedule.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import interview.guide.common.ai.LlmProviderRegistry;
import interview.guide.common.ai.PromptSanitizer;
import interview.guide.modules.interviewschedule.model.ParseResponse;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.ai.chat.client.ChatClient;

@DisplayName("面试邀约解析")
class InterviewParseServiceTest {

  private LlmProviderRegistry llmProviderRegistry;
  private PromptSanitizer promptSanitizer;
  private InterviewParseService interviewParseService;

  @BeforeEach
  void setUp() {
    llmProviderRegistry = mock(LlmProviderRegistry.class);
    promptSanitizer = mock(PromptSanitizer.class);
    interviewParseService =
        new InterviewParseService(llmProviderRegistry, new ObjectMapper(), promptSanitizer);
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {"feishu", "custom-provider"})
  @DisplayName("规则解析失败时始终使用默认模型，邀约来源不能指定模型")
  void usesDefaultModelForAiFallback(String source) {
    ChatClient client = mock(ChatClient.class, RETURNS_DEEP_STUBS);
    when(llmProviderRegistry.getChatClientOrDefault(null)).thenReturn(client);
    when(client.prompt().user(anyString()).call().content()).thenReturn("""
        {"companyName":"示例公司","position":"后端工程师","interviewTime":"2026-04-10T14:00:00"}
        """);

    ParseResponse response = interviewParseService.parse("示例公司邀请你明天下午两点面试后端工程师", source);

    verify(llmProviderRegistry).getChatClientOrDefault(null);
    assertThat(response.getParseMethod()).isEqualTo("ai");
    assertThat(response.getData().getCompanyName()).isEqualTo("示例公司");
  }

  static Stream<Arguments> feishuRoundCases() {
    String longRound = "第" + "9".repeat(500) + "轮";
    return Stream.of(
        Arguments.of(null, "第二轮", 2),
        Arguments.of("feishu", "第二轮", 2),
        Arguments.of(null, "第 二 轮", 2),
        Arguments.of("feishu", "第 二 轮", 2),
        Arguments.of(null, "第10轮", 10),
        Arguments.of("feishu", "第10轮", 10),
        Arguments.of(null, "第 10 场", 10),
        Arguments.of("feishu", "第 10 场", 10),
        Arguments.of(null, "第十轮", 10),
        Arguments.of("feishu", "第十轮", 10),
        Arguments.of(null, "无轮次", 1),
        Arguments.of("feishu", "无轮次", 1),
        Arguments.of(null, "第11轮", 1),
        Arguments.of("feishu", "第11轮", 1),
        Arguments.of(null, "第0轮", 1),
        Arguments.of("feishu", "第0轮", 1),
        Arguments.of(null, longRound, 1),
        Arguments.of("feishu", longRound, 1));
  }

  @ParameterizedTest(name = "[{index}] 来源={0}，预期轮次={2}")
  @MethodSource("feishuRoundCases")
  @DisplayName("飞书轮次完整捕获中文或数字 1 至 10，缺失、非法或超长沿用 1，规则返回且模型零调用")
  void parsesFeishuRoundNumber(String source, String roundText, int expectedRound) {
    ParseResponse response =
        interviewParseService.parse(feishuText(roundText), source);

    assertRuleParsed(response, expectedRound);
    assertThat(response.getData().getCompanyName()).isEqualTo("阿里巴巴");
    assertThat(response.getData().getPosition()).isEqualTo("Java工程师");
    assertThat(response.getData().getInterviewTime()).isNotNull();
  }

  static Stream<Arguments> tencentMeetingCases() {
    return Stream.of(
        Arguments.of(null, "会议号：0123456789", "会议号: 0123456789"),
        Arguments.of("tencent", "会议号：0123456789", "会议号: 0123456789"),
        Arguments.of(null, "密码：0012", "密码: 0012"),
        Arguments.of("tencent", "密码：0012", "密码: 0012"),
        Arguments.of(null, "会议号：0123456789\n密码：0012",
            "会议号: 0123456789 密码: 0012"),
        Arguments.of("tencent", "会议号：0123456789\n密码：0012",
            "会议号: 0123456789 密码: 0012"),
        Arguments.of(null, "", null),
        Arguments.of("tencent", "", null));
  }

  @ParameterizedTest(name = "来源={0}, 字段={1} -> {2}")
  @MethodSource("tencentMeetingCases")
  @DisplayName("腾讯会议号与密码只提取字段值，保留前导零且不重复标签或产生多余空格")
  void parsesTencentMeetingFields(String source, String fields, String expectedMeetingLink) {
    ParseResponse response =
        interviewParseService.parse(tencentText(fields), source);

    assertRuleParsed(response, 1);
    assertThat(response.getData().getMeetingLink()).isEqualTo(expectedMeetingLink);
    assertThat(response.getData().getCompanyName()).isEqualTo("腾讯");
    assertThat(response.getData().getPosition()).isEqualTo("后端工程师");
    assertThat(response.getData().getInterviewTime()).isNotNull();
  }

  private void assertRuleParsed(ParseResponse response, int expectedRound) {
    assertThat(response.getSuccess()).isTrue();
    assertThat(response.getParseMethod()).isEqualTo("rule");
    assertThat(response.getData()).isNotNull();
    assertThat(response.getData().getInterviewType()).isEqualTo("VIDEO");
    assertThat(response.getData().getRoundNumber()).isEqualTo(expectedRound);
    verifyNoInteractions(llmProviderRegistry, promptSanitizer);
  }

  private static String feishuText(String extra) {
    return "飞书会议\n时间：2026-04-10 14:00\n公司：阿里巴巴\n岗位：Java工程师\n" + extra;
  }

  private static String tencentText(String extra) {
    return "腾讯会议\n2026-04-10 14:00\n公司：腾讯\n岗位：后端工程师\n" + extra;
  }
}
