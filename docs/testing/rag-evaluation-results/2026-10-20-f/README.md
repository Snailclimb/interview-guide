# 2026-10-20 阶段 F 真实执行与验收结果

计划内工具、真实运行、比较、复核队列、测试和结果归档已执行。**发布验收未通过**：v4 在新答案上仍有拒答漏判，140 条生成观测中有 3 条执行失败，人工标签与最终独立题集尚未完成。本目录保留失败与准备阶段观测，没有根据答案调规则后挑选最佳一次。

执行代码固定为 `c10bb8a24e288d5fcf4ced3269bd29b112e725d7`，拒答规则 `full-answer-rules-v4`，评测器 `rag-eval-v3`。工具提交为 `f85bbe9`；`c10bb8a` 修复真实试跑发现的 Spring 代理配置快照污染，并增加代理/普通对象一致性测试。后续文档提交不反写执行时的 source hash。

## 运行清单

全部 run 都保留原始 JSON（gzip，无损）和 Markdown。文件及原始/存储 SHA-256 见 [清单](run-files-manifest.json)，参数、时间、错误与覆盖见 [执行汇总](evidence/execution-summary.json)，执行前计划见 [run-plan-final.json](evidence/run-plan-final.json)。

| run 后缀 | 用途 | 成功/计划样本 | 结果 |
| --- | --- | --- | --- |
| `f-legacy-1792452615554` | 准备阶段 | 0 | 源 Provider 解密准备错误，向量化前终止，保留失败报告 |
| `f-legacy-1792452702037` | 试跑 | 40/40，仅检索 | 配置快照混入代理字段，不作为正式受控臂 |
| `f-legacy-final-1792452813628` | 旧反斜杠，v1，仅检索 | 40/40 | 正式受控基准臂 |
| `f-production-1792452863668` | 当前 LF，v1，仅检索 | 40/40 | 正式受控候选臂 |
| `f-gen1-1792452909962` | v2/dev，全部生成 | 40/40 | executionPassed=true，qualityStatus=INCOMPLETE |
| `f-gen2-1792453211721` | v2/dev，全部生成 | 39/40 | `oos-08=ERROR`；执行门禁 FAIL |
| `f-gen3-1792453214133` | v2/dev，全部生成 | 40/40 | executionPassed=true，qualityStatus=INCOMPLETE |
| `f-candidates-1792453678942` | 20 条 AI 候选，全部生成 | 18/20 | `candidate-14/20=ERROR`；执行门禁 FAIL |

四轮生成共请求 140 条，137 条成功；不是 140 条有效质量样本。两臂正式检索另有 80 条，试跑另有 40 条，不混入生成分母。还执行了一次无效凭证探测与一次成功参数探测，均不是质量样本。没有追加质量驱动的重跑。

模型为 `qwen3.5-flash`，Embedding 为 `text-embedding-v3`（1024 维）；请求固定 temperature=0、topP=1、maxTokens=1024、seed=42，Chunk=800，改写及原问题融合关闭。供应商接受该请求，**seed 的确定性保证未被证明**。流式 harness 未取得逐题 usage 和实际账单，费用记未知，不能写成零费用。

三个隔离集群分别使用 PostgreSQL 15432/15433/15434、Redis 16379/16380/16381，Redis DB=1。gen2/gen3 使用独立工作区与独立数据库，候选运行与其重叠。日志存在较长墙钟间隔及网络失败；业务耗时分位数仅供记录，不能解释成隔离环境性能基准或 SLO 通过。

## 拒答：旧回放通过，新答案仍有漏判

[辅助核对](evidence/assisted-semantic-analysis.json) 由开发 AI 根据完整回答作出，非盲评、未经人工校准，不进入正式质量分母。范围为三轮各 8 条 OOS、三轮 `ctx-04` 和 20 条候选；3 条 ERROR 没有赋予语义标签。

