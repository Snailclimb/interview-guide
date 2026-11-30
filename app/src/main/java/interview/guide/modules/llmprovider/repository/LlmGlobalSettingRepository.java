package interview.guide.modules.llmprovider.repository;

import interview.guide.modules.llmprovider.model.LlmGlobalSettingEntity;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface LlmGlobalSettingRepository extends JpaRepository<LlmGlobalSettingEntity, Long> {
  @Query("select s.defaultEmbeddingProviderId from LlmGlobalSettingEntity s where s.id = 1")
  Optional<String> activeEmbeddingProvider();

  @Query("select s.defaultChatProviderId from LlmGlobalSettingEntity s where s.id = 1")
  Optional<String> activeChatProvider();

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select s from LlmGlobalSettingEntity s where s.id = 1")
  Optional<LlmGlobalSettingEntity> lockSettings();

  @Modifying
  @Query(value = "UPDATE llm_global_setting SET embedding_epoch=embedding_epoch+1 WHERE id=1", nativeQuery = true)
  void advanceEmbeddingEpoch();

  @Query(value = "select exists(select 1 from vector_store)", nativeQuery = true)
  boolean hasIndexedChunks();
}
