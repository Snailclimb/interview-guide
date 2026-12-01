# RAG 测评集（P1-01）

最小可复现的 RAG 基线测评：固定数据集 + 固定配置 + 独立可销毁环境，一条命令产出 JSON/Markdown 报告。

最新状态（2026-10-20）：[教学收尾](../../../../../docs/testing/rag-evaluation-results/2026-10-20-teaching/README.md) 已将 F 的 9 条真实漏判接入开发回归并修复到 `full-answer-rules-v5`，保留 7 条真实部分回答。A–F 工程工具与教学实验材料已具备教学使用条件。正式人工标签仍为 PENDING，发布验收未通过；本轮没有再次调用模型或改写 [F 历史报告](../../../../../docs/testing/rag-evaluation-results/2026-10-20-f/README.md)。下方各阶段的状态是历史记录。

## 教学验证入口

```bash
# 无模型调用、无数据库环境要求：固定拒答与服务契约回归，并生成绑定源码的证据。
./gradlew :app:ragRegressionEvidence --no-daemon
# 完整后端验证；真实 RAG 评测被排除。
./gradlew :app:test --no-daemon
```

先阅读同目录数据、评分口径与历史失败材料，再看新旧规则对比。固定答案回放用于验证代码修复；重新生成答案用于观察模型行为，二者不能互相代替。教学演示无需以正式质量门禁 PASS 为目标，不自动补填人工标签。

## 运行方式

前置条件：本机独立 PostgreSQL + pgvector、Redis 实例、源库中可用的 Embedding/Chat Provider 及本地 `.env`。当前启动守卫要求明确的非默认端口和 Redis DB；先按 [阶段 F 执行说明](execution-f/README.md) 做无网络预检查并核对服务归属。

```bash
# 单次开发基线：Chunk 800、关闭改写；使用独立实例，不是最终盲测。
RUN_RAG_EVAL=true POSTGRES_HOST=127.0.0.1 POSTGRES_PORT=15432 POSTGRES_DB=interview_guide \
REDIS_HOST=127.0.0.1 REDIS_PORT=16379 REDIS_DATABASE=1 \
RAG_EVAL_MODEL_OPTIONS_FILE=rag-eval/execution-f/model-options-example.json \
./gradlew :app:ragEvaluation --no-daemon
```

- `RUN_RAG_EVAL` 与 `rag-eval` 标签构成双保险，普通 `:app:test` 排除真实评测，不产生付费调用。
- 真实 task 加载根目录 `.env`，命令行显式环境变量优先；预检查 task 不加载 `.env`。
- 单题生成默认总时限 120 秒，可用 `RAG_EVAL_GENERATION_TIMEOUT_SECONDS=1..600` 调整；持续 token 不重置计时，超时为 `HARNESS_ERROR`，不计入质量分母。详情见执行说明。
- 示例模型选项已在 F 参数探测中被供应商接受，但未证明 seed 的确定性保证；不提供文件时未知参数仍记 UNPINNED，比较只能为描述性。
- 开启改写、改变分块等对照必须使用新 runId，按 E 的流程预先声明差异。完整生成、仅检索与 split 选择见阶段 E/F 说明。

## 环境隔离

- PostgreSQL/Redis 仅允许本机，拒绝默认 5432/6379 和 Redis DB 0，必须显式设置隔离参数；仍需人工确认端口属于独立实例。
- 每次运行取得管理库会话锁后重建 `interview_guide_rag_eval`，清理完成才释放锁；未取得锁不执行 DDL，失去连接不会另开无锁连接删库。
- 源库只读复制 Provider 配置，测评知识库、向量随评测库销毁。异常退出可能留下库，需要核对清理结果。
- Redis 使用独立实例及 DB index，避免消费其他项目或开发环境 Stream 消息。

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
| `split` | v1 历史字段：`dev`（30）/ `holdout`（10）；当前由 E 的 manifest 将旧 40 条统一列为已暴露 dev，运行时显式选择 split |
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

`executionSuccessRate`、`executionFailureCount` 和各错误计数单列执行覆盖情况；改写/检索耗时统计成功样本，生成/端到端耗时统计成功生成样本，失败总耗时单独输出 `failedExecution*`。各阶段分位数不能直接相加。`ragEvaluation` 的此项检查只保证执行完整性；质量放行另由阶段 E 的 `ragQualityGate` 执行，包含同条件检索无回退、人工覆盖与独立 holdout 等要求。

