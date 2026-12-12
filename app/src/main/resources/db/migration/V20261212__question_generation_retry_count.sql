-- 队列投递可能失败或重复，同一生成任务的重试次数随状态一并持久化。
ALTER TABLE knowledge_bases
  ADD COLUMN question_gen_retry_count INTEGER NOT NULL DEFAULT 0;
