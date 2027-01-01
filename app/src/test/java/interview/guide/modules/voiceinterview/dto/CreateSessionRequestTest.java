package interview.guide.modules.voiceinterview.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.json.JsonMapper;

@DisplayName("语音面试创建请求的 JSON 绑定")
class CreateSessionRequestTest {
  private final JsonMapper mapper = JsonMapper.builder().build();

  @ParameterizedTest
  @ValueSource(strings = {
      "{}",
      """
      {"skillId":"java-backend","introEnabled":null,"techEnabled":null,
       "projectEnabled":null,"hrEnabled":null,"plannedDuration":null}
      """
  })
  @DisplayName("缺省或显式为空的阶段和时长均使用创建默认值")
  void defaultsMissingAndNullOptions(String body) {
    var request = mapper.readValue(body, CreateSessionRequest.class);

    assertThat(request.getIntroEnabled()).isFalse();
    assertThat(request.getTechEnabled()).isTrue();
    assertThat(request.getProjectEnabled()).isTrue();
    assertThat(request.getHrEnabled()).isTrue();
    assertThat(request.getPlannedDuration()).isEqualTo(30);
  }

  @Test
  @DisplayName("部分配置时保留显式开关和时长，仅补齐缺省字段")
  void preservesExplicitOptions() {
    var request = mapper.readValue("""
        {"introEnabled":true,"techEnabled":false,"hrEnabled":false,"plannedDuration":15}
        """, CreateSessionRequest.class);

    assertThat(request.getIntroEnabled()).isTrue();
    assertThat(request.getTechEnabled()).isFalse();
    assertThat(request.getProjectEnabled()).isTrue();
    assertThat(request.getHrEnabled()).isFalse();
    assertThat(request.getPlannedDuration()).isEqualTo(15);
  }
}
