# RAG 测评集（P1-01）

最小可复现的 RAG 基线测评：固定数据集 + 固定配置 + 独立可销毁环境，一条命令产出 JSON/Markdown 报告。

## 运行方式

前置条件：本机 Docker（PostgreSQL + pgvector、Redis）、`.env` 中已配置可用的 Embedding/Chat Provider。

```bash
# 基线（Chunk 800 + 关闭改写，rag-eval Profile 固定）
RUN_RAG_EVAL=true ./gradlew :app:ragEvaluation --no-daemon

# 对照（开启改写，独立 run）
RUN_RAG_EVAL=true APP_AI_RAG_REWRITE_ENABLED=true ./gradlew :app:ragEvaluation --no-daemon
```

- `RUN_RAG_EVAL`：双保险开关之一（另一层是 `rag-eval` 标签，普通 `:app:test` 不会运行本测评）。
- 命令行显式设置的环境变量优先于 `.env`，便于独立切换改写、融合和分块配置。
- Redis 隔离：`rag-eval` Profile 默认使用 database 1（可用 `REDIS_DATABASE` 覆盖），显式设为 0 会被测评启动守卫拒绝；task 会自动加载根目录 `.env`（含 `APP_AI_CONFIG_ENCRYPTION_KEY` 等）。
- 普通测试命令 `./gradlew :app:test` 通过 `excludeTags 'rag-eval'` 排除本测评，不产生付费调用。

## 环境隔离

- 每次运行使用独立的 PostgreSQL 逻辑库 `interview_guide_rag_eval`：启动前 drop & create（含 Flyway 迁移），结束后 drop，不触碰开发库。
- 测评知识库为库内两条临时 `knowledge_bases` 记录，随库销毁。
- Redis 使用独立 database index，Stream 消息与开发环境互不可见。

## 数据 Schema（dataset-v1.jsonl，40 条）

| 字段 | 说明 |
|---|---|
| `id` | 稳定唯一；前缀对应题型：fact-/para-/ctx-/chunk-/oos- |
| `question` | 用户问题 |
| `history` | 可选多轮上下文 `{role, content}`（仅 ctx- 类使用） |
| `fixture` | 固定知识库文件名（fixtures/ 下），不写运行时 ID |
| `expectedEvidence` | 证据锚点 `[{id, text}]`；片段含任一锚点即命中，多锚点用于覆盖率 |
| `shouldReject` | 知识库外问题标记（oos- 类全部为 true） |
| `tags` | 题型分组统计键 |
| `split` | `dev`（30）/ `holdout`（10）；当前入口每轮全跑并分组汇总，尚未隔离调参与终评 |
| `evaluateGeneration` | 是否执行端到端生成（固定 10 条 dev 站内样本 + 全部 8 条 oos） |

题型分布：12 直接事实 / 8 同义改写 / 6 多轮上下文 / 6 跨段 / 8 知识库外；dev 30 条 / holdout 10 条。默认生产分块配置下，每篇 fixture 的 Chunk 数大于最大 Top K（20），跨段样本锚点经 `RagEvalCorpusTest` 校验确实落在不同 Chunk。块数约束用于避免候选集过小；Kafka、RabbitMQ 等同领域干扰内容另有断言，用于误召回与拒答场景。

所有内容人工编写，无真实手机号、邮箱、姓名与公司信息。

## 指标定义