| 观测 | OOS 执行成功 | 确定语义与业务一致 | 明确漏判 | 部分回答 |
| --- | --- | --- | --- | --- |
| 第一版历史基线 | 8/8 | 0/8 | 8 条历史拒答 | 当时 8 条均判纯拒答 |
| 2026-10-19 v3 run | 8/8 | 3/7 | oos-01/03/05/08 | oos-04，排除二元分母 |
| F gen1 | 8/8 | 6/7 | oos-03 | oos-04，正文保留 |
| F gen2 | 7/8 | 6/6 | 有效样本未观察到；oos-08 是 ERROR | oos-04，正文保留 |
| F gen3 | 8/8 | 4/7 | oos-01/05/06 | oos-04，正文保留 |

历史结果来自原有辅助核对，回答、配置和数据版本不同，仅作描述性比较。三轮共 20 次有效确定 OOS 观测中 16 次一致；它们重复使用相同问题，不能当作 20 条独立盲测题，也不能据此证明统计显著提升。

另外，`ctx-04` 三轮都明确说没有默认拒绝策略的名称，却都仍为 `ANSWERED`。20 条候选中，成功执行 18 条：10 条实质回答、4 条部分回答、4 条纯拒答（AI 辅助判断）；二元一致 12/14，`candidate-17/18` 漏判，4 条部分回答均保留。实际进入 NO_RESULT 的 18 次生成观测均属于已核对的纯拒答，未在这些观测中发现误拒答；这不等于对所有未来正常/部分回答的保证。

共保存 **9 条真实漏判观测**（包含重复题），[完整正文与哈希](evidence/observed-refusal-failures.json)、[同代码重放](evidence/refusal-replay.csv) 均可复现 `ANSWER_OR_PARTIAL/MIXED_ANSWER`。新发现没有反写旧 34 条开发回归，也没有自动变为人工标签。修复要求与验收边界见 [FOLLOWUP.md](FOLLOWUP.md)。

## 检索：换行修复没有解释此前的整体回退

正式两臂比较为 **CONTROLLED**，实验声明在候选运行前创建。其他检索参数、fixture、数据集、模型请求参数及源码指纹相同，只改变实际分隔符和对应策略版本；40/40 查询向量哈希一致。

| 口径 | Hit@K | Evidence Recall@K | MRR |
| --- | --- | --- | --- |
| 第一版历史基线，C/E 统一重算 | 31/32 = 96.875% | 0.9531 | 0.7026 |
| 2026-10-19 v3 run | 28/32 = 87.5% | 0.8281 | 0.7066 |
| F 旧反斜杠 | 28/32 = 87.5% | 0.8281 | 0.7066 |
| F 当前 LF | 28/32 = 87.5% | 0.8281 | 0.6956 |

旧反斜杠与 LF 的 Hit/Recall 无净回退，MRR 下降 0.0110，不能宣称全面提升。历史基线与当前 fixture/配置等不同，只能描述性比较。v2 预期均为 PENDING，其正式 Hit/MRR/Recall 仍为 null；上表受控实验使用冻结 v1，不拿 v2 草案补正式分数。

六组问题的完整逐题证据见 [JSON](evidence/retrieval-case-evidence.json) / [说明](evidence/retrieval-case-evidence.md)。锚点均完整入块且高于阈值 0.28；本轮目标片段在 Top K=8 之外，或只命中多证据题的一部分：

| 问题 | 旧/当前目标参考排名 | 解释 |
| --- | --- | --- |
| fact-03 | 13 → 12 | 树化条件未入前 8 |
| para-02 | 19 → 17 | 同一树化条件未入前 8 |
| ctx-04 | 10 → 10 | 查询缺少历史中的线程池主题，AbortPolicy 片段未入前 8 |
| fact-09 | 16 → 16 | 回表完整定义及原因未入前 8，属于旧坏例 |
| chunk-03 | 扩容 3 → 3；树化 17 → 17 | Recall 仍为 0.5 |
| chunk-04 | 过期策略 1 → 1；预热效果 11 → 13 | Recall 仍为 0.5 |

