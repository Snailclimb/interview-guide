package interview.guide.modules.voiceinterview.integration;

import com.sun.net.httpserver.HttpServer;
import interview.guide.common.ai.LlmProviderRegistry;
import interview.guide.common.config.LlmProviderProperties;
import interview.guide.common.exception.BusinessException;
import interview.guide.modules.auth.model.AccountRole;
import interview.guide.modules.auth.model.UserAccountEntity;
import interview.guide.modules.llmprovider.model.LlmProviderEntity;
import interview.guide.modules.llmprovider.repository.LlmProviderRepository;
import interview.guide.modules.llmprovider.service.ApiKeyEncryptionService;
import interview.guide.modules.llmprovider.service.LlmProviderBootstrapService;
import interview.guide.modules.resume.service.ResumePersistenceService;
import interview.guide.modules.voiceinterview.config.VoiceInterviewProperties;
import interview.guide.modules.voiceinterview.dto.CreateSessionRequest;
import interview.guide.modules.voiceinterview.dto.SessionResponseDTO;
import interview.guide.modules.voiceinterview.listener.VoiceEvaluateStreamProducer;
import interview.guide.modules.voiceinterview.model.VoiceInterviewSessionEntity;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewSessionRepository;
import interview.guide.modules.voiceinterview.service.VoiceInterviewService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = VoiceInterviewIntegrationTest.Config.class)
@ActiveProfiles("test")
@DisplayName("语音面试集成测试")
class VoiceInterviewIntegrationTest {

