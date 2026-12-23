package interview.guide.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties("app.auth")
public class AuthProperties {
  private boolean enabled = false;
  private String username = "admin";
  private String password;
  private boolean registrationEnabled = false;

  public boolean hasCredentials() {
    return password != null && !password.isBlank();
  }
}
