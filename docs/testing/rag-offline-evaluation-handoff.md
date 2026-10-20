# RAG 离线评测后续实施方案与交接记录

日期：2026-10-20。当前拒答规则为 `full-answer-rules-v5`。按教学项目范围，A–F 的工程工具、真实实验记录和已知问题回归已具备教学使用条件；本轮将 F 暴露的 9 次拒答漏判完整正文修复，7 条真实部分回答及旧 34 条开发案例保留正确业务决定，并给离线生成增加单题总时限。最新变更与验证见 [教学收尾记录](rag-evaluation-results/2026-10-20-teaching/README.md)。

**这不等于发布质量验收通过。** F 历史真实执行仍为 140 条中 137 成功、3 条 ERROR；v5 本轮只做同答案回放，没有新增真实模型调用。正式人工标签继续 PENDING；已曝光候选不是独立 holdout。人工复核、独立终评及 v5 新答案真实验收作为后续进阶项，不再作为本轮教学交付的阻塞项。历史报告与严格质量门禁均保持原样。

## 实施状态

| 阶段 | 状态 | 说明 |
| --- | --- | --- |
| A1 部分回答口径 | 工程实现完成；真实观测保留部分回答 | 三轮 oos-04 与候选成功执行的 4 条部分回答均保留 ANSWERED；人工质量未评分。 |
| A2 `file_hash` 与文件名边界 | 完成 | 完整 SHA-256、安全 runId 与输出边界均有回归。 |
| B 拒答漏判/误判 | 已知漏判修复，教学开发回归通过 | v5 修复 F 的 9 条冻结漏判；旧 34 条及 7 条真实部分回答保持通过。v5 新答案泛化与发布验收未验证。 |
| C 检索回退归因 | 工程与受控检索取证完成 | 两臂 Hit/Recall 相同，MRR 0.7066→0.6956；六组目标锚点完整入块但在 Top K 外，或仅部分证据入选。 |
| D 正式复核与数据版本 | 工具和数据草案完成，人工验收未完成 | 原 18/10 队列保留；F 新增 137 条语义、113 条质量待复核，数据预期 40+20 条 PENDING。 |
| E split/比较/门禁 | 工程完成，发布与独立性未通过 | 比较与门禁实际执行；候选仍是已曝光 AI 草案，最终独立集需另建。 |
| F 真实重跑与交付 | 计划执行及归档完成，验收未通过 | 两臂检索、三轮生成与候选均已执行，保留失败；gen1/gen3 质量 INCOMPLETE，gen2/candidates FAIL。 |

## 1. 接手目标与当前事实

进阶目标是让离线评测能够支撑版本验收：执行完整、评分口径独立、拒答行为可解释、检索回退可定位、实验可比较。当前已经可以运行评测，但尚未达到发布质量验收完成状态。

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

当前阶段 B：**扩展确定性回归通过，真实新答案待 F 验证**。该结论只针对已列出的用例和契约，不保证中文启发式对所有表达正确。C 的配置与本地归因见下文 C1；D 的工具和数据 v2 草案见 D1，正式人工复核仍未完成；E 的工具实施见 E4，独立最终 holdout 与发布验收、F 的真实新答案重跑仍待完成。

## 6. 阶段 C：定位检索回退，再做最小修复

关注样本：fact-03、para-02、ctx-04 从命中变为未命中；fact-09 两轮都未命中；chunk-03/04 覆盖率由 1 降到 0.5。当前 Hit@K=28/32、Evidence Recall=0.8281。

涉及文件：`KnowledgeBaseVectorProperties`、`KnowledgeBaseVectorService`、`KnowledgeBaseQueryService` 检索方法、`application.yml`、`RagEvalSample`、`RagEvalCorpusTest`、`RagEvalMetricsTest`。

