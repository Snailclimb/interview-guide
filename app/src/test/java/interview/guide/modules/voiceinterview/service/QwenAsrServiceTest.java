package interview.guide.modules.voiceinterview.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.alibaba.dashscope.audio.omni.OmniRealtimeConfig;
import com.alibaba.dashscope.audio.omni.OmniRealtimeConversation;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import interview.guide.modules.voiceinterview.config.VoiceInterviewProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@DisplayName("实时语音识别服务")
class QwenAsrServiceTest {

  private QwenAsrService asrService;

  @BeforeEach
  void setUp() {
    VoiceInterviewProperties properties = new VoiceInterviewProperties();
    VoiceInterviewProperties.AsrConfig asr = properties.getQwen().getAsr();
    asr.setUrl("wss://asr.invalid/realtime");
    asr.setModel("qwen3-asr-flash-realtime");
    asr.setApiKey("test-api-key");
    asr.setLanguage("zh");
    asr.setFormat("pcm");
    asr.setSampleRate(16000);
    asr.setEnableTurnDetection(true);
    asr.setTurnDetectionType("server_vad");
    asr.setTurnDetectionThreshold(0.0f);
    asr.setTurnDetectionSilenceDurationMs(400);

    asrService = new QwenAsrService(properties);
  }

  @Test
  @DisplayName("仅配置聊天模型时允许启动，使用实时识别时才提示缺少凭据")
  void reportsMissingKeyOnTranscription() {
    asrService.setApiKey("");
    assertDoesNotThrow(asrService::init);
    var errors = new ArrayList<Throwable>();
    asrService.startTranscription("text-only", text -> {}, errors::add);
    assertEquals(1, errors.size());
    assertInstanceOf(QwenAsrService.MissingApiKeyException.class, errors.getFirst());
    assertTrue(errors.getFirst().getMessage().contains("ASR API Key"));
    assertFalse(asrService.hasActiveSession("text-only"));
  }

  @Test
  @DisplayName("配置有效时服务初始化成功")
  void testInit() {
    assertDoesNotThrow(() -> asrService.init());
  }

  @Nested
  @DisplayName("实时识别会话生命周期")
  class SessionLifecycle {
    private MockedConstruction<OmniRealtimeConversation> sdk;

    @BeforeEach
    void mockConnections() {
      // 服务在调用线程构造 SDK 对象，再由连接线程使用同一个对象。
      sdk = mockConstruction(OmniRealtimeConversation.class);
      asrService.init();
    }

    @AfterEach
    void cleanUp() {
      try {
        asrService.destroy();
      } finally {
        sdk.close();
      }
    }

    private void startSessions(String... ids) throws Exception {
      var pending = new ArrayList<CompletableFuture<Void>>();
      for (String id : ids) {
        var ready = new CompletableFuture<Void>();
        pending.add(ready);
        asrService.startTranscription(id, text -> {}, null,
            () -> ready.complete(null), ready::completeExceptionally);
      }
      CompletableFuture.allOf(pending.toArray(CompletableFuture[]::new)).get(5, TimeUnit.SECONDS);
      assertEquals(ids.length, sdk.constructed().size());
      for (int i = 0; i < ids.length; i++) {
        assertTrue(asrService.hasActiveSession(ids[i]));
        assertTrue(asrService.isReady(ids[i]));
        var connection = sdk.constructed().get(i);
        var order = inOrder(connection);
        order.verify(connection).connect();
        order.verify(connection).updateSession(any(OmniRealtimeConfig.class));
      }
    }

    private void verifyStopped(OmniRealtimeConversation connection) throws Exception {
      var order = inOrder(connection);
      order.verify(connection).endSession();
      order.verify(connection).close();
    }

    @Test
    @DisplayName("连接并配置成功后可发送 Base64 编码的音频")
    void testStartTranscription() throws Exception {
      startSessions("session-1");
      asrService.sendAudio("session-1", new byte[]{1, 2, 3});
      verify(sdk.constructed().getFirst()).appendAudio("AQID");
    }

