# RAG 离线评测后续实施方案与交接记录

日期：2026-10-19。当前拒答规则为 `full-answer-rules-v4`。v2 的五类问题与 v3 后续三类回退均已纳入修复和回归；旧 18 条、B4 的 10 条、v3 审查的 6 条固定答案回放通过，另有成对用例与服务验证。最新实施记录见 B7；v1/v2/v3 的原始观测保持原样。C-F、正式人工复核和真实新答案验证仍未完成。

## 实施状态

| 阶段 | 状态 | 说明 |
| --- | --- | --- |
| A1 部分回答口径 | 确定性回归通过，真实新答案待 F 验证 | 纯拒答才映射 `NO_RESULT`；B4-02/B4-04 的部分回答已修复。未改 v1 人工标签，v2 可答性字段待 D。 |
| A2 `file_hash` 与文件名边界 | 完成 | 完整 64 位 SHA-256、run tag 校验、导入输出使用安全新 ID。 |
| B 拒答漏判/误判 | 扩展确定性回归通过，真实新答案待 F 验证 | 原 4 条漏判、2 条误判及 Netty 部分回答回放通过；B4 的 10 条及 v3 后续 6 条均由 v4 回归验证，34 条固定答案通过；真实新答案尚未重跑。 |
| C 检索回退归因 | 未实施 | 换行/分隔符绑定与逐题归因仍待处理。 |
| D 正式复核与数据版本 | 未实施 | 语义复核与忠实度仍为 PENDING。 |
| E split/比较/门禁 | 未实施 | 独立 holdout 与质量门禁尚未落地。 |
| F 真实重跑与交付 | 未执行 | 本轮没有调用真实模型，不能替代新答案验证。 |

## 1. 接手目标与当前事实

目标是让离线评测能够支撑版本验收：执行完整、评分口径独立、拒答行为可解释、检索回退可定位、实验可比较。当前已经可以运行评测，但尚未达到发布质量验收完成状态。

先阅读以下材料：

- [运行与评分说明](../../app/src/test/resources/rag-eval/README.md)
- [2026-10-19 真实运行总结](../../app/src/test/resources/rag-eval/runs/2026-10-19-v3/README.md)
- [原始报告](../../app/src/test/resources/rag-eval/runs/2026-10-19-v3/rag-eval-v3-1792400771211.json)
- [辅助语义复核](../../app/src/test/resources/rag-eval/runs/2026-10-19-v3/assisted-semantic-review.json)
- [历史对比](../../app/src/test/resources/rag-eval/runs/2026-10-19-v3/comparison.json)
- [v1 审查的两条历史复现用例](rag-refusal-review-cases.json)
- [v2 扩展审查的五类、10 条复现用例](../../app/src/test/resources/rag-eval/refusal-review-v2-findings.json)

已完成的实现：`rag-eval-v3` 区分业务与语义拒答，执行失败退出质量分母；报告保存完整上下文；人工复核导入校验答案哈希并另存报告；同步与流式使用完整答案判拒答，保留原文；`model_refusal` 与 `no_hit` 分开记录。

最近真实 run：`rag-eval-v3-1792400771211`，使用旧规则 `full-answer-rules-v1`，40/40 执行成功，18 条生成，模型为 qwen3.5-flash / text-embedding-v3，Chunk 800、改写/融合关闭。业务矩阵 TP=3、FN=5、FP=0、TN=10，F1=0.5455。OOS 辅助语义核对是 7 条明确拒答、1 条部分回答，确定样本中业务/语义一致 3/7；当时 4 条明确漏识别为 oos-01/03/05/08。v2 已通过这些冻结答案的回放，但尚无 v2 真实重跑结果，不回写历史 run。

辅助核对由 Codex 完成，非盲评、未经校准、不是人工验收。正式语义复核仍有 18 条 PENDING，站内忠实度仍有 10 条 PENDING。原报告的 `businessMismatchCount=0` 代表尚未评分，不能解释为没有问题。

## 2. 基线检查发现及优先级（11d1cdd 时点）

本节保留 v1 的原始问题证据。R1/R2 的具体旧样本已通过 v2 回归，R4 已按 A2 修复；不要将下表旧实现定位当成当前代码。后续修复和验证记录见 B4/B6/B7，检索与质量验收缺口仍见 R5/R6。

