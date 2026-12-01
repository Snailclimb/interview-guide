package interview.guide.rag;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import tools.jackson.databind.ObjectMapper;

/** 分阶段人工复核材料与严格导入；不调用模型，不产生自动 REVIEWED 标签。 */
public final class RagHumanReview {
  public static final String VERSION = "rag-human-review-v1";
  public static final String FAITHFULNESS = "context-faithfulness-human-v1";
  public static final String COMPLETENESS = "keypoint-completeness-human-v1";
  private static final ObjectMapper MAPPER = new ObjectMapper();

  private RagHumanReview() {
  }

  public static Map<String, Object> pending(String rubric) {
    Map<String, Object> review = new LinkedHashMap<>();
    review.put("rubricVersion", rubric);
    review.put("status", "PENDING");
    review.put("reviewerType", null);
    review.put("reviewer", null);
    review.put("reviewedAt", null);
    review.put("reason", null);
    if (RagRejectionReview.RUBRIC_VERSION.equals(rubric)) {
      review.put("rejected", null);
    } else if (FAITHFULNESS.equals(rubric)) {
      review.put("faithful", null);
      review.put("unsupportedClaims", List.of());
    } else {
      review.put("keyPointsConfirmed", null);
      review.put("coveredKeyPointIds", List.of());
    }
    return review;
  }

  /** 字段白名单：语义首轮不带样本 ID、预期分类、业务 outcome、检索命中或已有标签。 */
  public static Map<String, Object> queue(Map<String, Object> report,
      List<Map<String, Object>> dataset, String kind) {
    requireReport(report);
    if (!List.of("semantic", "quality").contains(kind)) {
      throw new IllegalArgumentException("复核种类仅支持 semantic/quality");
    }
    List<Map<String, Object>> cases = new ArrayList<>();
    for (Map<String, Object> sample : eligible(report, kind)) {
      Map<String, Object> definition = definition(dataset, sample);
      if (!(report.get("environment") instanceof Map<?, ?> environment)
          || !(environment.get("fixtureSha256:" + sample.get("fixture")) instanceof String fixtureHash)
          || !RagEvalDataset.text(definition, "fixtureSha256").startsWith(fixtureHash)
          || fixtureHash.length() < 16) {
        throw new IllegalArgumentException("报告与参考要点的 fixture 版本不一致或缺少哈希");
      }
      Map<String, Object> materials = materials(sample);
      if ("quality".equals(kind)) {
        Map<?, ?> assessment = (Map<?, ?>) definition.get("assessment");
        materials.put("keyPoints", assessment.get("keyPoints"));
        materials.put("keyPointDefinitionStatus", assessment.get("status"));
        materials.put("keyPointAuthorType", assessment.get("authorType"));
      }
      Map<String, Object> item = new LinkedHashMap<>();
      item.put("caseId", "case-%03d".formatted(cases.size() + 1));
      item.put("answerSha256", RagRejectionReview.pending(sample).get("answerSha256"));
      item.put("materialsSha256", hash(materials));
      item.put("materials", materials);
      if ("semantic".equals(kind)) {
        item.put("semantic", pending(RagRejectionReview.RUBRIC_VERSION));
      } else {
        item.put("faithfulness", pending(FAITHFULNESS));
        item.put("completeness", pending(COMPLETENESS));
      }
      cases.add(item);
    }
    return MAPPER.readValue(MAPPER.writeValueAsString(Map.of("schemaVersion", VERSION, "kind", kind,
        "runId", report.get("runId"), "sourceReportSha256", hash(report),
        "sourceDatasetSha256", hash(dataset), "cases", cases)), Map.class);
  }

  private static List<Map<String, Object>> eligible(Map<String, Object> report, String kind) {
    return RagRejectionReview.samples(report).stream().filter(RagEvalMetrics::isGenerated)
        .filter(s -> !"quality".equals(kind) || qualityEligible(s))
        .sorted(Comparator.comparing(s -> hash(s.get("id")))).toList();
  }

  private static boolean qualityEligible(Map<String, Object> sample) {
    return RagEvalMetrics.isGenerated(sample) && !RagEvalDataset.expectedReject(sample);
  }

  private static void requireReport(Map<String, Object> report) {
    if (!RagEvalMetrics.EVALUATOR_VERSION.equals(report.get("evaluatorVersion"))) {
      throw new IllegalArgumentException("只接受 rag-eval-v3 报告，不自动升级历史数据");
    }
    RagEvalDataset.text(report, "runId");
    Set<String> ids = new HashSet<>();
    for (var sample : RagRejectionReview.samples(report)) {
      if (!ids.add(RagEvalDataset.text(sample, "id"))) {
        throw new IllegalArgumentException("报告有重复样本");
      }
    }
  }

