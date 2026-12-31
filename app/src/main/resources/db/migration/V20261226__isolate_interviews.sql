-- 历史日程和没有关联简历的面试归默认管理员，关联简历的会话沿用简历归属。
ALTER TABLE interview_schedule ADD COLUMN user_id BIGINT;
UPDATE interview_schedule SET user_id = 1;
ALTER TABLE interview_schedule ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE interview_schedule
  ADD CONSTRAINT fk_interview_schedule_user FOREIGN KEY (user_id) REFERENCES app_users (id);
CREATE INDEX idx_interview_schedule_user_time ON interview_schedule (user_id, interview_time);

ALTER TABLE interview_sessions ADD COLUMN user_id BIGINT;

UPDATE interview_sessions s
SET user_id = r.user_id
FROM resumes r
WHERE s.resume_id = r.id;
UPDATE interview_sessions SET user_id = 1 WHERE user_id IS NULL;

ALTER TABLE interview_sessions ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE interview_sessions ADD CONSTRAINT fk_interview_sessions_user
  FOREIGN KEY (user_id) REFERENCES app_users (id);

DROP INDEX uk_interview_sessions_request_id;
ALTER TABLE interview_sessions ADD CONSTRAINT uk_interview_sessions_user_request
  UNIQUE (user_id, request_id);
CREATE INDEX idx_interview_sessions_user_created ON interview_sessions (user_id, created_at);

-- 旧版语音 user_id 是客户端标识，保留原值但不用于鉴权。
ALTER TABLE voice_interview_sessions ADD COLUMN account_user_id BIGINT;

UPDATE voice_interview_sessions s
SET account_user_id = r.user_id
FROM resumes r
WHERE s.resume_id = r.id;
UPDATE voice_interview_sessions SET account_user_id = 1 WHERE account_user_id IS NULL;

ALTER TABLE voice_interview_sessions RENAME COLUMN user_id TO legacy_user_id;
ALTER TABLE voice_interview_sessions RENAME COLUMN account_user_id TO user_id;
ALTER TABLE voice_interview_sessions ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE voice_interview_sessions ADD CONSTRAINT fk_voice_interview_sessions_user
  FOREIGN KEY (user_id) REFERENCES app_users (id);
CREATE INDEX idx_voice_interview_sessions_user_updated ON voice_interview_sessions (user_id, updated_at);
