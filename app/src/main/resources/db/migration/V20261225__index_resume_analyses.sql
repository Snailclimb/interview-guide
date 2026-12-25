-- 按简历查询最新分析和历史记录，时间相同时以主键倒序区分。
CREATE INDEX IF NOT EXISTS idx_resume_analyses_resume_time
  ON resume_analyses (resume_id, analyzed_at DESC, id DESC);
