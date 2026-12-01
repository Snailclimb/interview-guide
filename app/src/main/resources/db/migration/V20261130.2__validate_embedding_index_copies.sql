-- Rebuild unusable legacy copies on demand, including rollback targets.
DELETE FROM embedding_index_copy WHERE vector_norm(embedding) = 0;

ALTER TABLE embedding_index_copy
  ADD CONSTRAINT embedding_index_copy_nonzero CHECK (vector_norm(embedding) > 0);