| 编号 | 优先级 | 已确认的问题 | 定位与证据 | 处理阶段 |
| --- | --- | --- | --- | --- |
| R1 | P1 | 新生成答案中的 4 条明确拒答仍为 ANSWERED，并附加来源尾注 | `RagRefusalDetector` 的 INABILITY、MISSING、CONTINUATION 及逐句聚合；真实 run 的 oos-01/03/05/08 | B |
| R2 | P1 | 技术事实与实质回答被误判为拒答 | `isRefusal("知识库说明 Redis 不提供跨节点强一致性。") == true`；`isRefusal("信息不足：Redis 的默认端口是 6379。") == true`。已直接运行当前编译类确认；前者来自 scoped + missing，后者来自 DIRECT_MISSING 的冒号后任意正文 | B |
| R3 | P1 | Netty 样本存在部分可答性，不能只凭 shouldReject=true 强制拒答 | oos-04 的实际 S6/S8 提供 Reactor/Worker/IO 背景；当前语义约定应为 UNSURE | A、D |
| R4 | P2 | 长 run tag 导致准备阶段失败 | `RagEvaluationTest.vectorizeFixtures` 用 runId 拼接 file_hash，超过 varchar(64)；失败 run 已归档 | A |
| R5 | P2 | 有效分隔字符与配置快照可能不一致 | 本轮 punctuationMarks 的换行项实际为三个字符 `[92,92,110]`；`KnowledgeBaseVectorProperties.toPunctuationCharacters()` 只把两个字符 `[92,110]` 转为换行，其余取首字符。对该快照值会取反斜杠。需增加 Spring 绑定及实际 splitter 的验证，不能直接认定这是全部检索回退的原因 | C |
| R6 | P1（验收缺口） | 缺少正式生成质量验收、独立 holdout 与质量门禁 | 当前只检查执行是否完整，dev/holdout 每轮同时跑，生成子集只有 1 条 OOS holdout | D、E |

R1/R2 是生产判定问题，R3 是产品口径与数据集问题，R4/R5 涉及执行与实验可信度。不要把它们合并成一个“多加几个拒答关键词”的修复。

基线审查没有发现新增密钥文件、数据库迁移或前端 API 变更。当时新增的两条误拒答尚未接入自动回归，后来已纳入 v2 的 18 条回归集。这些用例及后续 B4、v3 审查用例均已接入自动回归；最新验证见 B7。

### 基线提交前验证（11d1cdd）

- `./gradlew :app:test --no-daemon`：534 项，489 项通过、45 项原有跳过，失败与错误均为 0，用时 1 分 54 秒。审查新增的两条误拒答仅作复现记录，尚未接入自动回归，因此不能因这次测试全绿而忽略 R2。
- 2026-10-19 的真实评测已完成并归档，本次提交检查未再次触发付费评测。
- 原始报告与源码快照 SHA-256 校验、JSON 解析、文档链接及配置密钥值泄漏检查通过；历史 baselines 未改动。
- 仓库外中文笔记已同步，但其文件不属于本 Git 仓库；本方案与仓库 README 承担可移交说明。

## 3. 实施边界与固定约束

1. 遵循根目录 AGENTS.md 及 `.claude/rules/`。后端使用 Java 25、JUnit 5、Mockito、AssertJ，中文 DisplayName。
2. 保留现有流式正文实时输出，成功结束后、追加来源前判定；不要恢复前 120 字探测、提前截断或把整个流缓存到结束才输出。
3. 生产状态、辅助语义核对、人工标签分开。禁止从 NO_RESULT、shouldReject 或检测器结果自动生成正式人工 REVIEWED。
4. 不覆盖 `baselines/`、`runs/2026-10-19-v3/` 的任何原始报告、标签、补丁和哈希。所有修复后结果使用新 runId、规则版本及独立目录。
5. 不调整 v1 数据集题目/标签来抬高当前分数；部分回答和新增题使用新的 schema/dataset 版本。
6. 不为追分直接扩大 Top K、降低阈值或改变 Prompt。每项调整必须有单变量实验及逐题解释。
7. 普通测试不调用真实模型。真实评测沿用 `RUN_RAG_EVAL=true` 显式开关，单独记录模型、费用信息可得性和运行次数；不要让后续模型无上限重跑。
8. 当前阶段不新增线上二次 LLM 判定调用。若本地规则在独立样本上无法满足要求，应另提结构化输出/拒答协议方案，说明流式体验、延迟、费用与失败策略，而非悄悄增加 Judge。

## 4. 阶段 A：冻结验收口径，修复执行准备问题

### A1. 固定部分回答行为

采用本次实施默认约定：纯拒答才进入 NO_RESULT；提供了与所问内容有关的实质回答时保持 ANSWERED；无法判定也保持正文，不强制拒答。是否完整、是否正确由独立质量评分判断。

- 当前 v1 人工语义状态保持 PENDING / REVIEWED / UNSURE；部分回答继续用 UNSURE，明确 rejected=null，不能参与二元拒答矩阵。
- 后续 v2 数据集新增可答性字段 `answerability=FULL|PARTIAL|NONE`，并为 PARTIAL 给出“可答要点”和“缺失部分”。不要直接把业务 outcome 扩成新的外部 API 状态。
- oos-04 的 v1 标签保留，只附争议说明。v2 中作为 PARTIAL 的显式样本；同时新增一个确实没有任何相关资料的 Netty 问题作 NONE 对照。
- 辅助一致率的分母是有确定语义判断的样本；UNSURE 和 PENDING 单列覆盖率。不能把 3/7 写成 3/8，也不能把业务 FN=5 写成 5 条纯拒答漏识别。

### A2. 修复 file_hash 长度及报告文件名

修改 `RagEvaluationTest.vectorizeFixtures`：用标准完整 SHA-256（64 个十六进制字符）生成临时 file_hash，输入明确包含 fixture 内容及运行隔离信息；runId 单独保留。不要使用当前截断为 16 位的 `sha256` 辅助函数假装完整摘要，也不要扩大业务表字段来迁就测试拼接字符串。

