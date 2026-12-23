package interview.guide.modules.auth.model;

import java.util.List;
import lombok.Getter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

@Getter
public final class AccountPrincipal extends User {
  private final Long userId;
  private final AccountRole role;
  private final long sessionVersion;

  public AccountPrincipal(UserAccountEntity account) {
    super(
        account.getUsername(),
        account.getPasswordHash() == null ? "" : account.getPasswordHash(),
        account.isEnabled(),
        true,
        true,
        true,
        List.of(new SimpleGrantedAuthority("ROLE_" + account.getRole().name())));
    this.userId = account.getId();
    this.role = account.getRole();
    this.sessionVersion = account.getSessionVersion();
  }

  public boolean isAdmin() {
    return role == AccountRole.ADMIN;
  }
}