1. **先检查分块，无需模型。** 使用真实 Spring 绑定后的配置调用生产 splitter，保存按序 chunk、内容哈希、长度和有效分隔字符。验证真实换行字符、单反斜杠+n、双反斜杠+n 的绑定与解析；明确唯一规范表示，对不支持值应报错或显式规范化，不能静默取首字符。增加配置绑定测试和默认值/环境覆盖测试。
2. **为每个丢失锚点建立证据表。** 原文是否存在、落在哪个 chunk、是否跨块、该 chunk 是否进入 Top K、分数/阈值、实际查询、证据归一化结果。严格区分原文缺失、分块断锚点、召回失败和标注匹配失败。
3. **比较条件。** 当前 Java fixture 哈希相同但块数 25→24，project fixture 哈希变化，系统 Prompt 变化。不要把 2026 历史值直接当同条件目标；先固定当前 fixture 和有效 splitter 参数建立基准。
4. **再动一个变量。** 若确认为换行转义错误，先修解析；若锚点跨块，在新数据版本改为更短原子证据并同时对基准与候选计分。确需检索参数变化时单独实验，保留每题得失和延迟。
5. **记录范围。** 修复分块后只重建独立评测库，不批量重向量化用户开发库；现有向量与新策略混用需另行迁移设计。

验收：5 条变化样本逐条有可复核归因；换行及分块契约通过；在同一配置/语料/算法下无未解释净回退。没有证据时不得承诺一定恢复历史 31/32，也不得删除 fact-09 这个既有坏例。

### C1. 实施结果与可验证边界（2026-10-19）

阶段 C 的本地工程工作完成；**真实召回无净回退尚未验收**，需按 F 固定条件重建独立评测库。详细逐题证据、运行命令和材料来源见 [阶段 C 取证记录](../../app/src/test/resources/rag-eval/retrieval-c/README.md)，完整有序分块与逐题排名见 [冻结 JSON](../../app/src/test/resources/rag-eval/retrieval-c/retrieval-diagnostics.json)。

- **分隔符修复**：真实 YAML 默认曾绑定为 `[92,92,110]`，旧解析输出反斜杠 92。规范写法改为普通 YAML 标量中的单反斜杠加 n；兼容旧双反斜杠和实际 LF，均规范化为 10。空值或不支持的多字符在启动/构造时失败。新策略 `token-v2`，生产与评测配置同时保存原始/有效分隔符，既有用户向量不自动重建。
- **历史重建**：按第一版源码的原生 splitter 与 v3 快照分别重建，40 题两轮共 656 条召回哈希全部唯一匹配；v3 完整正文也一致。归档全程未改写。
- **逐题归因**：fact-03/para-02/chunk-03 的树化锚点从第一版块 24 移到 v3 块 22，实际召回相邻块 23；ctx-04 的完整锚点仍在块 0，第一版 rank 8、v3 未召回；fact-09 两锚点始终在块 1、两轮未召回；chunk-04 的预热效果从块 19/rank 6 变为块 18 未召回。索引从 0 开始。所有锚点完整存在，未出现原文缺失、跨块断锚点或归一化匹配失败。历史没有未召回候选的全量排名/分数，排名截断、阈值及近似检索因素不可从 Top K 归档中进一步判定，标记 UNOBSERVED。
- **单变量分块对照**：固定当前语料与其他参数，换行修正后仍为 Java 24/project 21 块，9/24 与 14/21 块哈希变化，43 个锚点均保持完整。Java 的上述目标块正文不变，不能宣称换行是全部回退原因。第一版另有中文标点缺失、project 语料与 Prompt 不同等条件差异。
- **统一算法重算**：第一版 MRR 从旧公式 0.6818 重算为 0.7026，v3 为 0.7066；Hit 仍为 31/32→28/32，Recall 为 0.9531→0.8281。只对齐评分算法，不将历史运行包装成同条件 A/B。
- **回归与工具**：新增 `ragRetrievalDiagnostics` 本地 Gradle 任务，无模型、Embedding 或 DB 调用；真实绑定、环境覆盖、非法配置、全部历史重建、跨块/归一化诊断和冻结材料重放均纳入普通测试。原语料契约改走实际 YAML 绑定后的生产分块器。

验证：定向测试 96 项全部通过；`./gradlew :app:test --no-daemon` 全量 **749 项，704 通过、45 原有跳过、0 失败/错误**，用时 1 分 56 秒。未运行真实模型评测。