两个拒答矩阵都输出 `requestedSamples`（计划生成）、`eligibleSamples`（成功生成）、`excludedExecutionSamples`、`samples`（实际评分）、`coverage`（评分/成功生成）、`overallCoverage`（评分/计划生成）。语义矩阵另有 `pendingSamples`、`unsureSamples`、`invalidReviewSamples` 和 `businessMismatchSampleIds`。无样本或指标分母为零时输出 `null`，不伪造通过率或零分；例如没有正类时 Recall 未定义。

新报告同时输出 `validSamples`、各阶段的 `*Samples` 和拒答矩阵的 `samples`。`rewriteChangedSamples` 按逐样本 `rewrittenQuestion != question` 计数；`multiQuerySamples` 统计 `attemptedQueries` 多于一条的样本，可能来自双路融合或单路回退，不能直接等同于融合次数。

## 报告

- 原始输出：`app/build/reports/rag-eval/<run-id>.json` 与同名 `.md`（build 目录不入 Git）。
- 正式基线：人工复核并确认脱敏后，复制到本目录 `baselines/<run-id>.json|.md` 入 Git，与 dataset/fixture/Prompt hash、Git SHA、模型标识绑定。
- 配置快照读取 Spring 实际绑定的值，包含完整 vectorization、search 和 history 参数，不仅记录环境变量中的 chunkSize。
- 新报告使用 `evaluatorVersion=rag-eval-v3`：保留 `evidence-rank-v2` 的首命中修复，新增执行失败隔离和业务/语义拒答分离。旧 `rejection`、`predictedReject` 被明确的 `businessRejection`、`businessRejected` 及独立 `semanticRejection`、`semanticRejectionReview` 取代，不提供含混的兼容别名。
- 历史归档保持原样，不通过改版本号来冒充重跑结果。旧 MRR 可能受首命中排名 bug 影响；旧拒答 F1 是业务状态口径，不能解释成模型不会拒答。旧报告只保存片段前 200 字，不保证能完整重算；v3 额外保留完整检索文本、问题历史和期望证据供复核。

## 生产侧拒答识别

同步与流式入口共用 `RagRefusalDetector`（`full-answer-rules-v4`）。流式 chunk 实时透传，在正常完成后、追加来源尾注前，使用完整正文判定；不再只检查前 120 字，也不因开头出现“信息不足”就提前取消生成。识别到自然语言拒答时，轨迹为 `NO_RESULT`、请求指标为 `reject`，保留原回答且不追加来源；正常或部分回答仍为 `ANSWERED`。

v3 先清理 Markdown、引用和代码展示格式，再区分直接无法作答、资料缺失与范围限制；技术能力否定句、条件句、资料归属说明、隐私/虚构说明和查阅建议不会单独构成拒答。资料归属句先取出后面的技术陈述，标题和引用中的技术事实会保留为回答内容，但引用中的拒答提示语不会当成当前助手声明。只有纯拒答映射 `NO_RESULT`，出现实质回答部分时保留全文和正常来源，无法确定时返回 `UNKNOWN` 而不是强行判拒。它仍是中文业务启发式，可能漏判或误判，不能作为独立语义标签来源，`semanticRejectionReview` 仍默认 `PENDING`。

拒答原因分为 `invalid_request`（请求无效）、`no_hit`（检索无命中）和 `model_refusal`（有检索结果但模型拒答）。新增标签值需纳入监控面板；旧历史序列中的 `no_hit` 仍包含生成拒答，跨版本比较时应区分。模型空回答按 `ERROR` 处理；中途错误或取消不能根据已输出的拒答开头记成成功拒答。

回归测试读取第一版归档的 8 条知识库外原始回答、`refusal-regression-v2.json` 中 2026-10-19 v3 run 的完整 OOS 正文和两条误拒答复现，以及 `refusal-review-v2-findings.json` 的 10 条 B4 扩展审查用例；验证同步与逐字/17 字/整段流式入口得到相同业务决定，另覆盖拒答信号晚于 120 字、不同 chunk 边界、引述/条件句、部分作答、错误、取消、空输出和来源尾注只追加一次。这里只回放固定文本，不调用模型，也不重写历史报告。新评测报告配置快照包含 `refusalDetectorVersion`，真实重跑与人工语义复核仍需单独执行。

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

