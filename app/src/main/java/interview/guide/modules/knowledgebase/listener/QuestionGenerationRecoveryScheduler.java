package interview.guide.modules.knowledgebase.listener;

import interview.guide.modules.knowledgebase.model.KnowledgeBaseEntity;
import interview.guide.modules.knowledgebase.model.QuestionGenStatus;
import interview.guide.modules.knowledgebase.repository.KnowledgeBaseRepository;
import interview.guide.modules.knowledgebase.service.QuestionGenerationStateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 恢复未成功投递或执行节点异常退出的题目生成任务。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class QuestionGenerationRecoveryScheduler {

  private static final long QUEUED_STALE_MINUTES = 2;
  private static final long PROCESSING_STALE_MINUTES = 20;

  private final KnowledgeBaseRepository knowledgeBaseRepository;
  private final QuestionGenerationStateService stateService;
  private final QuestionGenStreamProducer producer;

  @Scheduled(fixedDelay = 60_000, initialDelay = 60_000)
  public void recoverStaleTasks() {
    LocalDateTime now = LocalDateTime.now();
    recover(QuestionGenStatus.QUEUED, now.minusMinutes(QUEUED_STALE_MINUTES));
    recover(QuestionGenStatus.PROCESSING, now.minusMinutes(PROCESSING_STALE_MINUTES));
  }

  private void recover(QuestionGenStatus status, LocalDateTime threshold) {
    List<KnowledgeBaseEntity> tasks = knowledgeBaseRepository
        .findStaleQuestionGenerationTasks(status, threshold);
    for (KnowledgeBaseEntity task : tasks) {
      String taskId = task.getQuestionGenTaskId();
      if (taskId == null) {
        continue;
      }
      var retry = stateService.recoverIfStale(task.getId(), taskId, status, threshold);
      if (retry.isPresent() && producer.sendGenerateTask(task.getId(), taskId, retry.getAsInt())) {
        log.info("补投题目生成任务: kbId={}, taskId={}, status={}, retryCount={}",
            task.getId(), taskId, status, retry.getAsInt());
      }
    }
  }
}