后续 F 增加检索对照要求：固定当前 fixture/模型/参数/评分算法，独立重建旧分隔符与 `token-v2` 两组向量，保存小规模评测语料的全量候选分数与排名、逐题得失及耗时。未召回块的历史分数不能补造；新运行另存。未获该证据前不承诺恢复 31/32，也不调整 Top K、阈值、Prompt 或 v1 锚点来抬分。

## 7. 阶段 D：正式复核与数据版本

- 对 18 条成功生成建立语义复核队列，材料包含问题、必要历史、实际完整上下文、完整回答；首次判断尽量隐藏 shouldReject 和业务 outcome，减少锚定。
- 人工按照当前 rubric 标 REVIEWED 或 UNSURE，保留理由、真实复核人和时间。没有人工参与时保留 PENDING；模型可准备草稿并标明身份，不能填假人名或用测试标注替代。
- 对 10 条站内生成补齐忠实度与必答要点评估。忠实度看实际上下文，不只看命中的 expectedEvidence；需要时给出 unsupportedClaims 及对应文本。
- 初始方案仅拒答有导入器；忠实度导入复用“run/sample/答案哈希绑定、完整校验、另存”原则，新增独立规则版本与测试，不直接编辑已归档 JSON。
- v2 按 FULL/PARTIAL/NONE 分组。迁移只影响新数据与新报告；v1 原矩阵保留，以免把标签变化包装成算法改进。

验收：待验收样本全部经过复核流程；无法二元判定的样本允许 UNSURE，但必须说明数量和理由；每项分数同时显示可评分覆盖率。没有人工输入时明确把“工程实现完成”和“人工质量验收未完成”分开交付。

### D1. 复核工具与数据 v2 实施结果（2026-10-19）

阶段 C 已提交为 `31c8c79`。本轮完成 D 的工程部分，**没有完成正式人工验收**。操作规则、完整命令和待复核材料见 [阶段 D 说明](../../app/src/test/resources/rag-eval/review-d/README.md)。

- `ragHumanReview export` 从原报告和数据 v2 导出两份独立材料：18 条语义首轮隐藏样本 ID、预期分类、业务状态、命中与既有标签；10 条质量队列提供问题、历史、完整回答、实际完整检索上下文和有出处的要点草案。第一轮仅分发语义文件，第二轮再分发质量文件。
- `import` / `import-both` 校验源 run、报告/数据/fixture/答案/材料哈希和工具/评分规则版本。任一条目无效则整批失败；来源不变，输出安全 UUID 新报告。两份队列可绑定同一原报告后合并导入。PENDING 不清除已有正式复核。
- 忠实度与要点覆盖独立使用 `context-faithfulness-human-v1`、`keypoint-completeness-human-v1`。不忠实结论须列原答案片段、理由和实际上下文 rank；要点计分须由复核人确认要点集合。非 PENDING 必须提供 HUMAN 身份声明、真实复核人、理由和含时区时间。工具验证格式与一致性，不认证现实身份，不替人打分。
- 每个维度输出有效/已评分/PENDING/UNSURE/无效标签数量及 coverage、overallCoverage；无已评分样本时 score=null。失败和取消退出质量分母，过期答案/上下文标签按无效处理。独立要点补齐 HashMap 扩容和死信处置，不能把旧锚点命中直接等同完整回答。
- 新增 `dataset-v2.jsonl`，沿用原 40 题和 split，拟分组 32 FULL、1 PARTIAL、7 NONE。`oos-04` 拟归部分可答，并新增 v2 证据；所有 40 条 assessment 均为 PENDING/AI_DRAFT，等待核查，未改 v1。现有 holdout 仍是已使用的回归样本，未新建盲测集。
- `ragDatasetReview export/import` 支持数据预期和参考要点的人工确认及另存；校验 fixture 和源样本哈希、出处及字段一致性。评测默认 v1，可用 `RAG_EVAL_DATASET=v2` 或 `RAG_EVAL_DATASET_FILE` 选择另存数据。v2 未确认预期退出正式质量统计，确认的 PARTIAL 参与检索分组但不进入二元拒答矩阵；原 shouldReject 仅作 v1 兼容信息。新增 datasetScoringPolicy 明确版本差异，不自动重算旧报告。

