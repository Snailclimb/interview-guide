package interview.guide.modules.voiceinterview.service;

import interview.guide.modules.voiceinterview.config.VoiceInterviewProperties;
import java.io.IOException;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Service
@Primary
@ConditionalOnProperty(name = "app.voice-interview.tts-provider", havingValue = "deepseek")
public class DeepSeekTtsService implements InterviewSpeechSynthesizer {
  private static final MediaType PCM = new MediaType("audio", "pcm");
  private static final int MAX_AUDIO_BYTES = 24_000 * 2 * 120;
  private final RestClient client;
  private final String voice;

  @Autowired
  public DeepSeekTtsService(VoiceInterviewProperties properties) {
    this(properties, RestClient.builder().requestFactory(ClientHttpRequestFactoryBuilder.jdk()
        .build(HttpClientSettings.defaults()
            .withConnectTimeout(Duration.ofSeconds(properties.getTtsConnectTimeoutSeconds()))
            .withReadTimeout(Duration.ofSeconds(properties.getTtsTimeoutSeconds())))));
  }

  DeepSeekTtsService(VoiceInterviewProperties properties, RestClient.Builder builder) {
    String key = properties.getDeepseekApiKey();
    if (key == null || key.isBlank()) {
      throw new IllegalStateException("DeepSeek TTS 需要设置 PROVIDER_DEEPSEEK_API_KEY");
    }
    client = builder.baseUrl("https://api.deepseek.com")
        .defaultHeaders(headers -> headers.setBearerAuth(key))
        .build();
    voice = properties.getDeepseekVoice().name().toLowerCase(Locale.ROOT);
  }

  @Override
  public byte[] synthesize(String text) {
    if (text == null || text.isBlank()) {
      return new byte[0];
    }
    try {
      return client.post().uri("/v1/tools/tts")
          .contentType(MediaType.APPLICATION_JSON)
          .body(Map.of("text", text, "voice_id", voice, "format", "pcm"))
          .exchange((request, response) -> {
            if (!response.getStatusCode().is2xxSuccessful()) {
              log.warn("DeepSeek TTS 返回 HTTP {}", response.getStatusCode().value());
              return new byte[0];
            }
            MediaType type = response.getHeaders().getContentType();
            if (!PCM.includes(type) && !MediaType.APPLICATION_OCTET_STREAM.includes(type)) {
              log.warn("DeepSeek TTS 返回了非 PCM 响应，Content-Type={}", type);
              return new byte[0];
            }
            byte[] pcm = response.getBody().readNBytes(MAX_AUDIO_BYTES + 1);
            if (pcm.length > MAX_AUDIO_BYTES || pcm.length % 2 != 0) {
              throw new IOException("DeepSeek TTS 返回的 PCM 长度异常");
            }
            return pcm;
          });
    } catch (RestClientException error) {
      log.warn("DeepSeek TTS 请求失败", error);
      return new byte[0];
    }
  }
}