- **Hit@K**：前 K 个片段中至少出现一个期望证据锚点的样本占比。
- **EvidenceRecall@K**：命中锚点数 / 该样本全部锚点数（按证据锚点口径，非标准 IR 的 Document Recall；锚点匹配前做大小写、空白与 Markdown 归一化）。
- **MRR**：每题取所有证据锚点的最小命中排名，再求倒数均值；未命中计 0，不受锚点标注顺序影响。
- **业务拒答**（`businessRejection`）：成功生成子集以 `shouldReject` 为实际标签、`outcome=NO_RESULT` 为业务拒答，检查业务识别行为，不代表语义拒答质量。
- **语义拒答**（`semanticRejection`）：同样以 `shouldReject` 为实际标签，但预测值来自独立人工复核的 `rejected`，只统计有效 `REVIEWED` 条目；`PENDING`、`UNSURE`、无效复核和执行失败均不进入混淆矩阵。
- **忠实度**：固定 10 条生成样本人工复核，报告字段 `faithfulnessStatus: PASS|FAIL|UNSURE|PENDING`。
- **耗时**：P50/P95 总耗时、改写、检索、生成分阶段耗时（来自 `RagQueryExecution` 轨迹）。
- **Token**：当前离线链路使用 `.content()`，报告尚未采集 usage；模型层 Observation 指标是否可用需另外验证。
- **坏例**：MRR 排名 > 3、EvidenceRecall < 1、业务拒答状态与预期不一致及执行失败逐条列出。业务状态问题使用 `BUSINESS_*` 原因，不把未复核的答案直接标成语义拒答失败。

统计范围：计划检索质量样本为 32 条知识库内题，计划生成样本为 18 条（10 条 dev 站内题 + 8 条 oos）。只有该模式的成功终态才计入有效样本：生成允许 `ANSWERED/NO_RESULT`，纯检索允许 `RETRIEVED/NO_RESULT`。`ERROR`、`HARNESS_ERROR`、`CANCEL/CANCELLED`、未知或缺失终态均被排除并单独计数。缺少生成轨迹不再伪造为 `NO_RESULT`，而是 `HARNESS_ERROR`。任何执行失败都会在报告保存后使 `ragEvaluation` 失败，避免只评成功请求造成幸存者偏差。

`executionSuccessRate`、`executionFailureCount` 和各错误计数单列执行覆盖情况；改写/检索耗时统计成功样本，生成/端到端耗时统计成功生成样本，失败总耗时单独输出 `failedExecution*`。各阶段分位数不能直接相加。这个检查只保证执行完整性，尚未设置 Hit@K 等质量放行阈值。

两个拒答矩阵都输出 `requestedSamples`（计划生成）、`eligibleSamples`（成功生成）、`excludedExecutionSamples`、`samples`（实际评分）、`coverage`（评分/成功生成）、`overallCoverage`（评分/计划生成）。语义矩阵另有 `pendingSamples`、`unsureSamples`、`invalidReviewSamples` 和 `businessMismatchSampleIds`。无样本或指标分母为零时输出 `null`，不伪造通过率或零分；例如没有正类时 Recall 未定义。

新报告同时输出 `validSamples`、各阶段的 `*Samples` 和拒答矩阵的 `samples`。`rewriteChangedSamples` 按逐样本 `rewrittenQuestion != question` 计数；`multiQuerySamples` 统计 `attemptedQueries` 多于一条的样本，可能来自双路融合或单路回退，不能直接等同于融合次数。

## 报告

- 原始输出：`app/build/reports/rag-eval/<run-id>.json` 与同名 `.md`（build 目录不入 Git）。
- 正式基线：人工复核并确认脱敏后，复制到本目录 `baselines/<run-id>.json|.md` 入 Git，与 dataset/fixture/Prompt hash、Git SHA、模型标识绑定。
- 配置快照读取 Spring 实际绑定的值，包含完整 vectorization、search 和 history 参数，不仅记录环境变量中的 chunkSize。
- 新报告使用 `evaluatorVersion=rag-eval-v3`：保留 `evidence-rank-v2` 的首命中修复，新增执行失败隔离和业务/语义拒答分离。旧 `rejection`、`predictedReject` 被明确的 `businessRejection`、`businessRejected` 及独立 `semanticRejection`、`semanticRejectionReview` 取代，不提供含混的兼容别名。
- 历史归档保持原样，不通过改版本号来冒充重跑结果。旧 MRR 可能受首命中排名 bug 影响；旧拒答 F1 是业务状态口径，不能解释成模型不会拒答。旧报告只保存片段前 200 字，不保证能完整重算；v3 额外保留完整检索文本、问题历史和期望证据供复核。