已由 CLI 导出并归档 [18 条语义队列](../../app/src/test/resources/rag-eval/review-d/semantic-review-pending.json)、[10 条质量队列](../../app/src/test/resources/rag-eval/review-d/quality-review-pending.json)、[40 条数据确认队列](../../app/src/test/resources/rag-eval/review-d/dataset-review-pending.json)。三份材料有确定性重放测试，均无 REVIEWED 标签。测试中的虚构复核身份只在临时目录使用，不是人工评测。

验证结果：RAG 定向测试 **90 项全部通过**；`./gradlew :app:test --no-daemon` 全量 **789 项，744 通过、45 项原有跳过、0 失败/错误**，用时 1 分 55 秒。测试覆盖材料重放、版本绑定、非法标注整批失败、PENDING/UNSURE 分母、数据 v2 直接加载校验与 v1 兼容。本轮没有调用真实模型或 Embedding。

仍需人完成：18 条答案语义、10 条忠实度/要点及 40 条可答性/参考要点的确认，允许有理由的 UNSURE。当前正式评分量为 0，不能宣称 D 人工验收或发布质量验收通过。E/F 整体验收尚未完成；本轮只为 D 增加数据选择入口，未实现独立 split/holdout 或门禁，也未调用真实模型或 Embedding。

## 8. 阶段 E：独立 split、对比工具与质量门禁

### E1. split 与实验筛选

在现有 harness 增加显式 dataset/split/生成模式参数，校验合法值并写入报告；开发迭代只跑 dev，终评使用新建且未参与调参的 holdout。现有 10 条 holdout 已被反复查看，只能继续作为回归样本，不重新宣称为盲测。

新 holdout 建议至少包含 10 条 FULL、5 条 NONE、5 条 PARTIAL，并覆盖多轮历史、同领域干扰与表达变体。数量是本方案的起始设计，不代表统计显著性保证；题目及标签由与调参分离的维护者保管，最后统一运行。新增元数据维护题目家族，避免同义改写泄漏到两侧。

### E2. 可比性检查与报告差异

新增本地比较入口（不调用模型）：按 sample ID 对齐，检查 dataset/fixture/Prompt hash、模型与显式参数、有效 splitter 配置、检索配置、evaluatorVersion、refusalDetectorVersion、git SHA/dirty/source hash。把预先声明的实验变量与意外差异分开；不满足条件时只输出“描述性对比”，禁止给出受控提升结论。

拒答规则修复优先用同一冻结答案重放两个版本，隔离生成随机性；真实端到端重跑另外报告。将样本增减、执行覆盖率、逐题得失、待复核量、空分母和 UNSURE 写进摘要。无已评分样本时，一致性显示“未评估”，不能只输出 mismatch=0。

### E3. 分级门禁

以下初始项目规则已实现为 `initial-project-v1`，阈值版本化并写入报告，后续修改须新增版本和测试：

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

### E4. 实施记录（2026-10-20）

阶段 D 已提交 `8e753ca`。操作、字段说明与命令见 [evaluation-e/README.md](../../app/src/test/resources/rag-eval/evaluation-e/README.md)。本轮仅运行本地工具和测试，没有 LLM/Embedding 调用。

