package interview.guide.modules.knowledgebase.service;

import interview.guide.modules.knowledgebase.model.KnowledgeBaseEntity;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseQuestionEntity;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseQuestionStatus;
import interview.guide.modules.knowledgebase.model.QuestionGenStatus;
import interview.guide.modules.knowledgebase.model.QuestionGenerationConfig;
import interview.guide.modules.knowledgebase.model.VectorStatus;
import interview.guide.modules.knowledgebase.repository.KnowledgeBaseQuestionRepository;
import interview.guide.modules.knowledgebase.repository.KnowledgeBaseRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(classes = QuestionGenerationTransactionTest.Config.class,
    properties = "spring.datasource.url=jdbc:h2:mem:question-claims;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
class QuestionGenerationTransactionTest {
  @ImportAutoConfiguration({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
  @EnableTransactionManagement
  @EntityScan(basePackageClasses = KnowledgeBaseEntity.class)
  @EnableJpaRepositories(basePackageClasses = KnowledgeBaseRepository.class)
  @Import(QuestionGenerationStateService.class)
  static class Config {
    @Bean
    ObjectMapper objectMapper() {
      return new ObjectMapper();
    }
  }

  @Autowired private QuestionGenerationStateService state;
  @Autowired private PlatformTransactionManager transactions;
  @Autowired private KnowledgeBaseRepository libraries;
  @Autowired private KnowledgeBaseQuestionRepository questions;

  @Test
  @DisplayName("重领后旧执行先提交无效，新执行写入失败回滚旧草稿，成功后仅替换草稿")
  void onlyReclaimedOwnerMayReplaceDrafts() {
    var kb = new KnowledgeBaseEntity();
    kb.setName("演练附件");
    kb.setFileHash("test-hash");
    kb.setOriginalFilename("test.txt");
    kb.setVectorStatus(VectorStatus.COMPLETED);
    libraries.save(kb);
    Long id = kb.getId();
    questions.saveAll(List.of(question(kb, "旧草稿", KnowledgeBaseQuestionStatus.DRAFT),
        question(kb, "已审核", KnowledgeBaseQuestionStatus.ACTIVE),
        question(kb, "已归档", KnowledgeBaseQuestionStatus.ARCHIVED)));
    String task = state.createTask(id, new QuestionGenerationConfig("junior", 1, 0, 1, null))
        .questionGenTaskId();
    assertThat(state.tryMarkProcessing(id, task, "A")).isTrue();
    var overdue = libraries.findById(id).orElseThrow();
    overdue.setQuestionGenUpdatedAt(LocalDateTime.now().minusMinutes(21));
    libraries.save(overdue);
    // 一个更新分类的事务已经读到了 A；它在 B 领取后提交也不能复活 A。
    new TransactionTemplate(transactions).executeWithoutResult(outer -> {
      var metadata = libraries.findById(id).orElseThrow();
      var takeover = new TransactionTemplate(transactions);
      takeover.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
      takeover.executeWithoutResult(inner -> {
        assertThat(state.resetStaleProcessing(id, task, LocalDateTime.now().minusMinutes(20))).isTrue();
        assertThat(state.tryMarkProcessing(id, task, "B")).isTrue();
      });
      metadata.setCategory("归档演练");
    });

    var fresh = question(kb, "新题", KnowledgeBaseQuestionStatus.DRAFT);
    assertThat(state.replaceQuestionsAndComplete(id, task, "A", List.of(fresh), 0)).isFalse();
    assertThat(state.resetForRetry(id, task, "A")).isFalse();
    assertThat(state.markFailed(id, task, "A")).isFalse();
    assertThatThrownBy(() -> state.replaceQuestionsAndComplete(id, task, "B",
        List.of(question(kb, null, KnowledgeBaseQuestionStatus.DRAFT)), 0))
        .isInstanceOf(DataIntegrityViolationException.class);
    assertThat(contents(id)).containsExactlyInAnyOrder("旧草稿", "已审核", "已归档");
    assertThat(state.getStatus(id).questionGenStatus()).isEqualTo(QuestionGenStatus.PROCESSING);
    assertThat(state.replaceQuestionsAndComplete(id, task, "B", List.of(fresh), 0)).isTrue();
    assertThat(contents(id)).containsExactlyInAnyOrder("新题", "已审核", "已归档");
    assertThat(state.getStatus(id).questionGenStatus()).isEqualTo(QuestionGenStatus.COMPLETED);
  }

  private List<String> contents(Long id) {
    return questions.findByKnowledgeBase_IdOrderByUpdatedAtDesc(id).stream()
        .map(KnowledgeBaseQuestionEntity::getQuestion).toList();
  }

  private KnowledgeBaseQuestionEntity question(KnowledgeBaseEntity kb, String text,
                                               KnowledgeBaseQuestionStatus status) {
    var question = new KnowledgeBaseQuestionEntity();
    question.setKnowledgeBase(kb);
    question.setQuestion(text);
    question.setStatus(status);
    return question;
  }
}
