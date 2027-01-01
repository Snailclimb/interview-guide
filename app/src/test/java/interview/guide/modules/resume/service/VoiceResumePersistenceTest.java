package interview.guide.modules.resume.service;

import interview.guide.common.model.AsyncTaskStatus;
import interview.guide.common.transaction.TransactionalExecutor;
import interview.guide.infrastructure.file.FileStorageService;
import interview.guide.infrastructure.mapper.ResumeMapper;
import interview.guide.modules.auth.model.UserAccountEntity;
import interview.guide.modules.interview.model.InterviewSessionEntity;
import interview.guide.modules.interview.service.InterviewPersistenceService;
import interview.guide.modules.interview.service.InterviewSessionService;
import interview.guide.modules.resume.model.ResumeEntity;
import interview.guide.modules.resume.repository.ResumeRepository;
import interview.guide.modules.voiceinterview.config.VoiceInterviewProperties;
import interview.guide.modules.voiceinterview.listener.VoiceEvaluateStreamProducer;
import interview.guide.modules.voiceinterview.model.VoiceInterviewEvaluationEntity;
import interview.guide.modules.voiceinterview.model.VoiceInterviewMessageEntity;
import interview.guide.modules.voiceinterview.model.VoiceInterviewSessionEntity;
import interview.guide.modules.voiceinterview.model.VoiceInterviewSessionEntity.InterviewPhase;
import interview.guide.modules.voiceinterview.model.VoiceInterviewSessionStatus;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewEvaluationRepository;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewMessageRepository;
import interview.guide.modules.voiceinterview.repository.VoiceInterviewSessionRepository;
import interview.guide.modules.voiceinterview.service.VoiceInterviewService;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = VoiceResumePersistenceTest.Config.class,
    properties = "spring.datasource.url=jdbc:h2:mem:voice-resume;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@Transactional
@DisplayName("简历与语音面试归属和评分（H2）")
class VoiceResumePersistenceTest {
  @ImportAutoConfiguration({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
  @EnableTransactionManagement
  @EntityScan(basePackageClasses = {ResumeEntity.class, InterviewSessionEntity.class,
      VoiceInterviewSessionEntity.class, UserAccountEntity.class})
  @EnableJpaRepositories(basePackageClasses = {ResumeRepository.class, VoiceInterviewSessionRepository.class})
  @Import({ResumePersistenceService.class, ResumeDeleteService.class,
      TransactionalExecutor.class, VoiceInterviewService.class})
  static class Config {}

  @Autowired private EntityManager em;
  @Autowired private VoiceInterviewService voice;
  @Autowired private ResumeDeleteService deletion;
  @Autowired private VoiceInterviewSessionRepository sessions;
  @Autowired private VoiceInterviewEvaluationRepository evaluations;
  @Autowired private VoiceInterviewMessageRepository messages;
  @MockitoBean private InterviewPersistenceService textPersistence;
  @MockitoBean private InterviewSessionService textSessions;
  @MockitoBean private FileStorageService storage;
  @MockitoBean private ResumeMapper mapper;
  @MockitoBean private ObjectMapper json;
  @MockitoBean private VoiceInterviewProperties properties;
  @MockitoBean private VoiceEvaluateStreamProducer producer;
  @MockitoBean private RedissonClient redis;

  @Test
  @DisplayName("删除简历一并删除本人的关联语音会话、对话、摘要与评估，保留其他会话")
  void deletesOnlyOwnedLinkedVoiceData() {
    ResumeEntity resume = new ResumeEntity();
    resume.setUserId(2L);
    resume.setOriginalFilename("test.txt");
    resume.setFileHash("test");
    em.persist(resume);
    Long first = session(2L, resume.getId(), 42);
    Long second = session(2L, resume.getId(), null);
    var active = sessions.findById(second).orElseThrow();
    active.setStatus(VoiceInterviewSessionStatus.IN_PROGRESS);
    active.setEvaluateStatus(null);
    active.setCurrentPhase(InterviewPhase.INTRO);
    Long generic = session(2L, null, 73);
    Long other = session(3L, resume.getId(), 91);
    messages.save(VoiceInterviewMessageEntity.builder().sessionId(first)
        .messageType(VoiceInterviewMessageEntity.MESSAGE_TYPE_SUMMARY).build());
    em.flush();
    em.clear();

    assertThat(voice.findSessionAccess(List.of(second))).containsKey(second);
    deletion.deleteResume(2L, resume.getId());
    em.flush();
    em.clear();

    assertThat(sessions.findAll()).extracting("id").containsExactlyInAnyOrder(generic, other);
    assertThat(messages.findAll()).extracting("sessionId").containsExactlyInAnyOrder(generic, other);
    assertThat(evaluations.findAll()).extracting("sessionId").containsExactlyInAnyOrder(generic, other);
    assertThat(voice.findSessionAccess(List.of(first, second))).isEmpty();
  }

  @Test
  @DisplayName("已删除会话即使有残留 Redis 缓存也不能写入迟到的语音消息")
  void ignoresLateMessageAfterDeletion() {
    RBucket<VoiceInterviewSessionEntity> bucket = mock();
    when(redis.<VoiceInterviewSessionEntity>getBucket(anyString())).thenReturn(bucket);
    when(bucket.get()).thenReturn(VoiceInterviewSessionEntity.builder().id(999L).build());

    voice.saveMessage(999L, null, "迟到的回复");

    assertThat(messages.countBySessionId(999L)).isZero();
  }

  @Test
  @DisplayName("仅批量读取本人的语音评分，正确区分有效分、零分、空分")
  void listsScoresWithoutPerSessionQueries() {
    Long scored = session(2L, null, 42);
    Long zero = session(2L, null, 0);
    Long empty = session(2L, null, null);
    session(3L, null, 91);
    em.flush();
    em.clear();
    var stats = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
    stats.setStatisticsEnabled(true);
    stats.clear();

    assertThat(voice.getAllSessions(2L, "COMPLETED")).extracting("sessionId", "overallScore")
        .containsExactlyInAnyOrder(tuple(scored, 42), tuple(zero, 0), tuple(empty, null));
    assertThat(stats.getPrepareStatementCount()).isLessThanOrEqualTo(3L);
  }

  private Long session(Long userId, Long resumeId, Integer score) {
    Long id = sessions.save(VoiceInterviewSessionEntity.builder().userId(userId).resumeId(resumeId)
        .roleType("java").currentPhase(InterviewPhase.COMPLETED)
        .status(VoiceInterviewSessionStatus.COMPLETED).evaluateStatus(AsyncTaskStatus.COMPLETED)
        .build()).getId();
    messages.save(VoiceInterviewMessageEntity.builder().sessionId(id).messageType("DIALOGUE").build());
    evaluations.save(VoiceInterviewEvaluationEntity.builder().sessionId(id).overallScore(score).build());
    return id;
  }
}
