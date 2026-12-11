package interview.guide.modules.auth.service;

import interview.guide.common.config.AuthProperties;
import interview.guide.common.exception.BusinessException;
import interview.guide.common.exception.ErrorCode;
import interview.guide.modules.auth.model.AccountPrincipal;
import interview.guide.modules.auth.model.AccountRole;
import interview.guide.modules.auth.model.ChangePasswordRequest;
import interview.guide.modules.auth.model.CreateAccountRequest;
import interview.guide.modules.auth.model.RegisterRequest;
import interview.guide.modules.auth.model.ResetPasswordRequest;
import interview.guide.modules.auth.model.UpdateUserStatusRequest;
import interview.guide.modules.auth.model.UserAccountEntity;
import interview.guide.modules.auth.model.UserAccountResponse;
import interview.guide.modules.auth.repository.UserAccountRepository;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountService implements UserDetailsService {
  // 与 Flyway 保留的管理员 ID 一致，单人模式与多账号模式共用同一默认归属。
  public static final long ADMIN_ID = 1L;
  private static final int MIN_PASSWORD_LENGTH = 8;
  private static final int MAX_PASSWORD_LENGTH = 256;

  private final UserAccountRepository accounts;
  private final PasswordEncoder passwordEncoder;

  @Transactional
  public void configureAdmin(AuthProperties properties) {
    var admin = accounts.findById(ADMIN_ID).orElseGet(() -> {
      var created = new UserAccountEntity();
      created.setUsername("admin");
      created.setRole(AccountRole.ADMIN);
      created.setEnabled(true);
      return accounts.saveAndFlush(created);
    });
    if (!Long.valueOf(ADMIN_ID).equals(admin.getId()) || admin.getRole() != AccountRole.ADMIN) {
      throw new IllegalStateException("缺少管理员数据，请检查 Flyway 迁移");
    }
    admin.setEnabled(true);
    if (!properties.isEnabled()) {
      return;
    }
    if (!properties.hasCredentials()) {
      admin.setPasswordHash(null);
      return;
    }

    String username = properties.getUsername();
    String password = properties.getPassword();
    if (username == null || username.isBlank() || !username.equals(username.strip())
        || normalize(username).length() > 64 || password.length() < MIN_PASSWORD_LENGTH
        || password.length() > MAX_PASSWORD_LENGTH) {
      throw new IllegalStateException("请配置有效的管理员账号（1–64 字符）和密码（8–256 字符）");
    }
    String normalized = normalize(username);
    if (accounts.findByUsername(normalized).filter(other -> other.getId() != ADMIN_ID).isPresent()) {
      throw new IllegalStateException("管理员账号与已有普通账号重名");
    }
    admin.setUsername(normalized);
    if (admin.getPasswordHash() == null || !passwordEncoder.matches(password, admin.getPasswordHash())) {
      admin.setPasswordHash(passwordEncoder.encode(password));
    }
  }

  @Transactional(readOnly = true)
  public AccountPrincipal getSingleUserPrincipal() {
    var admin = accounts.findById(ADMIN_ID).orElseGet(() -> {
      var fallback = new UserAccountEntity();
      fallback.setId(ADMIN_ID);
      fallback.setUsername("admin");
      fallback.setRole(AccountRole.ADMIN);
      fallback.setEnabled(true);
      return fallback;
    });
    return new AccountPrincipal(admin);
  }

  @Transactional(readOnly = true)
  public boolean isAccountEnabled(Long userId) {
    return userId != null && accounts.existsByIdAndEnabledTrue(userId);
  }

  @Transactional(readOnly = true)
  public List<UserAccountResponse> listUsers() {
    return accounts.findAllByOrderByIdAsc().stream()
        .map(AccountService::toResponse)
        .toList();
  }

  @Transactional
  public UserAccountResponse createUser(CreateAccountRequest request) {
    return toResponse(createUserAccount(request.username(), request.password()));
  }

  @Transactional
  public AccountPrincipal registerUser(RegisterRequest request) {
    return new AccountPrincipal(createUserAccount(request.username(), request.password()));
  }

  @Transactional
  public void changeOwnPassword(Long userId, ChangePasswordRequest request) {
    var account = accounts.findById(userId)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "账号不存在"));
    if (account.getRole() == AccountRole.ADMIN) {
      throw new BusinessException(
          ErrorCode.BAD_REQUEST, "管理员密码由环境变量配置管理，请在部署配置中修改");
    }
    if (account.getPasswordHash() == null
        || !passwordEncoder.matches(request.currentPassword(), account.getPasswordHash())) {
      throw new BusinessException(ErrorCode.BAD_REQUEST, "当前密码不正确");
    }
    validatePassword(request.newPassword(), "请输入新密码");
    account.setPasswordHash(passwordEncoder.encode(request.newPassword()));
  }

  @Transactional
  public UserAccountResponse updateUserStatus(Long targetUserId, UpdateUserStatusRequest request) {
    var account = accounts.findById(targetUserId)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "账号不存在"));
    if (account.getRole() == AccountRole.ADMIN) {
      throw new BusinessException(ErrorCode.FORBIDDEN, "不允许修改管理员账号状态");
    }
    account.setEnabled(Boolean.TRUE.equals(request.enabled()));
    return toResponse(accounts.saveAndFlush(account));
  }

  @Transactional
  public void resetUserPassword(Long targetUserId, ResetPasswordRequest request) {
    var account = accounts.findById(targetUserId)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "账号不存在"));
    if (account.getRole() == AccountRole.ADMIN) {
      throw new BusinessException(
          ErrorCode.FORBIDDEN, "管理员密码由环境变量配置管理，不可在此重置");
    }
    validatePassword(request.newPassword(), "请输入新密码");
    account.setPasswordHash(passwordEncoder.encode(request.newPassword()));
  }

  @Override
  @Transactional(readOnly = true)
  public AccountPrincipal loadUserByUsername(String username) {
    return accounts.findByUsername(normalize(username))
        .filter(account -> account.getPasswordHash() != null)
        .map(AccountPrincipal::new)
        .orElseThrow(() -> new UsernameNotFoundException("账号不存在"));
  }

  private UserAccountEntity createUserAccount(String rawUsername, String rawPassword) {
    String username = rawUsername == null ? "" : normalize(rawUsername);
    if (username.isEmpty()) {
      throw new BusinessException(ErrorCode.BAD_REQUEST, "请输入账号");
    }
    if (username.length() > 64) {
      throw new BusinessException(ErrorCode.BAD_REQUEST, "账号最多 64 个字符");
    }
    validatePassword(rawPassword, "请输入密码");
    if (accounts.findByUsername(username).isPresent()) {
      throw new BusinessException(ErrorCode.BAD_REQUEST, "账号已存在");
    }
    var account = new UserAccountEntity();
    account.setUsername(username);
    account.setPasswordHash(passwordEncoder.encode(rawPassword));
    account.setRole(AccountRole.USER);
    account.setEnabled(true);
    try {
      return accounts.saveAndFlush(account);
    } catch (DataIntegrityViolationException e) {
      throw new BusinessException(ErrorCode.BAD_REQUEST, "账号已存在");
    }
  }

  private static void validatePassword(String rawPassword, String blankMessage) {
    if (rawPassword == null || rawPassword.isBlank()) {
      throw new BusinessException(ErrorCode.BAD_REQUEST, blankMessage);
    }
    if (rawPassword.length() < MIN_PASSWORD_LENGTH || rawPassword.length() > MAX_PASSWORD_LENGTH) {
      throw new BusinessException(ErrorCode.BAD_REQUEST, "密码长度需在 8–256 个字符之间");
    }
  }

  private static UserAccountResponse toResponse(UserAccountEntity account) {
    return new UserAccountResponse(
        account.getId(),
        account.getUsername(),
        account.getRole(),
        account.isEnabled(),
        account.getCreatedAt());
  }

  private static String normalize(String username) {
    return username.strip().toLowerCase(Locale.ROOT);
  }
}