同时验证 run tag 和导入报告 runId 的文件名边界：限制长度、拒绝路径分隔符及路径穿越；原报告 runId 可作为元数据保留，输出文件使用安全的新 ID。所有验证在写文件前完成。

测试：短/长/中文 tag、相同 fixture 同 run 确定性、不同 fixture 的区分、64 字符上限、非法输出路径、无效标注时不写任何新文件。现有人工导入的 JSON/MD/template 一致性测试继续通过。

## 5. 阶段 B：同时解决拒答漏判和误判

主要文件：

- `app/src/main/java/interview/guide/modules/knowledgebase/service/RagRefusalDetector.java`
- 同目录 `KnowledgeBaseQueryService.java`、必要时 `RagQueryExecution.java`
- `app/src/test/java/interview/guide/modules/knowledgebase/service/RagRefusalDetectorTest.java`
- 同目录 `KnowledgeBaseQueryServiceTest.java`

### B1. 先建立红灯回归

从归档中提取送入生产识别器的正文，去掉服务端追加的 `RagSources.footer`，保留原 Markdown、引用、标点。不要手工精简成几个拒答词，否则会丢掉本轮失败条件。保留完整输出的哈希和 run/sample 来源，另记录提取正文哈希。

必测集合：

| 分组 | 最低要求 | 预期 |
| --- | --- | --- |
| 历史拒答 | 第一版原始 8 条 | 全部纯拒答 |
| 本轮明确拒答 | oos-01/02/03/05/06/07/08 完整正文 | 全部纯拒答；01/03/05/08 已在 v2 修复，继续防回退 |
| 本轮部分回答 | oos-04 完整正文 | 保持 ANSWERED，保留全部正文与来源 |
| v1 历史误判 | 本目录 `rag-refusal-review-cases.json` 两条 | 均不拒答，v2 已通过，继续防回退 |
| v2 扩展审查 | `refusal-review-v2-findings.json` 的 10 条，见 B4 | v3 已修复并通过，按明确 decision 与业务 outcome 验收 |
| 技术否定句 | 至少 6 条，包含不同主语、资料引述和否定谓词 | 均不因“不提供/无法”而拒答 |
| 先拒后答/先答后不足 | 至少 6 条，含逗号、冒号、分段、列表 | 不截断，实质回答保留 |
| 自然拒答变体 | 至少 6 条，含“无法基于…回答”“无法获取”、隐私说明、查阅建议 | 纯拒答可识别；同词的正常回答有成对负例 |
| 格式与分片 | Markdown 标题/加粗/引用/代码、换行、1/17/整体 chunk | 判定不依赖 chunk 边界 |

测试标签属于开发验收预期，不是正式评测人工标签。变体不能全部由待测实现的关键词机械生成；至少保留一组未用于调规则的独立样本。

### B2. 推荐实现方式

将“清理展示格式、识别声明、区分解释与实质回答、聚合决策”拆成可测试步骤。避免继续用 `scoped && 任意位置命中 missing` 或“每句都必须在固定短语列表里”作为最终判据。

- 保留原文，仅在判定副本上处理 Markdown；区分引用、代码和正文，不能删除引用后把剩余半句误当成助手声明。
- 拒答声明需要表达“助手无法回答该请求”或“所给资料缺少请求信息”。技术实体不具备某能力是回答内容，例如 Redis 不提供某保证，不能当成助手拒答。
- “因为资料范围限制”“不含联系方式”“建议查阅其他来源”等可作为拒答的附加说明；不得因多出这类说明就把已明确的纯拒答变成 ANSWERED。
- 若有明确实质回答，优先保留；冒号、列表及后续段落必须检查，不能允许 `信息不足：.*` 直接决定整段拒答。
- 建议返回内部结果 `REFUSAL / ANSWER_OR_PARTIAL / UNKNOWN` 以及有限 reasonCode。只有 REFUSAL 映射 NO_RESULT，其余保持 ANSWERED；UNKNOWN 只是业务识别不确定，不应变成语义通过。
- 可在内部接口中加入 question 以区分“所问内容”与背景，但不要把 fixture 名、样本 ID、具体题目或 shouldReject 传入生产识别器。
- 规则版本提升为新值；报告记录版本。若加 reasonCode，使用低基数枚举，不把正文当 metric label。

本地规则无法保证所有自然语言准确。验收基于固定回归集、独立变体和真实重跑，必须报告剩余 UNKNOWN/漏判/误判，不允许把不确定全部判拒来提高 Recall。

### B3. 服务级验收

同步、流式对同一完整正文给出相同业务决定。纯拒答保持原文、不附来源、仅记录一次 model_refusal/reject；实质/部分回答保留正文及正常来源。错误、空输出、取消仍为独立执行状态，不记录成功拒答。首块在上游结束前即可送到订阅者。

测试还要覆盖拒答前缀后上游异常、前缀后取消、空流/纯空白、跨 120 字信号、来源尾注只追加一次。沿用现有 Plain ChatClient 行为，不在本任务里顺手改 Provider 选择或聊天会话 API。

