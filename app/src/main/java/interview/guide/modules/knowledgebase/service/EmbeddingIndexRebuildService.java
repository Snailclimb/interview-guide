package interview.guide.modules.knowledgebase.service;

import interview.guide.common.ai.LlmProviderRegistry;
import interview.guide.common.log.ErrorLogSanitizer;
import interview.guide.common.transaction.TransactionalExecutor;
import interview.guide.modules.knowledgebase.repository.EmbeddingIndexRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmbeddingIndexRebuildService {
  private final EmbeddingIndexRepository indexes;
  private final LlmProviderRegistry registry;
  private final TransactionalExecutor transactions;

  @Scheduled(fixedRateString = "${app.ai.embedding-rebuild-interval-ms:2000}")
  public void rebuildBatch() {
    var job = indexes.claim(UUID.randomUUID());
    if (job == null) return;
    try {
      var chunks = indexes.missing(job);
      if (chunks.isEmpty()) {
        transactions.run(() -> {
          if (!indexes.lockLease(job)) return;
          if (indexes.missing(job).isEmpty()) indexes.publish(job);
          else indexes.release(job, false);
        });
        return;
      }
      var model = registry.getEmbeddingModel(job.provider());
      var embeddings = model.embed(chunks.stream().map(EmbeddingIndexRepository.Chunk::content).toList());
      if (embeddings.size() != chunks.size() || embeddings.stream().anyMatch(v -> v.length != 1024)) {
        throw new IllegalStateException("Embedding 批次返回数量或维度不符");
      }
      transactions.run(() -> {
        if (!indexes.lockLease(job)) return;
        indexes.saveBatch(job, chunks, embeddings);
        indexes.release(job, false);
      });
    } catch (Exception ex) {
      indexes.release(job, true);
      log.warn("向量索引重建失败，当前模型继续提供服务: provider={}", job.provider(), ErrorLogSanitizer.forLogging(ex));
    }
  }
}
