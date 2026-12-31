package interview.guide.modules.auth;

import interview.guide.common.config.AuthProperties;
import interview.guide.common.exception.BusinessException;
import interview.guide.common.exception.ErrorCode;
import interview.guide.common.transaction.TransactionalExecutor;
import interview.guide.modules.auth.model.AccountPrincipal;
import interview.guide.modules.auth.model.AccountRole;
import interview.guide.modules.auth.model.ChangePasswordRequest;
import interview.guide.modules.auth.model.CreateAccountRequest;
import interview.guide.modules.auth.model.ResetPasswordRequest;
import interview.guide.modules.auth.model.UpdateUserStatusRequest;
import interview.guide.modules.auth.model.UserAccountEntity;
import interview.guide.modules.auth.repository.UserAccountRepository;
import interview.guide.modules.auth.service.AccountService;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {
  @Mock
  private UserAccountRepository accounts;

  @Mock
  private PasswordEncoder passwordEncoder;

  @Spy
  private TransactionalExecutor transactions;

  @InjectMocks
  private AccountService accountService;

  @Nested
  @DisplayName("管理员初始化配置")
  class ConfigureAdminTests {
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "        "})
    @DisplayName("多账号模式缺少管理员密码或密码全为空白时在读写数据库前拒绝启动")
    void rejectsMissingPasswordBeforeTouchingAccounts(String password) {
      var properties = new AuthProperties();
      properties.setEnabled(true);
      properties.setPassword(password);

      assertThatThrownBy(() -> accountService.configureAdmin(properties))
          .isInstanceOf(IllegalStateException.class)
          .hasMessageContaining("APP_AUTH_PASSWORD");
      verifyNoInteractions(accounts, passwordEncoder);
    }

    @Test
    @DisplayName("单人模式下未配置密码也允许启动并保持启用状态")
    void allowsEmptyPasswordInSingleUserMode() {
      var admin = adminEntity();
      when(accounts.findById(1L)).thenReturn(Optional.of(admin));

      var properties = new AuthProperties();
      properties.setEnabled(false);

      accountService.configureAdmin(properties);

      assertThat(admin.isEnabled()).isTrue();
      assertThat(admin.getPasswordHash()).isNull();
    }

    @Test
    @DisplayName("切回单人模式时沿用原管理员身份，清除主体凭据并保留数据库密码")
    void preservesExistingAdminWithoutRetainingCredentials() {
      var admin = adminEntity();
      admin.setUsername("owner");
      admin.setPasswordHash("existing-hash");
      admin.setSessionVersion(7L);
      when(accounts.findById(1L)).thenReturn(Optional.of(admin));

      var principal = accountService.configureAdmin(new AuthProperties());

      assertThat(principal.getUserId()).isEqualTo(1L);
      assertThat(principal.getUsername()).isEqualTo("owner");
      assertThat(principal.isAdmin()).isTrue();
      assertThat(principal.getSessionVersion()).isEqualTo(7L);
      assertThat(principal.getPassword()).isNull();
      assertThat(admin.getPasswordHash()).isEqualTo("existing-hash");
      verifyNoInteractions(passwordEncoder);
    }

    @Test
    @DisplayName("多账号模式下管理员密码少于 8 位时启动配置失败")
    void rejectsAdminPasswordShorterThanEightChars() {
      var admin = adminEntity();
      when(accounts.findById(1L)).thenReturn(Optional.of(admin));

      var properties = new AuthProperties();
      properties.setEnabled(true);
      properties.setUsername("admin");
      properties.setPassword("1234567");

      assertThatThrownBy(() -> accountService.configureAdmin(properties))
          .isInstanceOf(IllegalStateException.class)
          .hasMessage("请配置有效的管理员账号（1–64 字符）和密码（8–256 字符）");
    }

    @Test
    @DisplayName("多账号模式下管理员密码为 8 位时允许完成配置")
    void acceptsEightCharAdminPassword() {
      var admin = adminEntity();
      when(accounts.findById(1L)).thenReturn(Optional.of(admin));
      when(accounts.findByUsername("admin")).thenReturn(Optional.of(admin));
      when(passwordEncoder.encode("Admin123")).thenReturn("encoded-hash");

      var properties = new AuthProperties();
      properties.setEnabled(true);
      properties.setUsername("admin");
      properties.setPassword("Admin123");

      accountService.configureAdmin(properties);

      assertThat(admin.getUsername()).isEqualTo("admin");
      assertThat(admin.getPasswordHash()).isEqualTo("encoded-hash");
    }
  }

  @Nested
  @DisplayName("用户创建与密码管理")
  class UserManagementTests {
    @Test
    @DisplayName("创建普通账号会规范化用户名并加密密码")
    void createsNormalizedOrdinaryUser() {
      when(accounts.findByUsername("alice")).thenReturn(Optional.empty());
      when(passwordEncoder.encode("Secret123")).thenReturn("hashed-secret");
      when(accounts.saveAndFlush(any(UserAccountEntity.class))).thenAnswer(call -> {
        UserAccountEntity entity = call.getArgument(0);
        entity.setId(2L);
        return entity;
      });

      var response = accountService.createUser(new CreateAccountRequest("  Alice ", "Secret123"));

      assertThat(response.id()).isEqualTo(2L);
      assertThat(response.username()).isEqualTo("alice");
      assertThat(response.role()).isEqualTo(AccountRole.USER);
      assertThat(response.enabled()).isTrue();
    }

    @Test
    @DisplayName("普通用户修改自身密码校验旧密码并拒绝管理员")
    void changesOwnPasswordForUserOnly() {
      var user = userEntity(2L, "alice", "old-hash", true);
      var principal = new AccountPrincipal(user);
      when(accounts.findById(2L)).thenReturn(Optional.of(user));
      when(accounts.updatePasswordAndRevokeSessions(2L, 0L, "new-hash")).thenReturn(1);
      when(passwordEncoder.matches("OldPass12", "old-hash")).thenReturn(true);
      when(passwordEncoder.matches("WrongPass", "old-hash")).thenReturn(false);
      when(passwordEncoder.encode("NewPass12")).thenReturn("new-hash");

      assertThatThrownBy(() -> accountService.changeOwnPassword(
              principal, new ChangePasswordRequest("WrongPass", "NewPass12")))
          .isInstanceOf(BusinessException.class)
          .extracting("code").isEqualTo(ErrorCode.BAD_REQUEST.getCode());

      verifyNoInteractions(transactions);
      accountService.changeOwnPassword(principal, new ChangePasswordRequest("OldPass12", "NewPass12"));

      var admin = adminEntity();
      when(accounts.findById(1L)).thenReturn(Optional.of(admin));
      assertThatThrownBy(() -> accountService.changeOwnPassword(
              new AccountPrincipal(admin), new ChangePasswordRequest("anything", "NewPass12")))
          .isInstanceOf(BusinessException.class)
          .hasMessage("管理员密码由环境变量配置管理，请在部署配置中修改");
    }

    @Test
    @DisplayName("密码计算期间账号版本变化时拒绝覆盖已提交的密码")
    void rejectsConcurrentChange() {
      var user = userEntity(2L, "alice", "old-hash", true);
      when(accounts.findById(2L)).thenReturn(Optional.of(user));
      when(passwordEncoder.matches("OldPass12", "old-hash")).thenReturn(true);
      when(passwordEncoder.encode("NewPass12")).thenReturn("new-hash");
      when(accounts.updatePasswordAndRevokeSessions(2L, 0L, "new-hash")).thenReturn(0);
      assertThatThrownBy(() -> accountService.changeOwnPassword(
              new AccountPrincipal(user), new ChangePasswordRequest("OldPass12", "NewPass12")))
          .isInstanceOf(BusinessException.class)
          .hasMessage("账号状态或密码已变更，请重试");
    }

    @Test
    @DisplayName("过滤器放行后账号被禁用再启用，旧会话不能修改密码")
    void rejectsStalePrincipalBeforeHashing() {
      var user = userEntity(2L, "alice", "old-hash", true);
      var principal = new AccountPrincipal(user);
      user.revokeSessions();
      when(accounts.findById(2L)).thenReturn(Optional.of(user));
      assertThatThrownBy(() -> accountService.changeOwnPassword(
              principal, new ChangePasswordRequest("OldPass12", "NewPass12")))
          .isInstanceOf(BusinessException.class)
          .extracting("code").isEqualTo(ErrorCode.UNAUTHORIZED.getCode());
      verifyNoInteractions(passwordEncoder, transactions);
    }

    @Test
    @DisplayName("管理员可启用禁用普通用户或重置密码，禁止操作管理员账号")
    void managesUserStatusAndPasswordExceptAdmin() {
      var user = userEntity(2L, "alice", "old-hash", true);
      when(accounts.findForUpdateById(2L)).thenReturn(Optional.of(user));
      when(accounts.findById(2L)).thenReturn(Optional.of(user));
      when(accounts.updatePasswordAndRevokeSessions(2L, 1L, "reset-hash")).thenReturn(1);
      when(accounts.saveAndFlush(user)).thenReturn(user);
      when(passwordEncoder.encode("Reset1234")).thenReturn("reset-hash");

      var disabled = accountService.updateUserStatus(2L, new UpdateUserStatusRequest(false));
      assertThat(disabled.enabled()).isFalse();

      accountService.resetUserPassword(2L, new ResetPasswordRequest("Reset1234"));

      var admin = adminEntity();
      when(accounts.findForUpdateById(1L)).thenReturn(Optional.of(admin));
      when(accounts.findById(1L)).thenReturn(Optional.of(admin));
      assertThatThrownBy(() -> accountService.updateUserStatus(1L, new UpdateUserStatusRequest(false)))
          .isInstanceOf(BusinessException.class)
          .extracting("code").isEqualTo(ErrorCode.FORBIDDEN.getCode());
      assertThatThrownBy(() -> accountService.resetUserPassword(1L, new ResetPasswordRequest("Reset1234")))
          .isInstanceOf(BusinessException.class)
          .extracting("code").isEqualTo(ErrorCode.FORBIDDEN.getCode());
    }
  }

  private static UserAccountEntity adminEntity() {
    var admin = new UserAccountEntity();
    admin.setId(1L);
    admin.setUsername("admin");
    admin.setRole(AccountRole.ADMIN);
    admin.setEnabled(true);
    return admin;
  }

  private static UserAccountEntity userEntity(
      Long id, String username, String passwordHash, boolean enabled) {
    var user = new UserAccountEntity();
    user.setId(id);
    user.setUsername(username);
    user.setPasswordHash(passwordHash);
    user.setRole(AccountRole.USER);
    user.setEnabled(enabled);
    return user;
  }
}
