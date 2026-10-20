package interview.guide.rag;

import interview.guide.modules.knowledgebase.model.KnowledgeBaseEntity;
import interview.guide.common.ai.LlmProviderRegistry;
import interview.guide.modules.knowledgebase.model.VectorStatus;
import interview.guide.modules.knowledgebase.repository.KnowledgeBaseRepository;
import interview.guide.modules.knowledgebase.service.KnowledgeBaseQueryService;
import interview.guide.modules.knowledgebase.service.KnowledgeBaseQueryProperties;
import interview.guide.modules.knowledgebase.service.KnowledgeBaseVectorService;
import interview.guide.modules.knowledgebase.service.KnowledgeBaseVectorProperties;
import interview.guide.modules.knowledgebase.service.RagQueryExecution;
import interview.guide.modules.knowledgebase.service.RagRefusalDetector;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

/**
 * RAG 测评（P1-01）。
 *
 * <p>运行方式见 app/src/test/resources/rag-eval/README.md：
 * <pre>RUN_RAG_EVAL=true REDIS_DATABASE=1 ./gradlew :app:ragEvaluation --no-daemon</pre>
 *
 * <p>双保险：rag-eval 标签（普通 :app:test 排除）+ RUN_RAG_EVAL 环境变量。
 * 环境使用独立可销毁的 PostgreSQL 逻辑库 interview_guide_rag_eval，不触碰开发库。
 */