- 评测新增 dataset/manifest/split/generation 选择，默认 dev + dataset 开关。全量家族、身份哈希和参数在数据库操作前校验，选择后的 ID/完整输入哈希写入报告。sidecar 将旧 40 题统一登记为 dev 回归，未改旧 JSONL 或历史分组；旧 holdout 已使用，不能再算独立。
- 新增 20 条 AI 候选（10 FULL、5 PARTIAL、5 NONE），包含多轮与同领域干扰，有出处的参考要点全部 PENDING。清单记录 AI_DEVELOPMENT_DRAFT，发布门禁拒绝以其冒充独立 holdout。仍须由与调参分离的维护者另建最终题集、声明并保管；工具只能核对家族与来源声明，不能证明人的现实独立性。
- `ragEvalCompare` 按 ID 比较，核对数据、fixture、Prompt、模型/参数、分块、检索、评分/规则与源码快照。运行前 `prepare` 实验声明绑定 baseline 哈希和精确 from/to；事后声明、未知条件或意外差异只能是 DESCRIPTIVE_ONLY。冻结答案重放另查完整材料，不可替代真实生成。
- 检索按完整文本重算；第一版使用哈希绑定的 C 重建材料，统一 MRR=0.7026，v3=0.7066。无完整证据显示未评估，不把旧 firstHitRank 当统一评分。实际历史比较已归档，结论仍仅描述性；语义一致性 UNEVALUATED，不将零冲突等同通过。
- `ragRegressionEvidence` 在专用测试任务前后取源码指纹，强制重跑两套生产拒答/服务测试；从实际新鲜 JUnit XML 统计，失败/错误/跳过/缺套件/源码变化均不出 PASS。禁止 `--tests` 缩小范围及缓存复用。
- `ragQualityGate` 独立核对预期输入与执行，分开 executionPassed 和 qualityStatus；要求已确认数据、语义/忠实度/要点覆盖、零确定冲突、同冻结集检索不回退、同源码回归证据及独立 holdout。UNSURE 暂保守地 INCOMPLETE；相同答案原有冲突改成 UNSURE 仍失败。诊断不以质量失败退出，release 则先保存报告再非零退出。
- 性能/成本仅报告 P50/P95、数量、模型及 usage 可得性，没有凭空设 SLO。当前 maxTokens/topP/seed 未显式固定，记录 UNPINNED_PROVIDER_DEFAULT，因此后续新报告也不能自动宣称受控比较；F 前需落实供应商支持的显式参数。

验证：RAG 定向测试 **121 项全部通过**；`./gradlew :app:test --no-daemon` 全量 **820 项，775 通过、45 项原有跳过、0 失败/错误**，用时约 1 分 58 秒。所有测试中的 REVIEWED 仅为合成校验数据，不写入正式复核材料。

实际 CLI 核验：固定回归取证 **251 项通过（拒答规则 146、查询服务 105）**，前后源码指纹一致。对不满足新验收条件的历史报告执行 release，已验证先保存门禁报告再非零退出；这不是新模型运行，也不是质量通过。

E 的工程能力已补齐，**独立 holdout 与发布验收未完成**。D 的 18 条语义、10 条质量、40 条数据预期仍 PENDING，另增 20 条候选预期 PENDING。F 的真实新答案、固定条件检索对照与无净回退尚未验证。固定规则回放、XML 测试证据、人工身份声明的格式校验均不能代替真实质量结果。

## 9. 阶段 F：固定条件真实重跑与交付

先完成 A/B 的确定性验证及 C 的归因，再运行真实模型。不得在相同结果上反复改标签和调词表直到分数好看。

运行前核对端口、默认 Provider、数据库隔离与目标配置。上次默认 5432/6379 被其他项目占用，所以使用临时 15432/16379；两个临时容器已清理，不能假设仍在。不要停止其他项目服务，不把源库或 Redis database 0 用作评测目标；不能并发运行使用同名评测库的任务。

```bash
# 不付费的回归；同一个输出目录的 Gradle 测试串行执行
./gradlew :app:test --tests '*RagRefusalDetectorTest' --tests '*KnowledgeBaseQueryServiceTest*' --tests 'interview.guide.rag.*' --no-daemon
./gradlew :app:test --no-daemon

# 真实评测：先确认独立环境与显式模型参数；此例仅开发回归，不是最终盲测
RUN_RAG_EVAL=true POSTGRES_HOST=127.0.0.1 POSTGRES_PORT=15432 \
REDIS_HOST=127.0.0.1 REDIS_PORT=16379 REDIS_DATABASE=1 \
APP_AI_RAG_REWRITE_ENABLED=false APP_AI_RAG_MERGE_ORIGINAL_QUERY=false \
APP_AI_RAG_VECTORIZATION_CHUNK_SIZE=800 RAG_EVAL_RUN_TAG=v4 \
RAG_EVAL_DATASET=v2 RAG_EVAL_SPLIT=dev RAG_EVAL_GENERATION=all \
RAG_EVAL_MODEL_OPTIONS_FILE=rag-eval/execution-f/model-options-example.json \
./gradlew :app:ragEvaluation --no-daemon
```