两个正式臂各 40 条的实际召回顺序都与同次向量的全量余弦参考前 K 一致。这个观测支持本次归因，不能推广为 HNSW 总能精确召回。未扩大 Top K、降低阈值或修改 Prompt 来追分。

## 可比性、失败与质量门禁

- 主工作区 source hash 为 `e7f474dc5b825efbcb3c1a50afff3166a758fe85a6cadea8c9d2a1fb51d74df4`；两个临时工作区为 `c74567b7dbddbe45c4f9c19f3711127e6ff8d768c148e3dd8d7db347569f50bb`。唯一文件差异是主工作区有 Git 忽略的 `application-dev.yml`，工作区没有；Java/评测代码同提交，运行日志均仅激活 rag-eval。证据见 [源码差异](evidence/source-tree-differences.json)。
- 比较器按既有严格契约将 gen1 与 gen2/gen3 比较标为 **DESCRIPTIVE_ONLY**，没有事后改报告或放宽校验。两轮仍可提供失败样本证据，不能宣称完成三轮严格受控稳定性验收。
- gen2 的 oos-08 与 candidate-14 发生 `StreamResetException: CANCEL`；candidate-20 发生 TLS handshake/EOF 错误。上层归为 ERROR。只能确认观察到的 I/O 错误，不能断言供应商或本机网络哪一侧负责。[脱敏错误事件](evidence/execution-errors.json) 保留依据。
- 全部正式样本的候选取证都完整；ERROR 仍退出质量分母。执行成功和候选取证完整不能替代语义质量通过。
- [门禁报告](evidence/gates) 中 gen1/gen3 为执行 PASS、质量 INCOMPLETE，gen2/candidates 为执行 FAIL、质量 FAIL。数据预期、语义/忠实度/要点覆盖、独立性未完成；真实 AI 辅助发现不伪装成正式人工 FAIL 标签。
- 对 gen1 实跑 release，先保存 INCOMPLETE 报告，再以非零码退出，见 [退出码核验](evidence/gates/release-exit-check.json)。

人工队列索引见 [review/index.json](evidence/review/index.json)：新运行共 **137 条语义待复核、113 条质量待复核**（每条独立忠实度与要点维度），另有 v2 40 条及候选 20 条数据预期确认队列，全部 PENDING。原 D 的 18 条语义、10 条质量队列仍原样保留。重复运行的队列数不是独立题数。

[质量风险辅助材料](evidence/assisted-quality-flags.json) 记录 gen1/gen3 的 ctx-03 补入“通常树化阈值为 8”，而实际上下文仅支持退化阈值 6；正式忠实度仍需真人复核。操作见 [HUMAN-REVIEW.md](HUMAN-REVIEW.md)。20 条候选已经被开发阅读，不能重新命名为独立盲测。

## 工程验证与清理

- `./gradlew :app:test --no-daemon`：855 项，810 通过、45 项原有跳过，0 失败/错误。
- 两种源码指纹下分别实跑 `:app:ragRegressionEvidence`：各 251 项通过（规则 146，查询服务 105），sourceStable=true；[JUnit 证据](evidence/verification) 保留原始 XML gzip 和哈希。这些测试尚不覆盖 F 新发现的 9 条失败，不据此宣称 B 已验收。
- 真实 PostgreSQL 锁探测验证第二连接被拒绝、失败连接不删库、关闭后可重获锁、清理后源库仍存在。
- 三个集群在删除容器前均确认评测库已清除、源库还在；6 个本任务容器及匿名卷已移除，不操作其他项目容器。[清理记录](evidence/cleanup.json)。
- 历史 baselines、2026-10-19-v3、retrieval-c、review-d 以及数据 v1/v2 没有改写。归档不包含密钥、密码或源库转储。

目前仍需完成的验收：解决并验证新答案漏判、处理执行失败后重新规划固定条件完整运行、真人复核、由独立维护者另建并保管最终集。当前证据明确阻止“RAG 拒答已完全解决”或“发布质量验收通过”的结论。
