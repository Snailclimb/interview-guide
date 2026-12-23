package interview.guide.rag;

import interview.guide.modules.knowledgebase.service.KnowledgeBaseVectorProperties;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.ObjectMapper;

/** 固定历史材料的阶段 C 本地取证；不重放模型或推测未召回 chunk 的分数。 */
public final class RagRetrievalDiagnostics {
  static final String BASELINE = "baselines/rag-eval-baseline-1788403462034.json";
  static final String V3 = "runs/2026-10-19-v3/rag-eval-v3-1792400771211.json";
  private static final List<String> FIXTURES = List.of("java-guide.md", "project-guide.md");
  private static final ObjectMapper MAPPER = new ObjectMapper();

  private RagRetrievalDiagnostics() {
  }

  public static void main(String[] args) throws IOException {
    if (args.length != 1) {
      throw new IllegalArgumentException("需要一个输出 JSON 文件路径");
    }
    Map<String, Object> report = buildReport();
    Path output = Path.of(args[0]).toAbsolutePath();
    Files.createDirectories(output.getParent());
    Files.writeString(output, MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(report));
    System.out.println("本地检索取证已生成：" + output);
  }

  @SuppressWarnings("unchecked")
  static Map<String, Object> buildReport() throws IOException {
    Map<String, Object> baseline = json(BASELINE);
    Map<String, Object> v3 = json(V3);
    Map<String, Object> baselineEnv = (Map<String, Object>) baseline.get("environment");
    Map<String, Object> v3Env = (Map<String, Object>) v3.get("environment");
    List<RagEvalSample> samples = resource("dataset-v1.jsonl").lines().filter(s -> !s.isBlank())
        .map(line -> RagEvalSample.fromMap(MAPPER.readValue(line, Map.class))).toList();
    verifyHash(resource("dataset-v1.jsonl"), (String) baselineEnv.get("datasetSha256"));
    verifyHash(resource("dataset-v1.jsonl"), (String) v3Env.get("datasetSha256"));
    KnowledgeBaseVectorProperties fixed = RagVectorConfiguration.defaults();
    Map<String, Object> observedConfig = (Map<String, Object>) v3Env.get("vectorization");
    // 重现修复前 charAt(0) 的行为，绝不能用已经修复的新 parser 伪造旧分块。
    List<Character> brokenMarks = ((List<String>) observedConfig.get("punctuationMarks")).stream()
        .map(mark -> "\\n".equals(mark) ? '\n' : mark.charAt(0)).toList();
    TextSplitter broken = TokenTextSplitter.builder()
        .withChunkSize(((Number) observedConfig.get("chunkSize")).intValue())
        .withMinChunkSizeChars(((Number) observedConfig.get("minChunkSizeChars")).intValue())
        .withMinChunkLengthToEmbed(((Number) observedConfig.get("minChunkLengthToEmbed")).intValue())
        .withMaxNumChunks(((Number) observedConfig.get("maxNumChunks")).intValue())
        .withKeepSeparator((Boolean) observedConfig.get("keepSeparator"))
        .withPunctuationMarks(brokenMarks).build();
    Map<String, Object> report = new LinkedHashMap<>();
    report.put("diagnosticVersion", "retrieval-forensics-v1");
    report.put("normalization", "RagEvalSample.normalize: whitespace/Markdown removal + lower-case ROOT");
    report.put("scope", "Local chunk reconstruction and archived retrieval rescoring; no new retrieval scores");
    report.put("baselineReportSha256", hash(resource(BASELINE)));
    report.put("v3ReportSha256", hash(resource(V3)));
    report.put("baselineEnvironment", baselineEnv);
    report.put("v3Environment", v3Env);
    report.put("fixedConfiguration", MAPPER.convertValue(fixed, Map.class));
    Map<String, Map<String, Corpus>> corpora = new LinkedHashMap<>();
    for (String scenario : List.of("baseline", "v3", "newline-fixed", "baseline-splitter-current-fixture")) {
      Map<String, Corpus> corpus = new LinkedHashMap<>();
      for (String fixture : FIXTURES) {
        String text = resource(scenario.equals("baseline") && fixture.equals("project-guide.md")
            ? "retrieval-c/inputs/project-guide-baseline.md" : "fixtures/" + fixture);
        Map<String, Object> env = scenario.equals("baseline") ? baselineEnv : v3Env;
        verifyHash(text, (String) env.get("fixtureSha256:" + fixture));
        TextSplitter splitter = switch (scenario) {
          case "baseline", "baseline-splitter-current-fixture" -> TokenTextSplitter.builder().build();
          case "v3" -> broken;
          default -> fixed.createTextSplitter();
        };
        List<String> chunks = splitter.apply(List.of(new Document(text))).stream().map(Document::getText).toList();
        if (scenario.equals("baseline") || scenario.equals("v3")) {
          if (chunks.size() != ((Number) env.get("chunkCount:" + fixture)).intValue()) {
            throw new IllegalStateException("历史块数不能重建：" + scenario + "/" + fixture);
          }
        }
        corpus.put(fixture, new Corpus(text, chunks));
      }
      corpora.put(scenario, corpus);
    }
    Map<String, Object> scenarios = new LinkedHashMap<>();
    for (var scenario : corpora.entrySet()) {
      Map<String, Object> fixtureReports = new LinkedHashMap<>();
      scenario.getValue().forEach((name, corpus) -> fixtureReports.put(name, corpus.snapshot()));
      List<String> marks = switch (scenario.getKey()) {
        case "baseline", "baseline-splitter-current-fixture" -> List.of(".", "?", "!", "\n");
        case "v3" -> brokenMarks.stream().map(String::valueOf).toList();
        default -> fixed.getEffectivePunctuationMarks();
      };
      scenarios.put(scenario.getKey(), Map.of("effectiveSeparators", marks,
          "effectiveCodePoints", marks.stream().map(s -> (int) s.charAt(0)).toList(), "fixtures", fixtureReports));
    }
    report.put("scenarios", scenarios);
    List<Map<String, Object>> rows = new ArrayList<>();
    List<Map<String, Object>> rescoredBaseline = new ArrayList<>();
    List<Map<String, Object>> rescoredV3 = new ArrayList<>();
    for (RagEvalSample sample : samples) {
      Map<String, Object> oldRun = sample(baseline, sample.id());
      Map<String, Object> newRun = sample(v3, sample.id());
      Map<String, Object> oldRow = analyze(sample, oldRun, corpora.get("baseline").get(sample.fixture()));
      Map<String, Object> newRow = analyze(sample, newRun, corpora.get("v3").get(sample.fixture()));
      rescoredBaseline.add(rescore(oldRun, oldRow));
      rescoredV3.add(rescore(newRun, newRow));
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("id", sample.id());
      row.put("question", sample.question());
      row.put("history", sample.history());
      row.put("fixture", sample.fixture());
      row.put("baseline", oldRow);
      row.put("v3", newRow);
      row.put("newlineFixedCoverage", coverage(sample, corpora.get("newline-fixed").get(sample.fixture())));
      row.put("baselineSplitterCurrentFixtureCoverage",
          coverage(sample, corpora.get("baseline-splitter-current-fixture").get(sample.fixture())));
      rows.add(row);
    }
    report.put("samples", rows);
    report.put("baselineRescoredMetrics", RagEvalMetrics.metricsOf(rescoredBaseline));
    report.put("v3RescoredMetrics", RagEvalMetrics.metricsOf(rescoredV3));
    return report;
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> sample(Map<String, Object> report, String id) {
    return ((List<Map<String, Object>>) report.get("samples")).stream()
        .filter(s -> id.equals(s.get("id"))).findFirst().orElseThrow();
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> analyze(RagEvalSample sample, Map<String, Object> run, Corpus corpus) {
    List<Map<String, Object>> retrieved = (List<Map<String, Object>>) run.get("retrievedDocs");
    List<Map<String, Object>> matched = new ArrayList<>();
    for (Map<String, Object> doc : retrieved) {
      List<Integer> indexes = new ArrayList<>();
      for (int i = 0; i < corpus.chunks().size(); i++) {
        String text = corpus.chunks().get(i);
        if (hash(text).substring(0, 16).equals(doc.get("contentHash"))) {
          if (doc.containsKey("text") && !text.equals(doc.get("text"))) {
            throw new IllegalStateException("归档正文与重建哈希不一致：" + sample.id());
          }
          indexes.add(i);
        }
      }
      if (indexes.size() != 1) {
        throw new IllegalStateException("无法唯一重建历史召回：" + sample.id() + "/" + doc.get("contentHash"));
      }
      Map<String, Object> match = new LinkedHashMap<>(doc);
      match.remove("text");
      match.remove("excerpt");
      match.put("chunkIndex", indexes.getFirst());
      matched.add(match);
    }
    List<Map<String, Object>> evidence = coverage(sample, corpus);
    for (Map<String, Object> anchor : evidence) {
      List<Integer> chunks = (List<Integer>) anchor.get("completeChunkIndexes");
      List<Integer> spanning = (List<Integer>) anchor.get("spanningChunkIndexes");
      List<Map<String, Object>> hits = matched.stream().filter(d -> chunks.contains(d.get("chunkIndex"))).toList();
      anchor.put("retrievedCompleteChunks", hits);
      anchor.put("retrievedSpanningChunks", matched.stream().filter(d -> spanning.contains(d.get("chunkIndex"))).toList());
      String cause = !(Boolean) anchor.get("normalizedSourceContains") ? "SOURCE_MISSING"
          : !chunks.isEmpty() ? (hits.isEmpty() ? "COMPLETE_CHUNK_NOT_RETRIEVED" : "HIT")
          : !spanning.isEmpty() ? "ANCHOR_CROSSES_CHUNK_BOUNDARY" : "SOURCE_TO_CHUNK_CONTENT_MISMATCH";
      anchor.put("classification", cause);
    }
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("attemptedQueries", run.get("attemptedQueries"));
    result.put("rewrittenQuestion", run.get("rewrittenQuestion"));
    result.put("topK", run.get("resolvedTopK"));
    result.put("minScore", run.get("resolvedMinScore"));
    result.put("retrieved", matched);
    result.put("evidence", evidence);
    result.put("unretrievedScores", "UNOBSERVED: archived Top K cannot distinguish rank cutoff from threshold");
    return result;
  }

  static List<Map<String, Object>> coverage(RagEvalSample sample, Corpus corpus) {
    List<Map<String, Object>> result = new ArrayList<>();
    for (RagEvalSample.Evidence evidence : sample.expectedEvidence()) {
      String anchor = RagEvalSample.normalize(evidence.text());
      List<Integer> complete = new ArrayList<>();
      List<String> normalizedChunks = corpus.chunks().stream().map(RagEvalSample::normalize).toList();
      for (int i = 0; i < normalizedChunks.size(); i++) {
        if (normalizedChunks.get(i).contains(anchor)) {
          complete.add(i);
        }
      }
      // 对跨块证据只记录连续片段范围；v1 仍要求完整锚点出现在单个 chunk，不能偷偷改分。
      List<Integer> spanning = new ArrayList<>();
      String joined = String.join("", normalizedChunks);
      int position = joined.indexOf(anchor);
      if (complete.isEmpty() && position >= 0) {
        int offset = 0;
        for (int i = 0; i < normalizedChunks.size(); i++) {
          int end = offset + normalizedChunks.get(i).length();
          if (end > position && offset < position + anchor.length()) {
            spanning.add(i);
          }
          offset = end;
        }
      }
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("id", evidence.id());
      row.put("text", evidence.text());
      row.put("normalizedText", anchor);
      row.put("rawSourceContains", corpus.source().contains(evidence.text()));
      row.put("normalizedSourceContains", RagEvalSample.normalize(corpus.source()).contains(anchor));
      row.put("completeChunkIndexes", complete);
      row.put("spanningChunkIndexes", spanning);
      result.add(row);
    }
    return result;
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> rescore(Map<String, Object> original, Map<String, Object> analysis) {
    List<Map<String, Object>> evidence = (List<Map<String, Object>>) analysis.get("evidence");
    List<Map<String, Object>> hits = evidence.stream()
        .filter(e -> !((List<?>) e.get("retrievedCompleteChunks")).isEmpty()).toList();
    int firstRank = hits.stream()
        .flatMap(e -> ((List<Map<String, Object>>) e.get("retrievedCompleteChunks")).stream())
        .mapToInt(d -> ((Number) d.get("rank")).intValue()).min().orElse(0);
    Map<String, Object> result = new LinkedHashMap<>(original);
    result.put("hit", !hits.isEmpty());
    result.put("firstHitRank", firstRank == 0 ? null : firstRank);
    result.put("evidenceRecall", evidence.isEmpty() ? null : (double) hits.size() / evidence.size());
    // 对齐当前计分算法，只修复派生指标，不修改原报告及人工标注。
    return result;
  }

  static record Corpus(String source, List<String> chunks) {
    Map<String, Object> snapshot() {
      List<Map<String, Object>> items = new ArrayList<>();
      for (int i = 0; i < chunks.size(); i++) {
        String text = chunks.get(i);
        items.add(Map.of("index", i, "text", text, "sha256", hash(text), "length", text.length()));
      }
      return Map.of("sourceSha256", hash(source), "sourceLength", source.length(),
          "chunkCount", chunks.size(), "chunks", items);
    }
  }

  static String resource(String name) throws IOException {
    try (var input = new ClassPathResource("rag-eval/" + name).getInputStream()) {
      return new String(input.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> json(String name) throws IOException {
    return MAPPER.readValue(resource(name), Map.class);
  }

  private static void verifyHash(String text, String expected) {
    if (expected == null || !hash(text).startsWith(expected)) {
      throw new IllegalStateException("取证输入与历史哈希不一致，应使用新的材料版本");
    }
  }

  static String hash(String text) {
    try {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
          .digest(text.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("JDK 不支持 SHA-256", e);
    }
  }
}