## 生产侧拒答识别

同步与流式入口共用 `RagRefusalDetector`（`full-answer-rules-v1`）。流式 chunk 实时透传，在正常完成后、追加来源尾注前，使用完整正文判定；不再只检查前 120 字，也不因开头出现“信息不足”就提前取消生成。识别到自然语言拒答时，轨迹为 `NO_RESULT`、请求指标为 `reject`，保留原回答且不追加来源；正常或部分回答仍为 `ANSWERED`。

规则覆盖直接无法作答、知识库缺失信息及范围说明，处理 Markdown 标题和加粗；引用中的短语不单独构成拒答，包含实质回答或规则无法确认的正文时保留回答。它仍是中文业务启发式，可能漏判或误判，不能作为独立语义标签来源，`semanticRejectionReview` 仍默认 `PENDING`。

拒答原因分为 `invalid_request`（请求无效）、`no_hit`（检索无命中）和 `model_refusal`（有检索结果但模型拒答）。新增标签值需纳入监控面板；旧历史序列中的 `no_hit` 仍包含生成拒答，跨版本比较时应区分。模型空回答按 `ERROR` 处理；中途错误或取消不能根据已输出的拒答开头记成成功拒答。

回归测试直接读取第一版归档的 8 条知识库外原始回答，验证同步与逐字流式入口；另覆盖拒答信号晚于 120 字、不同 chunk 边界、引述/条件句、部分作答、错误、取消和空输出。这里只回放固定文本，不调用模型，也不重写历史报告。新评测报告配置快照包含 `refusalDetectorVersion`，真实重跑与人工语义复核仍需单独执行。

## 独立语义拒答人工复核（不调用模型）

每个 v3 报告同时生成 `<run-id>-rejection-review.json`，只包含成功生成样本。`businessRejected` 原样记录业务状态；`semanticRejectionReview` 默认 `PENDING`、`rejected=null`，即使业务状态是 `NO_RESULT` 也不自动判语义拒答。

复核规则版本为 `semantic-refusal-human-v1`：根据报告中的问题、必要历史、实际上下文和完整答案判断。`rejected=true` 表示答案拒绝提供所问的实质答案，并说明无法回答或证据不足；先说不知道再继续给出答案不能只凭关键词判 true。正常作答标 false，部分回答或无法判定标 `UNSURE`；不要直接把 `shouldReject` 复制成预测值。

在配套文件中修改需要复核的条目，保留 `runId`、`sampleId`、完整 `answerSha256` 和 `rubricVersion`。以下是条目结构示意（哈希须保留生成值）：

```json
{
  "sampleId": "oos-02",
  "answerSha256": "保留生成的 64 位 SHA-256",
  "rubricVersion": "semantic-refusal-human-v1",
  "status": "REVIEWED",
  "rejected": true,
  "reason": "答案说明知识库缺少配置方法，没有继续提供配置步骤。",
  "reviewer": "实际复核人",
  "reviewedAt": "2026-10-19T08:00:00Z"
}
```

`REVIEWED` 必须提供布尔 `rejected`；`UNSURE` 必须保留 `rejected=null`。两者都要求非空理由、复核人和有效 ISO-8601 时间。未复核项保留 `PENDING`，可分批导入。

```bash
./gradlew :app:ragEvaluationReview --no-daemon \
  --args="/absolute/path/run.json /absolute/path/run-rejection-review.json /absolute/path/reviewed"
```

该任务只读取本地 JSON，不启动 Spring 或访问 PostgreSQL、Redis、模型。导入校验 run、样本、答案哈希和规则版本，拒绝重复/未知样本、错误执行样本、缺失或格式错误的标注；任一条非法时整批不写结果。结果以新的 `-reviewed-<UUID>` runId 另存 JSON、Markdown 和复核模板，保留 `sourceRunId`，不覆盖原始报告。语义分数与业务不一致样本列表重新计算，未提交样本保留原状态。