  private static Map<String, Object> definition(List<Map<String, Object>> dataset,
      Map<String, Object> sample) {
    List<Map<String, Object>> matching = dataset.stream()
        .filter(d -> d.get("id").equals(sample.get("id"))).toList();
    if (matching.size() != 1) {
      throw new IllegalArgumentException("复核数据中缺少或重复样本: " + sample.get("id"));
    }
    Map<String, Object> row = matching.getFirst();
    for (String key : List.of("question", "fixture", "history")) {
      if (!hash(row.get(key)).equals(hash(sample.get(key)))) {
        throw new IllegalArgumentException("问题、fixture 或历史与数据集不匹配: " + sample.get("id"));
      }
    }
    RagEvalDataset.validateAssessment(row.get("assessment"));
    return row;
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> materials(Map<String, Object> sample) {
    RagEvalDataset.text(sample, "answer");
    if (!(sample.get("retrievedDocs") instanceof List<?> docs)) {
      throw new IllegalArgumentException("复核必须提供实际 retrievedDocs 数组");
    }
    List<Map<String, Object>> contexts = new ArrayList<>();
    Set<Integer> ranks = new HashSet<>();
    for (Object raw : docs) {
      if (!(raw instanceof Map<?, ?> doc) || !(doc.get("rank") instanceof Number rank)
          || rank.intValue() <= 0 || rank.doubleValue() != rank.intValue()
          || !ranks.add(rank.intValue()) || !(doc.get("text") instanceof String text)) {
        throw new IllegalArgumentException("必须提供唯一 rank 与完整 text，不能用 excerpt 代替上下文");
      }
      contexts.add(Map.of("rank", rank.intValue(), "text", text));
    }
    Map<String, Object> materials = new LinkedHashMap<>();
    materials.put("question", RagEvalDataset.text(sample, "question"));
    if (!(sample.get("history") instanceof List<?>)) {
      throw new IllegalArgumentException("复核必须提供 history，空历史也须显式 []");
    }
    materials.put("history", sample.get("history"));
    materials.put("answer", sample.get("answer"));
    materials.put("contexts", contexts);
    return materials;
  }

  @SuppressWarnings("unchecked")
  public static Map<String, Object> apply(Map<String, Object> report,
      List<Map<String, Object>> dataset, Map<String, Object> submitted) {
    String kind = RagEvalDataset.text(submitted, "kind");
    Map<String, Object> expected = queue(report, dataset, kind);
    for (String key : List.of("schemaVersion", "kind", "runId", "sourceReportSha256", "sourceDatasetSha256")) {
      if (!expected.get(key).equals(submitted.get(key))) {
        throw new IllegalArgumentException("复核来源不匹配: " + key);
      }
    }
    List<Map<String, Object>> expectedCases = (List<Map<String, Object>>) expected.get("cases");
    if (!(submitted.get("cases") instanceof List<?> items) || items.size() != expectedCases.size()) {
      throw new IllegalArgumentException("须提交完整复核队列，未处理项保留 PENDING");
    }
    Map<String, Map<?, ?>> byCase = new LinkedHashMap<>();
    for (Object item : items) {
      if (!(item instanceof Map<?, ?> entry)
          || byCase.putIfAbsent(RagEvalDataset.text(entry, "caseId"), entry) != null) {
        throw new IllegalArgumentException("复核条目无效或重复 caseId");
      }
    }
    Map<String, Object> updated = MAPPER.readValue(MAPPER.writeValueAsString(report), Map.class);
    List<Map<String, Object>> samples = RagRejectionReview.samples(updated);
    List<Map<String, Object>> targets = eligible(updated, kind);
    for (int i = 0; i < expectedCases.size(); i++) {
      Map<String, Object> trusted = expectedCases.get(i);
      Map<?, ?> entry = byCase.get(trusted.get("caseId"));
      if (entry == null) {
        throw new IllegalArgumentException("未知或缺失 caseId");
      }
      for (String key : List.of("answerSha256", "materialsSha256", "materials")) {
        if (!hash(trusted.get(key)).equals(hash(entry.get(key)))) {
          throw new IllegalArgumentException("答案或复核材料被更改: " + key);
        }
      }
      String id = (String) targets.get(i).get("id");
      Map<String, Object> sample = samples.stream().filter(s -> id.equals(s.get("id"))).findFirst().orElseThrow();
      if ("semantic".equals(kind)) {
        Map<String, Object> semantic = checked(entry.get("semantic"), RagRejectionReview.RUBRIC_VERSION, trusted);
        semantic.putAll(Map.of("sampleId", id, "answerSha256", RagRejectionReview.pending(sample).get("answerSha256")));
        RagRejectionReview.checkedReview(sample, semantic);
        putUnlessPending(sample, "semanticRejectionReview", semantic);
      } else {
        Map<String, Object> faith = checked(entry.get("faithfulness"), FAITHFULNESS, trusted);
        Map<String, Object> complete = checked(entry.get("completeness"), COMPLETENESS, trusted);
        sample.put("qualityMaterials", trusted.get("materials"));
        sample.put("qualityMaterialsSha256", trusted.get("materialsSha256"));
        putUnlessPending(sample, "faithfulnessReview", faith);
        putUnlessPending(sample, "completenessReview", complete);
      }
    }
    updated.put("samples", samples);
    updated.put("businessRejection", RagEvalMetrics.businessRejectionMetrics(samples));
    updated.put("semanticRejection", RagEvalMetrics.semanticRejectionMetrics(samples));
    updated.put("qualityReviewMetrics", qualityMetrics(samples));
    if ("quality".equals(kind)) {
      updated.putIfAbsent("legacyFaithfulnessReview", updated.getOrDefault("faithfulnessReview", List.of()));
      updated.put("faithfulnessReview", samples.stream().filter(RagHumanReview::qualityEligible)
          .map(s -> Map.of("id", s.get("id"), "question", s.get("question"), "answer", s.get("answer"),
              "retrievedContext", s.get("retrievedDocs"), "expectedEvidence", s.getOrDefault("expectedEvidence", List.of()),
              "faithfulnessStatus", ((Map<?, ?>) s.get("faithfulnessReview")).get("status"),
              "faithfulnessReview", s.get("faithfulnessReview"), "completenessReview", s.get("completenessReview"))).toList());
    }
    return updated;
  }

  /** 两份队列绑定同一原报告，合并导入时先分别完成全部校验。 */
  public static Map<String, Object> applyBoth(Map<String, Object> report,
      List<Map<String, Object>> dataset, Map<String, Object> semanticQueue,
      Map<String, Object> qualityQueue) {
    if (!"semantic".equals(semanticQueue.get("kind")) || !"quality".equals(qualityQueue.get("kind"))) {
      throw new IllegalArgumentException("import-both 要求依次提供 semantic 和 quality 队列");
    }
    Map<String, Object> semantic = apply(report, dataset, semanticQueue);
    Map<String, Object> quality = apply(report, dataset, qualityQueue);
    Map<String, Object> reviews = new LinkedHashMap<>();
    RagRejectionReview.samples(semantic).forEach(s -> {
      if (s.get("semanticRejectionReview") != null) {
        reviews.put((String) s.get("id"), s.get("semanticRejectionReview"));
      }
    });
    List<Map<String, Object>> samples = RagRejectionReview.samples(quality);
    samples.forEach(s -> {
      if (reviews.containsKey(s.get("id"))) {
        s.put("semanticRejectionReview", reviews.get(s.get("id")));
      }
    });
    quality.put("samples", samples);
    quality.put("semanticRejection", RagEvalMetrics.semanticRejectionMetrics(samples));
    return quality;
  }

  private static void putUnlessPending(Map<String, Object> sample, String key, Map<String, Object> review) {
    if (!"PENDING".equals(review.get("status")) || sample.get(key) == null) {
      sample.put(key, review);
    }
  }

  @SuppressWarnings("unchecked")
  static Map<String, Object> checked(Object raw, String rubric, Map<String, Object> entry) {
    if (!(raw instanceof Map<?, ?> values) || !rubric.equals(values.get("rubricVersion"))) {
      throw new IllegalArgumentException("复核规则版本不匹配");
    }
    Object status = values.get("status");
    if (!List.of("PENDING", "UNSURE", "REVIEWED").contains(String.valueOf(status))) {
      throw new IllegalArgumentException("复核状态无效");
    }
    boolean scored = "REVIEWED".equals(status);
    if (!"PENDING".equals(status)) {
      RagEvalDataset.humanProvenance(values);
      RagEvalDataset.text(values, "reason");
    } else if (values.get("reviewer") != null || values.get("reviewedAt") != null) {
      throw new IllegalArgumentException("PENDING 不能携带已复核身份或时间");
    }
    Map<String, Object> material = (Map<String, Object>) entry.get("materials");
    if (RagRejectionReview.RUBRIC_VERSION.equals(rubric)) {
      booleanOrNull(values.get("rejected"), scored);
    } else if (FAITHFULNESS.equals(rubric)) {
      booleanOrNull(values.get("faithful"), scored);
      if (!(values.get("unsupportedClaims") instanceof List<?> claims)) {
        throw new IllegalArgumentException("unsupportedClaims 必须是数组");
      }
      if ((!scored || Boolean.TRUE.equals(values.get("faithful"))) && !claims.isEmpty()
          || scored && Boolean.FALSE.equals(values.get("faithful")) && claims.isEmpty()) {
        throw new IllegalArgumentException("忠实度结论与 unsupportedClaims 不一致");
      }
      List<Map<String, Object>> contexts = (List<Map<String, Object>>) material.get("contexts");
      Set<Object> validRanks = new HashSet<>(contexts.stream().map(c -> c.get("rank")).toList());
      for (Object claim : claims) {
        if (!(claim instanceof Map<?, ?> c)
            || !((String) material.get("answer")).contains(RagEvalDataset.text(c, "claim"))) {
          throw new IllegalArgumentException("unsupported claim 必须是原答案中的逐字片段");
        }
        RagEvalDataset.text(c, "reason");
        if (!(c.get("checkedContextRanks") instanceof List<?> ranks)
            || !validRanks.containsAll(ranks) || new HashSet<>(ranks).size() != ranks.size()
            || !contexts.isEmpty() && ranks.isEmpty()) {
          throw new IllegalArgumentException("须引用实际核查的上下文 rank");
        }
      }
    } else {
      if (!(values.get("coveredKeyPointIds") instanceof List<?> ids)) {
        throw new IllegalArgumentException("coveredKeyPointIds 必须是数组");
      }
      List<Map<String, Object>> points = (List<Map<String, Object>>) material.get("keyPoints");
      Set<Object> validIds = new HashSet<>(points.stream().map(p -> p.get("id")).toList());
      if (!validIds.containsAll(ids) || new HashSet<>(ids).size() != ids.size()
          || scored && (!Boolean.TRUE.equals(values.get("keyPointsConfirmed")) || points.isEmpty())
          || !scored && (!ids.isEmpty() || values.get("keyPointsConfirmed") != null)) {
        throw new IllegalArgumentException("要点覆盖必须绑定已确认的要点；PENDING/UNSURE 不得计分");
      }
    }
    Map<String, Object> result = new LinkedHashMap<>();
    for (String key : pending(rubric).keySet()) {
      result.put(key, values.get(key));
    }
    result.put("materialsSha256", entry.get("materialsSha256"));
    return result;
  }

  private static void booleanOrNull(Object value, boolean scored) {
    if (scored ? !(value instanceof Boolean) : value != null) {
      throw new IllegalArgumentException("REVIEWED 要求布尔结论，PENDING/UNSURE 必须为 null");
    }
  }

  @SuppressWarnings("unchecked")
  public static Map<String, Object> qualityMetrics(List<Map<String, Object>> samples) {
    Map<String, Object> metrics = new LinkedHashMap<>();
    for (String dimension : List.of("faithfulness", "completeness")) {
      int eligible = 0, scored = 0, pending = 0, unsure = 0, invalid = 0, requested = 0;
      double sum = 0;
      for (var sample : samples) {
        if (Boolean.TRUE.equals(sample.get("evaluateGeneration")) && !RagEvalDataset.expectedReject(sample)) {
          requested++;
        }
        if (!qualityEligible(sample)) {
          continue;
        }
        eligible++;
        Object raw = sample.get(dimension + "Review");
        if (raw == null) {
          pending++;
          continue;
        }
        try {
          Map<String, Object> material = (Map<String, Object>) sample.get("qualityMaterials");
          Map<String, Object> current = materials(sample);
          if (material == null) {
            throw new IllegalArgumentException("缺少质量复核材料");
          }
          for (String key : current.keySet()) {
            if (!hash(current.get(key)).equals(hash(material.get(key)))) {
              throw new IllegalArgumentException("质量标签已过期");
            }
          }
          Map<?, ?> source = (Map<?, ?>) raw;
          if (!hash(material).equals(source.get("materialsSha256"))) {
            throw new IllegalArgumentException("质量标签材料哈希不匹配");
          }
          Map<String, Object> review = checked(raw, dimension.equals("faithfulness") ? FAITHFULNESS : COMPLETENESS,
              Map.of("materials", material, "materialsSha256", hash(material)));
          switch ((String) review.get("status")) {
            case "PENDING" -> pending++;
            case "UNSURE" -> unsure++;
            case "REVIEWED" -> {
              scored++;
              sum += dimension.equals("faithfulness") ? (Boolean.TRUE.equals(review.get("faithful")) ? 1 : 0)
                  : (double) ((List<?>) review.get("coveredKeyPointIds")).size() / ((List<?>) material.get("keyPoints")).size();
            }
            default -> throw new IllegalArgumentException("未知状态");
          }
        } catch (IllegalArgumentException | ClassCastException e) {
          invalid++;
        }
      }
      Map<String, Object> m = new LinkedHashMap<>();
      m.put("requestedSamples", requested);
      m.put("eligibleSamples", eligible);
      m.put("excludedExecutionSamples", requested - eligible);
      m.put("scoredSamples", scored);
      m.put("pendingSamples", pending);
      m.put("unsureSamples", unsure);
      m.put("invalidReviewSamples", invalid);
      m.put("coverage", eligible == 0 ? null : (double) scored / eligible);
      m.put("overallCoverage", requested == 0 ? null : (double) scored / requested);
      m.put("score", scored == 0 ? null : sum / scored);
      metrics.put(dimension, m);
    }
    return metrics;
  }

  /** 排序键后计算材料哈希，避免 Map 序列化顺序造成跨进程误差。 */
  static String hash(Object value) {
    try {
      byte[] bytes = MAPPER.writeValueAsString(canonical(value)).getBytes(StandardCharsets.UTF_8);
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("JDK 缺少 SHA-256", e);
    }
  }

  private static Object canonical(Object value) {
    if (value instanceof Map<?, ?> map) {
      Map<String, Object> sorted = new TreeMap<>();
      map.forEach((k, v) -> sorted.put(k.toString(), canonical(v)));
      return sorted;
    }
    if (value instanceof List<?> list) {
      return list.stream().map(RagHumanReview::canonical).toList();
    }
    return value;
  }

  private static Path writeNew(Path directory, String prefix, String content) throws IOException {
    Path root = directory.toAbsolutePath().normalize();
    Files.createDirectories(root);
    Path output = root.resolve(prefix + UUID.randomUUID() + ".json");
    Files.writeString(output, content, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
    return output;
  }

  @SuppressWarnings("unchecked")
  public static void main(String[] args) throws IOException {
    if (args.length == 4 && args[0].equals("export")) {
      Map<String, Object> report = MAPPER.readValue(Path.of(args[1]).toFile(), Map.class);
      List<Map<String, Object>> dataset = RagEvalDataset.load(args[2]);
      // 两份材料都校验完成后再写；第一轮只分发 semantic 文件。
      String semantic = MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(queue(report, dataset, "semantic"));
      String quality = MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(queue(report, dataset, "quality"));
      System.out.println(writeNew(Path.of(args[3]), "semantic-queue-", semantic));
      System.out.println(writeNew(Path.of(args[3]), "quality-queue-", quality));
    } else if (args.length == 5 && args[0].equals("import")
        || args.length == 6 && args[0].equals("import-both")) {
      Map<String, Object> report = MAPPER.readValue(Path.of(args[1]).toFile(), Map.class);
      List<Map<String, Object>> dataset = RagEvalDataset.load(args[2]);
      Map<String, Object> queue = MAPPER.readValue(Path.of(args[3]).toFile(), Map.class);
      Map<String, Object> updated = args.length == 6
          ? applyBoth(report, dataset, queue, MAPPER.readValue(Path.of(args[4]).toFile(), Map.class))
          : apply(report, dataset, queue);
      updated.put("sourceRunId", report.get("runId"));
      updated.put("runId", RagEvalRunId.reviewedRunId());
      updated.put("reviewImportedAt", Instant.now().toString());
      updated.put("reviewToolVersion", VERSION);
      RagEvalReportWriter.write(Path.of(args[args.length - 1]), (String) updated.get("runId"), updated);
      System.out.println("人工复核另存完成：" + updated.get("runId"));
    } else {
      throw new IllegalArgumentException("参数: export <report> <dataset-v2.jsonl> <输出目录> 或 import <report> <dataset-v2.jsonl> <queue> <输出目录>");
    }
  }
}