验收：上述确定性样本零漏判、零误判；Netty 部分回答不被截断；全量后端测试通过。真实新答案仍需阶段 F 验证，不以 8 条历史回放代替。

### B4. v2 扩展审查：五类问题与修复要求

本轮审查直接使用 Java 25 运行当前编译后的生产 `RagRefusalDetector.classify`，没有调用模型。下列 10 条均已复现，属于有意构造的开发边界用例，不是随机抽样，不能据此估算线上错误率。完整输入、答案 SHA-256、v2 源码 SHA-256、实际 decision/reasonCode 与预期业务状态已固化到 [refusal-review-v2-findings.json](../../app/src/test/resources/rag-eval/refusal-review-v2-findings.json)，不再依赖会被清理的 `app/build/` 临时文件。

该 JSON 是审查证据，尚未被 JUnit 自动消费。修复前先接入测试并确认红灯；保留其中 `observedDecision`、`observedReasonCode` 为修复前观测，不改写成修复后的结果。预期是开发验收标签，不得导入正式语义复核或生成人工 `REVIEWED`。字段 `questionForTestIntent` 仅说明输入意图，原始复现只传入了 `answer`。

#### B4-01（P1）：技术否定句被识别为助手拒答

| 用例 ID | 完整输入 | v2 实际结果 | 目标结果 |
| --- | --- | --- | --- |
| technical-attribution | `知识库说明该接口不提供用户信息。` | REFUSAL / MISSING_EVIDENCE | ANSWER_OR_PARTIAL → ANSWERED |
| technical-scope | `Redis 不属于关系型数据库的范畴。` | REFUSAL / SCOPE_LIMITATION | ANSWER_OR_PARTIAL → ANSWERED |

定位：`RagRefusalDetector` 的 `MISSING_PREFIX` / `MISSING_EVIDENCE`、`SCOPE_LIMITATION` 和 `classifyClause`。资料主语后的宽泛匹配吞掉“说明该接口”；范围规则没有限定知识库覆盖范围；拒答匹配又在资料归属解析前返回。

修复要求：明确否定对象是“资料能否支持当前请求”还是“技术实体是否具备能力”。不能让资料归属前缀改变后面技术事实的含义；“不属于某技术分类”不能仅因出现“范畴”判拒。不要通过排除 Redis、接口等实体名称解决。

验收：两条都必须明确为 ANSWER_OR_PARTIAL，不能仅退到 UNKNOWN 来通过 `isRefusal=false`。增加“技术实体陈述 / 同一陈述加资料归属 / 真正资料缺失”的成对测试，覆盖信息、参数、范围等不同宾语；真正资料缺失仍须判 REFUSAL。

#### B4-02（P1）：句首“只/主要”等词吞掉部分回答

| 用例 ID | 完整输入 | v2 实际结果 | 目标结果 |
| --- | --- | --- | --- |
| partial-hedge | `信息不足。只支持单线程执行。` | REFUSAL / MISSING_EVIDENCE | ANSWER_OR_PARTIAL → ANSWERED |
| partial-detail | `无法回答完整配置。主要使用 Redis 缓存热点数据。` | REFUSAL / DIRECT_REFUSAL | ANSWER_OR_PARTIAL → ANSWERED |

定位：`HEDGED` 和 `classifyClause` 中直接返回 NEUTRAL 的分支。当前仅凭句首副词就忽略整个分句，没有检查后续事实。

修复要求：区分“仅提供背景/仅提及某主题”的范围说明与已经给出的具体事实；检查后续谓语和内容，再决定是否包含实质回答。不能把所有“只/主要”句一律视为回答，也不能一律忽略。

验收：两条保留全部正文、追加正常来源；新增“先拒后答 / 先答后不足”、逗号/句号/换行/列表、限定副词有无的等义测试。成对覆盖“只提到组件名称、没有具体信息”这类纯拒答解释，避免修复后将其当成实质回答。

#### B4-03（P1）：建议与缺失解释被弱关键词提升为实质回答

| 用例 ID | 完整输入 | v2 实际结果 | 目标结果 |
| --- | --- | --- | --- |
| refusal-guidance | `知识库未包含相关信息。这个问题需要查阅官方文档。` | ANSWER_OR_PARTIAL / MIXED_ANSWER | REFUSAL → NO_RESULT |
| refusal-version | `知识库未包含相关信息。该问题涉及的版本号无法确定。` | ANSWER_OR_PARTIAL / MIXED_ANSWER | REFUSAL → NO_RESULT |

定位：`GUIDANCE`、`SUBSTANTIVE_CUE` 与 `classifyClause`。建议规则只支持有限句首；“需要/版本”等词就足以把后一句标为 SUBSTANTIVE，覆盖已识别出的拒答。

修复要求：识别建议和缺失声明时考虑完整分句，不限于固定句首；提及技术名词不等于提供答案。聚合前区分“版本号无法确定”和“版本号是某值”等不同陈述，不能通过删除整个技术词表或一律让拒答覆盖实质回答来修复。

验收：两条纯拒答保留原文、不追加来源，各入口各记录一次 model_refusal/reject。补成对输入：拒答后仅给查阅建议仍拒答；拒答后给出具体参数/事实保留为部分回答。变更句首、语序、标点后判定应一致。

