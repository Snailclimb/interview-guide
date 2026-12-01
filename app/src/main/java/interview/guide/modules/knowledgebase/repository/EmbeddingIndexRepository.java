package interview.guide.modules.knowledgebase.repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** The source of truth for a generation is the set of live chunk IDs in vector_store. */
@Repository
@RequiredArgsConstructor
public class EmbeddingIndexRepository {
  private final JdbcTemplate jdbc;

  public record Job(UUID lease, String provider, String profile) {}
  public record Chunk(UUID id, String content) {}

  public Job claim(UUID lease) {
    return jdbc.query("""
        UPDATE llm_global_setting s SET embedding_lease=?, embedding_lease_until=now()+interval '10 minutes'
        FROM llm_provider_config p
        WHERE s.id=1 AND s.pending_embedding_provider=p.id AND NOT s.embedding_rebuild_failed
          AND (s.embedding_lease IS NULL OR s.embedding_lease_until < now())
        RETURNING p.id, embedding_profile(p)::text
        """, (rs, n) -> new Job(lease, rs.getString(1), rs.getString(2)), lease)
        .stream().findFirst().orElse(null);
  }

  public List<Chunk> missing(Job job) {
    return jdbc.query("""
        SELECT v.id, v.content FROM vector_store v
        WHERE NOT EXISTS (SELECT 1 FROM embedding_index_copy c WHERE c.profile=?::jsonb AND c.chunk_id=v.id)
        ORDER BY v.id LIMIT 10
        """, (rs, n) -> new Chunk(rs.getObject(1, UUID.class), rs.getString(2)), job.profile());
  }

  public boolean lockLease(Job job) {
    return !jdbc.queryForList("""
        SELECT id FROM llm_global_setting WHERE id=1 AND embedding_lease=?
          AND pending_embedding_provider=? FOR UPDATE
        """, Long.class, job.lease(), job.provider()).isEmpty();
  }

  public void saveBatch(Job job, List<Chunk> chunks, List<float[]> embeddings) {
    List<Object[]> rows = new ArrayList<>(chunks.size());
    for (int i = 0; i < chunks.size(); i++) {
      Chunk chunk = chunks.get(i);
      rows.add(new Object[]{job.profile(), Arrays.toString(embeddings.get(i)), chunk.id(), chunk.content()});
    }
    jdbc.batchUpdate("""
        INSERT INTO embedding_index_copy(profile, chunk_id, embedding)
        SELECT ?::jsonb, id, ?::vector FROM vector_store WHERE id=? AND content IS NOT DISTINCT FROM ?
        ON CONFLICT DO NOTHING
        """, rows);
  }

  public void release(Job job, boolean failed) {
    jdbc.update("""
        UPDATE llm_global_setting SET embedding_lease=NULL, embedding_lease_until=NULL,
          embedding_rebuild_failed=? WHERE id=1 AND embedding_lease=?
        """, failed, job.lease());
  }

  /** Caller holds the settings row lock and has rechecked coverage in the same transaction. */
  public void publish(Job job) {
    jdbc.update("""
        DELETE FROM embedding_index_copy WHERE profile <> ?::jsonb AND profile NOT IN (
          SELECT embedding_profile(p) FROM llm_provider_config p JOIN llm_global_setting s
            ON p.id=s.default_embedding_provider_id WHERE s.id=1)
        """, job.profile());
    jdbc.update("""
        INSERT INTO embedding_index_copy(profile,chunk_id,embedding)
        SELECT coalesce(v.metadata::jsonb->'embedding_profile', embedding_profile(p)), v.id, v.embedding
        FROM vector_store v CROSS JOIN llm_global_setting s
        JOIN llm_provider_config p ON p.id=s.default_embedding_provider_id WHERE s.id=1
          AND vector_norm(v.embedding) > 0
        ON CONFLICT DO NOTHING
        """);
    jdbc.update("""
        UPDATE llm_global_setting SET default_embedding_provider_id=?, pending_embedding_provider=NULL,
          embedding_epoch=embedding_epoch+1, embedding_lease=NULL, embedding_lease_until=NULL,
          embedding_rebuild_failed=false, updated_at=CURRENT_TIMESTAMP WHERE id=1
        """, job.provider());
    jdbc.update("""
        UPDATE vector_store v SET embedding=c.embedding,
          metadata=jsonb_set(coalesce(v.metadata::jsonb,'{}'),'{embedding_profile}',c.profile)::json
        FROM embedding_index_copy c WHERE c.chunk_id=v.id AND c.profile=?::jsonb
        """, job.profile());
    jdbc.update("DELETE FROM embedding_index_copy WHERE profile=?::jsonb", job.profile());
  }
}
