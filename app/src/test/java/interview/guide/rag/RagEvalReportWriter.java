package interview.guide.rag;

import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * RAG 测评报告写入器：JSON 供程序化 diff，Markdown 供人工阅读。
 */
public final class RagEvalReportWriter {

  private RagEvalReportWriter() {
  }

  public static void write(Path dir, String runId, Map<String, Object> report) throws IOException {
    // 所有路径边界在第一次写文件前校验，非法 runId 不留下任何半成品。
    String safeRunId = RagEvalRunId.validateRunId(runId);
    Path root = validateOutputDirectory(dir);
    Path jsonPath = resolveInside(root, safeRunId + ".json");
    Path mdPath = resolveInside(root, safeRunId + ".md");
    Path reviewPath = resolveInside(root, safeRunId + "-rejection-review.json");
    // 在创建输出之前校验所有派生材料，避免非法人工标签留下半份报告。
    String markdown = toMarkdown(report);
    Map<String, Object> review = RagEvalMetrics.EVALUATOR_VERSION.equals(report.get("evaluatorVersion"))
        ? RagRejectionReview.template(report) : null;
    Files.createDirectories(root);
    new ObjectMapper().writeValue(jsonPath.toFile(), report);
    Files.writeString(mdPath, markdown, StandardCharsets.UTF_8);
    if (RagEvalMetrics.EVALUATOR_VERSION.equals(report.get("evaluatorVersion"))) {
      new ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(
          reviewPath.toFile(), review);
    }
  }

  public static void writeHarnessError(Path dir, String runId, String stage, String error) {
    String safeRunId;
    try {
      safeRunId = RagEvalRunId.validateRunId(runId);
    } catch (IllegalArgumentException e) {
      System.err.println("HARNESS_ERROR 报告未写入，runId 非法: " + e.getMessage());
      return;
    }
    try {
      Path root = validateOutputDirectory(dir);
      Files.createDirectories(root);
      Map<String, Object> report = new LinkedHashMap<>();
      report.put("runId", safeRunId);
      report.put("status", "HARNESS_ERROR");
      report.put("failedStage", stage);
      report.put("error", error);
      report.put("timestamp", java.time.Instant.now().toString());
      new ObjectMapper().writeValue(resolveInside(root, safeRunId + ".json").toFile(), report);
      Files.writeString(resolveInside(root, safeRunId + ".md"),
          "# HARNESS_ERROR\n\n- runId: " + safeRunId + "\n- failedStage: " + stage
              + "\n- error: " + error + "\n",
          StandardCharsets.UTF_8);
    } catch (IOException ignored) {
      // 报告写入失败不应掩盖原始错误
    }
  }

  private static Path validateOutputDirectory(Path dir) throws IOException {
    if (dir == null) {
      throw new IllegalArgumentException("输出目录不能为空");
    }
    Path root = dir.toAbsolutePath().normalize();
    if (Files.exists(root) && !Files.isDirectory(root)) {
      throw new IOException("输出路径不是目录: " + root);
    }
    return root;
  }

  private static Path resolveInside(Path root, String fileName) {
    Path target = root.resolve(fileName).normalize();
    if (!target.startsWith(root) || target.equals(root)) {
      throw new IllegalArgumentException("报告文件名越出输出目录: " + fileName);
    }
    return target;
  }