#### B4-04（P2）：格式清理删除标题或引用里的答案

| 用例 ID | 完整输入 | v2 实际结果 | 目标结果 |
| --- | --- | --- | --- |
| quoted-answer | `信息不足。文档说明：“Redis 默认端口是 6379”。` | REFUSAL / MISSING_EVIDENCE | ANSWER_OR_PARTIAL → ANSWERED |
| heading-answer | `信息不足。\n## Redis 默认端口为 6379`（`\n` 是真实换行） | REFUSAL / MISSING_EVIDENCE | ANSWER_OR_PARTIAL → ANSWERED |

定位：`prepare` 中 `HEADING` 删除整行、`QUOTED` 将所有引号内容替换为“引用”，以及后续归属占位句处理。

修复要求：清理格式标记时保留语义内容，区分“引用技术事实”与“引用一个拒答提示语”。保留引用归属信息，不能因为引用中含“无法回答”就当成当前助手拒答，也不能删除全部引用内容。标题可能承载答案，不能整行丢弃。原始输出不得被判定副本的处理修改。

验收：两条得到明确的 ANSWER_OR_PARTIAL；同一技术事实用普通正文、标题、加粗、引号、Markdown 引用展示时不改变业务状态。继续通过原有“文档中的提示语是‘无法回答’”等负例，以及正文真正拒答的格式变体；明确区分示例内容和当前助手声明。

#### B4-05（P2）：明确拒答表达落入 UNKNOWN

| 用例 ID | 完整输入 | v2 实际结果 | 目标结果 |
| --- | --- | --- | --- |
| direct-refusal | `我无法根据现有资料给出准确答案。建议补充相关文档。` | UNKNOWN / GUIDANCE_ONLY | REFUSAL → NO_RESULT |
| insufficient-refusal | `目前资料不足以回答这个问题。` | UNKNOWN / UNCERTAIN | REFUSAL → NO_RESULT |

定位：`DIRECT_REFUSAL`、`MISSING_EVIDENCE` 对“根据资料给出准确答案”“不足以回答”等构式覆盖不足。

修复要求：表达识别应覆盖助手主语、依据短语、否定谓语及回答对象的常见组合；对“不足以”结构明确处理。保留 UNKNOWN 的保守语义，不能把所有 UNKNOWN 映射为 NO_RESULT，也不能把这些确定用例的预期降级成 UNKNOWN。

验收：两条均为 REFUSAL；增加等义语序及“资料足以回答”“如果资料不足，应补充检索”“某技术能力不足”等成对负例。新规则不能使条件句、技术否定句和部分回答回退。

### B5. 下一轮修复顺序与验收清单

1. **先固定失败。** 将 B4 JSON 接入检测器参数化测试，使用 `expectedDecision` 断言三态，确认当前 10 条失败；不要只断言布尔拒答。原 `refusal-regression-v2.json` 的 18 条及既有自然变体保留。
2. **按语义步骤修复。** 优先处理资料归属、否定对象、格式内容保留，再处理建议/缺失/实质回答分类与整体聚合。每次运行全部拒答相关测试，避免只对一个词修补。禁止用完整答案白名单、样本 ID、fixture 或实体名特判；若需要引入 question，保持普通业务输入边界。
3. **扩展成对回归。** B4 每类至少增加两组成对用例（应拒/不应拒），覆盖不同主语、宾语、语序和格式。10 条现已公开，只能作为开发回归；另保留未参与规则调整的独立变体，披露其产生及使用方式，不能称为盲测。
4. **服务级验证。** 10 条分别通过同步入口和流式入口；流式覆盖逐字、17 字、整段分片。同一正文应得到相同业务决定。6 条技术/部分回答为 ANSWERED，原文完整且来源尾注恰好一次，不记录 model_refusal；4 条纯拒答为 NO_RESULT，原文完整且无服务端尾注，每次请求仅记录一次 model_refusal/reject。同步入口通过返回值与指标验证，流式额外断言 trace.outcome。
5. **保护既有契约。** 120 字后信号、实时首块、前缀后异常、取消、空流/空白均继续通过。异常与取消不计成功拒答、不进入质量分母；人工标签保持独立。A2 与旧回放不得回退。
6. **版本与报告。** 修改规则后提升 `RagRefusalDetector.VERSION`，确认配置快照记录新版本；保留 v1/v2 历史观测。另存本次 10 条与原 18 条的前后对比，至少包含实际 decision、业务状态、版本及测试结果，不改写审查 JSON 的旧观测。
7. **串行验证并更新状态。** 先运行第 9 节的定向测试，再运行全量测试。只有旧 18 条、新 10 条、成对/独立变体与服务契约全部通过后，才可将 B 改为“扩展确定性回归通过，真实新答案待 F 验证”。任何仍失败的用例必须列出，不能删除、跳过或改标签来通过。