详细任务拆分、审查发现、回归用例和验收标准见 [RAG 离线评测后续实施方案](../../../../../docs/testing/rag-offline-evaluation-handoff.md)。阶段 A/B 首轮代码、回归材料和验证结果见下文。最新状态：**阶段 B 扩展确定性回归通过，真实新答案待 F 验证**；B4/B5 的 10 条以及后续 v3 审查的 6 条回退已由 v4 修复，旧 18 条归档、成对变体及同步/流式契约通过，最新记录见下文 v4 段落。C 的配置修复与本地归因已完成；D 的工具和数据 v2 草案已完成；E 的筛选/比较/门禁工具已完成（见文末），正式人工复核、独立 holdout 与 F 的真实重跑仍未完成，不能解释为发布质量验收完成。

## 2026-10-19 阶段 A/B 实施记录

基线提交 `11d1cdd`。本节记录阶段 A/B 首轮实现、B4/B5 扩展审查修复和后续验证；扩展审查发现五类问题已由 `full-answer-rules-v3` 修复。A1/A2 已通过现有验证；当时阶段 C-F 未实施；后续 C 的实施记录见文末，真实新答案仍待 F 验证。

### A1 部分回答口径

- 生产判定明确为 `REFUSAL / ANSWER_OR_PARTIAL / UNKNOWN`；只有 `REFUSAL` 映射 `NO_RESULT`，其余保持 `ANSWERED`。
- 纯拒答保留原文、不追加来源；含实质回答的部分回答保留全部正文和正常来源。
- v1 正式语义标签未改：`PENDING` 保留，`UNSURE` 的 `rejected` 仍为 `null`，没有把 `shouldReject` 或生产判定写成人工 `REVIEWED`。
- 本轮没有新增 `dataset-v2.jsonl` 的 `answerability` 字段；FULL/PARTIAL/NONE 数据迁移属于后续阶段 D。

### A2 执行准备

- `RagEvaluationTest.vectorizeFixtures` 改用新的 `RagEvalRunId.fixtureFileHash`：完整 SHA-256，固定域 + fixture 名 + runId + 正文，输出固定 64 位十六进制，不再用 16 位展示摘要拼 `file_hash`。
- `runId` 单独保留；run tag 最长 40 字符，拒绝空值、首尾空白、路径分隔符、`..` 和未知字符，中文 tag 允许且不参与数据库字段长度。
- `RagEvalReportWriter` 在创建目录和写文件前校验 runId，并确认解析后的文件仍位于输出目录内；输出目录是普通文件时拒绝覆盖。
- 人工复核导入的源 runId 只作为 `sourceRunId` 元数据；输出文件名使用新的 `rag-eval-reviewed-<UUID>`，不再由源 runId 拼接。
- 无效标注在 `apply` 阶段整批失败，不创建输出目录、不写任何新报告。

### B1 回归材料

新增 [refusal-regression-v2.json](refusal-regression-v2.json)，共 18 条完整正文：第一版基线 8 条历史拒答；2026-10-19 v3 run 的 7 条明确拒答和 `oos-04` 部分回答；审查发现的两条误拒答（技术否定句、冒号后实质回答）。

每条记录保留 run/sample 来源、原答案完整哈希、去掉服务端来源尾注后的正文哈希和开发验收预期。文件中的 `note` 明确写明：这些是开发回归预期，不是正式人工语义标签。

测试另覆盖技术否定句、先拒后答/分段/冒号/列表、自然拒答变体（含 4 条实现完成后加入的独立变体）、共用关键词负例，以及标题、加粗、引用、换行、代码块和不同 chunk 边界。现有覆盖未发现下述扩展审查用例中的问题。

### B2 生产规则

`RagRefusalDetector` 规则版本提升为 `full-answer-rules-v2`，拆分为：清理展示格式并单独移除引用；识别直接无法作答、资料缺失、范围限制三类声明；排除条件句、技术能力否定、资料归属说明、隐私/虚构说明和查阅建议；聚合决策时出现实质回答优先保留，只有纯拒答返回 `REFUSAL`，不确定返回 `UNKNOWN` 且不映射成 `NO_RESULT`。

规则没有接收 fixture 名、样本 ID、`shouldReject` 或题目答案，也没有新增线上二次 LLM 判定调用。

### B3 服务验收

