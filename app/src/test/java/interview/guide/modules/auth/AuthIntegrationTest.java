package interview.guide.modules.auth;

import interview.guide.common.config.AppConfigProperties;
import interview.guide.common.config.AuthProperties;
import interview.guide.common.config.CorsConfig;
import interview.guide.common.config.CorsProperties;
import interview.guide.common.config.SecurityConfig;
import interview.guide.common.exception.GlobalExceptionHandler;
import interview.guide.common.result.Result;
import interview.guide.common.transaction.TransactionalExecutor;
import interview.guide.infrastructure.export.PdfExportService;
import interview.guide.infrastructure.file.FileHashService;
import interview.guide.infrastructure.file.FileStorageService;
import interview.guide.infrastructure.file.FileValidationService;
import interview.guide.infrastructure.mapper.InterviewMapperImpl;
import interview.guide.infrastructure.mapper.ResumeMapperImpl;
import interview.guide.modules.auth.model.AccountPrincipal;
import interview.guide.modules.auth.model.ChangePasswordRequest;
import interview.guide.modules.auth.model.CreateAccountRequest;
import interview.guide.modules.auth.model.LoginRequest;
import interview.guide.modules.auth.model.RegisterRequest;
import interview.guide.modules.auth.model.ResetPasswordRequest;
import interview.guide.modules.auth.model.UpdateUserStatusRequest;
import interview.guide.modules.auth.model.UserAccountEntity;
import interview.guide.modules.auth.repository.UserAccountRepository;
import interview.guide.modules.auth.service.AccountService;
import interview.guide.modules.auth.service.AuthService;
import interview.guide.modules.interview.InterviewController;
import interview.guide.modules.interviewschedule.InterviewScheduleController;
import interview.guide.modules.interviewschedule.model.InterviewScheduleEntity;
import interview.guide.modules.interviewschedule.repository.InterviewScheduleRepository;
import interview.guide.modules.interviewschedule.service.InterviewParseService;
import interview.guide.modules.interviewschedule.service.InterviewScheduleService;
import interview.guide.modules.interview.model.InterviewSessionEntity;
import interview.guide.modules.interview.service.InterviewHistoryService;
import interview.guide.modules.interview.service.InterviewPersistenceService;
import interview.guide.modules.interview.service.InterviewSessionService;
import interview.guide.modules.resume.ResumeController;
import interview.guide.modules.resume.listener.AnalyzeStreamProducer;
import interview.guide.modules.resume.model.ResumeEntity;
import interview.guide.modules.resume.repository.ResumeRepository;
import interview.guide.modules.resume.service.ResumeDeleteService;
import interview.guide.modules.resume.service.ResumeHistoryService;
import interview.guide.modules.resume.service.ResumeParseService;
import interview.guide.modules.resume.service.ResumePersistenceService;
import interview.guide.modules.resume.service.ResumeUploadService;
import interview.guide.modules.voiceinterview.config.VoiceInterviewProperties;
import interview.guide.modules.voiceinterview.controller.VoiceInterviewController;
import interview.guide.modules.voiceinterview.listener.VoiceEvaluateStreamProducer;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewEvaluationRepository;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewMessageRepository;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewSessionRepository;
import interview.guide.modules.voiceinterview.service.VoiceInterviewEvaluationService;
import interview.guide.modules.voiceinterview.service.VoiceInterviewService;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.sql.DataSource;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitWebConfig(AuthIntegrationTest.WebConfig.class)
class AuthIntegrationTest {
  private static final String TEST_PASSWORD = UUID.randomUUID().toString();
  private static final String CONFIG_PATH = "/api/auth/config";
  private static final String LOGIN_PATH = "/api/auth/login";
  private static final String REGISTER_PATH = "/api/auth/register";
  private static final String SESSION_PATH = "/api/auth/session";
  private static final String PASSWORD_PATH = "/api/auth/password";
  private static final String USERS_PATH = "/api/auth/users";
  private static final String RESUME_PATH = "/api/resumes";
  private static final int RESUME_NOT_FOUND = 2001;
  private static final String ADMIN_RESOURCE_PATH = "/api/test-admin-resource";

  @Autowired
  private WebApplicationContext context;

  @Autowired
  private ObjectMapper mapper;

  @Autowired
  private UserAccountRepository accounts;

  private MockMvc mvc;

  @DynamicPropertySource
  static void authProperties(DynamicPropertyRegistry registry) {
    registry.add("app.auth.enabled", () -> "true");
    registry.add("app.auth.username", () -> "admin");
    registry.add("app.auth.password", () -> TEST_PASSWORD);
    registry.add("app.auth.registration-enabled", () -> "true");
  }

  @BeforeEach
  void setUp() {
    mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
  }