@Import(RagEvaluationTest.ExperimentConfiguration.class)
@Tag("rag-eval")
@EnabledIfEnvironmentVariable(named = "RUN_RAG_EVAL", matches = "true")
@ActiveProfiles("rag-eval")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RagEvaluationTest {

  private static final String EVAL_DB = "interview_guide_rag_eval";
  private static final String DATASET = System.getenv().getOrDefault("RAG_EVAL_DATASET_FILE",
      RagEvalDataset.resourceName(System.getenv().getOrDefault("RAG_EVAL_DATASET", "v1")));
  private static final String REPORT_DIR =
      System.getProperty("ragEval.reportDir", "build/reports/rag-eval");
  private static final String RUN_ID =
      RagEvalRunId.forTag(System.getenv().getOrDefault("RAG_EVAL_RUN_TAG", "baseline"));

  private static String evalDbUrl;
  private static String sourceDbUrl;
  private static RagEvalIsolation isolation;
  private static RagEvalIsolation.Target target;
  private static RagEvalModelOptions modelOptions;
  private static RagEvalSelection selection;
  private static Map<String, Object> provenance;
  private static Map<String, Object> experiment = Map.of();
  private static String startedAt;
  private static Duration generationTimeout = Duration.ofSeconds(120);

  @TestConfiguration(proxyBeanMethods = false)
  static class ExperimentConfiguration {
    @Bean
    @Primary
    KnowledgeBaseVectorProperties evaluationVectorProperties(
        @Qualifier("knowledgeBaseVectorProperties") KnowledgeBaseVectorProperties base, Environment environment) {
      return RagEvalSplitter.configure(base, environment.getProperty("RAG_EVAL_SPLITTER", "production"));
    }
  }

  @MockitoSpyBean(name = "embeddingModel")
  private EmbeddingModel embeddingModel;
  @MockitoSpyBean
  private LlmProviderRegistry providerRegistry;
  private final RagCandidateAudit candidateAudit = new RagCandidateAudit();
  private final Map<String, List<RagCandidateAudit.Chunk>> retrievalCorpus = new LinkedHashMap<>();

  @BeforeEach
  void installEvaluationInstrumentation() {
    doAnswer(invocation -> {
      float[] vector = (float[]) invocation.callRealMethod();
      candidateAudit.capture(invocation.getArgument(0), vector);
      return vector;
    }).when(embeddingModel).embed(anyString());
    if (modelOptions != null) {
      doAnswer(invocation -> modelOptions.apply((ChatClient) invocation.callRealMethod()))
          .when(providerRegistry).getPlainChatClient();
    }
  }

  @Autowired
  private KnowledgeBaseRepository knowledgeBaseRepository;
  @Autowired
  private KnowledgeBaseVectorService vectorService;
  @Autowired
  private KnowledgeBaseQueryService queryService;
  @Autowired
  private KnowledgeBaseQueryProperties queryProperties;
  @Autowired
  private KnowledgeBaseVectorProperties vectorProperties;

  private final ObjectMapper objectMapper = new ObjectMapper();
  private final Map<String, Long> fixtureKbIds = new HashMap<>();

  @DynamicPropertySource
  static void datasource(DynamicPropertyRegistry registry) {
    if (evalDbUrl != null) {
      registry.add("spring.datasource.url", () -> evalDbUrl);
    }
  }

  @BeforeAll
  static void recreateDatabase() throws IOException {
    // 数据与参数错误在任何数据库操作和付费调用之前失败。
    startedAt = Instant.now().toString();
    selection = RagEvalSelection.fromEnvironment(DATASET);
    generationTimeout = RagEvalGeneration.timeout(System.getenv("RAG_EVAL_GENERATION_TIMEOUT_SECONDS"));
    provenance = RagEvalProvenance.snapshot();
    String experimentFile = System.getenv("RAG_EVAL_EXPERIMENT_FILE");
    if (experimentFile != null) {
      experiment = RagEvalComparison.read(experimentFile);
      if (!"rag-experiment-v1".equals(experiment.get("schemaVersion"))
          || !(experiment.get("changes") instanceof Map<?, ?>)
          || !Instant.parse((String) experiment.get("createdAt"))
              .isBefore(Instant.parse(startedAt))) {
        throw new IllegalArgumentException("实验声明必须在运行前创建，包含 changes 与正确 schemaVersion");
      }
    }
    target = RagEvalIsolation.target(System.getenv());
    RagEvalSplitter.validate(System.getenv().getOrDefault("RAG_EVAL_SPLITTER", "production"));
    String optionsFile = System.getenv("RAG_EVAL_MODEL_OPTIONS_FILE");
    modelOptions = optionsFile == null ? null : RagEvalModelOptions.from(RagEvalComparison.read(optionsFile));
    evalDbUrl = target.databaseUrl(EVAL_DB);
    sourceDbUrl = target.databaseUrl(target.sourceDatabase());
    try {
      isolation = RagEvalIsolation.open(target, env("POSTGRES_USER", "postgres"), env("POSTGRES_PASSWORD", "123456"));
      isolation.recreate();
    } catch (Exception e) {
      if (isolation != null) {
        try {
          isolation.close();
        } catch (Exception cleanup) {
          e.addSuppressed(cleanup);
        } finally {
          isolation = null;
        }
      }
      RagEvalReportWriter.writeHarnessError(Path.of(REPORT_DIR), RUN_ID, "ISOLATION", e.getClass().getSimpleName());
      fail("RAG 独立环境初始化失败；未持锁时不会重建评测库", e);
    }
  }

  @AfterAll
  static void dropDatabase() throws Exception {
    if (isolation != null) {
      try {
        isolation.close();
      } finally {
        isolation = null;
      }
    }
  }

  @Test
  void runEvaluation() {
    Map<String, Object> report = new LinkedHashMap<>();
    try {
      report = executeWithStages();
      RagEvalReportWriter.write(Path.of(REPORT_DIR), RUN_ID, report);
    } catch (Exception e) {
      String stage = e instanceof HarnessStageException h ? h.stage : "UNKNOWN";
      RagEvalReportWriter.writeHarnessError(Path.of(REPORT_DIR), RUN_ID, stage,
          e.getClass().getSimpleName() + ": " + e.getMessage());
      fail("RAG 测评在阶段 " + stage + " 失败：" + e.getMessage()
          + "，错误报告见 " + REPORT_DIR + "/" + RUN_ID + ".json");
    }
    RagEvalMetrics.requireSuccessfulExecution(RagRejectionReview.samples(report));
  }

  private Map<String, Object> executeWithStages() throws Exception {
    List<RagEvalSample> samples = stage("DATASET_LOAD", this::loadSamplesChecked);
    Map<String, String> fixtureContents = stage("FIXTURE_LOAD", () -> loadFixtures(samples));
    stageRun("PROVIDER_SETUP", this::seedProvidersFromSourceDatabase);
    Map<String, Integer> chunkCounts = stage("VECTORIZATION", () -> vectorizeFixtures(fixtureContents));

    stageRun("CANDIDATE_CORPUS", this::loadRetrievalCorpus);

    List<Map<String, Object>> sampleResults = new ArrayList<>();
    List<Map<String, Object>> badCases = new ArrayList<>();
    List<Map<String, Object>> faithfulnessReview = new ArrayList<>();
    for (RagEvalSample sample : samples) {
      sampleResults.add(evaluateSample(sample, faithfulnessReview, badCases));
    }
    final List<Map<String, Object>> results = sampleResults;
    final List<Map<String, Object>> bad = badCases;
    final List<Map<String, Object>> faith = faithfulnessReview;
    return stage("REPORT", () -> buildReport(samples, results, bad, faith, chunkCounts));
  }

  private interface StageSupplier<T> {
    T get() throws Exception;
  }

  private interface StageRunnable {
    void run() throws Exception;
  }

  private <T> T stage(String name, StageSupplier<T> supplier) throws Exception {
    try {
      return supplier.get();
    } catch (Exception e) {
      throw new HarnessStageException(name, e);
    }
  }

  private void stageRun(String name, StageRunnable runnable) throws Exception {
    try {
      runnable.run();
    } catch (Exception e) {
      throw new HarnessStageException(name, e);
    }
  }

  private static final class HarnessStageException extends RuntimeException {
    final String stage;

    HarnessStageException(String stage, Exception cause) {
      super(stage + ": " + cause.getMessage(), cause);
      this.stage = stage;
    }
  }

  private List<RagEvalSample> loadSamplesChecked() throws IOException {
    return loadSamples();
  }

  // ========== 样本执行 ==========

  private Map<String, Object> evaluateSample(RagEvalSample sample,
                                             List<Map<String, Object>> faithfulnessReview,
                                             List<Map<String, Object>> badCases) {
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("id", sample.id());
    result.put("split", sample.split());
    result.put("tags", sample.tags());
    result.put("question", sample.question());
    result.put("history", sample.history());
    result.put("fixture", sample.fixture());
    result.put("expectedEvidence", sample.expectedEvidence());
    result.put("shouldReject", sample.shouldReject());
    result.put("evaluateGeneration", sample.evaluateGeneration());
    if (!sample.assessment().isEmpty()) {
      result.put("assessment", sample.assessment());
    }
    clearQualityFields(result);
    long totalStart = System.nanoTime();
    RagQueryExecution observed = null;
    candidateAudit.begin();
    try {
      Long kbId = fixtureKbIds.get(sample.fixture());
      if (kbId == null) {
        throw new IllegalStateException("fixture 未向量化: " + sample.fixture());
      }
      List<Message> history = toMessages(sample.history());

      RagQueryExecution execution;
      if (sample.evaluateGeneration()) {
        List<RagQueryExecution> trace = new ArrayList<>();
        RagEvalGeneration.withinDeadline(queryService
            .answerQuestionStream(List.of(kbId), sample.question(), history, trace::add), generationTimeout)
            .blockLast();
        if (trace.size() != 1) {
          throw new IllegalStateException("生成必须产生且仅产生一个执行终态，实际为 " + trace.size());
        }
        execution = trace.getFirst();
      } else {
        execution = queryService.retrieveOnly(List.of(kbId), sample.question(), history);
      }

      observed = execution;
      result.put("outcome", execution.outcome());
      result.put("rewrittenQuestion", execution.rewrittenQuestion());
      result.put("attemptedQueries", execution.attemptedQueries());
      result.put("resolvedTopK", execution.resolvedTopK());
      result.put("resolvedMinScore", execution.resolvedMinScore());
      result.put("answer", execution.answer());
      result.put("retrievedDocs", execution.retrievedDocs().stream()
          .map(d -> Map.of(
              "rank", d.rank(),
              "score", d.score() != null ? d.score() : -1.0,
              "text", d.text() != null ? d.text() : "",
              "excerpt", excerpt(d.text(), 200),
              "contentHash", sha256Quiet(d.text())))
          .toList());
      result.put("rewriteMs", execution.rewriteDurationMs());
      result.put("retrievalMs", execution.retrievalDurationMs());
      result.put("generationMs", execution.generationDurationMs());
      result.put("totalMs", (System.nanoTime() - totalStart) / 1_000_000);
      if (!RagEvalMetrics.isSuccessful(result)) {
        result.put("error", "执行未成功完成，outcome=" + execution.outcome());
        badCases.add(badCase(sample, "EXECUTION_FAILURE", (String) result.get("error"), result));
        return result;
      }
      if (sample.evaluateGeneration()
          && (execution.answer() == null || execution.answer().isBlank())) {
        throw new IllegalStateException("成功生成的执行轨迹缺少答案");
      }

      List<String> hitEvidenceIds = new ArrayList<>();
      Integer firstHitRank = null;
      List<String> docTexts = execution.retrievedDocs().stream()
          .map(RagQueryExecution.RetrievedDoc::text).toList();
      for (RagEvalSample.Evidence evidence : sample.expectedEvidence()) {
        String normalizedEvidence = RagEvalSample.normalize(evidence.text());
        for (int i = 0; i < docTexts.size(); i++) {
          if (docTexts.get(i) != null
              && RagEvalSample.normalize(docTexts.get(i)).contains(normalizedEvidence)) {
            hitEvidenceIds.add(evidence.id());
            if (firstHitRank == null || i + 1 < firstHitRank) {
              firstHitRank = i + 1;
            }
            break;
          }
        }
      }
      boolean hit = !hitEvidenceIds.isEmpty() && !sample.expectedEvidence().isEmpty();
      double evidenceRecall = sample.expectedEvidence().isEmpty() ? 1.0
          : (double) hitEvidenceIds.size() / sample.expectedEvidence().size();
      Boolean businessRejected = sample.evaluateGeneration()
          ? "NO_RESULT".equals(execution.outcome()) : null;

      if (sample.evaluateGeneration() && !RagEvalDataset.expectedReject(result)) {
        faithfulnessReview.add(faithfulnessEntry(sample, execution));
      }

      result.put("hit", hit);
      result.put("hitEvidenceIds", hitEvidenceIds);
      result.put("firstHitRank", firstHitRank);
      result.put("evidenceRecall", evidenceRecall);
      result.put("businessRejected", businessRejected);
      if (sample.evaluateGeneration()) {
        result.put("semanticRejectionReview", RagRejectionReview.pending(result));
      }

      collectBadCase(sample, result, firstHitRank, evidenceRecall, businessRejected, badCases);
      return result;
    } catch (Exception e) {
      result.put("outcome", "HARNESS_ERROR");
      clearQualityFields(result);
      result.put("error", e.getClass().getSimpleName() + ": " + e.getMessage());
      result.put("totalMs", (System.nanoTime() - totalStart) / 1_000_000);
      badCases.add(badCase(sample, "HARNESS_ERROR",
          e.getClass().getSimpleName() + ": " + e.getMessage(), result));
      return result;
    } finally {
      List<RagCandidateAudit.Query> captured = candidateAudit.end();
      long auditStart = System.nanoTime();
      try {
        if (observed == null) {
          result.put("candidateAudit", Map.of("status", "INCOMPLETE", "reason", "未取得生产执行轨迹"));
        } else {
          result.put("candidateAudit", RagCandidateAudit.analyze(retrievalCorpus.get(sample.fixture()), captured,
              observed, sample.expectedEvidence()));
        }
      } catch (RuntimeException e) {
        // 诊断失败不篡改已经观测到的业务终态；单独阻止证据完整性验收。
        result.put("candidateAudit", Map.of("status", "INCOMPLETE", "reason", e.getClass().getSimpleName()));
      }
      result.put("candidateAuditMs", (System.nanoTime() - auditStart) / 1_000_000);
    }
  }

  private void clearQualityFields(Map<String, Object> result) {
    result.put("hit", null);
    result.put("hitEvidenceIds", List.of());
    result.put("firstHitRank", null);
    result.put("evidenceRecall", null);
    result.put("businessRejected", null);
    result.put("semanticRejectionReview", null);
  }

  private void collectBadCase(RagEvalSample sample, Map<String, Object> result, Integer firstHitRank,
                              double evidenceRecall, Boolean businessRejected,
                              List<Map<String, Object>> badCases) {
    if (!RagEvalDataset.confirmed(result)) {
      return;
    }
    String reason = null;
    String detail = null;
    if (RagEvalDataset.binaryEligible(result) && RagEvalDataset.expectedReject(result)
        && Boolean.FALSE.equals(businessRejected)) {
      reason = "BUSINESS_OOS_NOT_REJECTED";
      detail = "知识库外问题未进入业务拒答状态；语义是否拒答待独立复核";
    } else if (RagEvalDataset.binaryEligible(result) && !RagEvalDataset.expectedReject(result)
        && Boolean.TRUE.equals(businessRejected)) {
      reason = "BUSINESS_FALSE_REJECT";
      detail = "站内问题进入业务拒答状态；答案语义待独立复核";
    } else if (!RagEvalDataset.expectedReject(result) && Boolean.FALSE.equals(result.get("hit"))) {
      reason = "NO_EVIDENCE_HIT";
      detail = "Top-K 内未命中任何证据锚点";
    } else if (!RagEvalDataset.expectedReject(result) && evidenceRecall < 1.0) {
      reason = "EVIDENCE_INCOMPLETE";
      detail = "证据锚点未全部召回，Recall=" + evidenceRecall;
    } else if (!RagEvalDataset.expectedReject(result) && firstHitRank != null && firstHitRank > 3) {
      reason = "LOW_FIRST_RANK";
      detail = "首个命中排名=" + firstHitRank;
    }
    if (reason != null) {
      badCases.add(badCase(sample, reason, detail, result));
    }
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> badCase(RagEvalSample sample, String reason, String detail,
                                      Map<String, Object> result) {
    Map<String, Object> c = new LinkedHashMap<>();
    c.put("id", sample.id());
    c.put("question", sample.question());
    c.put("tags", sample.tags());
    c.put("reason", reason);
    c.put("detail", detail);
    c.put("answerExcerpt", excerpt(result.get("answer"), 300));
    c.put("topDocs", ((List<Map<String, Object>>) result.getOrDefault("retrievedDocs", List.of()))
        .stream().limit(3).toList());
    c.put("expectedEvidence", sample.expectedEvidence().stream()
        .map(RagEvalSample.Evidence::text).toList());
    return c;
  }

  private String excerpt(Object text, int limit) {
    if (!(text instanceof String s) || s.isEmpty()) {
      return "(空)";
    }
    return s.length() > limit ? s.substring(0, limit) + "…" : s;
  }

  private Map<String, Object> faithfulnessEntry(RagEvalSample sample, RagQueryExecution execution) {
    Map<String, Object> f = new LinkedHashMap<>();
    f.put("id", sample.id());
    f.put("question", sample.question());
    f.put("expectedEvidence", sample.expectedEvidence().stream().map(RagEvalSample.Evidence::text).toList());
    f.put("answer", execution.answer());
    f.put("retrievedContext", execution.retrievedDocs().stream()
        .map(RagQueryExecution.RetrievedDoc::text).toList());
    f.put("evidenceIds", sample.expectedEvidence().stream().map(RagEvalSample.Evidence::id).toList());
    f.put("faithfulnessStatus", "PENDING");
    f.put("unsupportedClaims", null);
    f.put("reason", null);
    f.put("reviewer", null);
    f.put("reviewedAt", null);
    return f;
  }

  // ========== 报告汇总 ==========

  private Map<String, Object> buildReport(List<RagEvalSample> samples,
                                          List<Map<String, Object>> sampleResults,
                                          List<Map<String, Object>> badCases,
                                          List<Map<String, Object>> faithfulnessReview,
                                          Map<String, Integer> chunkCounts) throws Exception {
    Map<String, Object> report = new LinkedHashMap<>();
    report.put("runId", RUN_ID);
    report.put("evaluatorVersion", RagEvalMetrics.EVALUATOR_VERSION);
    report.put("timestamp", Instant.now().toString());
    report.put("startedAt", startedAt);
    report.put("runKind", "END_TO_END");
    report.put("selection", selection.snapshot());
    report.put("candidateAuditRequired", true);
    report.put("candidateAuditStatus", sampleResults.stream().allMatch(r -> r.get("candidateAudit") instanceof Map<?, ?> audit
        && "COMPLETE".equals(audit.get("status"))) ? "COMPLETE" : "INCOMPLETE");
    report.put("retrievalCorpus", retrievalCorpus);
    report.put("isolation", target.snapshot());
    if (!experiment.isEmpty()) {
      report.put("experimentSha256", RagHumanReview.hash(experiment));
    }
    report.put("environment", buildEnvironment(chunkCounts));
    report.put("metrics", buildMetrics(sampleResults));
    report.put("businessRejection", RagEvalMetrics.businessRejectionMetrics(sampleResults));
    report.put("semanticRejection", RagEvalMetrics.semanticRejectionMetrics(sampleResults));
    report.put("qualityReviewMetrics", RagHumanReview.qualityMetrics(sampleResults));
    report.put("badCases", badCases);
    report.put("faithfulnessReview", faithfulnessReview);
    report.put("samples", sampleResults);
    report.put("datasetVersion", DATASET);
    report.put("datasetSize", samples.size());
    if (sampleResults.stream().anyMatch(r -> r.containsKey("assessment"))) {
      report.put("answerabilityGroups", RagEvalDataset.groups(sampleResults));
      report.put("datasetScoringPolicy", "answerability-confirmed-v2; PARTIAL excluded from binary refusal matrix");
    }
    return report;
  }

  private Map<String, Object> buildEnvironment(Map<String, Integer> chunkCounts) throws Exception {
    Map<String, Object> env = new LinkedHashMap<>();
    env.putAll(provenance);
    env.put("sourceStable", provenance.get("sourceSha256").equals(RagEvalProvenance.snapshot().get("sourceSha256")));
    env.put("generationTimeoutSeconds", generationTimeout.toSeconds());
    env.put("datasetSha256", RagEvalDataset.sha256(RagEvalDataset.read(DATASET)));
    for (String fixture : List.of("java-guide.md", "project-guide.md")) {
      env.put("fixtureSha256:" + fixture,
          shortSha256(new ClassPathResource("rag-eval/fixtures/" + fixture).getInputStream().readAllBytes()));
    }
    for (String prompt : List.of("knowledgebase-query-system.st", "knowledgebase-query-user.st",
        "knowledgebase-query-rewrite.st")) {
      env.put("promptSha256:" + prompt,
          shortSha256(new ClassPathResource("prompts/" + prompt).getInputStream().readAllBytes()));
    }
    env.putAll(configurationSnapshot());
    env.put("redisDatabase", System.getenv().getOrDefault("REDIS_DATABASE", "1(rag-eval Profile 默认)"));
    env.put("evalDatabase", EVAL_DB + "（每 run 重建）");
    env.put("tokenUsage", "null（当前链路 .content() 无法取得 usage，补齐属 P1-04）");
    env.put("springAiVersion", springAiVersion());
    Map<String, Object> providers = providerSnapshot();
    env.putAll(providers);
    String chat = "provider:" + providers.get("defaultChatProvider");
    String embedding = "provider:" + providers.get("defaultEmbeddingProvider");
    Map<String, Object> models = new LinkedHashMap<>();
    models.put("chat", providers.get(chat + ".model"));
    models.put("embedding", providers.get(embedding + ".embeddingModel"));
    models.put("temperature", providers.get(chat + ".temperature") == null ? 0.2 : providers.get(chat + ".temperature"));
    models.put("maxTokens", "UNPINNED_PROVIDER_DEFAULT");
    models.put("topP", "UNPINNED_PROVIDER_DEFAULT");
    models.put("seed", "UNPINNED_PROVIDER_DEFAULT");
    if (modelOptions != null) {
      models.putAll(modelOptions.snapshot());
      models.put("parameterSource", "EVAL_CHAT_CLIENT_OVERRIDE");
      models.put("supportVerification", "REQUESTED; successful calls do not prove provider honors seed");
    }
    env.put("modelParameters", models);
    chunkCounts.forEach((fixture, count) -> env.put("chunkCount:" + fixture, count));
    return env;
  }

  private Map<String, Object> configurationSnapshot() {
    Map<String, Object> snapshot = new LinkedHashMap<>();
    snapshot.put("refusalDetectorVersion", RagRefusalDetector.VERSION);
    snapshot.put("rewriteEnabled", queryProperties.getRewrite().isEnabled());
    snapshot.put("mergeOriginalQuery", queryProperties.getSearch().isMergeOriginalQuery());
    snapshot.put("chunkSize", vectorProperties.getChunkSize());
    // 读取 Spring 绑定后的有效配置，保留标点等会影响分块结果的参数。
    snapshot.put("vectorization", RagVectorConfiguration.snapshot(vectorProperties));
    snapshot.put("search", objectMapper.convertValue(queryProperties.getSearch(), Map.class));
    snapshot.put("history", objectMapper.convertValue(queryProperties.getHistory(), Map.class));
    return snapshot;
  }

  /**
   * 从测评库读取 Provider 快照（模型、Embedding 模型、温度），不含密钥。
   */
  private Map<String, Object> providerSnapshot() throws Exception {
    Map<String, Object> snapshot = new LinkedHashMap<>();
    try (Connection conn = DriverManager.getConnection(evalDbUrl,
        env("POSTGRES_USER", "postgres"), env("POSTGRES_PASSWORD", "123456"));
        var stmt = conn.createStatement();
        var rs = stmt.executeQuery(
            "SELECT id, model, embedding_model, temperature FROM llm_provider_config"
                + " WHERE id IN (SELECT default_chat_provider_id FROM llm_global_setting"
                + "   UNION SELECT default_embedding_provider_id FROM llm_global_setting)")) {
      while (rs.next()) {
        String id = rs.getString("id");
        snapshot.put("provider:" + id + ".model", rs.getString("model"));
        snapshot.put("provider:" + id + ".embeddingModel", rs.getString("embedding_model"));
        snapshot.put("provider:" + id + ".temperature", rs.getObject("temperature"));
      }
    }
    try (Connection conn = DriverManager.getConnection(evalDbUrl,
        env("POSTGRES_USER", "postgres"), env("POSTGRES_PASSWORD", "123456"));
        var stmt = conn.createStatement();
        var rs = stmt.executeQuery("SELECT default_chat_provider_id, default_embedding_provider_id"
            + " FROM llm_global_setting")) {
      while (rs.next()) {
        snapshot.put("defaultChatProvider", rs.getString(1));
        snapshot.put("defaultEmbeddingProvider", rs.getString(2));
      }
    }
    return snapshot;
  }

  private String springAiVersion() {
    Package pkg = org.springframework.ai.chat.client.ChatClient.class.getPackage();
    String version = pkg != null ? pkg.getImplementationVersion() : null;
    return version != null ? version : "unknown";
  }

  private String sha256Quiet(String text) {
    try {
      return shortSha256(text != null ? text.getBytes(StandardCharsets.UTF_8) : new byte[0]);
    } catch (Exception e) {
      return "error";
    }
  }

  private Map<String, Object> buildMetrics(List<Map<String, Object>> results) {
    Map<String, Object> metrics = new LinkedHashMap<>();
    metrics.put("overall", RagEvalMetrics.metricsOf(results));
    metrics.put("dev", RagEvalMetrics.metricsOf(results.stream()
        .filter(r -> "dev".equals(r.get("split"))).toList()));
    metrics.put("holdout", RagEvalMetrics.metricsOf(results.stream()
        .filter(r -> "holdout".equals(r.get("split"))).toList()));
    results.stream().map(r -> (List<String>) r.get("tags"))
        .flatMap(List::stream).distinct().sorted()
        .forEach(tag -> metrics.put("tag:" + tag, RagEvalMetrics.metricsOf(results.stream()
            .filter(r -> ((List<String>) r.get("tags")).contains(tag)).toList())));
    return metrics;
  }

  // ========== 数据准备 ==========

  private List<RagEvalSample> loadSamples() throws IOException {
    return selection.rows().stream().map(RagEvalSample::fromMap).toList();
  }

  private Map<String, String> loadFixtures(List<RagEvalSample> samples) throws IOException {
    Map<String, String> contents = new HashMap<>();
    for (RagEvalSample sample : samples) {
      if (!contents.containsKey(sample.fixture())) {
        contents.put(sample.fixture(), new String(
            new ClassPathResource("rag-eval/fixtures/" + sample.fixture())
                .getInputStream().readAllBytes(), StandardCharsets.UTF_8));
      }
    }
    return contents;
  }

  private Map<String, Integer> vectorizeFixtures(Map<String, String> fixtureContents) {
    Map<String, Integer> chunkCounts = new LinkedHashMap<>();
    fixtureContents.forEach((fixture, content) -> {
      KnowledgeBaseEntity kb = new KnowledgeBaseEntity();
      kb.setName("rag-eval-" + fixture);
      kb.setOriginalFilename(fixture);
      String fileHash = RagEvalRunId.fixtureFileHash(fixture, content, RUN_ID);
      if (fileHash.length() != RagEvalRunId.SHA256_HEX_LENGTH) {
        throw new IllegalStateException("fixture file_hash 必须是完整 SHA-256: " + fixture);
      }
      kb.setFileHash(fileHash);
      kb.setContentType("text/markdown");
      kb.setFileSize((long) content.length());
      kb.setVectorStatus(VectorStatus.PENDING);
      KnowledgeBaseEntity saved = knowledgeBaseRepository.save(kb);
      vectorService.vectorizeAndStore(saved.getId(), content);
      fixtureKbIds.put(fixture, saved.getId());
      // 使用生产链路真实写入的 chunkCount（由向量化快照更新），保证与 chunk-size 配置一致
      int chunks = knowledgeBaseRepository.findById(saved.getId())
          .map(KnowledgeBaseEntity::getChunkCount).orElse(0);
      chunkCounts.put(fixture, chunks);
    });
    return chunkCounts;
  }

  private void loadRetrievalCorpus() throws Exception {
    Map<Long, Integer> expectedCounts = new HashMap<>();
    knowledgeBaseRepository.findAllById(fixtureKbIds.values())
        .forEach(kb -> expectedCounts.put(kb.getId(), kb.getChunkCount()));
    List<Long> ids = List.copyOf(fixtureKbIds.values());
    Map<Long, List<RagCandidateAudit.Chunk>> byKb = new HashMap<>();
    String placeholders = String.join(",", ids.stream().map(id -> "?").toList());
    try (Connection connection = DriverManager.getConnection(evalDbUrl,
        env("POSTGRES_USER", "postgres"), env("POSTGRES_PASSWORD", "123456"))) {
      connection.setReadOnly(true);
      try (var statement = connection.prepareStatement(
          "SELECT id::text, content, embedding::text, (metadata->>'chunk_index')::int AS chunk_index,"
              + " metadata->>'kb_id' AS kb_id FROM vector_store WHERE metadata->>'kb_id' IN ("
              + placeholders + ") ORDER BY kb_id, chunk_index, id")) {
        for (int i = 0; i < ids.size(); i++) {
          statement.setString(i + 1, ids.get(i).toString());
        }
        try (var records = statement.executeQuery()) {
          while (records.next()) {
            float[] vector = RagCandidateAudit.parseVector(records.getString(3));
            if (vector.length != 1024) {
              throw new IllegalStateException("候选向量维度必须为 1024");
            }
            byKb.computeIfAbsent(records.getLong(5), id -> new ArrayList<>())
                .add(new RagCandidateAudit.Chunk(records.getString(1), records.getInt(4), records.getString(2), vector));
          }
        }
      }
    }
    for (var entry : fixtureKbIds.entrySet()) {
      List<RagCandidateAudit.Chunk> chunks = byKb.getOrDefault(entry.getValue(), List.of());
      if (!Integer.valueOf(chunks.size()).equals(expectedCounts.get(entry.getValue())) || chunks.isEmpty()) {
        throw new IllegalStateException("候选 corpus 与生产入库 chunkCount 不一致");
      }
      retrievalCorpus.put(entry.getKey(), List.copyOf(chunks));
    }
  }

  /**
   * 测评库启动时会按 application.yml seed 空 key 的 Provider，
   * 这里用开发库的真实配置整体替换（密文使用相同加密钥，可直接复制），
   * 使 Embedding / Chat 走与开发环境一致的 Provider。
   */
  private void seedProvidersFromSourceDatabase() throws Exception {
    try (Connection source = DriverManager.getConnection(sourceDbUrl,
        env("POSTGRES_USER", "postgres"), env("POSTGRES_PASSWORD", "123456"));
        Connection target = DriverManager.getConnection(evalDbUrl,
            env("POSTGRES_USER", "postgres"), env("POSTGRES_PASSWORD", "123456"))) {
      source.setReadOnly(true);
      replaceTable(source, target, "llm_provider_config");
      replaceTable(source, target, "llm_global_setting");
    }
  }

  private void replaceTable(Connection source, Connection target, String table) throws Exception {
    try (Statement tgt = target.createStatement()) {
      tgt.execute("DELETE FROM " + table);
    }
    copyTable(source, target, table);
  }

  private void copyTable(Connection source, Connection target, String table) throws Exception {
    try (Statement src = source.createStatement();
        var rs = src.executeQuery("SELECT * FROM " + table);
        Statement tgt = target.createStatement()) {
      var meta = rs.getMetaData();
      int columnCount = meta.getColumnCount();
      List<String> columns = new ArrayList<>();
      for (int i = 1; i <= columnCount; i++) {
        columns.add(meta.getColumnName(i));
      }
      String columnList = String.join(", ", columns);
      while (rs.next()) {
        List<String> values = new ArrayList<>();
        for (int i = 1; i <= columnCount; i++) {
          Object value = rs.getObject(i);
          values.add(value == null ? "NULL" : "'" + value.toString().replace("'", "''") + "'");
        }
        tgt.executeUpdate("INSERT INTO " + table + " (" + columnList + ") VALUES ("
            + String.join(", ", values) + ")");
      }
    }
  }

  private List<Message> toMessages(List<RagEvalSample.HistoryMessage> history) {
    List<Message> messages = new ArrayList<>();
    for (RagEvalSample.HistoryMessage m : history) {
      messages.add("assistant".equals(m.role())
          ? new AssistantMessage(m.content()) : new UserMessage(m.content()));
    }
    return messages;
  }

  // ========== 工具 ==========

  private static long percentile(List<Long> sorted, double p) {
    int index = (int) Math.min(sorted.size() - 1, Math.round(p * (sorted.size() - 1)));
    return sorted.get(index);
  }

  private static double round(double value) {
    return Math.round(value * 10000) / 10000.0;
  }

  private static String shortSha256(byte[] data) throws Exception {
    MessageDigest digest = MessageDigest.getInstance("SHA-256");
    return HexFormat.of().formatHex(digest.digest(data)).substring(0, 16);
  }

  private static String env(String key, String defaultValue) {
    String value = System.getenv(key);
    return value == null || value.isBlank() ? defaultValue : value;
  }
}