同步和流式入口继续共用同一完整正文判定。新增服务级回归覆盖 v3 的 8 条 OOS 和 2 条误判用例，验证同一正文在同步/逐字流式得到相同业务决定；纯拒答保留原文、不附来源、只记一次 `model_refusal`；`oos-04` 部分回答完整保留并追加来源；来源尾注只追加一次。原有的 120 字后信号、chunk 边界、前缀后异常、取消、空输出和实时首块测试继续通过。

### B4/B5 扩展审查修复与最终验证

独立审查在首轮 v2 上又复现五类问题：技术否定句误拒、句首限定词导致部分回答误拒、建议/缺失解释被当成实质回答、格式清理删除标题/引用中的答案、明确拒答落入 UNKNOWN。10 条完整输入、修复前 decision/reasonCode、预期三态与业务结果已固化到 [refusal-review-v2-findings.json](refusal-review-v2-findings.json)；该文件的旧观测未改写，也不是正式人工语义标签。

`full-answer-rules-v3` 的修复：

- 资料归属句先解析后面的实际陈述，“知识库说明该接口不提供用户信息”不再被当成资料缺失；“不属于某技术范畴”不再被当成知识库范围限制。
- 只/主要等限定词不再让整个分句直接失效，而是区分“仅提及/仅提供背景”和已经给出的具体事实。
- 建议与缺失声明按完整分句识别；拒答后的查阅建议、版本号无法确定不会被弱关键词提升为实质回答。
- 标题只去掉 `#` 标记并保留标题正文；引用内容单独用于识别技术事实，引用中的“无法回答/未检索到”等提示语不计为当前助手拒答。
- 补全“我无法根据现有资料给出准确答案”“目前资料不足以回答”等明确拒答构式。

修复前后对比见 [refusal-fix-v3-comparison.json](refusal-fix-v3-comparison.json)：10 条 B4 用例中 6 条为 `ANSWER_OR_PARTIAL → ANSWERED`，4 条为 `REFUSAL → NO_RESULT`；原 18 条归档回归全部保持预期。同步/流式服务测试对 10 条分别覆盖逐字、17 字和整段分片，共 30 个服务用例。

`./gradlew :app:test --no-daemon`：683 项测试，638 项通过，45 项原有跳过，失败 0，错误 0，用时 1 分 55 秒。拒答规则测试 117 项、查询服务测试 59 项、runId/file_hash 边界 12 项、报告写入 4 项、人工复核 7 项。交接方案第 9 节的定向命令：249 项全部通过。本轮没有运行 `RUN_RAG_EVAL=true`，没有调用真实模型。

状态：**扩展确定性回归通过，真实新答案待 F 验证**。C 的换行/分隔符绑定与本地检索归因已完成，见下节。D 的工具与 v2 草案见文末；未完成：D 的正式人工语义、忠实度、要点与可答性确认；E 的独立最终 holdout 与发布门禁验收（工具已完成，见文末）；F 的固定条件真实重跑。当前 `full-answer-rules-v4` 在真实新答案上的漏判/误判仍需重跑统计，独立变体不构成盲测或统计显著性证明。历史 `baselines/`、`runs/2026-10-19-v3/` 未改写；旧报告仍保留 `full-answer-rules-v1` 标识。

### v4 后续三类回退修复

v3 通过原 28 条固定答案后，审查发现引用对象、技术推断局限及具体操作要求三类回退。本轮先接入 [6 条修复前复现](refusal-review-v3-findings.json)，确认全部失败后升级为 `full-answer-rules-v4`；修复方式与验收范围见交接方案 B7。

当前旧 18 条、B4 的 10 条及新增 6 条，共 34 条固定答案通过，另新增 22 条语境成对测试。16 条审查用例组合三种分片，共 48 个服务级用例同时验证同步/流式的正文、来源、指标及 trace。修复前后结果见 [v4 对比](refusal-fix-v4-comparison.json)，保留旧版本观测与源码/答案哈希，测试校验当前回放结果。历史 v3 对比不覆盖。

验证结果：定向测试 296 项全部通过；`./gradlew :app:test --no-daemon` 全量 730 项，685 通过、45 原有跳过、0 失败/错误，用时 1 分 54 秒。该轮没有调用真实模型，C-F 当时尚未实施；C 的后续结果见下节，人工标签、独立 holdout 与质量门禁仍待完成。

## 2026-10-19 真实重跑结果