一次真实运行只能作为观测。需要说明稳定性时，在相同配置下有限重复（建议 3 次，显式记录次数及费用信息），所有失败 run 也留档；不挑最佳一轮。未获下一阶段运行授权时先交付工程验证与命令，真实结果标为未执行，不伪造。

交付物必须包含：代码和回归测试、新规则/数据版本、逐条拒答对比、部分回答说明、检索归因表、原始报告与复核出处、可比性检查、门禁结果、已知未完成项。更新仓库 README 和外部中文笔记，历史数字仍保留历史标识。不要把 AI 辅助复核写成人工验收。

### F1. 执行准备工具实施（2026-10-20）

阶段 E 已提交为 `d2c0379`。本轮继续完成 F 的执行准备与证据采集，未启动真实评测。详细命令见 [execution-f/README.md](../../app/src/test/resources/rag-eval/execution-f/README.md)。

1. `ragEvalPreflight` 仅核对显式环境、隔离目标、数据/split、PENDING 覆盖和模型请求参数；不加载 `.env`，不连接服务。配置失败也保存报告，服务状态保持 NOT_CHECKED。
2. `RagEvalIsolation` 在任何 DROP 前取得 PostgreSQL 管理库会话锁，持锁重建和清理；失败不使用新无锁连接删除。必须明确本机非默认端口、非零 Redis DB，源库只读且与评测库分离。端口合法不能证明服务归属，真实锁争用尚未实测。
3. `RagEvalModelOptions` 仅包装 RAG 实际取得的 Plain ChatClient。显式 temperature/topP/maxTokens/seed 进入同步和流式请求；参数文件可选，缺省仍为 UNPINNED。供应商是否支持并遵循 seed 尚待验证，不能把请求值写成复现保证。
4. `RagEvalSplitter` 提供测试范围内的 production/legacy-backslash 对照，保持 Top K、阈值和其他分块参数。Spring 二次绑定后有效分隔符与策略标识均有测试，生产解析器不回退。
5. `RagCandidateAudit` 捕获 PgVectorStore 同次查询向量，以实际全部 chunk 计算余弦参考排名；记录向量、正文哈希、证据锚点、阈值/Top K 边界及最终上下文成员，无额外 Embedding 请求。这不是 HNSW 实际候选轨迹，近似索引、多路融合及并列边界不得直接当成拒召原因。
6. 新报告显式要求候选取证，缺少逐题材料时门禁为 INCOMPLETE；不会把成功业务终态改成 ERROR，诊断计算耗时单列，不混入业务耗时。

本地验证：RAG 定向 155 项通过；`./gradlew :app:test --no-daemon` 全量 854 项，809 通过、45 项原有跳过、0 失败/错误。固定拒答回归重新取证为 PASS（检测器 146 项、查询服务 105 项，共 251 项，sourceStable=true；证据在 build/reports/rag-regression，绑定当前未提交源码哈希）。另外实跑预检查 CLI：合法配置为 configurationValid=true、40 条未确认预期、40 条请求生成、paidCalls=0、databaseMutations=0；默认 PostgreSQL 5432 被拒绝，失败前已保存 JSON，服务仍 NOT_CHECKED。测试使用 mock JDBC/Embedding，人工标签仍保持 PENDING；真实服务、模型参数支持、固定条件新答案与检索对照仍未执行。接手时先完成必要人工确认和独立 holdout，再按预算执行新运行与复核。历史基线、v3 run、C/D 归档和 v1/v2 数据未改写。

### F2. 真实执行与最终交付（2026-10-20）

执行代码固定在 `c10bb8a`（前置工具 `f85bbe9`）。完整报告、预先声明的实验、参数探测、复核队列、哈希、失败重放与下一步验收要求集中在 [2026-10-20-f](rag-evaluation-results/2026-10-20-f/README.md)。准备阶段解密失败和配置代理污染试跑均保留；快照修复增加 Spring 代理回归，之后冻结代码，未按新答案调规则再重跑。

