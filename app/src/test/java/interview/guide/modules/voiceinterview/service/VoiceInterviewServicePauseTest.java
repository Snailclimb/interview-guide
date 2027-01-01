package interview.guide.modules.voiceinterview.service;

import interview.guide.modules.voiceinterview.listener.VoiceEvaluateStreamProducer;
import interview.guide.modules.voiceinterview.model.VoiceInterviewSessionEntity;
import interview.guide.modules.voiceinterview.model.VoiceInterviewSessionStatus;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewMessageRepository;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewSessionRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("语音面试断线后的暂停与恢复")
class VoiceInterviewServicePauseTest {
  @Mock private VoiceInterviewSessionRepository sessions;
  @Mock private VoiceInterviewMessageRepository messages;
  @Mock private RedissonClient redis;
  @Mock private RBucket<VoiceInterviewSessionEntity> cache;
  @Mock private VoiceEvaluateStreamProducer producer;
  @InjectMocks private VoiceInterviewService service;

  private final VoiceInterviewSessionEntity session = VoiceInterviewSessionEntity.builder()
      .id(42L).userId(7L).currentPhase(VoiceInterviewSessionEntity.InterviewPhase.TECH).build();

  @Test
  @DisplayName("宽限期内退出登录仅暂停一次，本人恢复后保留阶段且不投递评估")
  void pausesOnceAndResumesWithoutEvaluation() {
    when(sessions.findByIdForUpdate(42L)).thenReturn(Optional.of(session));
    when(sessions.findByIdAndUserId(42L, 7L)).thenReturn(Optional.of(session));
    when(sessions.save(session)).thenReturn(session);
    when(redis.<VoiceInterviewSessionEntity>getBucket(anyString())).thenReturn(cache);
    var disconnectedAt = LocalDateTime.now().minusSeconds(10);

    service.pauseAfterDisconnect(7L, 42L, disconnectedAt);
    service.pauseAfterDisconnect(7L, 42L, disconnectedAt);
    assertThat(session.getStatus()).isEqualTo(VoiceInterviewSessionStatus.PAUSED);
    verify(cache).delete();

    var resumed = service.resumeSession(7L, 42L);
    assertThat(resumed.getCurrentPhase()).isEqualTo("TECH");
    service.pauseAfterDisconnect(7L, 42L, disconnectedAt);
    service.endSessionIfInProgress(7L, 42L, disconnectedAt);
    assertThat(session.getStatus()).isEqualTo(VoiceInterviewSessionStatus.IN_PROGRESS);
    assertThat(session.getEndTime()).isNull();
    verifyNoInteractions(producer);
  }

  @Test
  @DisplayName("旧断线任务不能暂停其他账号的面试")
  void ignoresDifferentOwner() {
    when(sessions.findByIdForUpdate(42L)).thenReturn(Optional.of(session));
    service.pauseAfterDisconnect(8L, 42L, LocalDateTime.now());
    assertThat(session.getStatus()).isEqualTo(VoiceInterviewSessionStatus.IN_PROGRESS);
    verify(sessions, never()).save(session);
    verifyNoInteractions(producer, redis);
  }
}