  @Test
  @DisplayName("多账号模式下匿名请求访问会话与业务接口返回 401")
  void deniesAnonymousRequests() throws Exception {
    mvc.perform(get(CONFIG_PATH))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data.authEnabled").value(true))
        .andExpect(jsonPath("$.data.registrationEnabled").value(true));

    mvc.perform(get(SESSION_PATH)).andExpect(status().isUnauthorized());
    mvc.perform(get(RESUME_PATH + "/statistics")).andExpect(status().isUnauthorized());
    mvc.perform(get(USERS_PATH)).andExpect(status().isUnauthorized());
    mvc.perform(get(ADMIN_RESOURCE_PATH))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value(401));
    mvc.perform(post(ADMIN_RESOURCE_PATH)).andExpect(status().isUnauthorized());
  }

  @Test
  @DisplayName("登录校验 CSRF 与密码，退出登录使会话失效")
  void validatesLoginAndLogout() throws Exception {
    mvc.perform(post(LOGIN_PATH)
            .contentType("application/json")
            .content(mapper.writeValueAsString(new LoginRequest("admin", TEST_PASSWORD))))
        .andExpect(status().isForbidden());

    var anonymous = csrf(null);
    mvc.perform(post(LOGIN_PATH).session(anonymous.session())
            .header(anonymous.headerName(), anonymous.token())
            .contentType("application/json")
            .content(mapper.writeValueAsString(new LoginRequest("admin", "wrong-password"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(401))
        .andExpect(jsonPath("$.message").value("账号或密码错误"));

    var loginResult = mvc.perform(post(LOGIN_PATH).session(anonymous.session())
            .header(anonymous.headerName(), anonymous.token())
            .contentType("application/json")
            .content(mapper.writeValueAsString(new LoginRequest("admin", TEST_PASSWORD))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data.username").value("admin"))
        .andExpect(jsonPath("$.data.admin").value(true))
        .andReturn();

    var adminSession = (MockHttpSession) loginResult.getRequest().getSession(false);
    assertThat(adminSession).isNotNull();
    mvc.perform(get(ADMIN_RESOURCE_PATH).session(adminSession))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data").value("1:admin"));

    var authedCsrf = csrf(adminSession);
    mvc.perform(post("/api/auth/logout").session(adminSession)
            .header(authedCsrf.headerName(), authedCsrf.token()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200));

    mvc.perform(get(SESSION_PATH).session(adminSession))
        .andExpect(status().isUnauthorized());
  }

  @Test
  @DisplayName("切换账号后旧标签页不能读取数据、上传简历或退出当前会话")
  void rejectsRequestsFromAnotherAccountTab() throws Exception {
    String username = "tab_" + UUID.randomUUID();
    var session = register(username, "Pass1234");
    var token = csrf(session);
    String expected = "X-Expected-User-Id";
    long currentId = accounts.findByUsername(username).orElseThrow().getId();
    long oldId = accounts.findByUsername("admin").orElseThrow().getId();

    mvc.perform(get("/api/auth/csrf").header(expected, oldId))
        .andExpect(status().isUnauthorized());
    mvc.perform(get("/api/auth/csrf").session(session).header(expected, oldId))
        .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value(409));
    mvc.perform(get(RESUME_PATH).session(session).header(expected, oldId))
        .andExpect(status().isConflict());
    mvc.perform(multipart(RESUME_PATH + "/upload")
            .file(new MockMultipartFile("file", "old.txt", "text/plain", new byte[]{1}))
            .session(session).header(expected, oldId).header(token.headerName(), token.token()))
        .andExpect(status().isConflict());
    mvc.perform(post("/api/auth/logout").session(session)
            .header(expected, oldId).header(token.headerName(), token.token()))
        .andExpect(status().isConflict());

    mvc.perform(get(RESUME_PATH).session(session).header(expected, currentId))
        .andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
    mvc.perform(get(USERS_PATH).session(session).header(expected, currentId))
        .andExpect(status().isForbidden());
    mvc.perform(post("/api/auth/logout").session(session)
            .header(expected, currentId).header(token.headerName(), token.token()))
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName("普通用户不能访问管理接口，自助改密后当前设备和其他设备均须重新登录")
  void allowsRegisterAndPasswordChangeWhileBlockingAdminEndpoints() throws Exception {
    String username = "user_" + UUID.randomUUID().toString().substring(0, 8);
    var userSession = register(username, "Pass1234");
    var otherSession = login(username, "Pass1234");

    mvc.perform(get(SESSION_PATH).session(userSession))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.username").value(username))
        .andExpect(jsonPath("$.data.admin").value(false));

    mvc.perform(get(USERS_PATH).session(userSession))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value(403));
    mvc.perform(get(ADMIN_RESOURCE_PATH).session(userSession))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value(403));

    var userCsrf = csrf(userSession);
    mvc.perform(put(PASSWORD_PATH).session(userSession)
            .header(userCsrf.headerName(), userCsrf.token())
            .contentType("application/json")
            .content(mapper.writeValueAsString(new ChangePasswordRequest("WrongPass", "NewPass12"))))
        .andExpect(jsonPath("$.code").value(400));
    mvc.perform(get(SESSION_PATH).session(otherSession)).andExpect(status().isOk());
    mvc.perform(put(PASSWORD_PATH).session(userSession)
            .header(userCsrf.headerName(), userCsrf.token())
            .contentType("application/json")
            .content(mapper.writeValueAsString(new ChangePasswordRequest("Pass1234", "NewPass12"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200));

    assertThat(userSession.isInvalid()).isTrue();
    mvc.perform(get(SESSION_PATH).session(otherSession)).andExpect(status().isUnauthorized());
    var token = csrf(null);
    mvc.perform(post(LOGIN_PATH).session(token.session())
            .header(token.headerName(), token.token()).contentType("application/json")
            .content(mapper.writeValueAsString(new LoginRequest(username, "Pass1234"))))
        .andExpect(jsonPath("$.code").value(401));
    var reloginSession = login(username, "NewPass12");
    mvc.perform(get(SESSION_PATH).session(reloginSession))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.username").value(username));
  }

  @Test
  @DisplayName("已有管理员漏配密码时初始化失败，原密码仍可登录")
  void missingPasswordPreservesAdmin(@Autowired AccountService service) throws Exception {
    var properties = new AuthProperties();
    properties.setEnabled(true);
    String hash = accounts.findById(1L).orElseThrow().getPasswordHash();
    assertThatThrownBy(() -> service.configureAdmin(properties))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("APP_AUTH_PASSWORD");
    assertThat(accounts.findById(1L).orElseThrow().getPasswordHash()).isEqualTo(hash);
    login("admin", TEST_PASSWORD);
  }

  @Test
  @DisplayName("禁用期间未发请求的会话在重新启用后仍失效，重新登录才可访问")
  void reEnablingDoesNotRestoreIdleSessions() throws Exception {
    String username = "idle_" + UUID.randomUUID();
    var idle = register(username, "Pass1234");
    var admin = login("admin", TEST_PASSWORD);
    var token = csrf(admin);
    long id = accounts.findByUsername(username).orElseThrow().getId();
    for (boolean enabled : new boolean[]{false, true}) {
      mvc.perform(patch(USERS_PATH + "/" + id + "/status").session(admin)
              .header(token.headerName(), token.token()).contentType("application/json")
              .content(mapper.writeValueAsString(new UpdateUserStatusRequest(enabled))))
          .andExpect(jsonPath("$.data.enabled").value(enabled));
    }
    mvc.perform(get(SESSION_PATH).session(idle)).andExpect(status().isUnauthorized());
    mvc.perform(get(SESSION_PATH).session(login(username, "Pass1234")))
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName("已登录用户读取公开配置不查库，访问会话接口仍校验账号")
  void skipsAccountQueryForPublicConfig(@Autowired EntityManagerFactory factory) throws Exception {
    var session = login("admin", TEST_PASSWORD);
    var stats = factory.unwrap(SessionFactory.class).getStatistics();
    boolean enabled = stats.isStatisticsEnabled();
    stats.setStatisticsEnabled(true);
    try {
      long before = stats.getPrepareStatementCount();
      mvc.perform(get(CONFIG_PATH).session(session)).andExpect(status().isOk());
      assertThat(stats.getPrepareStatementCount()).isEqualTo(before);
      mvc.perform(get(SESSION_PATH).session(session)).andExpect(status().isOk());
      assertThat(stats.getPrepareStatementCount()).isGreaterThan(before);
    } finally {
      stats.setStatisticsEnabled(enabled);
    }
  }

  @Test
  @DisplayName("重置密码后读取配置跳过校验，访问受保护接口时拒绝并销毁旧会话")
  void readsConfigAfterPasswordReset(@Autowired AccountService service) throws Exception {
    String username = "refresh_" + UUID.randomUUID();
    var session = register(username, "Pass1234");
    var otherSession = login(username, "Pass1234");
    long id = accounts.findByUsername(username).orElseThrow().getId();

    service.resetUserPassword(id, new ResetPasswordRequest("Reset1234"));
    mvc.perform(get(CONFIG_PATH).session(session))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data.authEnabled").value(true))
        .andExpect(jsonPath("$.data.registrationEnabled").value(true));
    assertThat(session.isInvalid()).isFalse();
    mvc.perform(get(SESSION_PATH).session(session)).andExpect(status().isUnauthorized());
    assertThat(session.isInvalid()).isTrue();
    mvc.perform(get(RESUME_PATH).session(otherSession))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value(401));
    assertThat(otherSession.isInvalid()).isTrue();
  }

  @Test
  @DisplayName("同一版本的两次密码写入只有第一次成功，旧版本不能覆盖新密码")
  void preventsLostPasswordUpdate(@Autowired TransactionalExecutor transactions) throws Exception {
    String username = "race_" + UUID.randomUUID();
    register(username, "Pass1234");
    var before = accounts.findByUsername(username).orElseThrow();
    long id = before.getId();
    long version = before.getSessionVersion();
    transactions.run(() -> {
      assertThat(accounts.updatePasswordAndRevokeSessions(id, version, "first")).isOne();
      assertThat(accounts.updatePasswordAndRevokeSessions(id, version, "second")).isZero();
    });
    var after = accounts.findById(id).orElseThrow();
    assertThat(after.getSessionVersion()).isEqualTo(version + 1);
    assertThat(after.getPasswordHash()).isEqualTo("first");
  }

  @Test
  @DisplayName("旧会话可访问健康检查、获取 CSRF 并直接重新登录或注册，不能跳过 CSRF")
  void publicEndpointsAllowStaleSessions(@Autowired AccountService service) throws Exception {
    String username = "public_" + UUID.randomUUID();
    var first = register(username, "Pass1234");
    var second = login(username, "Pass1234");
    long id = accounts.findByUsername(username).orElseThrow().getId();
    service.resetUserPassword(id, new ResetPasswordRequest("Reset1234"));

    mvc.perform(get("/actuator/health").session(first)).andExpect(status().isOk());
    for (String path : List.of(LOGIN_PATH, REGISTER_PATH)) {
      mvc.perform(post(path).session(first)).andExpect(status().isForbidden());
    }
    var token = csrf(first);
    mvc.perform(post(LOGIN_PATH).session(first)
            .header(token.headerName(), token.token()).contentType("application/json")
            .content(mapper.writeValueAsString(new LoginRequest(username, "Reset1234"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200));
    mvc.perform(get(SESSION_PATH).session(first))
        .andExpect(jsonPath("$.data.username").value(username));

    String newUser = "new_" + UUID.randomUUID();
    var otherToken = csrf(second);
    mvc.perform(post(REGISTER_PATH).session(second)
            .header(otherToken.headerName(), otherToken.token()).contentType("application/json")
            .content(mapper.writeValueAsString(new RegisterRequest(newUser, "Pass1234"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200));
    mvc.perform(get(SESSION_PATH).session(second))
        .andExpect(jsonPath("$.data.username").value(newUser));
  }

  @Test
  @DisplayName("管理员重置密码后所有旧会话失效，新密码登录成功")
  void passwordResetRevokesAllSessions() throws Exception {
    String username = "reset_" + UUID.randomUUID();
    var first = register(username, "Pass1234");
    var second = login(username, "Pass1234");
    var admin = login("admin", TEST_PASSWORD);
    var token = csrf(admin);
    long id = accounts.findByUsername(username).orElseThrow().getId();
    mvc.perform(put(USERS_PATH + "/" + id + "/password").session(admin)
            .header(token.headerName(), token.token()).contentType("application/json")
            .content(mapper.writeValueAsString(new ResetPasswordRequest("Reset1234"))))
        .andExpect(jsonPath("$.code").value(200));
    mvc.perform(get(SESSION_PATH).session(first)).andExpect(status().isUnauthorized());
    mvc.perform(get(SESSION_PATH).session(second)).andExpect(status().isUnauthorized());
    mvc.perform(get(SESSION_PATH).session(login(username, "Reset1234")))
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName("管理员可创建用户、重置密码与启用禁用，禁用后用户当前会话立即失效")
  void managesUsersAndInvalidatesDisabledSessions() throws Exception {
    var adminSession = login("admin", TEST_PASSWORD);
    var adminCsrf = csrf(adminSession);

    String username = "managed_" + UUID.randomUUID().toString().substring(0, 8);
    var createResult = mvc.perform(post(USERS_PATH).session(adminSession)
            .header(adminCsrf.headerName(), adminCsrf.token())
            .contentType("application/json")
            .content(mapper.writeValueAsString(new CreateAccountRequest(username, "InitPass1"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data.username").value(username))
        .andExpect(jsonPath("$.data.enabled").value(true))
        .andReturn();
    long createdId = mapper.readTree(createResult.getResponse().getContentAsByteArray())
        .path("data").path("id").asLong();

    mvc.perform(get(USERS_PATH).session(adminSession))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data[?(@.id == " + createdId + ")].username").value(username));

    var userSession = login(username, "InitPass1");
    mvc.perform(get(SESSION_PATH).session(userSession))
        .andExpect(status().isOk());

    // 禁用后读取配置不校验会话，下一次访问受保护接口时才销毁旧会话。
    mvc.perform(patch(USERS_PATH + "/" + createdId + "/status").session(adminSession)
            .header(adminCsrf.headerName(), adminCsrf.token())
            .contentType("application/json")
            .content(mapper.writeValueAsString(new UpdateUserStatusRequest(false))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data.enabled").value(false));

    mvc.perform(get(CONFIG_PATH).session(userSession))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.authEnabled").value(true));
    assertThat(userSession.isInvalid()).isFalse();
    mvc.perform(get(SESSION_PATH).session(userSession))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value(401));
    assertThat(userSession.isInvalid()).isTrue();

    var loginCsrf = csrf(null);
    mvc.perform(post(LOGIN_PATH).session(loginCsrf.session())
            .header(loginCsrf.headerName(), loginCsrf.token())
            .contentType("application/json")
            .content(mapper.writeValueAsString(new LoginRequest(username, "InitPass1"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(403))
        .andExpect(jsonPath("$.message").value("账号已被禁用，请联系管理员"));

    // 管理员重置密码并重新启用账号后，可使用新密码登录。
    mvc.perform(put(USERS_PATH + "/" + createdId + "/password").session(adminSession)
            .header(adminCsrf.headerName(), adminCsrf.token())
            .contentType("application/json")
            .content(mapper.writeValueAsString(new ResetPasswordRequest("ResetPass9"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200));

    mvc.perform(patch(USERS_PATH + "/" + createdId + "/status").session(adminSession)
            .header(adminCsrf.headerName(), adminCsrf.token())
            .contentType("application/json")
            .content(mapper.writeValueAsString(new UpdateUserStatusRequest(true))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.enabled").value(true));

    var newSession = login(username, "ResetPass9");
    mvc.perform(get(SESSION_PATH).session(newSession))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.username").value(username));

    // 禁止管理员对自身账号进行禁用或密码重置。
    mvc.perform(patch(USERS_PATH + "/1/status").session(adminSession)
            .header(adminCsrf.headerName(), adminCsrf.token())
            .contentType("application/json")
            .content(mapper.writeValueAsString(new UpdateUserStatusRequest(false))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(403));

    assertThat(accounts.findByUsername(username)).isPresent();
  }

  @Test
  @DisplayName("普通用户可访问面试入口，不能查看、更新或删除其他账号的日程")
  void isolatesSchedules() throws Exception {
    var owner = register("a_" + UUID.randomUUID().toString().substring(0, 8), TEST_PASSWORD);
    var other = register("b_" + UUID.randomUUID().toString().substring(0, 8), TEST_PASSWORD);
    var token = csrf(owner);
    var otherToken = csrf(other);
    String path = "/api/interview-schedule";
    String body = """
        {"companyName":"示例公司","position":"后端","interviewTime":"2027-01-01T09:00:00"}
        """;
    var response = mvc.perform(post(path).session(owner).header(token.headerName(), token.token())
            .contentType("application/json").content(body))
        .andExpect(jsonPath("$.code").value(200)).andReturn().getResponse();
    String item = path + "/" + mapper.readTree(response.getContentAsByteArray()).at("/data/id").asLong();
    mvc.perform(get(path).session(other)).andExpect(jsonPath("$.data").isEmpty());
    mvc.perform(get(item).session(other)).andExpect(jsonPath("$.code").value(9001));
    mvc.perform(put(item).session(other).header(otherToken.headerName(), otherToken.token())
            .contentType("application/json").content(body))
        .andExpect(jsonPath("$.code").value(9001));
    mvc.perform(delete(item).session(other).header(otherToken.headerName(), otherToken.token()))
        .andExpect(jsonPath("$.code").value(9001));
    mvc.perform(get(item).session(owner)).andExpect(jsonPath("$.data.companyName").value("示例公司"));
    mvc.perform(get("/api/interview/sessions").session(owner)).andExpect(status().isOk());
    mvc.perform(get("/api/voice-interview/sessions").session(owner)).andExpect(status().isOk());
  }

  @Test
  @DisplayName("简历按账号去重与隔离，跨账号详情、导出、重试、删除和发起面试均被拒绝")
  void isolatesResumesAcrossAccounts() throws Exception {
    var adminSession = login("admin", TEST_PASSWORD);
    var adminCsrf = csrf(adminSession);

    String aliceName = "alice_" + UUID.randomUUID().toString().substring(0, 8);
    String bobName = "bob_" + UUID.randomUUID().toString().substring(0, 8);
    var aliceSession = register(aliceName, "Pass1234");
    var bobSession = register(bobName, "Pass1234");
    var aliceCsrf = csrf(aliceSession);
    var bobCsrf = csrf(bobSession);

    // 迁移前的旧简历归属管理员（id=1），普通用户无法访问。
    mvc.perform(get(RESUME_PATH)).andExpect(status().isUnauthorized());
    mvc.perform(get(RESUME_PATH + "/1/detail").session(adminSession))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.filename").value("旧简历.txt"));
    mvc.perform(get(RESUME_PATH + "/1/detail").session(aliceSession))
        .andExpect(jsonPath("$.code").value(RESUME_NOT_FOUND));

    // 不同账号上传同一份文件各自建档；同一账号重复上传则命中账号内去重。
    long aliceResumeId = uploadResume(aliceSession, aliceCsrf, "alice.txt", false);
    assertThat(uploadResume(aliceSession, aliceCsrf, "renamed.txt", true)).isEqualTo(aliceResumeId);
    long bobResumeId = uploadResume(bobSession, bobCsrf, "bob.txt", false);
    assertThat(bobResumeId).isNotEqualTo(aliceResumeId);

    mvc.perform(get(RESUME_PATH + "/statistics").session(aliceSession))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data.totalCount").value(1))
        .andExpect(jsonPath("$.data.totalInterviewCount").value(0))
        .andExpect(jsonPath("$.data.totalAccessCount").value(2));
    mvc.perform(get(RESUME_PATH + "/statistics").session(bobSession))
        .andExpect(jsonPath("$.data.totalCount").value(1))
        .andExpect(jsonPath("$.data.totalAccessCount").value(1));

    mvc.perform(get(RESUME_PATH).session(aliceSession))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.length()").value(1))
        .andExpect(jsonPath("$.data[0].id").value((int) aliceResumeId))
        .andExpect(jsonPath("$.data[0].accessCount").value(2));
    mvc.perform(get(RESUME_PATH).session(bobSession))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.length()").value(1))
        .andExpect(jsonPath("$.data[0].id").value((int) bobResumeId));

    // 跨账号访问详情、导出、重新分析、删除均返回 RESUME_NOT_FOUND。
    String aliceResumePath = RESUME_PATH + "/" + aliceResumeId;
    mvc.perform(get(aliceResumePath + "/detail").session(aliceSession))
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data.filename").value("alice.txt"));
    mvc.perform(get(aliceResumePath + "/detail").session(adminSession))
        .andExpect(jsonPath("$.code").value(RESUME_NOT_FOUND));
    for (String suffix : new String[]{"/detail", "/export"}) {
      mvc.perform(get(aliceResumePath + suffix).session(bobSession))
          .andExpect(jsonPath("$.code").value(RESUME_NOT_FOUND));
    }
    mvc.perform(post(aliceResumePath + "/reanalyze")
            .session(bobSession)
            .header(bobCsrf.headerName(), bobCsrf.token()))
        .andExpect(jsonPath("$.code").value(RESUME_NOT_FOUND));
    mvc.perform(delete(aliceResumePath)
            .session(bobSession)
            .header(bobCsrf.headerName(), bobCsrf.token()))
        .andExpect(jsonPath("$.code").value(RESUME_NOT_FOUND));

    // 面试入口不能借他人 resumeId 越权读取简历。
    mvc.perform(get("/api/interview/sessions/unfinished/" + aliceResumeId).session(adminSession))
        .andExpect(jsonPath("$.code").value(RESUME_NOT_FOUND));
    mvc.perform(post("/api/interview/sessions")
            .session(adminSession)
            .header(adminCsrf.headerName(), adminCsrf.token())
            .contentType("application/json")
            .content(mapper.writeValueAsString(Map.of(
                "resumeId", aliceResumeId, "questionCount", 3, "skillId", "java-backend"))))
        .andExpect(jsonPath("$.code").value(RESUME_NOT_FOUND));
    mvc.perform(post("/api/voice-interview/sessions")
            .session(adminSession)
            .header(adminCsrf.headerName(), adminCsrf.token())
            .contentType("application/json")
            .content(mapper.writeValueAsString(Map.of("resumeId", aliceResumeId))))
        .andExpect(jsonPath("$.code").value(RESUME_NOT_FOUND));

    // 所属账号可以重新分析并删除自己的简历，且不影响其他账号的同哈希简历。
    mvc.perform(post(aliceResumePath + "/reanalyze")
            .session(aliceSession)
            .header(aliceCsrf.headerName(), aliceCsrf.token()))
        .andExpect(jsonPath("$.code").value(200));
    mvc.perform(delete(aliceResumePath)
            .session(aliceSession)
            .header(aliceCsrf.headerName(), aliceCsrf.token()))
        .andExpect(jsonPath("$.code").value(200));
    mvc.perform(get(RESUME_PATH + "/" + bobResumeId + "/detail").session(bobSession))
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data.filename").value("bob.txt"));
  }

  private long uploadResume(
      MockHttpSession session, CsrfState csrf, String filename, boolean duplicate) throws Exception {
    var file = new MockMultipartFile("file", filename, "text/plain", new byte[]{1, 2, 3});
    var result = mvc.perform(multipart(RESUME_PATH + "/upload")
            .file(file)
            .session(session)
            .header(csrf.headerName(), csrf.token()))
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data.duplicate").value(duplicate))
        .andReturn();
    return mapper.readTree(result.getResponse().getContentAsByteArray())
        .at("/data/storage/resumeId").asLong();
  }

  private CsrfState csrf(MockHttpSession session) throws Exception {
    var request = get("/api/auth/csrf");
    if (session != null) {
      request.session(session);
    }
    var result = mvc.perform(request).andExpect(status().isOk()).andReturn();
    var data = mapper.readTree(result.getResponse().getContentAsByteArray()).path("data");
    return new CsrfState(
        (MockHttpSession) result.getRequest().getSession(false),
        data.path("headerName").asString(),
        data.path("token").asString());
  }

  private MockHttpSession login(String username, String password) throws Exception {
    var csrf = csrf(null);
    var result = mvc.perform(post(LOGIN_PATH).session(csrf.session())
            .header(csrf.headerName(), csrf.token())
            .contentType("application/json")
            .content(mapper.writeValueAsString(new LoginRequest(username, password))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200))
        .andReturn();
    return (MockHttpSession) result.getRequest().getSession(false);
  }

  private MockHttpSession register(String username, String password) throws Exception {
    var csrf = csrf(null);
    var result = mvc.perform(post(REGISTER_PATH).session(csrf.session())
            .header(csrf.headerName(), csrf.token())
            .contentType("application/json")
            .content(mapper.writeValueAsString(new RegisterRequest(username, password))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200))
        .andReturn();
    return (MockHttpSession) result.getRequest().getSession(false);
  }

  private record CsrfState(MockHttpSession session, String headerName, String token) {}

  @TestConfiguration(proxyBeanMethods = false)
  @EnableWebMvc
  @EnableTransactionManagement(proxyTargetClass = true)
  @EnableConfigurationProperties({CorsProperties.class, AppConfigProperties.class})
  @EnableJpaRepositories(basePackageClasses = {
      InterviewScheduleRepository.class,
      UserAccountRepository.class,
      ResumeRepository.class
  })
  @Import({
      SecurityConfig.class,
      CorsConfig.class,
      GlobalExceptionHandler.class,
      AuthController.class,
      AuthService.class,
      AccountService.class,
      ResumeController.class,
      ResumeUploadService.class,
      ResumeHistoryService.class,
      ResumeDeleteService.class,
      ResumePersistenceService.class,
      TransactionalExecutor.class,
      FileHashService.class,
      ResumeMapperImpl.class,
      InterviewMapperImpl.class,
      InterviewScheduleController.class,
      InterviewScheduleService.class,
      InterviewController.class,
      VoiceInterviewController.class
  })
  static class WebConfig {
    @Bean
    SingleConnectionDataSource dataSource() {
      var dataSource = new SingleConnectionDataSource(
          "jdbc:h2:mem:auth-" + UUID.randomUUID() + ";MODE=PostgreSQL", "sa", "", true);
      var jdbc = new JdbcTemplate(dataSource);
      jdbc.execute("""
          CREATE TABLE resumes (
            id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
            access_count INTEGER,
            analyze_error VARCHAR(500),
            analyze_status VARCHAR(20),
            analyze_updated_at TIMESTAMP(6),
            analyze_recovery_count INTEGER NOT NULL DEFAULT 0,
            analyze_attempt_id VARCHAR(36),
            content_type VARCHAR(255),
            file_hash VARCHAR(64) NOT NULL,
            file_size BIGINT,
            last_accessed_at TIMESTAMP(6),
            original_filename VARCHAR(255) NOT NULL,
            resume_text TEXT,
            storage_key VARCHAR(500),
            storage_url VARCHAR(1000),
            uploaded_at TIMESTAMP(6) NOT NULL,
            CONSTRAINT idx_resume_hash UNIQUE (file_hash)
          )
          """);
      jdbc.execute("""
          CREATE TABLE resume_analyses (
            id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
            analyzed_at TIMESTAMP(6) NOT NULL,
            content_score INTEGER,
            expression_score INTEGER,
            overall_score INTEGER,
            project_score INTEGER,
            skill_match_score INTEGER,
            strengths_json TEXT,
            structure_score INTEGER,
            suggestions_json TEXT,
            summary TEXT,
            resume_id BIGINT NOT NULL REFERENCES resumes(id)
          )
          """);
      jdbc.execute("""
          CREATE TABLE interview_schedule (
            id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
            user_id BIGINT NOT NULL, company_name VARCHAR(255), position VARCHAR(255),
            interview_time TIMESTAMP, interview_type VARCHAR(255), meeting_link TEXT,
            round_number INTEGER, interviewer VARCHAR(255), notes TEXT, status VARCHAR(20),
            created_at TIMESTAMP, updated_at TIMESTAMP
          )
          """);
      // 简历列表在同一条查询中统计面试次数，Hibernate 校验时也会检查会话关联的答案表。
      jdbc.execute("""
          CREATE TABLE interview_sessions (
            user_id BIGINT NOT NULL,
            id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
            session_id VARCHAR(36) NOT NULL UNIQUE,
            request_id VARCHAR(64) UNIQUE,
            resume_id BIGINT REFERENCES resumes(id),
            skill_id VARCHAR(64),
            difficulty VARCHAR(16),
            total_questions INTEGER,
            current_question_index INTEGER,
            status VARCHAR(20),
            questions_json TEXT,
            overall_score INTEGER,
            overall_feedback TEXT,
            strengths_json TEXT,
            improvements_json TEXT,
            reference_answers_json TEXT,
            created_at TIMESTAMP(6) NOT NULL,
            completed_at TIMESTAMP(6),
            evaluate_status VARCHAR(20),
            evaluate_error VARCHAR(500),
            llm_provider VARCHAR(50),
            source_type VARCHAR(32),
            knowledge_base_id BIGINT,
            interview_category VARCHAR(64)
          )
          """);
      jdbc.execute("""
          CREATE TABLE interview_answers (
            id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
            session_id BIGINT NOT NULL REFERENCES interview_sessions(id),
            question_index INTEGER,
            question TEXT,
            category VARCHAR(255),
            user_answer TEXT,
            reference_answer TEXT,
            score INTEGER,
            feedback TEXT,
            key_points_json TEXT,
            answered_at TIMESTAMP(6) NOT NULL,
            UNIQUE (session_id, question_index)
          )
          """);
      jdbc.update("""
          INSERT INTO resumes (file_hash, original_filename, uploaded_at)
          VALUES ('legacy-hash', '旧简历.txt', CURRENT_TIMESTAMP)
          """);
      new ResourceDatabasePopulator(
          new ClassPathResource("db/migration/V20261223__create_app_users.sql"),
          new ClassPathResource("db/migration/V20261224__isolate_resumes.sql"))
          .execute(dataSource);
      return dataSource;
    }

    @Bean
    LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
      var factory = new LocalContainerEntityManagerFactoryBean();
      factory.setDataSource(dataSource);
      factory.setPackagesToScan(
          UserAccountEntity.class.getPackageName(),
          InterviewScheduleEntity.class.getPackageName(),
          InterviewSessionEntity.class.getPackageName(),
          ResumeEntity.class.getPackageName());
      factory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
      factory.setJpaPropertyMap(Map.of(
          "hibernate.hbm2ddl.auto", "validate",
          "hibernate.physical_naming_strategy",
          "org.hibernate.boot.model.naming.PhysicalNamingStrategySnakeCaseImpl"));
      return factory;
    }

    @Bean
    JpaTransactionManager transactionManager(EntityManagerFactory factory) {
      return new JpaTransactionManager(factory);
    }

    @Bean
    ResumeParseService resumeParseService() {
      var parser = mock(ResumeParseService.class);
      when(parser.detectContentType(any())).thenReturn("text/plain");
      when(parser.parseResume(any())).thenReturn("测试简历正文");
      return parser;
    }

    @Bean
    FileStorageService fileStorageService() {
      var storage = mock(FileStorageService.class);
      when(storage.uploadResume(any())).thenAnswer(call -> UUID.randomUUID().toString());
      when(storage.getFileUrl(anyString())).thenAnswer(call -> "https://example.test/" + call.getArgument(0));
      return storage;
    }

    @Bean
    FileValidationService fileValidationService() {
      return mock(FileValidationService.class);
    }

    @Bean
    AnalyzeStreamProducer analyzeStreamProducer() {
      var producer = mock(AnalyzeStreamProducer.class);
      when(producer.sendAnalyzeTask(anyLong())).thenReturn(true);
      return producer;
    }

    @Bean
    PdfExportService pdfExportService() {
      return mock(PdfExportService.class);
    }

    @Bean
    InterviewParseService interviewParseService() {
      return mock(InterviewParseService.class);
    }

    @Bean
    InterviewPersistenceService interviewPersistenceService() {
      return mock(InterviewPersistenceService.class);
    }

    @Bean
    InterviewSessionService interviewSessionService() {
      return mock(InterviewSessionService.class);
    }

    @Bean
    InterviewHistoryService interviewHistoryService() {
      return mock(InterviewHistoryService.class);
    }

    @Bean
    VoiceInterviewService voiceInterviewService(ResumePersistenceService resumes) {
      return new VoiceInterviewService(mock(VoiceInterviewSessionRepository.class),
          mock(VoiceInterviewMessageRepository.class), mock(VoiceInterviewEvaluationRepository.class),
          mock(RedissonClient.class), new VoiceInterviewProperties(),
          mock(VoiceEvaluateStreamProducer.class), resumes);
    }

    @Bean
    VoiceInterviewEvaluationService voiceInterviewEvaluationService() {
      return mock(VoiceInterviewEvaluationService.class);
    }

    @Bean
    VoiceEvaluateStreamProducer voiceEvaluateStreamProducer() {
      return mock(VoiceEvaluateStreamProducer.class);
    }

    @Bean
    ObjectMapper mapper() {
      return JsonMapper.builder().build();
    }

    @RestController
    static class TestAdminResourceController {
      @GetMapping("/actuator/health")
      public Result<String> health() {
        return Result.success("UP");
      }

      @GetMapping("/api/test-admin-resource")
      public Result<String> get(@AuthenticationPrincipal AccountPrincipal principal) {
        return Result.success(principal.getUserId() + ":" + principal.getUsername());
      }

      @PostMapping("/api/test-admin-resource")
      public Result<String> post(@AuthenticationPrincipal AccountPrincipal principal) {
        return Result.success("posted:" + principal.getUserId());
      }
    }
  }
}