- **实际执行**：v1 旧反斜杠/当前 LF 各 40 条仅检索；v2 三轮各 40 条全部生成；另有 20 条 AI 候选。生成成功率依次 40/40、39/40、40/40、18/20。oos-08（第二轮）、candidate-14/20 为网络 I/O ERROR，均退出质量分母。
- **真实拒答**：OOS 辅助一致依次 6/7、6/6、4/7；第二轮另有 1 条 ERROR，oos-04 三轮都为部分回答并保留正文。候选有效二元一致 12/14、部分回答 4/4 保留，另有 2 条 ERROR。ctx-04 三轮都仍漏判。共 9 条真实漏判可冻结重放为 ANSWER_OR_PARTIAL/MIXED_ANSWER，见 [完整案例](rag-evaluation-results/2026-10-20-f/evidence/observed-refusal-failures.json)。这些是 AI 开发判断，不是 HUMAN/REVIEWED。
- **检索归因**：单变量比较 CONTROLLED，40/40 查询向量相同；Hit 28/32、Recall 0.8281 两臂不变，MRR 0.7066→0.6956。六组锚点完整入块且高于阈值，但关键证据排名在前 8 之外；实际顺序与全量参考排序一致。仅支持本次观测，不推广到全部 HNSW 查询。历史第一版仍仅描述性比较。
- **重复与门禁**：两临时工作区缺少主目录被忽略的 application-dev.yml，其他执行源码相同，日志均只启用 rag-eval；严格指纹检查将跨工作区比较降为 DESCRIPTIVE_ONLY，未手改报告。分别生成匹配实际源码指纹的 251 项回归证据。gen1/gen3 门禁 INCOMPLETE，gen2/candidates 因 ERROR 为 FAIL；release 实测先保存报告再退出 1。
- **人工材料**：新语义队列 137 条、质量队列 113 条（忠实度与要点两个维度），另有 60 条数据预期队列，全部 PENDING。gen1/gen3 的 ctx-03 补充了实际召回上下文没有的树化数值，列为质量风险供真人核查。旧 D 队列不覆盖，20 候选不冒充独立终评。
- **测试与清理**：全量 855 项，810 通过、45 原有跳过、0 失败/错误；两种源码各固定回归 251 项通过。真实 PostgreSQL 竞争锁、重获锁、评测库清理和源库保留均验证。6 个专用容器及匿名卷已清理，其他项目服务未变更；临时工作区结果已归档。

本轮完成了 F 的计划执行与证据交付，没有完成发布质量验收。按方案“不在相同结果上反复调词表”的约束，保留 v4 失败事实；[新问题修复与验收要求](rag-evaluation-results/2026-10-20-f/FOLLOWUP.md) 已列完整复现、正反例保护、问题相关性边界、执行失败处理和下一次固定条件要求。人工身份与独立 holdout 不能由开发 AI 代办。

## 10. 建议提交顺序与接手提示词

按 A（口径/执行准备）、B（判定与回归）、C（检索归因及证据支持的修复）、D/E（复核/数据/门禁）、F（结果归档）分批提交。每批说明问题、结果、验证与残留风险。不要把生产判定与分块参数修改揉成无法归因的一次实验。

可以把下面这段发给接手模型：

> 请先阅读 AGENTS.md、本方案 F2 及 docs/testing/rag-evaluation-results/2026-10-20-f/FOLLOWUP.md。执行代码 c10bb8a 的 v4 旧回归通过，但 F 真实新答案仍有 9 次拒答漏判，140 条生成含 3 条 ERROR；发布未通过。保留本轮原始报告和所有失败，先把完整新失败建成开发红灯回归，同时保护正常/部分回答；不要改标签追分，不新增隐藏的线上二次 Judge。严格区分缺失/范围说明与相关实质回答，必要时先设计问题关联或响应协议。完成修复后另行冻结新输入与限定运行计划，统一工作区来源清单，独立复核。数据预期、语义、忠实度、要点与最终独立 holdout 仍需真人；没有实际确认不得写 HUMAN/REVIEWED 或宣称发布验收通过。