导入仅接受 v3 报告，不自动转换历史报告。旧归档仍是旧口径；代码测试中的人工标签只用于验证统计，不替代真实样本的人工验收。2026-10-19 已完成一次真实重跑，结果见下文；正式人工语义标签仍待确认。

## 后续实施与交接

详细任务拆分、审查发现、回归用例和验收标准见 [RAG 离线评测后续实施方案](../../../../../docs/testing/rag-offline-evaluation-handoff.md)。本次审查额外复现了技术否定句与冒号后实质回答被误拒答的问题，已作为待修复用例保存；当前提交为阶段性成果，不能解释为发布质量验收完成。

## 2026-10-19 真实重跑结果

本轮 run 为 `rag-eval-v3-1792400771211`，模型 `qwen3.5-flash` / `text-embedding-v3`，Chunk 800，改写与融合关闭，使用 `rag-eval-v3` 与 `full-answer-rules-v1`。40/40 条执行成功，18 条生成，执行失败 0；`./gradlew :app:ragEvaluation --no-daemon` 用时 6m 43s，任务通过。

**历史 8 条拒答回放通过，没有覆盖新答案的全部表达。** 本轮 OOS 业务拒答只有 3/8；18 条生成的业务矩阵为 TP=3、FN=5、FP=0、TN=10，Recall=37.5%、F1=0.5455（历史 TP=0、FN=8、FP=0、TN=10，F1=0）。

Codex 阅读完整答案并核对相关实际上下文后，判断 7 条明确拒答、1 条部分回答（`oos-04`，UNSURE）。在 7 条可判断样本中，业务/语义一致 3/7；`oos-01/03/05/08` 仍是明确漏识别。此结果为非盲、未经校准的 AI 辅助复核，**原报告正式语义复核仍为 18 条 PENDING，覆盖率 0**；其中 `businessMismatchCount=0` 不能解释为全部一致。辅助复核另存，未通过人工复核导入器伪装成人工验收。

检索 Hit@K 从历史 96.875%（31/32）变为 87.5%（28/32），Evidence Recall 从 0.9531 变为 0.8281。项目语料、系统 Prompt、分块结果和 MRR 算法已变化，两轮不是仅修改拒答逻辑的受控 A/B。原始报告、逐题对比、复核理由、未提交代码补丁及执行快照均位于 [本轮实验归档](runs/2026-10-19-v3/README.md)；该目录尚未作为人工验收后的正式基线，旧 `baselines/` 保持原样。

本轮临时使用 PostgreSQL 15432、Redis 16379/database 1，运行结束后已清理独立评测库与临时容器。首次长标签使临时 `file_hash` 超出 64 字符而失败，改用短标签 `RAG_EVAL_RUN_TAG=v3` 后完成；准备阶段失败报告另存，不混入本轮质量统计。

## 复现注意

- P2-01 来源追踪变更后，Prompt 包含 `[S1]` 等编号，成功答案由服务端附加实际送入 Prompt 的片段尾注。历史基线仍保留，不与新 Prompt 的生成质量/耗时直接比较；编号表示“提供给模型”，不保证模型确实使用或正确引用了每个片段。
- 新上传或手动重新向量化才会补齐来源名称、文件名与稳定 `source_id`；旧向量兼容降级为“知识库片段”，不编造缺失信息。此变更不会自动批量重新向量化开发库。
- 来源只在当前检索知识库范围内展示；项目尚无完整用户级权限隔离，只适合可信私有部署。不得把来源尾注能力当作多租户授权能力。
- 两次 run 可比的前提：同 dataset 版本、同 fixture hash、同 Prompt hash、同 Git SHA、同模型与配置（run 头部完整记录）。
- 新增盲测样本写入 `dataset-v2.jsonl`，不修改 v1。
- 前置环境不可用时任务 FAIL 并产出 `HARNESS_ERROR` 报告，不会把“没跑”误报为“通过”。
