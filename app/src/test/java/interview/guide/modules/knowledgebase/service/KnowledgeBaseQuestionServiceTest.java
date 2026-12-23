package interview.guide.modules.knowledgebase.service;

import interview.guide.common.exception.BusinessException;
import interview.guide.modules.knowledgebase.listener.QuestionGenStreamProducer;
import interview.guide.modules.knowledgebase.model.CreateKnowledgeBaseQuestionRequest;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseEntity;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseQuestionDTO;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseQuestionEntity;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseQuestionFollowUpDTO;
import interview.guide.modules.knowledgebase.model.KnowledgeBaseQuestionStatus;
import interview.guide.modules.knowledgebase.model.UpdateKnowledgeBaseQuestionRequest;
import interview.guide.modules.knowledgebase.repository.KnowledgeBaseQuestionRepository;
import interview.guide.modules.knowledgebase.repository.KnowledgeBaseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KnowledgeBaseQuestionServiceTest {

  @Mock
  private KnowledgeBaseRepository knowledgeBaseRepository;
  @Mock
  private KnowledgeBaseQuestionRepository questionRepository;
  @Mock
  private QuestionGenStreamProducer questionGenStreamProducer;
  @Mock
  private QuestionGenerationStateService questionGenerationStateService;

  private final ObjectMapper objectMapper = new ObjectMapper();
  private KnowledgeBaseQuestionService service;

  @BeforeEach
  void setUp() {
    service = new KnowledgeBaseQuestionService(
        knowledgeBaseRepository,
        questionRepository,
        objectMapper,
        questionGenStreamProducer,
        questionGenerationStateService
    );
  }

  @Nested
  @DisplayName("listQuestions 筛选")
  class ListFiltering {

    @Test
    @DisplayName("按 category 筛选时只返回该方向的题")
    void shouldFilterByCategory() {
      KnowledgeBaseQuestionEntity redis = entity("Redis 主问题", "Redis");
      KnowledgeBaseQuestionEntity jvm = entity("JVM 主问题", "JVM");
      when(questionRepository.findByKnowledgeBase_IdOrderByUpdatedAtDesc(1L))
          .thenReturn(List.of(redis, jvm));

      List<KnowledgeBaseQuestionDTO> result =
          service.listQuestions(1L, null, "Redis", null, null);

      assertThat(result).hasSize(1);
      assertThat(result.get(0).category()).isEqualTo("Redis");
    }

    @Test
    @DisplayName("category 为空白时返回全部")
    void shouldReturnAllWhenCategoryIsBlank() {
      when(questionRepository.findByKnowledgeBase_IdOrderByUpdatedAtDesc(1L))
          .thenReturn(List.of(entity("Q1", "JVM"), entity("Q2", "Redis")));

      List<KnowledgeBaseQuestionDTO> result =
          service.listQuestions(1L, null, "  ", null, null);

      assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("兼容字符串数组格式的历史追问")
    void shouldReadLegacyStringFollowUps() throws Exception {
      KnowledgeBaseQuestionEntity question = entity("Q1", "JVM");
      question.setFollowUpsJson(objectMapper.writeValueAsString(List.of("追问1")));
      when(questionRepository.findByKnowledgeBase_IdOrderByUpdatedAtDesc(1L))
          .thenReturn(List.of(question));

      List<KnowledgeBaseQuestionDTO> result =
          service.listQuestions(1L, null, null, null, null);

      assertThat(result.get(0).followUps()).hasSize(1);
      assertThat(result.get(0).followUps().get(0).question()).isEqualTo("追问1");
    }
  }

  @Test
  @DisplayName("创建时直接启用也会校验追问；同样内容可先存为草稿")
  void validatesActiveCreationButAllowsDraft() {
    var kb = new KnowledgeBaseEntity();
    when(knowledgeBaseRepository.findById(1L)).thenReturn(Optional.of(kb));
    for (var status : List.of(KnowledgeBaseQuestionStatus.DRAFT, KnowledgeBaseQuestionStatus.ACTIVE)) {
      var request = new CreateKnowledgeBaseQuestionRequest("mid", null, "附件", "哪天到期？",
          null, "第十四天", List.of("14 天"), "保留期限：100 分",
          List.of(new KnowledgeBaseQuestionFollowUpDTO("通知谁？")), null, status);
      if (status == KnowledgeBaseQuestionStatus.ACTIVE) {
        assertThatThrownBy(() -> service.createQuestion(1L, request))
            .isInstanceOf(BusinessException.class).hasMessageContaining("第 1 个追问");
      } else {
        when(questionRepository.save(any()))
            .thenAnswer(inv -> inv.getArgument(0));
        assertThat(service.createQuestion(1L, request).status()).isEqualTo(status);
      }
    }
  }

  @Test
  @DisplayName("状态入口拒绝十分制，编辑已启用题也不能清除参考答案")
  void validatesStatusAndActiveEdits() {
    var question = entity("哪天到期？", "附件");
    question.setKeyPointsJson("[\"期限\"]");
    question.setReferenceAnswer("十四天");
    question.setScoringRubric("期限：10 分");
    when(questionRepository.findById(1L)).thenReturn(Optional.of(question));
    assertThatThrownBy(() -> service.updateStatus(1L, KnowledgeBaseQuestionStatus.ACTIVE))
        .isInstanceOf(BusinessException.class).hasMessageContaining("合计 100 分");

    question.setStatus(KnowledgeBaseQuestionStatus.ACTIVE);
    question.setScoringRubric("期限：100 分");
    var edit = new UpdateKnowledgeBaseQuestionRequest(null, null, null, null, null,
        "  ", null, null, null, null, null);
    assertThatThrownBy(() -> service.updateQuestion(1L, edit))
        .isInstanceOf(BusinessException.class).hasMessageContaining("参考答案");
  }

  @Test
  @DisplayName("主问题和追问逐题验证分值，不能将两题凑成百分")
  void validatesFollowUpWeightsIndependently() {
    var question = entity("哪天到期？", "附件");
    question.setKeyPointsJson("[\"期限\"]");
    question.setReferenceAnswer("十四天");
    question.setScoringRubric("起算日：50 分；期限：50 分；");
    var followUp = new KnowledgeBaseQuestionFollowUpDTO("通知谁？", "上传人", List.of("上传人"), "对象：110 分");
    question.setFollowUpsJson(objectMapper.writeValueAsString(List.of(followUp)));
    when(questionRepository.findById(1L)).thenReturn(Optional.of(question));
    assertThatThrownBy(() -> service.updateStatus(1L, KnowledgeBaseQuestionStatus.ACTIVE))
        .isInstanceOf(BusinessException.class).hasMessageContaining("第 1 个追问").hasMessageContaining("100 分");
  }

  private KnowledgeBaseQuestionEntity entity(String question, String category) {
    KnowledgeBaseEntity kb = new KnowledgeBaseEntity();
    kb.setId(1L);
    kb.setName("Spring Boot 实战");
    KnowledgeBaseQuestionEntity entity = new KnowledgeBaseQuestionEntity();
    entity.setKnowledgeBase(kb);
    entity.setSkillId(KnowledgeBaseQuestionEntity.DEFAULT_SKILL_ID);
    entity.setDifficulty("mid");
    entity.setCategory(category);
    entity.setQuestion(question);
    entity.setStatus(KnowledgeBaseQuestionStatus.DRAFT);
    return entity;
  }

}