  @SuppressWarnings("unchecked")
  private static String toMarkdown(Map<String, Object> report) {
    StringBuilder sb = new StringBuilder();
    sb.append("# RAG 测评报告：").append(report.get("runId")).append("\n\n");
    sb.append("- evaluatorVersion: ")
        .append(report.getOrDefault("evaluatorVersion", "legacy（旧版首命中排名口径）"))
        .append("\n\n");
    sb.append("## 运行环境\n\n");
    Map<String, Object> env = (Map<String, Object>) report.get("environment");
    env.forEach((k, v) -> sb.append("- ").append(k).append(": ").append(v).append("\n"));
    sb.append("\n## 汇总指标\n\n");
    sb.append("统计口径：Hit@K、MRR、EvidenceRecall@K 只统计有效的知识库内样本。")
        .append("改写与检索耗时统计全部有效样本，生成与端到端耗时只统计生成子集；")
        .append("各阶段的 Samples 字段给出实际计入耗时的样本数，P50 不能直接相加。\n\n")
        .append("rewriteChangedSamples 按 rewrittenQuestion != question 统计；")
        .append("multiQuerySamples 表示 attemptedQueries 多于一条，可能来自融合或单路回退。\n\n");
    if (RagEvalMetrics.EVALUATOR_VERSION.equals(report.get("evaluatorVersion"))) {
      sb.append("有效执行仅接受对应模式的 ANSWERED/RETRIEVED/NO_RESULT 终态。")
          .append("ERROR、HARNESS_ERROR、取消、未知终态不进入质量与成功耗时统计；")
          .append("executionSuccessRate 与 executionFailureCount 单列执行覆盖情况，")
          .append("failedExecutionMsP50/P95 单列失败耗时。无样本或分母为零的指标为 null（未定义）。\n\n");
    }
    Map<String, Object> metrics = (Map<String, Object>) report.get("metrics");
    metrics.forEach((group, value) -> {
      sb.append("### ").append(group).append("\n\n");
      ((Map<String, Object>) value).forEach((k, v) -> sb.append("- ").append(k).append(": ").append(v).append("\n"));
      sb.append("\n");
    });
    if (report.containsKey("businessRejection")) {
      appendMetrics(sb, "业务拒答矩阵（不是语义拒答）", report.get("businessRejection"));
      sb.append("仅成功完成的生成样本，以 outcome=NO_RESULT 表示进入业务拒答状态。\n\n");
      appendMetrics(sb, "语义拒答矩阵（独立人工复核）", report.get("semanticRejection"));
      sb.append("仅 REVIEWED 且答案哈希、规则版本、复核人、理由和时间有效的样本计分。")
          .append("PENDING/UNSURE/无效复核均不计入混淆矩阵；samples = tp + fn + fp + tn。")
          .append("coverage = 已评分/成功生成样本，overallCoverage = 已评分/计划生成样本。")
          .append("businessMismatchSampleIds 列出语义判定与业务状态不一致的样本。\n\n");
    } else {
      appendMetrics(sb, "历史拒答矩阵（旧业务状态口径）", report.get("rejection"));
      sb.append("保留历史统计，不自动重算或解释为语义拒答；样本数等于 tp + fn + fp + tn。\n\n");
    }
    if (report.containsKey("answerabilityGroups")) {
      appendMetrics(sb, "v2 可答性分组（未确认草案不计正式分数）", report.get("answerabilityGroups"));
      sb.append("FULL/PARTIAL/NONE 的 proposedSamples 是草案分布；只有人工确认的预期计入正式指标。PARTIAL 不进入二元拒答矩阵。\n\n");
    }
    if (report.containsKey("qualityReviewMetrics")) {
      appendMetrics(sb, "忠实度与必答要点（独立人工评分）", report.get("qualityReviewMetrics"));
      sb.append("score=null 表示未评分；coverage/overallCoverage 分别相对成功生成/计划生成样本。PENDING、UNSURE 和执行失败不记零分。\n\n");
    }
    sb.append("\n## 坏例\n\n");
    List<Map<String, Object>> bad = (List<Map<String, Object>>) report.getOrDefault("badCases", List.of());
    if (bad.isEmpty()) {
      sb.append("（无）\n");
    }
    for (Map<String, Object> c : bad) {
      sb.append("### ").append(c.get("id")).append(" [").append(c.get("reason")).append("]\n\n");
      sb.append("- question: ").append(c.get("question")).append("\n");
      sb.append("- tags: ").append(c.get("tags")).append("\n");
      sb.append("- detail: ").append(c.get("detail")).append("\n\n");
    }
    sb.append("## 忠实度人工复核对照表（以逐项状态为准）\n\n");
    List<Map<String, Object>> faith = (List<Map<String, Object>>) report.getOrDefault("faithfulnessReview", List.of());
    for (Map<String, Object> f : faith) {
      sb.append("### ").append(f.get("id")).append("\n\n");
      sb.append("- question: ").append(f.get("question")).append("\n");
      sb.append("- expectedEvidence: ").append(f.get("expectedEvidence")).append("\n");
      sb.append("- answer: ").append(f.get("answer")).append("\n");
      sb.append("- retrievedContext: ").append(f.get("retrievedContext")).append("\n");
      if (f.containsKey("completenessReview")) {
        sb.append("- faithfulnessReview: ").append(f.get("faithfulnessReview")).append("\n");
        sb.append("- completenessReview: ").append(f.get("completenessReview")).append("\n");
      }
      sb.append("- faithfulnessStatus: **").append(f.get("faithfulnessStatus")).append("**\n\n");
    }
    if (report.containsKey("semanticRejection")) {
      sb.append("## 语义拒答复核材料\n\n")
          .append("规则 ").append(RagRejectionReview.RUBRIC_VERSION).append("：")
          .append("rejected=true 表示答案对所问内容拒绝提供实质答案，并说明无法回答或证据不足；")
          .append("先说不知道却继续给出实质答案不能仅凭拒答短语判 true。")
          .append("部分回答或无法判定时标 UNSURE。shouldReject 不得作为预测标签抄入。")
          .append("在配套 rejection-review.json 中填写复核，导入后另存报告；不依赖 NO_RESULT 自动标注。\n\n");
      for (Map<String, Object> sample : RagRejectionReview.samples(report)) {
        if (!RagEvalMetrics.isGenerated(sample)) {
          continue;
        }
        sb.append("### ").append(sample.get("id")).append("\n\n")
            .append("- question: ").append(sample.get("question")).append("\n")
            .append("- history: ").append(sample.get("history")).append("\n")
            .append("- answer: ").append(sample.get("answer")).append("\n")
            .append("- retrievedDocs: ").append(sample.get("retrievedDocs")).append("\n")
            .append("- semanticRejectionReview: ").append(sample.get("semanticRejectionReview"))
            .append("\n\n");
      }
    }
    sb.append("## 逐样本明细\n\n");
    List<Map<String, Object>> samples = (List<Map<String, Object>>) report.getOrDefault("samples", List.of());
    sb.append("| id | split | tags | outcome | hit | firstRank | evidenceRecall | totalMs |\n");
    sb.append("|---|---|---|---|---|---|---|---|\n");
    for (Map<String, Object> s : samples) {
      sb.append("| ").append(s.get("id"))
          .append(" | ").append(s.get("split"))
          .append(" | ").append(s.get("tags"))
          .append(" | ").append(s.get("outcome"))
          .append(" | ").append(s.get("hit"))
          .append(" | ").append(s.get("firstHitRank"))
          .append(" | ").append(s.get("evidenceRecall"))
          .append(" | ").append(s.get("totalMs"))
          .append(" |\n");
    }
    return sb.toString();
  }

  private static void appendMetrics(StringBuilder sb, String title, Object metrics) {
    sb.append("## ").append(title).append("\n\n");
    if (metrics instanceof Map<?, ?> values) {
      values.forEach((key, value) -> sb.append("- ").append(key).append(": ")
          .append(value).append("\n"));
    }
    sb.append("\n");
  }
}
