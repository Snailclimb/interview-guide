package interview.guide.modules.voiceinterview.config;

import interview.guide.modules.auth.model.AccountPrincipal;
import interview.guide.modules.voiceinterview.service.VoiceInterviewService;
import java.util.HashMap;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.socket.WebSocketHandler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VoiceInterviewHandshakeInterceptorTest {
  @Test
  @DisplayName("语音握手拒绝匿名和非本人会话，只为本人写入可信账号和会话编号")
  void verifiesSessionOwner() {
    var service = mock(VoiceInterviewService.class);
    var interceptor = new VoiceInterviewHandshakeInterceptor(service);
    var servlet = new MockHttpServletRequest("GET", "/ws/voice-interview/9");
    var request = new ServletServerHttpRequest(servlet);
    var response = mock(ServerHttpResponse.class);
    var handler = mock(WebSocketHandler.class);
    var attributes = new HashMap<String, Object>();
    assertThat(interceptor.beforeHandshake(request, response, handler, attributes)).isFalse();
    verify(response).setStatusCode(HttpStatus.UNAUTHORIZED);

    var account = mock(AccountPrincipal.class);
    when(account.getUserId()).thenReturn(2L);
    var httpSession = servlet.getSession();
    servlet.setUserPrincipal(
        UsernamePasswordAuthenticationToken.authenticated(account, null, List.of()));
    assertThat(interceptor.beforeHandshake(request, response, handler, attributes)).isFalse();
    verify(response).setStatusCode(HttpStatus.NOT_FOUND);
    assertThat(attributes).isEmpty();

    when(service.ownsSession(2L, 9L)).thenReturn(true);
    assertThat(interceptor.beforeHandshake(request, response, handler, attributes)).isTrue();
    assertThat(attributes)
        .containsEntry(VoiceInterviewHandshakeInterceptor.HTTP_SESSION_ATTRIBUTE, httpSession)
        .containsEntry(VoiceInterviewHandshakeInterceptor.USER_ID_ATTRIBUTE, 2L)
        .containsEntry(VoiceInterviewHandshakeInterceptor.SESSION_ID_ATTRIBUTE, 9L);
  }
}