    @ImportAutoConfiguration({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
    @EnableTransactionManagement
    @EntityScan(basePackageClasses = {VoiceInterviewSessionEntity.class, LlmProviderEntity.class, UserAccountEntity.class})
    @EnableJpaRepositories(basePackageClasses = {VoiceInterviewSessionRepository.class, LlmProviderRepository.class})
    @EnableConfigurationProperties({VoiceInterviewProperties.class, LlmProviderProperties.class})
    @Import({VoiceInterviewService.class, LlmProviderRegistry.class, ApiKeyEncryptionService.class,
        LlmProviderBootstrapService.class})
    static class Config {
        @Bean RedissonClient redissonClient() {
            RedissonClient client = mock(RedissonClient.class);
            RBucket<Object> bucket = mock();
            when(client.getBucket(anyString())).thenReturn(bucket);
            return client;
        }
        @Bean ResumePersistenceService resumes() { return mock(ResumePersistenceService.class); }
        @Bean VoiceEvaluateStreamProducer producer() { return mock(VoiceEvaluateStreamProducer.class); }
    }

    private static HttpServer server;

    @DynamicPropertySource
    static void localProvider(DynamicPropertyRegistry properties) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", exchange -> {
            byte[] body = """
                {"id":"test","object":"chat.completion","created":1,"model":"test-chat",
                 "choices":[{"index":0,"message":{"role":"assistant","content":"面试开始"},"finish_reason":"stop"}]}
                """.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            try (var out = exchange.getResponseBody()) { out.write(body); }
        });
        server.start();
        properties.add("app.ai.providers.dashscope.base-url", () -> "http://127.0.0.1:" + server.getAddress().getPort() + "/v1");
    }

    @AfterAll
    static void stopServer() { if (server != null) server.stop(0); }

    @Autowired
    private LlmProviderRegistry registry;

    @Test
    @DisplayName("创建语音会话后按默认 Provider 从本地服务取得面试回复")
    void resolvesVoiceClientForSession() {
        var result = voiceInterviewService.createSession(1L, CreateSessionRequest.builder().build());
        var session = sessionRepository.findById(result.getSessionId()).orElseThrow();
        assertEquals("面试开始", registry.getVoiceChatClient(session.getLlmProvider())
            .prompt("开始").call().content());
    }

    @Autowired
    private VoiceInterviewService voiceInterviewService;

    @Autowired
    private VoiceInterviewSessionRepository sessionRepository;

    @Autowired
    private VoiceInterviewProperties properties;

    @BeforeEach
    void setUp() {
        // Clean up database
        sessionRepository.deleteAll();
    }

    @Test
    @DisplayName("其他账号不能列出、读取、暂停、结束或删除语音面试")
    void isolatesVoiceSessions() {
        var request = CreateSessionRequest.builder().build();
        Long id = voiceInterviewService.createSession(2L, request).getSessionId();
        assertTrue(voiceInterviewService.getAllSessions(1L, null).isEmpty());
        var mine = voiceInterviewService.getAllSessions(2L, "IN_PROGRESS");
        assertEquals(1, mine.size());
        assertEquals(id, mine.getFirst().getSessionId());
        assertEquals(0L, mine.getFirst().getMessageCount());
        assertFalse(voiceInterviewService.ownsSession(1L, id));
        assertThrows(BusinessException.class, () -> voiceInterviewService.getConversationHistoryDTO(1L, id));
        assertThrows(BusinessException.class, () -> voiceInterviewService.pauseSession(1L, id, "pause"));
        assertThrows(BusinessException.class, () -> voiceInterviewService.endSession(1L, id));
        assertThrows(BusinessException.class, () -> voiceInterviewService.deleteSession(1L, id));
        assertTrue(voiceInterviewService.ownsSession(2L, id));
        var access = voiceInterviewService.findSessionAccess(List.of(id));
        assertEquals(2L, access.get(id).userId());
        assertEquals("IN_PROGRESS", voiceInterviewService.getSessionDTO(2L, id).getStatus());
    }

    @Test
    @DisplayName("登录过期仅暂停本人的进行中面试，恢复后保留对话并忽略旧断线任务")
    void restoresAfterLoginExpiry() {
        var request = CreateSessionRequest.builder().build();
        Long id = voiceInterviewService.createSession(7L, request).getSessionId();
        voiceInterviewService.saveMessage(id, null, "请介绍项目");
        var disconnectedAt = LocalDateTime.now().minusSeconds(1);

        voiceInterviewService.pauseAfterLoginExpired(8L, id);
        voiceInterviewService.endSessionIfInProgress(8L, id, disconnectedAt);
        assertEquals("IN_PROGRESS", voiceInterviewService.getSessionDTO(7L, id).getStatus());
        voiceInterviewService.pauseAfterLoginExpired(7L, id);
        assertEquals("PAUSED", voiceInterviewService.getSessionDTO(7L, id).getStatus());
        assertTrue(voiceInterviewService.findSessionAccess(List.of(id)).isEmpty());
        assertThrows(BusinessException.class, () -> voiceInterviewService.resumeSession(8L, id));

        assertEquals("IN_PROGRESS", voiceInterviewService.resumeSession(7L, id).getStatus());
        voiceInterviewService.pauseAfterDisconnect(7L, id, disconnectedAt);
        voiceInterviewService.endSessionIfInProgress(7L, id, disconnectedAt);
        assertEquals("IN_PROGRESS", voiceInterviewService.getSessionDTO(7L, id).getStatus());
        var history = voiceInterviewService.getConversationHistoryDTO(7L, id);
        assertEquals("请介绍项目", history.getFirst().getAiGeneratedText());

        voiceInterviewService.endSession(7L, id);
        voiceInterviewService.pauseAfterLoginExpired(7L, id);
        assertEquals("COMPLETED", voiceInterviewService.getSessionDTO(7L, id).getStatus());
        assertTrue(voiceInterviewService.findSessionAccess(List.of(id)).isEmpty());
    }

    @Test
    @Transactional
    @DisplayName("语音连接批量校验读取最新账号版本，禁用后无有效版本，已删除的会话不返回")
    void readsAccessForActiveSockets(@Autowired EntityManager entityManager) {
        var account = new UserAccountEntity();
        account.setUsername("voice-owner");
        account.setRole(AccountRole.USER);
        entityManager.persist(account);
        var request = CreateSessionRequest.builder().build();
        var first = voiceInterviewService.createSession(account.getId(), request).getSessionId();
        var second = voiceInterviewService.createSession(account.getId(), request).getSessionId();
        var ids = List.of(first, second);
        assertEquals(0L, voiceInterviewService.findSessionAccess(ids).get(first).sessionVersion());

        account.revokeSessions();
        sessionRepository.deleteById(second);
        var access = voiceInterviewService.findSessionAccess(ids);
        assertEquals(1L, access.get(first).sessionVersion());
        assertFalse(access.containsKey(second));

        account.setEnabled(false);
        assertNull(voiceInterviewService.findSessionAccess(ids).get(first).sessionVersion());
    }

    @Nested
    @DisplayName("完整面试流程测试")
    class CompleteInterviewFlowTests {

        @Test
        @DisplayName("完整面试流程 - 创建会话到结束会话")
        void testCompleteInterviewFlow() {
            // Step 1: Create session
            CreateSessionRequest createRequest = CreateSessionRequest.builder()
                .skillId("ali-p8")
                .introEnabled(true)
                .techEnabled(true)
                .projectEnabled(true)
                .hrEnabled(true)
                .plannedDuration(30)
                .build();

            SessionResponseDTO sessionResponse = voiceInterviewService.createSession(1L, createRequest);

            assertNotNull(sessionResponse);
            assertNotNull(sessionResponse.getSessionId());
            assertEquals("ali-p8", sessionResponse.getRoleType());
            assertEquals("INTRO", sessionResponse.getCurrentPhase());
            assertEquals("IN_PROGRESS", sessionResponse.getStatus());

            Long sessionId = sessionResponse.getSessionId();

            // Verify session was saved to database
            VoiceInterviewSessionEntity savedSession = sessionRepository.findById(sessionId).orElse(null);
            assertNotNull(savedSession);
            assertEquals("ali-p8", savedSession.getRoleType());

            // Step 2: Test phase transition logic
            LocalDateTime phaseStartTime = LocalDateTime.now();
            boolean shouldTransition = voiceInterviewService.shouldTransitionToNextPhase(
                savedSession, phaseStartTime, 2
            );

            // Should not transition yet (INTRO phase, low question count)
            assertFalse(shouldTransition, "Should not transition with low question count");

            // Step 3: End session
            voiceInterviewService.endSession(1L, sessionId);

            // Verify session status
            VoiceInterviewSessionEntity endedSession = sessionRepository.findById(sessionId).orElse(null);
            assertNotNull(endedSession);
            assertEquals(VoiceInterviewSessionEntity.InterviewPhase.COMPLETED, endedSession.getCurrentPhase());
        }

        @Test
        @DisplayName("会话状态转换 - 验证阶段转换条件")
        void testPhaseTransition() {
            // Create session with INTRO and TECH phases
            CreateSessionRequest request = CreateSessionRequest.builder()
                .skillId("byteance-algo")
                .introEnabled(true)
                .techEnabled(true)
                .projectEnabled(false)
                .hrEnabled(false)
                .plannedDuration(20)
                .build();

            SessionResponseDTO sessionResponse = voiceInterviewService.createSession(1L, request);
            Long sessionId = sessionResponse.getSessionId();

            // Initial phase should be INTRO
            assertEquals("INTRO", sessionResponse.getCurrentPhase());

            VoiceInterviewSessionEntity session = sessionRepository.findById(sessionId).orElseThrow();

            // Test phase transition conditions
            LocalDateTime phaseStartTime = LocalDateTime.now().minusMinutes(10); // 10 minutes ago
            int questionCount = 3; // Low question count

            boolean shouldTransition = voiceInterviewService.shouldTransitionToNextPhase(
                session, phaseStartTime, questionCount
            );

            // Verify transition logic works
            assertTrue(shouldTransition);
        }

        @Test
        @DisplayName("会话持久化 - 数据库存储和检索")
        void testSessionPersistence() {
            CreateSessionRequest request = CreateSessionRequest.builder()
                .skillId("tencent-backend")
                .introEnabled(true)
                .plannedDuration(25)
                .build();

            SessionResponseDTO sessionResponse = voiceInterviewService.createSession(1L, request);
            Long sessionId = sessionResponse.getSessionId();

            // Verify database persistence
            VoiceInterviewSessionEntity dbSession = sessionRepository.findById(sessionId).orElse(null);
            assertNotNull(dbSession);
            assertEquals(sessionId, dbSession.getId());
            assertEquals("tencent-backend", dbSession.getRoleType());

            // Verify we can retrieve the session
            VoiceInterviewSessionEntity retrievedSession = sessionRepository.findById(sessionId).orElse(null);
            assertNotNull(retrievedSession);
            assertEquals(dbSession.getCurrentPhase(), retrievedSession.getCurrentPhase());
        }

        @Test
        @DisplayName("多阶段会话 - 验证所有阶段都能正确初始化")
        void testMultiPhaseSession() {
            CreateSessionRequest request = CreateSessionRequest.builder()
                .skillId("ali-p8")
                .introEnabled(true)
                .techEnabled(true)
                .projectEnabled(true)
                .hrEnabled(true)
                .plannedDuration(45)
                .build();

            SessionResponseDTO sessionResponse = voiceInterviewService.createSession(1L, request);
            Long sessionId = sessionResponse.getSessionId();

            VoiceInterviewSessionEntity session = sessionRepository.findById(sessionId).orElseThrow();

            // Verify all phases are properly configured
            assertEquals(VoiceInterviewSessionEntity.InterviewPhase.INTRO, session.getCurrentPhase());

            // Test transition logic for each phase
            LocalDateTime startTime = LocalDateTime.now();

            // INTRO phase
            session.setCurrentPhase(VoiceInterviewSessionEntity.InterviewPhase.INTRO);
            boolean introTransition = voiceInterviewService.shouldTransitionToNextPhase(
                session, startTime.minusMinutes(10), 5
            );

            // TECH phase
            session.setCurrentPhase(VoiceInterviewSessionEntity.InterviewPhase.TECH);
            boolean techTransition = voiceInterviewService.shouldTransitionToNextPhase(
                session, startTime.minusMinutes(12), 9
            );

            // Verify logic works for all phases
            assertTrue(introTransition);
            assertTrue(techTransition);
        }
    }

    @Nested
    @DisplayName("错误处理测试")
    class ErrorHandlingTests {

        @Test
        @DisplayName("处理无效的会话ID")
        void testInvalidSessionId() {
            // Try to end a non-existent session
            assertThrows(BusinessException.class, () -> voiceInterviewService.endSession(1L, 99999L));
        }

        @Test
        @DisplayName("处理空配置 - 验证默认值")
        void testEmptyConfiguration() {
            // Create session with minimal configuration
            CreateSessionRequest request = CreateSessionRequest.builder()
                .skillId("ali-p8")
                .build();

            SessionResponseDTO sessionResponse = voiceInterviewService.createSession(1L, request);

            assertNotNull(sessionResponse);
            assertNotNull(sessionResponse.getSessionId());
        }

        @Test
        @DisplayName("处理不同角色类型")
        void testDifferentRoleTypes() {
            String[] roleTypes = {"ali-p8", "byteance-algo", "tencent-backend"};

            for (String roleType : roleTypes) {
                CreateSessionRequest request = CreateSessionRequest.builder()
                    .skillId(roleType)
                    .plannedDuration(30)
                    .build();

                SessionResponseDTO sessionResponse = voiceInterviewService.createSession(1L, request);

                assertNotNull(sessionResponse, "Session should be created for role: " + roleType);
                assertEquals(roleType, sessionResponse.getRoleType());
            }
        }
    }

    @Nested
    @DisplayName("配置验证测试")
    class ConfigurationTests {

        @Test
        @DisplayName("验证面试阶段配置")
        void testPhaseConfiguration() {
            VoiceInterviewProperties.PhaseConfig phaseConfig = properties.getPhase();

            assertNotNull(phaseConfig.getIntro(), "INTRO phase config should not be null");
            assertNotNull(phaseConfig.getTech(), "TECH phase config should not be null");
            assertNotNull(phaseConfig.getProject(), "PROJECT phase config should not be null");
            assertNotNull(phaseConfig.getHr(), "HR phase config should not be null");

            // Verify reasonable duration limits
            assertTrue(phaseConfig.getIntro().getMaxDuration() > 0);
            assertTrue(phaseConfig.getTech().getMaxDuration() > 0);
            assertTrue(phaseConfig.getProject().getMaxDuration() > 0);
            assertTrue(phaseConfig.getHr().getMaxDuration() > 0);
        }

        @Test
        @DisplayName("验证阶段配置参数")
        void testPhaseConfigParameters() {
            VoiceInterviewProperties.PhaseConfig phaseConfig = properties.getPhase();

            // Verify INTRO phase
            VoiceInterviewProperties.DurationConfig intro = phaseConfig.getIntro();
            assertTrue(intro.getSuggestedDuration() > 0);
            assertTrue(intro.getMinQuestions() >= 0);
            assertTrue(intro.getMaxQuestions() > intro.getMinQuestions());

            // Verify TECH phase
            VoiceInterviewProperties.DurationConfig tech = phaseConfig.getTech();
            assertTrue(tech.getSuggestedDuration() > 0);
            assertTrue(tech.getMinQuestions() >= 0);
            assertTrue(tech.getMaxQuestions() > tech.getMinQuestions());

            // Verify PROJECT phase
            VoiceInterviewProperties.DurationConfig project = phaseConfig.getProject();
            assertTrue(project.getSuggestedDuration() > 0);
            assertTrue(project.getMinQuestions() >= 0);
            assertTrue(project.getMaxQuestions() > project.getMinQuestions());

            // Verify HR phase
            VoiceInterviewProperties.DurationConfig hr = phaseConfig.getHr();
            assertTrue(hr.getSuggestedDuration() > 0);
            assertTrue(hr.getMinQuestions() >= 0);
            assertTrue(hr.getMaxQuestions() > hr.getMinQuestions());
        }

        @Test
        @DisplayName("验证配置完整性")
        void testConfigurationCompleteness() {
            assertNotNull(properties, "Properties should not be null");
            assertNotNull(properties.getPhase(), "Phase config should not be null");

            VoiceInterviewProperties.PhaseConfig phaseConfig = properties.getPhase();

            // Verify all phases have non-null configs
            assertNotNull(phaseConfig.getIntro());
            assertNotNull(phaseConfig.getTech());
            assertNotNull(phaseConfig.getProject());
            assertNotNull(phaseConfig.getHr());
        }
    }

    @AfterEach
    void tearDown() {
        // Clean up test data
        sessionRepository.deleteAll();
    }
}