本轮 run 为 `rag-eval-v3-1792400771211`，模型 `qwen3.5-flash` / `text-embedding-v3`，Chunk 800，改写与融合关闭，使用 `rag-eval-v3` 与 `full-answer-rules-v1`。该结果保留为 v1 历史观测，不能与后来的 v2/v3 规则回放或真实重跑混为同一实验。40/40 条执行成功，18 条生成，执行失败 0；`./gradlew :app:ragEvaluation --no-daemon` 用时 6m 43s，任务通过。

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


## 2026-10-19 阶段 C：分隔符与检索归因

状态：**配置修复与本地取证完成，真实召回无净回退待 F 验证。** 详细证据和运行命令见 [retrieval-c/README.md](retrieval-c/README.md)，有序分块、全部历史召回映射、逐题证据和重算结果见 [retrieval-diagnostics.json](retrieval-c/retrieval-diagnostics.json)。

`application.yml` 普通标量的换行默认值修正为单反斜杠加 n；解析器兼容旧双反斜杠和实际 LF，不再静默取首字符。非法项启动失败，默认策略升为 `token-v2`，生产/评测配置快照同时记录原始值与有效字符。改配置不会自动迁移旧向量，本次未修改用户数据库。

本地工具 `./gradlew :app:ragRetrievalDiagnostics --no-daemon` 重建两轮全部 656 条召回哈希，并对固定当前语料做旧分隔符/修正 LF 的单变量分块对照。六组关注问题的丢失证据均完整存在于 chunk，属于证据块未召回；没有跨块断锚点。43 个锚点在修复后的生产 splitter 中仍完整，不能据此替代真实检索效果验收。

历史统一评分后：Hit 31/32→28/32、Evidence Recall 0.9531→0.8281、MRR 0.7026→0.7066；第一版原 MRR=0.6818 使用旧公式。配置/语料/Prompt 仍不同，上述比较不是受控 A/B。历史未保存未召回块的完整排名与分数，不推测阈值或排名截断的具体贡献；F 需要补全候选证据。本轮未调 Top K/阈值/Prompt、未改 dataset-v1、未调用 Embedding/LLM。

验证：定向测试 96 项全部通过；`./gradlew :app:test --no-daemon` 全量 **749 项，704 通过、45 原有跳过、0 失败/错误**，用时 1 分 56 秒。未运行真实模型评测。


## 2026-10-19 阶段 D：工具完成，人工验收待处理

阶段 C 已提交 `31c8c79`。阶段 D 的规则、命令、统计口径和待复核文件见 [review-d/README.md](review-d/README.md)。当前 **18 条语义、10 条质量、40 条数据预期均为 PENDING**，正式评分为零；没有调用 LLM/Embedding。

新增 `ragHumanReview` 支持语义首轮与质量二轮分别导出、严格绑定导入、两份队列合并及另存报告；质量覆盖和忠实度独立统计，未评分显示 null，错误/取消不计入质量。新增 `ragDatasetReview` 用于可答性、参考要点和证据的人工确认，输出新的 JSONL。

[dataset-v2.jsonl](dataset-v2.jsonl) 保留原 40 题，拟分组 FULL/PARTIAL/NONE 为 32/1/7，全部带 AI_DRAFT/PENDING 来源；Netty 问题拟标 PARTIAL，等待人工核查。v1 数据、标签和历史报告不变。原 split 沿用，不能称为新盲测。

评测仍默认 v1；显式 `RAG_EVAL_DATASET=v2` 或 `RAG_EVAL_DATASET_FILE=/绝对路径/另存数据.jsonl` 选择新数据。PENDING 的预期不进入正式 Hit/MRR/Recall 或拒答矩阵；确认后的 PARTIAL 单列，不进入二元拒答矩阵。新报告记录数据哈希与 `datasetScoringPolicy`。CLI 文档中的真实评测环境变量仅为说明，本轮未执行真实评测。

验证结果：RAG 定向测试 **90 项全部通过**；`./gradlew :app:test --no-daemon` 全量 **789 项，744 通过、45 项原有跳过、0 失败/错误**，用时 1 分 55 秒。测试覆盖材料重放、版本绑定、非法标注整批失败、PENDING/UNSURE 分母、数据 v2 直接加载校验与 v1 兼容。本轮没有调用真实模型或 Embedding。


## 2026-10-20 阶段 E：工程工具完成，独立与发布验收待处理