    @Test
    @DisplayName("停止识别时先结束会话，再关闭连接并移除会话")
    void testStopTranscription() throws Exception {
      startSessions("session-1");
      asrService.stopTranscription("session-1");
      assertFalse(asrService.hasActiveSession("session-1"));
      verifyStopped(sdk.constructed().getFirst());
    }

    @Test
    @DisplayName("并发建立两个会话时，停止其中一个不影响另一个")
    void testMultipleSessions() throws Exception {
      startSessions("session-1", "session-2");
      var first = sdk.constructed().getFirst();
      var second = sdk.constructed().getLast();

      asrService.stopTranscription("session-1");
      assertFalse(asrService.hasActiveSession("session-1"));
      verifyStopped(first);
      assertTrue(asrService.isReady("session-2"));
      verify(second, never()).endSession();
      verify(second, never()).close();

      asrService.stopTranscription("session-2");
      assertFalse(asrService.hasActiveSession("session-2"));
      verifyStopped(second);
    }

    @Test
    @DisplayName("销毁服务时结束并关闭全部活跃会话")
    void testDestroy() throws Exception {
      startSessions("session-1", "session-2");
      assertDoesNotThrow(asrService::destroy);
      assertFalse(asrService.hasActiveSession("session-1"));
      assertFalse(asrService.hasActiveSession("session-2"));
      for (var connection : sdk.constructed()) {
        verifyStopped(connection);
      }
    }
  }

  @Test
  @DisplayName("向不存在的会话发送音频时抛出异常")
  void testSendAudioToNonExistentSession() {
    asrService.init();

    byte[] audioData = new byte[1024];

    assertThrows(IllegalStateException.class, () -> {
      asrService.sendAudio("non-existent-session", audioData);
    });
  }

  @Test
  @DisplayName("已确认文本为空时使用临时识别结果")
  void extractTranscriptPayload_textAndStash() {
    JsonObject o = JsonParser.parseString(
        "{\"type\":\"conversation.item.input_audio_transcription.text\",\"text\":\"\",\"stash\":\"北京的\"}"
    ).getAsJsonObject();
    assertEquals("北京的", QwenAsrService.extractTranscriptPayload(o));
  }

  @Test
  @DisplayName("合并已确认文本和临时识别结果")
  void extractTranscriptPayload_mixedPrefixSuffix() {
    JsonObject o = JsonParser.parseString(
        "{\"type\":\"conversation.item.input_audio_transcription.text\",\"text\":\"今天天气不错，\",\"stash\":\"阳光\"}"
    ).getAsJsonObject();
    assertEquals("今天天气不错，阳光", QwenAsrService.extractTranscriptPayload(o));
  }

  @Test
  @DisplayName("reload 应更新所有 ASR 配置字段")
  void testReloadUpdatesAllFields() throws Exception {
    VoiceInterviewProperties newProps = new VoiceInterviewProperties();
    VoiceInterviewProperties.AsrConfig newAsr = newProps.getQwen().getAsr();
    newAsr.setUrl("wss://new-host.example.com/ws");
    newAsr.setModel("new-asr-model");
    newAsr.setApiKey("new-api-key");
    newAsr.setLanguage("en");
    newAsr.setFormat("wav");
    newAsr.setSampleRate(8000);
    newAsr.setEnableTurnDetection(false);
    newAsr.setTurnDetectionType("client_vad");
    newAsr.setTurnDetectionThreshold(0.5f);
    newAsr.setTurnDetectionSilenceDurationMs(200);

    asrService.reload(newProps);

    assertEquals("wss://new-host.example.com/ws", field(asrService, "url"));
    assertEquals("new-asr-model", field(asrService, "model"));
    assertEquals("new-api-key", field(asrService, "apiKey"));
    assertEquals("en", field(asrService, "language"));
    assertEquals("wav", field(asrService, "format"));
    assertEquals(8000, field(asrService, "sampleRate"));
    assertEquals(false, field(asrService, "enableTurnDetection"));
    assertEquals("client_vad", field(asrService, "turnDetectionType"));
    assertEquals(0.5f, field(asrService, "turnDetectionThreshold"));
    assertEquals(200, field(asrService, "turnDetectionSilenceDurationMs"));
  }

