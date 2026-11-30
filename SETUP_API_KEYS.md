# 🔑 API 密钥配置指南

语音面试功能需要配置以下 API 密钥才能正常工作。

## 📋 必需的 API 服务

### 阿里云百炼 AI (DashScope)

**用途**:
- **LLM 对话**: 生成面试问题、评估回答
- **ASR 语音识别**: 将用户语音实时转换为文本（qwen3-asr-flash-realtime）
- **TTS 语音合成**: 将 AI 回答实时转换为语音（qwen3-tts-flash-realtime）

**统一 API Key**: 一个密钥即可使用所有功能，无需分别申请！

**获取步骤**:
1. 访问 [阿里云百炼平台](https://bailian.console.aliyun.com/)
2. 登录/注册阿里云账号
3. 开通 DashScope 服务（有免费额度）
4. 创建 API Key
5. 复制 API Key

**配置变量**:
```bash
AI_BAILIAN_API_KEY=sk-xxxxxxxxxxxxxxxxxxxxxxxx
```

聊天、语音识别和语音合成按各自服务计费。可在服务商控制台查看当前计费档和账户额度。[百炼计费说明](https://help.aliyun.com/zh/model-studio/billing-for-model-studio) · [DeepSeek 模型与工具计费](https://api-docs.deepseek.com/quick_start/pricing/)

---

## ⚙️ 配置步骤

### 方式 1: 使用 .env 文件（推荐）

1. 复制示例配置文件：
```bash
cp .env.example .env
```

2. 编辑 `.env` 文件，填入您的实际密钥：
```bash
# 使用您自己的密钥替换以下占位符
AI_BAILIAN_API_KEY=sk-your-actual-key-here

# 可选：选择不同的 LLM 模型
# 默认 Flash 档，也可改为 qwen4-max
AI_MODEL=qwen3.8-flash
```

3. 启动应用时会自动读取 `.env` 文件

### 方式 2: 使用环境变量

```bash
# Linux/Mac
export AI_BAILIAN_API_KEY=sk-your-key
export AI_MODEL=qwen3.8-flash  # 可选

# Windows PowerShell
$env:AI_BAILIAN_API_KEY="sk-your-key"
$env:AI_MODEL="qwen3.8-flash"  # 可选
```

### 方式 3: 在 IDE 中配置

**IDEA**:
1. Run → Edit Configurations
2. 选择 Spring Boot 配置
3. Environment variables 中添加上述变量

**VS Code**:
1. 创建 `.vscode/launch.json`
2. 添加 env 配置

---

## 🔍 验证配置

启动应用后，检查日志：

```
✅ 成功日志示例:
QwenAsrService initialized with model: qwen3-asr-flash-realtime
QwenTtsService initialized with model: qwen3-tts-flash-realtime, voice: Cherry
DashScope LLM service initialized

❌ 失败日志示例:
WebSocket failed: Expected HTTP 101 response but was '401 Unauthorized'
（说明 API Key 无效或未配置）
```

---

## 💡 成本优化建议

1. **使用免费额度**: 新用户都有免费试用额度
2. **限制并发**: 配置 `rate-limit` 参数控制并发数
3. **选择合适模型**:
   - 开发测试可使用 Flash 档并设置调用预算
   - 生产环境优先按场景选择，当前默认使用 `qwen3.8-flash`
4. **控制面试时长**: 通过 `plannedDuration` 参数限制面试时长

---

## 🆘 常见问题

**Q: 必须使用阿里云吗？**

A: 聊天可选择不同 Provider。实时语音识别使用百炼。语音合成默认使用百炼，也可在部署环境设置 `APP_VOICE_TTS_PROVIDER=deepseek` 和 `PROVIDER_DEEPSEEK_API_KEY` 后重启。

**Q: 如何降低成本？**

A: 1) 选择 Flash 档；2) 限制面试时长；3) 添加用户配额限制

**Q: API 密钥会泄露吗？**

A: `.env` 文件已加入 `.gitignore`，不会提交到 Git。请妥善保管您的密钥。

**Q: 测试时需要付费吗？**

A: 阿里云新用户有免费额度，足够测试使用。正式上线后再考虑付费。

**Q: 一个 API Key 真的够用吗？**

A: 是的！项目已升级到 Qwen3 实时语音模型，LLM、ASR、TTS 共用一个 DashScope API Key，无需分别申请。

---

## 📞 获取帮助

- 阿里云文档: https://help.aliyun.com/
- DashScope 文档: https://help.aliyun.com/zh/dashscope/
- Qwen3 实时语音文档: https://help.aliyun.com/zh/model-studio/realtime-api-reference
