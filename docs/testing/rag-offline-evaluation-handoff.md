# RAG 离线评测后续实施方案与交接记录

日期：2026-10-19。本文是待实施方案；本次只检查、归档和提交已有成果，不实现下列后续任务。

## 1. 接手目标与当前事实

目标是让离线评测能够支撑版本验收：执行完整、评分口径独立、拒答行为可解释、检索回退可定位、实验可比较。当前已经可以运行评测，但尚未达到发布质量验收完成状态。

先阅读以下材料：

- [运行与评分说明](../../app/src/test/resources/rag-eval/README.md)
- [2026-10-19 真实运行总结](../../app/src/test/resources/rag-eval/runs/2026-10-19-v3/README.md)
- [原始报告](../../app/src/test/resources/rag-eval/runs/2026-10-19-v3/rag-eval-v3-1792400771211.json)
- [辅助语义复核](../../app/src/test/resources/rag-eval/runs/2026-10-19-v3/assisted-semantic-review.json)
- [历史对比](../../app/src/test/resources/rag-eval/runs/2026-10-19-v3/comparison.json)
- [本次审查新增复现用例](rag-refusal-review-cases.json)

已完成的实现：`rag-eval-v3` 区分业务与语义拒答，执行失败退出质量分母；报告保存完整上下文；人工复核导入校验答案哈希并另存报告；同步与流式使用完整答案判拒答，保留原文；`model_refusal` 与 `no_hit` 分开记录。

最近真实 run：`rag-eval-v3-1792400771211`，40/40 执行成功，18 条生成，模型为 qwen3.5-flash / text-embedding-v3，Chunk 800、改写/融合关闭。业务矩阵 TP=3、FN=5、FP=0、TN=10，F1=0.5455。OOS 辅助语义核对是 7 条明确拒答、1 条部分回答，确定样本中业务/语义一致 3/7；4 条明确漏识别为 oos-01/03/05/08。

辅助核对由 Codex 完成，非盲评、未经校准、不是人工验收。正式语义复核仍有 18 条 PENDING，站内忠实度仍有 10 条 PENDING。原报告的 `businessMismatchCount=0` 代表尚未评分，不能解释为没有问题。

## 2. 本次检查发现及优先级

| 编号 | 优先级 | 已确认的问题 | 定位与证据 | 处理阶段 |
| --- | --- | --- | --- | --- |
| R1 | P1 | 新生成答案中的 4 条明确拒答仍为 ANSWERED，并附加来源尾注 | `RagRefusalDetector` 的 INABILITY、MISSING、CONTINUATION 及逐句聚合；真实 run 的 oos-01/03/05/08 | B |
| R2 | P1 | 技术事实与实质回答被误判为拒答 | `isRefusal("知识库说明 Redis 不提供跨节点强一致性。") == true`；`isRefusal("信息不足：Redis 的默认端口是 6379。") == true`。已直接运行当前编译类确认；前者来自 scoped + missing，后者来自 DIRECT_MISSING 的冒号后任意正文 | B |
| R3 | P1 | Netty 样本存在部分可答性，不能只凭 shouldReject=true 强制拒答 | oos-04 的实际 S6/S8 提供 Reactor/Worker/IO 背景；当前语义约定应为 UNSURE | A、D |
| R4 | P2 | 长 run tag 导致准备阶段失败 | `RagEvaluationTest.vectorizeFixtures` 用 runId 拼接 file_hash，超过 varchar(64)；失败 run 已归档 | A |
| R5 | P2 | 有效分隔字符与配置快照可能不一致 | 本轮 punctuationMarks 的换行项实际为三个字符 `[92,92,110]`；`KnowledgeBaseVectorProperties.toPunctuationCharacters()` 只把两个字符 `[92,110]` 转为换行，其余取首字符。对该快照值会取反斜杠。需增加 Spring 绑定及实际 splitter 的验证，不能直接认定这是全部检索回退的原因 | C |
| R6 | P1（验收缺口） | 缺少正式生成质量验收、独立 holdout 与质量门禁 | 当前只检查执行是否完整，dev/holdout 每轮同时跑，生成子集只有 1 条 OOS holdout | D、E |

R1/R2 是生产判定问题，R3 是产品口径与数据集问题，R4/R5 涉及执行与实验可信度。不要把它们合并成一个“多加几个拒答关键词”的修复。

本次审查没有发现新增密钥文件、数据库迁移或前端 API 变更。已有测试通过不代表 R1/R2 已解决，下面的新增复现用例尚未接入自动回归。提交是可交接的阶段性成果，P1 项解决前不宣称发布验收通过。

### 本次提交前验证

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
| 本轮明确拒答 | oos-01/02/03/05/06/07/08 完整正文 | 全部纯拒答，重点先复现 01/03/05/08 当前失败 |
| 本轮部分回答 | oos-04 完整正文 | 保持 ANSWERED，保留全部正文与来源 |
| 新发现误判 | 本目录 `rag-refusal-review-cases.json` 两条 | 均不拒答 |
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

> 请先阅读 AGENTS.md、docs/testing/rag-offline-evaluation-handoff.md 和其中链接的真实运行报告。按 A→B→C→D/E→F 实施，每阶段先复现再修复，保留历史数据。优先解决四条真实拒答漏识别及审查发现的两条误拒答，同时保留 Netty 部分回答。不要简单追加关键词或用 shouldReject 生成语义标签。保持流式实时输出、错误隔离与独立人工复核。全量测试串行运行，报告真实验证结果；没有人工输入、盲测材料或后续真实模型运行授权时，明确标记对应验收尚未完成。不得把本次阶段提交描述为已具备发布质量保证。
