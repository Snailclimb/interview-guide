package interview.guide.rag;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 不连接数据库、不探测模型、不重置任何数据的运行准备检查。 */
public final class RagEvalPreflight {
  private RagEvalPreflight() {
  }

  public static void main(String[] args) throws IOException {
    if (args.length != 1) {
      throw new IllegalArgumentException("用法: outdir（读取显式环境变量，不读取 .env）");
    }
    Map<String, Object> report = inspect(System.getenv());
    System.out.println(RagEvalComparison.write(Path.of(args[0]), "preflight", report));
    if (!Boolean.TRUE.equals(report.get("configurationValid"))) {
      throw new IllegalStateException("准备配置未满足，报告已保存；未连接任何外部服务");
    }
  }

  public static Map<String, Object> inspect(Map<String, String> env) {
    Map<String, Object> result = new LinkedHashMap<>();
    List<String> problems = new ArrayList<>();
    result.put("schemaVersion", "rag-preflight-v1");
    try {
      result.put("isolation", RagEvalIsolation.target(env).snapshot());
    } catch (IllegalArgumentException e) {
      problems.add(e.getMessage());
    }
    try {
      String dataset = env.getOrDefault("RAG_EVAL_DATASET_FILE",
          RagEvalDataset.resourceName(env.getOrDefault("RAG_EVAL_DATASET", "v1")));
      var rows = RagEvalDataset.load(dataset);
      var selected = RagEvalSelection.select(rows, RagEvalComparison.read(env.getOrDefault(
          "RAG_EVAL_MANIFEST", RagEvalSelection.DEFAULT_MANIFEST)), env.getOrDefault("RAG_EVAL_SPLIT", "dev"),
          env.getOrDefault("RAG_EVAL_GENERATION", "dataset"));
      result.put("selection", selected.snapshot());
      result.put("unconfirmedExpectedLabels", selected.rows().stream().filter(r -> !RagEvalDataset.confirmed(r)).count());
      result.put("requestedGenerationSamples", selected.rows().stream().filter(r -> Boolean.TRUE.equals(r.get("evaluateGeneration"))).count());
      result.put("splitter", RagEvalSplitter.validate(env.getOrDefault("RAG_EVAL_SPLITTER", "production")));
      String optionsFile = env.get("RAG_EVAL_MODEL_OPTIONS_FILE");
      result.put("modelOptions", optionsFile == null ? "PROVIDER_DEFAULT_UNPINNED"
          : RagEvalModelOptions.from(RagEvalComparison.read(optionsFile)).snapshot());
      result.put("runId", RagEvalRunId.forTag(env.getOrDefault("RAG_EVAL_RUN_TAG", "preflight")));
      result.put("generationTimeoutSeconds",
          RagEvalGeneration.timeout(env.get("RAG_EVAL_GENERATION_TIMEOUT_SECONDS")).toSeconds());
    } catch (IOException | RuntimeException e) {
      // 不回显文件内容、环境变量值或可能包含密钥的解析器上下文。
      problems.add("数据、清单、split、生成模式、分块模式、模型参数、生成时限或 run tag 校验失败："
          + e.getClass().getSimpleName());
    }
    result.put("configurationValid", problems.isEmpty());
    result.put("problems", problems);
    result.put("services", "NOT_CHECKED: 此工具不联网，不能证明端口对应服务隔离或模型支持参数");
    result.put("releaseQuality", "UNEVALUATED: 人工复核、独立 holdout、真实运行与质量门禁另行完成");
    result.put("paidCalls", 0);
    result.put("databaseMutations", 0);
    return result;
  }
}
