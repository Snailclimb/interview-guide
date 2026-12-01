package interview.guide.rag;

import interview.guide.modules.knowledgebase.service.RagQueryExecution;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 同一次生产查询向量的全量余弦参考排名；不再请求 Embedding，不冒充 HNSW 的实际候选轨迹。 */
public final class RagCandidateAudit {
  public record Chunk(String id, int index, String text, float[] embedding) {
    public Chunk {
      embedding = embedding.clone();
    }
  }
  public record Query(String text, float[] embedding) {
    public Query {
      embedding = embedding.clone();
    }
  }

  private boolean active;
  private final List<Query> captured = new ArrayList<>();

  public synchronized void begin() {
    if (active) {
      throw new IllegalStateException("候选取证不支持重叠的样本执行");
    }
    captured.clear();
    active = true;
  }

  public synchronized void capture(String query, float[] embedding) {
    if (active) {
      captured.add(new Query(query, embedding));
    }
  }

  public synchronized List<Query> end() {
    active = false;
    var result = List.copyOf(captured);
    captured.clear();
    return result;
  }

  public static Map<String, Object> analyze(List<Chunk> corpus, List<Query> queries,
      RagQueryExecution execution, List<RagEvalSample.Evidence> evidence) {
    if (!queries.stream().map(Query::text).toList().equals(execution.attemptedQueries())) {
      throw new IllegalArgumentException("捕获的查询向量与实际 attemptedQueries 不一致");
    }
    if (corpus.isEmpty()) {
      throw new IllegalArgumentException("候选 corpus 不能为空");
    }
    Set<String> ids = new HashSet<>();
    for (var chunk : corpus) {
      if (!ids.add(chunk.id())) {
        throw new IllegalArgumentException("候选 corpus ID 重复");
      }
    }
    List<String> finalTexts = execution.retrievedDocs().stream().map(RagQueryExecution.RetrievedDoc::text).toList();
    List<Map<String, Object>> attempts = new ArrayList<>();
    for (Query query : queries) {
      List<Map<String, Object>> candidates = new ArrayList<>();
      for (Chunk chunk : corpus) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", chunk.id());
        row.put("chunkIndex", chunk.index());
        row.put("contentSha256", RagEvalDataset.sha256(chunk.text()));
        row.put("similarity", cosine(query.embedding(), chunk.embedding()));
        row.put("inFinalContext", finalTexts.contains(chunk.text()));
        row.put("evidenceIds", evidence.stream().filter(e -> RagEvalSample.normalize(chunk.text())
            .contains(RagEvalSample.normalize(e.text()))).map(RagEvalSample.Evidence::id).toList());
        candidates.add(row);
      }
      candidates.sort(Comparator.<Map<String, Object>>comparingDouble(r -> ((Number) r.get("similarity")).doubleValue())
          .reversed().thenComparing(r -> r.get("id").toString()));
      for (int i = 0; i < candidates.size(); i++) {
        var row = candidates.get(i);
        double score = ((Number) row.get("similarity")).doubleValue();
        boolean tied = i > 0 && near(score, candidates.get(i - 1))
            || i + 1 < candidates.size() && near(score, candidates.get(i + 1));
        row.put("referenceRank", i + 1);
        row.put("aboveThreshold", score > execution.resolvedMinScore());
        row.put("insideReferenceTopK", i < execution.resolvedTopK());
        row.put("boundaryOrTie", tied || Math.abs(score - execution.resolvedMinScore()) <= 1e-6);
        row.put("observation", Boolean.TRUE.equals(row.get("inFinalContext")) ? "SELECTED_IN_FINAL_CONTEXT"
            : Boolean.TRUE.equals(row.get("boundaryOrTie")) ? "TIE_OR_THRESHOLD_BOUNDARY"
            : score < execution.resolvedMinScore() ? "BELOW_THRESHOLD"
            : i >= execution.resolvedTopK() ? "OUTSIDE_REFERENCE_TOP_K" : "NOT_SELECTED_DESPITE_REFERENCE_ELIGIBILITY");
      }
      attempts.add(Map.of("query", query.text(), "queryEmbedding", query.embedding(),
          "queryEmbeddingSha256", vectorHash(query.embedding()), "candidateCount", corpus.size(), "candidates", candidates));
    }
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("schemaVersion", "rag-candidate-audit-v1");
    result.put("status", "COMPLETE");
    result.put("method", "SAME_QUERY_EMBEDDING_FULL_CORPUS_COSINE_REFERENCE");
    result.put("limitation", "参考排名不是 HNSW 实际候选轨迹；并列、浮点边界、近似索引和多查询融合需分开解释");
    result.put("additionalEmbeddingCalls", 0);
    result.put("topK", execution.resolvedTopK());
    result.put("minScore", execution.resolvedMinScore());
    result.put("attempts", attempts);
    return result;
  }

  private static boolean near(double score, Map<String, Object> row) {
    return Math.abs(score - ((Number) row.get("similarity")).doubleValue()) <= 1e-6;
  }

  static double cosine(float[] a, float[] b) {
    if (a.length == 0 || a.length != b.length) {
      throw new IllegalArgumentException("向量维度不匹配或为空");
    }
    double dot = 0, left = 0, right = 0;
    for (int i = 0; i < a.length; i++) {
      if (!Float.isFinite(a[i]) || !Float.isFinite(b[i])) {
        throw new IllegalArgumentException("向量包含非有限值");
      }
      dot += (double) a[i] * b[i];
      left += (double) a[i] * a[i];
      right += (double) b[i] * b[i];
    }
    if (left == 0 || right == 0) {
      throw new IllegalArgumentException("零向量无法计算余弦");
    }
    return Math.max(-1, Math.min(1, dot / Math.sqrt(left * right)));
  }

  public static float[] parseVector(String text) {
    if (text == null || !text.startsWith("[") || !text.endsWith("]")) {
      throw new IllegalArgumentException("非法 pgvector 文本");
    }
    String[] parts = text.substring(1, text.length() - 1).split(",");
    float[] values = new float[parts.length];
    for (int i = 0; i < parts.length; i++) {
      values[i] = Float.parseFloat(parts[i]);
    }
    cosine(values, values);
    return values;
  }

  public static String vectorHash(float[] vector) {
    ByteBuffer bytes = ByteBuffer.allocate(vector.length * Float.BYTES);
    for (float value : vector) {
      bytes.putFloat(value);
    }
    try {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes.array()));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("JDK 缺少 SHA-256", e);
    }
  }
}