  private static Object field(Object obj, String name) throws Exception {
    Field f = obj.getClass().getDeclaredField(name);
    f.setAccessible(true);
    return f.get(obj);
  }

  @Nested
  @DisplayName("ASR 事件日志隐私")
  class EventLogPrivacy {

    private final Logger asrLogger =
        (Logger) LoggerFactory.getLogger(QwenAsrService.class);
    private final ListAppender<ILoggingEvent> appender =
        new ListAppender<>();
    private Level originalLevel;

    @BeforeEach
    void setUpAppender() {
      originalLevel = asrLogger.getLevel();
      asrLogger.setLevel(Level.DEBUG);
      appender.start();
      asrLogger.addAppender(appender);
    }

    @AfterEach
    void detachAppender() {
      asrLogger.setLevel(originalLevel);
      asrLogger.detachAppender(appender);
    }

    private String capturedLogs() {
      StringBuilder sb = new StringBuilder();
      for (ILoggingEvent event : appender.list) {
        sb.append(event.getFormattedMessage()).append('\n');
      }
      return sb.toString();
    }

    private void invokeHandleServerEvent(String sessionId, JsonObject message) throws Exception {
      Method method = QwenAsrService.class.getDeclaredMethod(
          "handleServerEvent", String.class, JsonObject.class,
          Consumer.class, Consumer.class,
          Consumer.class);
      method.setAccessible(true);
      method.invoke(asrService, sessionId, message,
          (Consumer<String>) text -> { },
          (Consumer<String>) text -> { },
          (Consumer<Throwable>) error -> { });
    }

    @Test
    @DisplayName("转写完成事件日志不包含转写原文，只记录长度")
    void shouldNotLogTranscriptText() throws Exception {
      String marker = "转写敏感标记MARKER-ASR-4d8e";
      JsonObject message = JsonParser.parseString(
          "{\"type\":\"conversation.item.input_audio_transcription.completed\","
              + "\"transcript\":\"" + marker + "\",\"language\":\"zh\"}").getAsJsonObject();

      invokeHandleServerEvent("sess-log-1", message);

      assertTrue(capturedLogs().contains("textLength: " + marker.length()));
      assertFalse(capturedLogs().contains(marker));
    }

    @Test
    @DisplayName("转写失败事件日志不包含完整 JSON 消息体")
    void shouldNotLogFailedEventPayload() throws Exception {
      String marker = "失败事件敏感标记MARKER-ASR-FAIL-6a1f";
      JsonObject message = JsonParser.parseString(
          "{\"type\":\"conversation.item.input_audio_transcription.failed\","
              + "\"transcript\":\"" + marker + "\"}").getAsJsonObject();

      invokeHandleServerEvent("sess-log-2", message);

      assertTrue(capturedLogs().contains("sess-log-2"));
      assertFalse(capturedLogs().contains(marker));
    }

    @Test
    @DisplayName("未处理转写事件日志只记录事件类型")
    void shouldNotLogUnhandledEventPayload() throws Exception {
      String marker = "未处理事件敏感标记MARKER-ASR-UNHANDLED-77aa";
      JsonObject message = JsonParser.parseString(
          "{\"type\":\"conversation.item.input_audio_transcription.unknown\","
              + "\"transcript\":\"" + marker + "\"}").getAsJsonObject();

      invokeHandleServerEvent("sess-log-3", message);

      assertTrue(capturedLogs().contains(
            "conversation.item.input_audio_transcription.unknown"));
      assertFalse(capturedLogs().contains(marker));
    }
  }
}