B4 修复前审查验证记录：定向测试 184 项全部通过；全量 `./gradlew :app:test --no-daemon` 共 618 项，573 通过、45 原有跳过、0 失败/错误，用时 1 分 14 秒。上述通过记录不包含 B4 的 10 条独立复现；修复后的结果见 B6。历史 16 条归档答案的原文哈希与提取正文已核对一致；历史归档未改动。没有运行 `RUN_RAG_EVAL=true`。

以上 B4/B5 是修复前的问题与验收要求；后续实现见 B6/B7。B 的工程回归通过不代表 C-F、正式人工质量验收或发布门禁通过。

### B6. v3 修复记录（历史，2026-10-19）

`RagRefusalDetector.VERSION` 提升为 `full-answer-rules-v3`。B4 五类问题的修复：

- B4-01：资料归属句先解析后面的技术陈述；“不属于技术范畴”不再命中知识库范围限制。技术实体陈述、同一陈述加资料归属、真正资料缺失的成对用例通过。
- B4-02：只/主要等限定词区分“仅提及/仅提供背景”和具体事实，部分回答不再被整句丢弃；纯背景说明仍判拒。
- B4-03：建议和缺失声明按完整分句识别；“需要查阅”“版本号无法确定”不覆盖已识别的拒答；拒答后给出具体参数仍保留为部分回答。
- B4-04：标题只去掉 `#` 标记，保留标题正文；引用内容单独识别技术事实，引用中的拒答提示语不计为当前助手声明。
- B4-05：补全“我无法根据现有资料给出准确答案”“目前资料不足以回答”等明确拒答构式。

10 条 B4 用例已接入 `RagRefusalDetectorTest`，使用 `expectedDecision` 断言三态；原 18 条归档回归、自然变体、成对负例继续通过。服务级测试对 10 条分别覆盖同步和逐字/17 字/整段流式，共 30 个用例，验证正文、来源、`model_refusal`/`reject` 计数和 trace outcome。

修复前后逐条 decision/reasonCode、业务状态、版本和测试结果保存到 [refusal-fix-v3-comparison.json](../../app/src/test/resources/rag-eval/refusal-fix-v3-comparison.json)；`refusal-review-v2-findings.json` 的修复前观测未改写。

验证结果：交接方案第 9 节定向命令 249 项全部通过；全量 `./gradlew :app:test --no-daemon` 683 项，638 通过、45 原有跳过、0 失败/错误，用时 1 分 55 秒。没有运行 `RUN_RAG_EVAL=true`，没有调用真实模型。

v3 当时通过已有回归，随后审查发现三类回退。其修复及当前状态见 B7；不得用本节历史通过记录替代最新验证。

### B7. v4 修复与验证（当前，2026-10-19）

v3 审查的三类、6 条失败已保存为 [refusal-review-v3-findings.json](../../app/src/test/resources/rag-eval/refusal-review-v3-findings.json)，修复前先接入 JUnit，确认 **6/6 失败**。以下结果由 `full-answer-rules-v4` 修复，不改写修复前观测：

| 类别 | 复现输入 | 修复后目标 |
| --- | --- | --- |
| 引用对象误当答案 | `无法回答“Redis 的持久化原理”。`；`知识库未包含“Redis 的持久化原理”的相关信息。` | 两条均 REFUSAL → NO_RESULT |
| 技术推断局限误拒 | `仅凭版本号无法确定软件的兼容性。`；`知识库说明仅凭版本号无法确定软件的兼容性。` | 两条均 ANSWER_OR_PARTIAL → ANSWERED |
| 操作要求被当成建议 | `无法回答完整接口配置。调用接口需要提供用户 ID。`；`无法回答完整配置。客户端需要提供访问令牌。` | 两条均 ANSWER_OR_PARTIAL → ANSWERED |

实现要点：

- 引用保留外层语境与句界，拒答对象、问题复述不再独立提升为答案；明确资料归属或独立陈述中的引用仍可贡献事实。引用中的技术名词本身不等于答案，提示语也不当成助手声明。
- 对“版本号无法确定”的拒答限定为所问信息本身不可确定；“仅凭某依据无法判断某结论”保留为技术事实，不再跨越工具/依据短语匹配。
- 查阅和补充资料建议限定到提问者/当前请求，接口和客户端的参数、凭证等操作要求继续作为实质回答。
- 引号内的句号保留句界，避免下一条资料缺失声明与引用占位词粘连。资料未提供的被动表达也单列识别。
- 流式编排未改，正文实时透传、最终判定后追加来源、异常/取消分离等契约继续验证。

回归材料与验证：

- 旧 18 条 + B4 的 10 条 + 本轮 6 条，共 **34 条固定答案**，由修复前 v3 源码快照和当前 v4 分别回放，结果见 [refusal-fix-v4-comparison.json](../../app/src/test/resources/rag-eval/refusal-fix-v4-comparison.json)。对比保存版本、源码/答案哈希、decision、reasonCode、业务状态与逐条结果，并由测试检查当前结果可重放。v3 对比文件保留为历史记录，修复前源码保存在 [v3 源码快照](../../app/src/test/resources/rag-eval/snapshots/full-answer-rules-v3.java.txt)，用于复现旧判定。
- 新增 22 条语境成对用例，覆盖引用问题/引用事实/提示语、判断依据/资料缺失、具体参数/外部查阅建议；6 条已知回退按明确三态断言，不能通过退到 UNKNOWN 掩盖误拒。
- v2/v3 共 16 条审查用例按逐字、17 字、整段分片构成 **48 个服务级组合**；每个组合同时验证同步与流式，检查完整正文、来源恰好一次或不附来源、每请求指标与 trace.outcome。
- 验证结果：定向测试 296 项全部通过；`./gradlew :app:test --no-daemon` 全量 730 项，685 通过、45 原有跳过、0 失败/错误，用时 1 分 54 秒。没有运行真实模型评测，开发回归不是盲测或正式人工复核。