阶段 D 已提交 `8e753ca`。操作见 [evaluation-e/README.md](evaluation-e/README.md)。新增显式 split/generation 筛选、题目家族与输入哈希校验、本地报告比较、运行前实验声明、固定拒答 JUnit 取证和分级质量门禁。

默认 `RAG_EVAL_SPLIT=dev`、`RAG_EVAL_GENERATION=dataset`。sidecar 将旧 40 题统一为 dev 回归，保留原始数据/历史 split；旧 holdout 不再当盲测。另有 20 条 AI 候选（10 FULL/5 PARTIAL/5 NONE），全部 PENDING，尚未独立维护。最终 holdout 须独立建立且避免题目家族泄漏。

`ragEvalCompare` 重新匹配完整检索文本、逐题对齐，检查模型参数、语料、配置与源码等条件。第一版按 C 的哈希绑定重建材料算 MRR=0.7026；v3=0.7066。归档 [historical-comparison.json](evaluation-e/historical-comparison.json) 为 DESCRIPTIVE_ONLY，语义一致性 UNEVALUATED。当前生产 topP/maxTokens/seed 未显式固定，快照记录未知默认；F 前未解决时不得宣称受控提升。

`ragRegressionEvidence` 强制重跑生产拒答及服务测试，绑定前后源码哈希与 JUnit XML；`ragQualityGate` 分开 executionPassed 和质量 PASS/FAIL/INCOMPLETE。PENDING/UNSURE/缺失证据不能通过；release 先保存门禁报告再失败退出。真实模型开关仍有双保险，本轮没有付费调用。

验证：RAG 定向测试 **121 项全部通过**；`./gradlew :app:test --no-daemon` 全量 **820 项，775 通过、45 项原有跳过、0 失败/错误**，用时约 1 分 58 秒。D 的正式人工复核、新 holdout 独立性、F 的真实新答案及受控检索实验仍未完成，不能宣称发布质量验收通过。


## 阶段 F 工具实施（2026-10-20）

**运行准备与取证工具完成，真实重跑未执行**。新增无网络预检查、评测库持锁生命周期、测试范围内的显式模型参数、旧反斜杠分块对照、同次查询向量的全量余弦参考排名；操作、证据字段与限制见 [执行说明](execution-f/README.md)。候选取证缺失在门禁中为 INCOMPLETE，业务执行状态独立保留。

本轮仅执行本地工程验证，不连接真实数据库或模型。Spring 绑定验证覆盖二次绑定后的策略标识，模型参数验证覆盖同步/流式，实际 PgVectorStore 配合 mock SQL/Embedding 验证无额外向量请求。RAG 定向 155 项通过；全量 854 项，809 通过、45 项原有跳过、0 失败/错误，详见交接方案 F1。真实 PostgreSQL 并发锁、Provider 参数支持、8 条 OOS 新答案、检索对照和人工复核仍待完成，不能表述为发布质量验收通过。


## 阶段 F 真实结果（2026-10-20）

执行代码 `c10bb8a`，规则 `full-answer-rules-v4`。两臂仅检索各 40/40 成功，单变量比较 CONTROLLED：Hit 87.5%、Recall 0.8281 不变，MRR 0.7066→0.6956。三轮生成 40/40、39/40、40/40，20 候选 18/20；失败均保留，未拼接成功样本或反复重跑。

三轮 OOS 辅助一致为 6/7、6/6、4/7，第二轮另有一条 ERROR；Netty 部分回答三轮保留。候选二元一致 12/14，4 条有效部分回答保留；三轮 ctx-04 仍漏判。9 条新失败正文、哈希和同版本重放均入档，不写成正式人工标签。跨工作区 source hash 因本地被忽略的 dev 配置不同而降为描述性比较，严格可比性没有放宽。

新导出 137 条语义和 113 条质量队列，数据确认队列 40+20 条，全部 PENDING。gen1/gen3 正式门禁 INCOMPLETE，gen2/candidates FAIL；release 验证了先保存再非零退出。候选已曝光，不是最终独立 holdout。

全量测试 855 项：810 通过、45 原有跳过；两种实际源码指纹的固定规则/服务回归各 251 项通过。原始结果、检索六组证据、JUnit、失败归因、人工操作和后续修复要求见上方最新交付。真实数据库锁探测和清理完成，专用容器已删除。不能表述为“拒答全部解决”或“发布验收通过”。
