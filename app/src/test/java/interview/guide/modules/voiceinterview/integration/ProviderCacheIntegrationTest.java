package interview.guide.modules.voiceinterview.integration;

import interview.guide.common.ai.LlmProviderRegistry;
import interview.guide.common.config.LlmProviderProperties;
import interview.guide.modules.llmprovider.dto.CreateProviderRequest;
import interview.guide.modules.llmprovider.dto.UpdateProviderRequest;
import interview.guide.modules.llmprovider.repository.LlmGlobalSettingRepository;
import interview.guide.modules.llmprovider.repository.LlmProviderRepository;
import interview.guide.modules.llmprovider.service.ApiKeyEncryptionService;
import interview.guide.modules.llmprovider.service.LlmProviderConfigService;
import interview.guide.modules.voiceinterview.service.QwenAsrService;
import interview.guide.modules.voiceinterview.service.QwenTtsService;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = VoiceInterviewIntegrationTest.Config.class, properties = {
    "app.ai.config-yaml-path=", "app.ai.config-env-path=",
    "spring.datasource.url=jdbc:h2:mem:cache-test;DB_CLOSE_DELAY=-1"})
@Import(LlmProviderConfigService.class)
@ActiveProfiles("test")
class ProviderCacheIntegrationTest {
  @Autowired private LlmProviderConfigService service;
  @Autowired private LlmProviderRegistry first;
  @Autowired private LlmProviderProperties properties;
  @Autowired private LlmProviderRepository providers;
  @Autowired private LlmGlobalSettingRepository settings;
  @Autowired private ApiKeyEncryptionService encryption;
  @Autowired private PlatformTransactionManager manager;
  @MockitoBean private QwenTtsService tts;
  @MockitoBean private QwenAsrService asr;

  @Test
  @DisplayName("两个实例仅在密钥轮换提交后替换客户端，回滚不会传播")
  void observesOnlyCommittedCredentials() {
    String id = "rotation-test";
    service.createProvider(new CreateProviderRequest(id, "http://127.0.0.1:1", "initial",
        "test-chat", null, null));
    var second = new LlmProviderRegistry(properties, providers, settings, encryption, null, null, null);
    var initial = second.getPlainChatClient(id);
    var local = first.getPlainChatClient(id);
    var tx = new TransactionTemplate(manager);
    tx.executeWithoutResult(status -> {
      service.updateProvider(id, rotate("rolled-back"));
      assertThat(CompletableFuture.supplyAsync(() -> second.getPlainChatClient(id)).join()).isSameAs(initial);
      status.setRollbackOnly();
    });
    assertThat(first.getPlainChatClient(id)).isSameAs(local);
    assertThat(second.getPlainChatClient(id)).isSameAs(initial);
    tx.executeWithoutResult(status -> {
      service.updateProvider(id, rotate("committed"));
      assertThat(CompletableFuture.supplyAsync(() -> second.getPlainChatClient(id)).join()).isSameAs(initial);
    });
    assertThat(first.getPlainChatClient(id)).isNotSameAs(local);
    assertThat(second.getPlainChatClient(id)).isNotSameAs(initial);
  }

  private UpdateProviderRequest rotate(String key) {
    return new UpdateProviderRequest(null, key, null, null, null, null, null);
  }
}
