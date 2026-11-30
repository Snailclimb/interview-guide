package interview.guide.modules.voiceinterview.service;

import interview.guide.modules.voiceinterview.config.VoiceInterviewProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withUnauthorizedRequest;

class DeepSeekTtsServiceTest {
  private final RestClient.Builder builder = RestClient.builder();
  private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

  @Test
  @DisplayName("按官方合成接口发送音色和文本，将原始 PCM 交给面试播放器")
  void synthesizesPcm() {
    byte[] pcm = {1, 0, 2, 0};
    server.expect(requestTo("https://api.deepseek.com/v1/tools/tts"))
        .andExpect(method(HttpMethod.POST))
        .andExpect(header("Authorization", "Bearer test-key"))
        .andExpect(content().json("""
            {"text":"请介绍你的项目","voice_id":"tide","format":"pcm"}
            """))
        .andRespond(withSuccess(pcm, new MediaType("audio", "pcm")));
    assertThat(service().synthesize("请介绍你的项目")).containsExactly(pcm);
    server.verify();
  }

  @Test
  @DisplayName("鉴权失败时保留文字回复，错误正文不会当作语音播放")
  void skipsFailedAudio() {
    server.expect(requestTo("https://api.deepseek.com/v1/tools/tts"))
        .andRespond(withUnauthorizedRequest().body("invalid key"));
    assertThat(service().synthesize("测试")).isEmpty();
    server.verify();
  }

  @Test
  @DisplayName("上游返回 HTTP 200 和 JSON 错误时保留文字回复")
  void skipsJsonResponse() {
    server.expect(requestTo("https://api.deepseek.com/v1/tools/tts"))
        .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
    assertThat(service().synthesize("测试")).isEmpty();
    server.verify();
  }

  private DeepSeekTtsService service() {
    VoiceInterviewProperties properties = new VoiceInterviewProperties();
    properties.setDeepseekApiKey("test-key");
    properties.setDeepseekVoice(VoiceInterviewProperties.DeepSeekVoice.TIDE);
    return new DeepSeekTtsService(properties, builder);
  }
}