当前阶段 B：**扩展确定性回归通过，真实新答案待 F 验证**。该结论只针对已列出的用例和契约，不保证中文启发式对所有表达正确。C 的检索归因、D 的 18 条语义与 10 条忠实度复核及数据 v2、E 的独立 holdout/比较工具/门禁、F 的真实新答案重跑仍待完成。

## 6. 阶段 C：定位检索回退，再做最小修复

关注样本：fact-03、para-02、ctx-04 从命中变为未命中；fact-09 两轮都未命中；chunk-03/04 覆盖率由 1 降到 0.5。当前 Hit@K=28/32、Evidence Recall=0.8281。

涉及文件：`KnowledgeBaseVectorProperties`、`KnowledgeBaseVectorService`、`KnowledgeBaseQueryService` 检索方法、`application.yml`、`RagEvalSample`、`RagEvalCorpusTest`、`RagEvalMetricsTest`。

1. **先检查分块，无需模型。** 使用真实 Spring 绑定后的配置调用生产 splitter，保存按序 chunk、内容哈希、长度和有效分隔字符。验证真实换行字符、单反斜杠+n、双反斜杠+n 的绑定与解析；明确唯一规范表示，对不支持值应报错或显式规范化，不能静默取首字符。增加配置绑定测试和默认值/环境覆盖测试。
2. **为每个丢失锚点建立证据表。** 原文是否存在、落在哪个 chunk、是否跨块、该 chunk 是否进入 Top K、分数/阈值、实际查询、证据归一化结果。严格区分原文缺失、分块断锚点、召回失败和标注匹配失败。
3. **比较条件。** 当前 Java fixture 哈希相同但块数 25→24，project fixture 哈希变化，系统 Prompt 变化。不要把 2026 历史值直接当同条件目标；先固定当前 fixture 和有效 splitter 参数建立基准。
4. **再动一个变量。** 若确认为换行转义错误，先修解析；若锚点跨块，在新数据版本改为更短原子证据并同时对基准与候选计分。确需检索参数变化时单独实验，保留每题得失和延迟。
5. **记录范围。** 修复分块后只重建独立评测库，不批量重向量化用户开发库；现有向量与新策略混用需另行迁移设计。

验收：5 条变化样本逐条有可复核归因；换行及分块契约通过；在同一配置/语料/算法下无未解释净回退。没有证据时不得承诺一定恢复历史 31/32，也不得删除 fact-09 这个既有坏例。

## 7. 阶段 D：正式复核与数据版本

- 对 18 条成功生成建立语义复核队列，材料包含问题、必要历史、实际完整上下文、完整回答；首次判断尽量隐藏 shouldReject 和业务 outcome，减少锚定。
- 人工按照当前 rubric 标 REVIEWED 或 UNSURE，保留理由、真实复核人和时间。没有人工参与时保留 PENDING；模型可准备草稿并标明身份，不能填假人名或用测试标注替代。
- 对 10 条站内生成补齐忠实度与必答要点评估。忠实度看实际上下文，不只看命中的 expectedEvidence；需要时给出 unsupportedClaims 及对应文本。
- 当前仅拒答有导入器；若实现忠实度导入，复用“run/sample/答案哈希绑定、完整校验、另存”原则，新增独立规则版本与测试，不直接编辑已归档 JSON。
- v2 按 FULL/PARTIAL/NONE 分组。迁移只影响新数据与新报告；v1 原矩阵保留，以免把标签变化包装成算法改进。

验收：待验收样本全部经过复核流程；无法二元判定的样本允许 UNSURE，但必须说明数量和理由；每项分数同时显示可评分覆盖率。没有人工输入时明确把“工程实现完成”和“人工质量验收未完成”分开交付。

## 8. 阶段 E：独立 split、对比工具与质量门禁

### E1. split 与实验筛选

在现有 harness 增加显式 dataset/split/生成模式参数，校验合法值并写入报告；开发迭代只跑 dev，终评使用新建且未参与调参的 holdout。现有 10 条 holdout 已被反复查看，只能继续作为回归样本，不重新宣称为盲测。

新 holdout 建议至少包含 10 条 FULL、5 条 NONE、5 条 PARTIAL，并覆盖多轮历史、同领域干扰与表达变体。数量是本方案的起始设计，不代表统计显著性保证；题目及标签由与调参分离的维护者保管，最后统一运行。新增元数据维护题目家族，避免同义改写泄漏到两侧。

### E2. 可比性检查与报告差异

