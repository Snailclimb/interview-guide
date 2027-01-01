package interview.guide.modules.voiceinterview.handler;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.fasterxml.jackson.databind.ObjectMapper;
import interview.guide.common.config.AuthProperties;
import interview.guide.modules.auth.model.AccountPrincipal;
import interview.guide.modules.voiceinterview.config.VoiceInterviewHandshakeInterceptor;
import interview.guide.modules.voiceinterview.config.VoiceInterviewProperties;
import interview.guide.modules.voiceinterview.context.VoiceContextCompressor;
import interview.guide.modules.voiceinterview.context.VoiceHistoryLoader;
import interview.guide.modules.voiceinterview.dto.WebSocketControlMessage;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewSessionRepository.SessionAccess;
import interview.guide.modules.voiceinterview.service.DashscopeLlmService;
import interview.guide.modules.voiceinterview.service.QwenAsrService;
import interview.guide.modules.voiceinterview.service.QwenTtsService;
import interview.guide.modules.voiceinterview.service.VoiceInterviewService;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VoiceInterviewWebSocketHandlerTest {

  @Mock
  private ObjectMapper objectMapper;
  @Mock
  private QwenAsrService sttService;
  @Mock
  private QwenTtsService ttsService;
  @Mock
  private DashscopeLlmService llmService;
  @Mock
  private VoiceInterviewService interviewService;
  @Mock
  private VoiceContextCompressor voiceContextCompressor;
  @Mock
  private VoiceHistoryLoader voiceHistoryLoader;
  @Mock
  private ObjectProvider<MeterRegistry> meterRegistryProvider;

  private final AuthProperties auth = new AuthProperties();
  private VoiceInterviewWebSocketHandler handler;

  @AfterEach
  void tearDown() {
    if (handler != null) {
      handler.destroy();
    }
  }

  @Test
  @DisplayName("WebSocket 结束语音面试使用握手绑定的账号和会话 ID")
  void endsInterviewWithTheAuthenticatedSocketAccount() throws Exception {
    handler = newHandler(new VoiceInterviewProperties());
    var socket = mock(WebSocketSession.class);
    when(socket.getAttributes()).thenReturn(Map.of(
        VoiceInterviewHandshakeInterceptor.USER_ID_ATTRIBUTE, 7L,
        VoiceInterviewHandshakeInterceptor.SESSION_ID_ATTRIBUTE, 42L));

    fieldMap("sessions").put(42L, socket);
    when(interviewService.findSessionAccess(any())).thenReturn(Map.of(42L, new SessionAccess(42L, 7L, null)));
    String payload = """
        {"type":"control","action":"end_interview","data":{"userId":99,"sessionId":99}}
        """;
    var json = new ObjectMapper().readTree(payload);
    when(objectMapper.readTree(payload)).thenReturn(json);
    when(objectMapper.treeToValue(json, WebSocketControlMessage.class)).thenReturn(
        WebSocketControlMessage.builder().action("end_interview").data(Map.of("userId", 99, "sessionId", 99)).build());

    handler.handleTextMessage(socket, new TextMessage(payload));

    verify(interviewService).endSession(7L, 42L);
  }

  @Test
  @DisplayName("禁用账号或改密后，既有语音连接在控制消息执行前关闭")
  void rejectsRevokedLogin() throws Exception {
    auth.setEnabled(true);
    handler = newHandler(new VoiceInterviewProperties(), new ObjectMapper());
    var principal = mock(AccountPrincipal.class);
    when(principal.getUserId()).thenReturn(7L);
    var http = new MockHttpSession();
    var token = UsernamePasswordAuthenticationToken.authenticated(principal, null, List.of());
    http.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
        new SecurityContextImpl(token));
    var socket = mock(WebSocketSession.class);
    when(socket.getAttributes()).thenReturn(Map.of(
        VoiceInterviewHandshakeInterceptor.HTTP_SESSION_ATTRIBUTE, http,
        VoiceInterviewHandshakeInterceptor.USER_ID_ATTRIBUTE, 7L,
        VoiceInterviewHandshakeInterceptor.SESSION_ID_ATTRIBUTE, 42L));
    fieldMap("sessions").put(42L, socket);
    when(interviewService.findSessionAccess(any()))
        .thenReturn(Map.of(42L, new SessionAccess(42L, 7L, 0L)))
        .thenReturn(Map.of(42L, new SessionAccess(42L, 7L, 1L)));
    handler.checkActiveSessions();
    verify(socket, never()).close(any());
    handler.handleTextMessage(socket, new TextMessage("""
        {"type":"control","action":"end_interview"}
        """));
    verify(socket).close(CloseStatus.POLICY_VIOLATION);
    verify(interviewService).pauseAfterLoginExpired(7L, 42L);
    verify(interviewService, never()).endSession(anyLong(), anyLong());
  }

  @Test
  @DisplayName("HTTP 会话退出后，后台检查关闭空闲语音连接")
  void closesLoggedOutSocket() throws Exception {
    auth.setEnabled(true);
    handler = newHandler(new VoiceInterviewProperties());
    var http = new MockHttpSession();
    var socket = mock(WebSocketSession.class);
    when(socket.getAttributes()).thenReturn(Map.of(
        VoiceInterviewHandshakeInterceptor.HTTP_SESSION_ATTRIBUTE, http,
        VoiceInterviewHandshakeInterceptor.USER_ID_ATTRIBUTE, 7L,
        VoiceInterviewHandshakeInterceptor.SESSION_ID_ATTRIBUTE, 42L));
    fieldMap("sessions").put(42L, socket);
    when(interviewService.findSessionAccess(any())).thenReturn(Map.of(42L, new SessionAccess(42L, 7L, 0L)));
    fieldMap("lastActivityTime").put(42L, System.currentTimeMillis());
    http.invalidate();
    handler.checkActiveSessions();
    verify(socket).close(CloseStatus.POLICY_VIOLATION);
    // 客户端回报普通关闭码时，不应再结束已经暂停的面试。
    handler.afterConnectionClosed(socket, CloseStatus.NORMAL);
    verify(interviewService).pauseAfterLoginExpired(7L, 42L);
    verify(sttService).stopTranscription(42L);
    assertThat(fieldMap("sessions")).doesNotContainKey(42L);
    assertThat(fieldMap("lastActivityTime")).doesNotContainKey(42L);
    assertThat(fieldMap("pendingEnds")).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"logout", "revoked", "valid"})
  @DisplayName("普通断开早于登录轮询，宽限期结束时只有原登录仍有效才自动交卷")
  void rechecksLoginAfterDisconnect(String login) throws Exception {
    auth.setEnabled(true);
    handler = newHandler(new VoiceInterviewProperties());
    var http = new MockHttpSession();
    var principal = mock(AccountPrincipal.class);
    lenient().when(principal.getUserId()).thenReturn(7L);
    http.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
        new SecurityContextImpl(UsernamePasswordAuthenticationToken.authenticated(principal, null, List.of())));
    var socket = mock(WebSocketSession.class);
    when(socket.getAttributes()).thenReturn(Map.of(
        VoiceInterviewHandshakeInterceptor.HTTP_SESSION_ATTRIBUTE, http,
        VoiceInterviewHandshakeInterceptor.USER_ID_ATTRIBUTE, 7L,
        VoiceInterviewHandshakeInterceptor.SESSION_ID_ATTRIBUTE, 42L));
    fieldMap("sessions").put(42L, socket);
    handler.afterConnectionClosed(socket, CloseStatus.NORMAL);
    var pending = (Runnable) fieldMap("pendingEnds").get(42L);
    if ("logout".equals(login)) http.invalidate();
    long version = "revoked".equals(login) ? 1L : 0L;
    when(interviewService.findSessionAccess(any()))
        .thenReturn(Map.of(42L, new SessionAccess(42L, 7L, version)));

    pending.run();
    if ("valid".equals(login)) {
      verify(interviewService).endSessionIfInProgress(eq(7L), eq(42L), any());
      verify(interviewService, never()).pauseAfterDisconnect(anyLong(), anyLong(), any());
    } else {
      verify(interviewService).pauseAfterDisconnect(eq(7L), eq(42L), any());
      verify(interviewService, never()).endSessionIfInProgress(anyLong(), anyLong(), any());
    }
    assertThat(fieldMap("pendingEnds")).isEmpty();
  }

  @Test
  @DisplayName("旧连接正在停止识别时重连，过时的断线任务不能结束新连接")
  void reconnectsDuringCloseCleanup() throws Exception {
    handler = newHandler(new VoiceInterviewProperties(), new ObjectMapper());
    var old = socketForInterview();
    var current = socketForInterview();
    prepareSttState(42L, old, false);
    when(interviewService.findSessionAccess(any()))
        .thenReturn(Map.of(42L, new SessionAccess(42L, 7L, null)));

    var stopping = new CountDownLatch(1);
    var release = new CountDownLatch(1);
    var registering = new CountDownLatch(1);
    doAnswer(call -> {
      stopping.countDown();
      assertThat(release.await(5, TimeUnit.SECONDS)).isTrue();
      return null;
    }).when(sttService).stopTranscription(42L);
    var close = new FutureTask<Void>(() -> {
      handler.afterConnectionClosed(old, CloseStatus.NORMAL);
      return null;
    });
    var reconnect = new FutureTask<Void>(() -> {
      registering.countDown();
      handler.afterConnectionEstablished(current);
      return null;
    });
    Thread.startVirtualThread(close);
    Runnable oldEnd;
    try {
      assertThat(stopping.await(5, TimeUnit.SECONDS)).isTrue();
      oldEnd = (Runnable) fieldMap("pendingEnds").get(42L);
      Thread.startVirtualThread(reconnect);
      assertThat(registering.await(5, TimeUnit.SECONDS)).isTrue();
    } finally {
      release.countDown();
    }
    close.get(5, TimeUnit.SECONDS);
    reconnect.get(5, TimeUnit.SECONDS);

    verify(sttService).startTranscription(eq(42L), any(), any(), any(), any());
    assertThat(fieldMap("sessionStates")).containsKey(42L);
    assertThat(fieldMap("pendingEnds")).isEmpty();
    // 不等待真实计时器，模拟旧任务在下一轮断线时才执行。
    handler.afterConnectionClosed(current, CloseStatus.SERVER_ERROR);
    oldEnd.run();
    verify(interviewService, never()).endSessionIfInProgress(anyLong(), anyLong(), any());
    var latestEnd = (Runnable) fieldMap("pendingEnds").get(42L);
    latestEnd.run();
    latestEnd.run();
    verify(interviewService).endSessionIfInProgress(eq(7L), eq(42L), any());
    assertThat(fieldMap("pendingEnds")).isEmpty();
  }

  private WebSocketSession socketForInterview() {
    var socket = mock(WebSocketSession.class);
    when(socket.getAttributes()).thenReturn(Map.of(
        VoiceInterviewHandshakeInterceptor.USER_ID_ATTRIBUTE, 7L,
        VoiceInterviewHandshakeInterceptor.SESSION_ID_ATTRIBUTE, 42L));
    return socket;
  }

  @Test
  @DisplayName("重新连接先清理旧识别服务，再启动本次识别")
  void replacesActiveTranscription() throws Exception {
    handler = newHandler(new VoiceInterviewProperties(), new ObjectMapper());
    var old = mock(WebSocketSession.class);
    prepareSttState(42L, old, false);
    var current = mock(WebSocketSession.class);
    when(current.getAttributes()).thenReturn(Map.of(
        VoiceInterviewHandshakeInterceptor.USER_ID_ATTRIBUTE, 7L,
        VoiceInterviewHandshakeInterceptor.SESSION_ID_ATTRIBUTE, 42L));
    when(interviewService.findSessionAccess(any())).thenReturn(Map.of(42L, new SessionAccess(42L, 7L, null)));
    handler.afterConnectionEstablished(current);

    var calls = inOrder(old, sttService);
    calls.verify(old).close(CloseStatus.NORMAL);
    calls.verify(sttService).stopTranscription(42L);
    calls.verify(sttService).startTranscription(eq(42L), any(), any(), any(), any());
  }

  @Test
  @DisplayName("旧连接的关闭回调不会删除新连接或结束面试")
  void ignoresSupersededSocket() throws Exception {
    handler = newHandler(new VoiceInterviewProperties());
    var old = mock(WebSocketSession.class);
    when(old.getAttributes()).thenReturn(Map.of(VoiceInterviewHandshakeInterceptor.SESSION_ID_ATTRIBUTE, 42L));
    var current = mock(WebSocketSession.class);
    prepareSttState(42L, current, false);
    handler.afterConnectionClosed(old, CloseStatus.NORMAL);
    assertThat(fieldMap("sessions").get(42L)).isSameAs(current);
    assertThat(fieldMap("sessionStates")).containsKey(42L);
    verify(sttService, never()).stopTranscription(42L);
    verify(interviewService, never()).endSessionIfInProgress(anyLong(), anyLong(), any());
  }

  @Test
  @DisplayName("默认关闭开场音频预热，应用启动时不调用云端 TTS")
  void shouldNotWarmupOpeningAudioByDefault() throws InterruptedException {
    VoiceInterviewProperties properties = new VoiceInterviewProperties();
    CountDownLatch ttsCalled = new CountDownLatch(1);
    lenient().when(ttsService.synthesize(anyString())).thenAnswer(invocation -> {
      ttsCalled.countDown();
      return new byte[0];
    });
    handler = newHandler(properties);

    assertThat(properties.isOpeningAudioWarmupEnabled()).isFalse();

    handler.warmupOpeningAudioCache();

    assertThat(ttsCalled.await(300, TimeUnit.MILLISECONDS)).isFalse();
  }

  @Test
  @DisplayName("显式开启开场音频预热后才调用云端 TTS")
  void shouldWarmupOpeningAudioWhenExplicitlyEnabled() throws InterruptedException {
    VoiceInterviewProperties properties = new VoiceInterviewProperties();
    properties.setOpeningAudioWarmupEnabled(true);
    properties.getOpening().setSkillQuestions(Map.of("java-backend", "你好，开始面试。"));
    properties.getOpening().setAlgorithmQuestion("");
    properties.getOpening().setBackendQuestion("");
    CountDownLatch ttsCalled = new CountDownLatch(1);
    when(ttsService.synthesize("你好，开始面试。")).thenAnswer(invocation -> {
      ttsCalled.countDown();
      return new byte[0];
    });
    handler = newHandler(properties);

    handler.warmupOpeningAudioCache();

    assertThat(ttsCalled.await(1, TimeUnit.SECONDS)).isTrue();
  }

  @Test
  @DisplayName("上一轮提交后到达的临时字幕不会推送到当前轮")
  void shouldIgnoreLatePartialAfterPreviousTurnWasSubmitted() throws Exception {
    WebSocketSession session = mock(WebSocketSession.class);
    handler = newHandler(new VoiceInterviewProperties(), new ObjectMapper());
    prepareSttState(49L, session, true);

    invokeHandleSttResult(49L, "这是上一轮回答", false);

    verify(session, never()).sendMessage(any(TextMessage.class));
  }

  @Test
  @DisplayName("上一轮处理完成后当前轮临时字幕可以正常推送")
  void shouldSendPartialForCurrentTurnWhenNotProcessing() throws Exception {
    WebSocketSession session = mock(WebSocketSession.class);
    when(session.isOpen()).thenReturn(true);
    handler = newHandler(new VoiceInterviewProperties(), new ObjectMapper());
    prepareSttState(49L, session, false);

    invokeHandleSttResult(49L, "这是当前轮回答", false);

    ArgumentCaptor<TextMessage> messageCaptor = ArgumentCaptor.forClass(TextMessage.class);
    verify(session).sendMessage(messageCaptor.capture());
    assertThat(messageCaptor.getValue().getPayload())
        .contains("\"type\":\"subtitle\"")
        .contains("这是当前轮回答");
  }

  @Test
  @DisplayName("缺少百炼密钥时只提示一次，定时检查和音频帧均不触发重连")
  void missingKeyStopsRetries() throws Exception {
    var session = mock(WebSocketSession.class);
    when(session.isOpen()).thenReturn(true);
    handler = newHandler(new VoiceInterviewProperties(), new ObjectMapper());
    prepareSttState(49L, session, false);
    doAnswer(call -> {
      Consumer<Throwable> error = call.getArgument(4);
      error.accept(new QwenAsrService.MissingApiKeyException());
      return null;
    }).when(sttService).startTranscription(anyLong(), any(), any(), any(), any());

    ReflectionTestUtils.invokeMethod(handler, "startDashScopeStt", 49L, session);
    var scheduler = (ScheduledThreadPoolExecutor) ReflectionTestUtils.getField(handler, "utteranceMergeScheduler");
    assertThat(scheduler.getQueue()).isEmpty();
    ReflectionTestUtils.invokeMethod(handler, "checkAsrReadyOrRetry", 49L, session, 0);
    ReflectionTestUtils.invokeMethod(handler, "handleUserAudio", 49L, "AA==");

    var messages = ArgumentCaptor.forClass(TextMessage.class);
    verify(session).sendMessage(messages.capture());
    assertThat(messages.getValue().getPayload()).contains("请先配置百炼 ASR API Key");
    verify(sttService, never()).restartTranscription(anyLong(), any(), any(), any(), any());
    verify(sttService, never()).sendAudio(anyLong(), any());
  }

  @Test
  @DisplayName("旧连接的识别重试不能重启替代连接的识别服务")
  void ignoresAsrRetryAfterConnectionReplacement() throws Exception {
    handler = newHandler(new VoiceInterviewProperties(), new ObjectMapper());
    var old = mock(WebSocketSession.class);
    var current = mock(WebSocketSession.class);
    when(old.isOpen()).thenReturn(true);
    lenient().when(current.isOpen()).thenReturn(true);
    prepareSttState(49L, old, false);
    when(sttService.isReady(49L)).thenAnswer(call -> {
      prepareSttState(49L, current, false);
      return false;
    });

    ReflectionTestUtils.invokeMethod(handler, "checkAsrReadyOrRetry", 49L, old, 0);

    verify(sttService, never()).restartTranscription(anyLong(), any(), any(), any(), any());
    assertThat(fieldMap("sessions").get(49L)).isSameAs(current);
  }

  @Test
  @DisplayName("语音连接暂未就绪时保留定时重连")
  void transientFailureStillRetries() throws Exception {
    var session = mock(WebSocketSession.class);
    when(session.isOpen()).thenReturn(true);
    handler = newHandler(new VoiceInterviewProperties(), new ObjectMapper());
    prepareSttState(49L, session, false);
    ReflectionTestUtils.invokeMethod(handler, "checkAsrReadyOrRetry", 49L, session, 0);
    verify(sttService).restartTranscription(anyLong(), any(), any(), any(), any());
    var messages = ArgumentCaptor.forClass(TextMessage.class);
    verify(session).sendMessage(messages.capture());
    assertThat(messages.getValue().getPayload()).contains("asr_reconnecting");
  }

  private VoiceInterviewWebSocketHandler newHandler(VoiceInterviewProperties properties) {
    return newHandler(properties, objectMapper);
  }

  private VoiceInterviewWebSocketHandler newHandler(
      VoiceInterviewProperties properties,
      ObjectMapper handlerObjectMapper) {
    return new VoiceInterviewWebSocketHandler(
        handlerObjectMapper,
        sttService,
        ttsService,
        llmService,
        interviewService,
        voiceContextCompressor,
        voiceHistoryLoader,
        auth,
        properties,
        meterRegistryProvider
    );
  }

  private void prepareSttState(
      Long sessionId,
      WebSocketSession session,
      boolean processing) throws Exception {
    fieldMap("sessions").put(sessionId, session);

    Class<?> stateType = Class.forName(
        VoiceInterviewWebSocketHandler.class.getName() + "$SessionState");
    Constructor<?> constructor = stateType.getDeclaredConstructor();
    constructor.setAccessible(true);
    Object state = constructor.newInstance();
    Method isProcessing = stateType.getDeclaredMethod("isProcessing");
    isProcessing.setAccessible(true);
    ((AtomicBoolean) isProcessing.invoke(state)).set(processing);
    fieldMap("sessionStates").put(sessionId, state);
  }

  private void invokeHandleSttResult(
      Long sessionId,
      String text,
      boolean finalSegment) throws Exception {
    Method method = VoiceInterviewWebSocketHandler.class.getDeclaredMethod(
        "handleSttResult", Long.class, String.class, boolean.class);
    method.setAccessible(true);
    method.invoke(handler, sessionId, text, finalSegment);
  }

  @SuppressWarnings("unchecked")
  private Map<Long, Object> fieldMap(String fieldName) throws Exception {
    Field field = VoiceInterviewWebSocketHandler.class.getDeclaredField(fieldName);
    field.setAccessible(true);
    return (Map<Long, Object>) field.get(handler);
  }
  @Nested
  @DisplayName("STT 日志隐私")
  class SttLogPrivacy {

    private final Logger handlerLogger =
        (Logger) LoggerFactory.getLogger(VoiceInterviewWebSocketHandler.class);
    private final ListAppender<ILoggingEvent> logAppender = new ListAppender<>();
    private ch.qos.logback.classic.Level originalLevel;

    @BeforeEach
    void setUpAppender() {
      originalLevel = handlerLogger.getLevel();
      handlerLogger.setLevel(ch.qos.logback.classic.Level.DEBUG);
      logAppender.start();
      handlerLogger.addAppender(logAppender);
    }

    @AfterEach
    void tearDownAppender() {
      handlerLogger.setLevel(originalLevel);
      handlerLogger.detachAppender(logAppender);
    }

    @Test
    @DisplayName("迟到与最终转写片段日志不包含转写原文，只记录长度")
    void shouldNotLogSttText() throws Exception {
      String lateMarker = "迟到转写敏感标记MARKER-STT-LATE-2e9b";
      String finalMarker = "最终转写敏感标记MARKER-STT-FINAL-c47a";
      WebSocketSession session = mock(WebSocketSession.class);
      when(session.isOpen()).thenReturn(true);
      handler = newHandler(new VoiceInterviewProperties(), new ObjectMapper());
      prepareSttState(51L, session, true);

      invokeHandleSttResult(51L, lateMarker, false);

      prepareSttState(52L, session, false);
      invokeHandleSttResult(52L, finalMarker, true);

      StringBuilder logs = new StringBuilder();
      for (ILoggingEvent event : logAppender.list) {
        logs.append(event.getFormattedMessage()).append('\n');
      }
      assertThat(logs.toString()).doesNotContain(lateMarker);
      assertThat(logs.toString()).doesNotContain(finalMarker);
      assertThat(logs.toString()).contains("textLength=" + lateMarker.length());
      assertThat(logs.toString()).contains("textLength=" + finalMarker.length());
    }
  }
}
