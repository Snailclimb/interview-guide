-- Only migrate known built-in presets on their original official endpoints.
-- Existing embedding indexes must continue using the model that produced them.
UPDATE llm_provider_config
SET model = 'qwen3.8-flash', updated_at = CURRENT_TIMESTAMP
WHERE builtin AND id = 'dashscope' AND model = 'qwen3.5-flash'
  AND base_url = 'https://dashscope.aliyuncs.com/compatible-mode/v1';

UPDATE llm_provider_config
SET model = 'deepseek-flash', updated_at = CURRENT_TIMESTAMP
WHERE builtin AND id = 'deepseek' AND base_url = 'https://api.deepseek.com'
  AND model IN ('deepseek-v4-flash', 'deepseek-chat', 'deepseek-reasoner');

UPDATE llm_provider_config
SET model = 'kimi-k3.1-pro', temperature = 1, updated_at = CURRENT_TIMESTAMP
WHERE builtin AND id = 'kimi' AND base_url = 'https://api.moonshot.cn/v1'
  AND model IN ('kimi-latest', 'kimi-k2.6', 'kimi-k2.5', 'kimi-k2-thinking', 'kimi-k2');

UPDATE llm_provider_config
SET model = 'glm-5.3', updated_at = CURRENT_TIMESTAMP
WHERE builtin AND id = 'glm' AND model = 'glm-5'
  AND base_url = 'https://open.bigmodel.cn/api/paas/v4';