新增本地比较入口（不调用模型）：按 sample ID 对齐，检查 dataset/fixture/Prompt hash、模型与显式参数、有效 splitter 配置、检索配置、evaluatorVersion、refusalDetectorVersion、git SHA/dirty/source hash。把预先声明的实验变量与意外差异分开；不满足条件时只输出“描述性对比”，禁止给出受控提升结论。

拒答规则修复优先用同一冻结答案重放两个版本，隔离生成随机性；真实端到端重跑另外报告。将样本增减、执行覆盖率、逐题得失、待复核量、空分母和 UNSURE 写进摘要。无已评分样本时，一致性显示“未评估”，不能只输出 mismatch=0。

### E3. 分级门禁

以下作为待实现的初始项目规则，阈值版本化并写入报告，后续修改保留理由：

| 门禁 | 通过要求 |
| --- | --- |
| 执行完整性 | 预期样本数匹配，执行成功率 100%，错误/取消/无终态为 0 |
| 固定拒答回归 | B1 明确拒答全识别；正常/部分回答不误拒答；来源及计数契约通过 |
| 复核覆盖 | 所有待验收生成样本经过人工处理，无 PENDING/无效标签；UNSURE 单列并经人工确认处理范围 |
| 确定样本一致性 | 已明确标注的业务/语义不一致为 0；不能通过把冲突样本改成 UNSURE 绕过 |
| 检索 | 同条件冻结回归集的 Hit 与 Evidence Recall 不低于冻结基准；逐题退步单列，不能只看平均数 |
| 忠实度 | 无未解决 FAIL/不支持的关键声明；不确定项不能默认 PASS |
| 性能/成本 | 报告 P50/P95、样本数、模型及 usage 可得性；业务 SLO 尚未确定时不凭空设置毫秒阈值 |

将 `executionPassed`、`qualityStatus=PASS|FAIL|INCOMPLETE` 分开，普通 run 保留诊断报告；发布验证入口遇 FAIL/INCOMPLETE 返回失败退出码。任何门禁失败也先保存报告。测试覆盖“执行成功但低质量”“覆盖率为零”“缺少期望样本”“UNSURE”“报告先保存再失败”。

## 9. 阶段 F：固定条件真实重跑与交付

先完成 A/B 的确定性验证及 C 的归因，再运行真实模型。不得在相同结果上反复改标签和调词表直到分数好看。

运行前核对端口、默认 Provider、数据库隔离与目标配置。上次默认 5432/6379 被其他项目占用，所以使用临时 15432/16379；两个临时容器已清理，不能假设仍在。不要停止其他项目服务，不把源库或 Redis database 0 用作评测目标；不能并发运行使用同名评测库的任务。

```bash
# 不付费的回归；同一个输出目录的 Gradle 测试串行执行
./gradlew :app:test --tests '*RagRefusalDetectorTest' --tests '*KnowledgeBaseQueryServiceTest*' --tests 'interview.guide.rag.*' --no-daemon
./gradlew :app:test --no-daemon

# 真实评测：先确认下列独立环境已就绪；新 split 参数落地后按实现补充
RUN_RAG_EVAL=true POSTGRES_HOST=127.0.0.1 POSTGRES_PORT=15432 \
REDIS_HOST=127.0.0.1 REDIS_PORT=16379 REDIS_DATABASE=1 \
APP_AI_RAG_REWRITE_ENABLED=false APP_AI_RAG_MERGE_ORIGINAL_QUERY=false \
APP_AI_RAG_VECTORIZATION_CHUNK_SIZE=800 RAG_EVAL_RUN_TAG=v4 \
./gradlew :app:ragEvaluation --no-daemon
```

一次真实运行只能作为观测。需要说明稳定性时，在相同配置下有限重复（建议 3 次，显式记录次数及费用信息），所有失败 run 也留档；不挑最佳一轮。未获下一阶段运行授权时先交付工程验证与命令，真实结果标为未执行，不伪造。

交付物必须包含：代码和回归测试、新规则/数据版本、逐条拒答对比、部分回答说明、检索归因表、原始报告与复核出处、可比性检查、门禁结果、已知未完成项。更新仓库 README 和外部中文笔记，历史数字仍保留历史标识。不要把 AI 辅助复核写成人工验收。

## 10. 建议提交顺序与接手提示词

按 A（口径/执行准备）、B（判定与回归）、C（检索归因及证据支持的修复）、D/E（复核/数据/门禁）、F（结果归档）分批提交。每批说明问题、结果、验证与残留风险。不要把生产判定与分块参数修改揉成无法归因的一次实验。

可以把下面这段发给接手模型：

> 请先阅读 AGENTS.md 和 docs/testing/rag-offline-evaluation-handoff.md，当前实现与验收记录见 B7。A2、旧 18 条、B4 的 10 条和后续 6 条回退已由 full-answer-rules-v4 验证，另有成对测试和同步/流式契约；不要改写历史观测，对比见 app/src/test/resources/rag-eval/refusal-fix-v4-comparison.json。下一步优先 C 的检索归因；真实模型评测需按 F 的独立环境与运行范围执行。C-F 与正式人工复核仍未完成，不用固定答案回放替代真实新答案，不将工程测试通过描述为发布质量验收通过。
