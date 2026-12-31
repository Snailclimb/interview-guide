package interview.guide.modules.auth;

import interview.guide.modules.auth.model.LoginRequest;
import interview.guide.modules.auth.model.RegisterRequest;
import interview.guide.modules.auth.model.UserAccountEntity;
import interview.guide.modules.auth.model.AccountRole;
import interview.guide.modules.auth.repository.UserAccountRepository;
import jakarta.persistence.EntityManagerFactory;
import org.assertj.core.api.SoftAssertions;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitWebConfig(AuthIntegrationTest.WebConfig.class)
class AuthSingleUserModeIntegrationTest {
  @Autowired
  private WebApplicationContext context;

  @Autowired
  private ObjectMapper mapper;

  @Autowired
  private UserAccountRepository accounts;

  private MockMvc mvc;

  @DynamicPropertySource
  static void authProperties(DynamicPropertyRegistry registry) {
    registry.add("app.auth.enabled", () -> "false");
  }

  @BeforeEach
  void setUp() {
    mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
  }

  @Test
  @DisplayName("单人模式连续请求不查询管理员，简历列表只执行一条业务 SQL")
  void skipsAccountQueriesInSingleUserMode(@Autowired EntityManagerFactory factory) throws Exception {
    var stats = factory.unwrap(SessionFactory.class).getStatistics();
    boolean enabled = stats.isStatisticsEnabled();
    stats.setStatisticsEnabled(true);
    try {
      long before = stats.getPrepareStatementCount();
      mvc.perform(get("/api/auth/config")).andExpect(status().isOk());
      mvc.perform(get("/api/auth/session")).andExpect(jsonPath("$.data.id").value(1));
      mvc.perform(get("/api/auth/session")).andExpect(jsonPath("$.data.admin").value(true));
      mvc.perform(get("/api/test-admin-resource")).andExpect(jsonPath("$.data").value("1:admin"));
      mvc.perform(post("/api/test-admin-resource")).andExpect(jsonPath("$.data").value("posted:1"));
      long afterAuth = stats.getPrepareStatementCount();

      mvc.perform(get("/api/resumes")).andExpect(jsonPath("$.code").value(200));
      long afterList = stats.getPrepareStatementCount();
      SoftAssertions.assertSoftly(softly -> {
        softly.assertThat(afterAuth - before).as("连续请求的认证 SQL 数").isZero();
        softly.assertThat(afterList - afterAuth).as("简历列表请求的 SQL 数").isEqualTo(1);
      });
    } finally {
      stats.setStatisticsEnabled(enabled);
    }
  }

  @Test
  @DisplayName("切回单人模式后拒绝账号管理请求，保留多账号模式下的用户和密码")
  void deniesAccountManagementWithoutChangingUsers() throws Exception {
    var user = new UserAccountEntity();
    user.setUsername("existing");
    user.setPasswordHash("existing-hash");
    user.setRole(AccountRole.USER);
    accounts.saveAndFlush(user);
    var before = accounts.findAllByOrderByIdAsc();
    String path = "/api/auth/users/" + user.getId();
    mvc.perform(get("/api/auth/users")).andExpect(status().isForbidden());
    mvc.perform(post("/api/auth/users").contentType("application/json")
            .content("{\"username\":\"another\",\"password\":\"Pass1234\"}"))
        .andExpect(status().isForbidden());
    mvc.perform(patch(path + "/status").contentType("application/json")
            .content("{\"enabled\":false}"))
        .andExpect(status().isForbidden());
    mvc.perform(put(path + "/password").contentType("application/json")
            .content("{\"newPassword\":\"Reset1234\"}"))
        .andExpect(status().isForbidden());
    mvc.perform(put("/api/auth/password").contentType("application/json")
            .content("{\"currentPassword\":\"Pass1234\",\"newPassword\":\"Reset1234\"}"))
        .andExpect(status().isForbidden());
    assertThat(accounts.findAllByOrderByIdAsc()).usingRecursiveComparison().isEqualTo(before);
  }

  @Test
  @DisplayName("默认单人模式下免登录且免 CSRF 直接使用默认管理员身份访问业务接口")
  void allowsDirectAccessWithoutLoginOrCsrfInSingleUserMode() throws Exception {
    mvc.perform(post("/api/interview-schedule").contentType("application/json").content("""
            {"companyName":"单人测试","position":"后端","interviewTime":"2027-01-01T09:00:00"}
            """))
        .andExpect(jsonPath("$.code").value(200));
    mvc.perform(get("/api/interview-schedule"))
        .andExpect(jsonPath("$.data[0].companyName").value("单人测试"));
    mvc.perform(get("/api/interview/sessions")).andExpect(status().isOk());
    mvc.perform(get("/api/voice-interview/sessions")).andExpect(status().isOk());

    mvc.perform(get("/api/auth/config"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data.authEnabled").value(false))
        .andExpect(jsonPath("$.data.registrationEnabled").value(false));

    mvc.perform(get("/api/auth/csrf"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200));

    mvc.perform(get("/api/auth/session"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data.id").value(1))
        .andExpect(jsonPath("$.data.username").value("admin"))
        .andExpect(jsonPath("$.data.admin").value(true));

    mvc.perform(get("/api/test-admin-resource"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data").value("1:admin"));

    mvc.perform(post("/api/test-admin-resource"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data").value("posted:1"));

    // 单人模式下免登录直接上传、查看迁移简历和个人简历。
    mvc.perform(get("/api/resumes"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].filename").value("旧简历.txt"));

    var file = new MockMultipartFile("file", "single.txt", "text/plain", new byte[]{9, 8, 7});
    mvc.perform(multipart("/api/resumes/upload").file(file))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data.duplicate").value(false));

    mvc.perform(get("/api/resumes"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.length()").value(2));

    mvc.perform(post("/api/auth/login")
            .contentType("application/json")
            .content(mapper.writeValueAsString(new LoginRequest("admin", "Admin123"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(400));

    mvc.perform(post("/api/auth/register")
            .contentType("application/json")
            .content(mapper.writeValueAsString(new RegisterRequest("alice", "Pass1234"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(400));
  }
}
