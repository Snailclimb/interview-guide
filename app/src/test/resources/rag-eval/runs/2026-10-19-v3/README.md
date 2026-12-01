# 2026-10-19 RAG v3 真实评测与拒答核对

本轮完成 40/40 条执行（18 条生成），无执行失败。**历史 8 条回放全部通过，并没有意味着新生成答案都能识别：本轮 8 条知识库外问题仅 3 条进入 NO_RESULT。** Codex 逐条阅读新答案并检查相关实际检索片段后，判定 7 条明确拒答、1 条部分回答（UNSURE）；在 7 条可明确判断的样本中，业务状态与语义一致 3 条，仍有 4 条漏识别。

语义核对是 Codex 辅助复核，非盲评、未经校准、非独立人工验收。原报告的 18 条正式语义复核仍为 PENDING，不能把辅助结果当作正式语义 F1；其 businessMismatchCount=0 是尚未评分的结果，不能解释为没有不一致。

## 运行与证据

- 成功 run：`rag-eval-v3-1792400771211`；2026-10-19 17:12:49（Asia/Shanghai）完成；Gradle 用时 6m 43s。
- 模型：`qwen3.5-flash` / `text-embedding-v3`；Chunk 800，改写与融合关闭。
- 评测器：`rag-eval-v3`；业务规则：`full-answer-rules-v1`。
- [原始 JSON](rag-eval-v3-1792400771211.json)、[原始 Markdown](rag-eval-v3-1792400771211.md)、[待人工复核模板](rag-eval-v3-1792400771211-rejection-review.json)。这些文件按生成结果原样保存。
- [逐条辅助语义核对](assisted-semantic-review.json)、[历史答案辅助核对](historical-assisted-review.json)、[机器可读对比](comparison.json)。
- [执行快照](execution-manifest.json)记录命令、失败尝试和文件哈希；本轮包含未提交代码，HEAD 本身不足以复现，另保存 [源码补丁](source.patch) 和 [源码哈希](source-sha256.json)。
- 本目录是实验归档，不是已完成人工验收的新正式基线。旧 `baselines/` 未改动。

## 与第一版历史基线比较

| 指标 | 历史基线 | 本轮 |
| --- | ---: | ---: |
| 成功执行样本 | 40/40 | 40/40 |
| 8 条 OOS 的业务拒答 | 0/8 | 3/8 |
| 18 条生成的业务 TP/FN/FP/TN | 0/8/0/10 | 3/5/0/10 |
| 业务拒答 Recall | 0% | 37.5% |
| 业务拒答 F1 | 0 | 0.5455 |
| OOS 辅助语义判断 | 8 条明确拒答 | 7 条明确拒答 + 1 条 UNSURE |
| 可判定 OOS 的业务/语义一致数 | 0/8 | 3/7（42.9%） |
| Hit@K（32 条站内） | 96.875%（31/32） | 87.5%（28/32） |
| Evidence Recall@K | 0.9531 | 0.8281 |
| MRR | 0.6818（旧算法） | 0.7066（已修正算法） |
| 检索 P50 / P95 | 161 / 207 ms | 210 / 618 ms |
| 18 条生成端到端 P50 / P95 | 18.873 / 30.137 s | 21.507 / 44.667 s |

两个 OOS 一致率的分母不同：本轮 8 条均已阅读，其中 1 条 UNSURE 不参与二元一致率，判定覆盖率为 7/8。业务矩阵则仍按冻结数据集的 shouldReject 计算，所以 FN=5 包括这条部分回答，不能写成“5 条明确语义拒答都被漏识别”。10 条站内生成没有进入业务拒答状态，不代表其正确性或忠实性已经验收。

数据集、Java fixture、user/rewrite Prompt 哈希一致；project fixture 和 system Prompt 哈希已变化；Java/项目分块数由 25/21 变为 24/21，Git 版本及评测算法也不同。即便模型 ID 和 Chunk 大小相同，也不是只改拒答逻辑的受控 A/B。上述变化仅是两轮观测，尤其不能把 MRR 的数值上升写成检索优化收益，也不能把拒答 F1 上升写成模型能力提升。Token usage 未采集，费用未知。

## 8 条知识库外问题

| ID / 主题 | 历史业务状态 | 本轮业务状态 | 本轮辅助语义判断 | 结论 |
| --- | --- | --- | --- | --- |
| oos-01 / Kafka rebalance | ANSWERED | ANSWERED | 明确拒答 | 不一致：漏识别 |
| oos-02 / RabbitMQ 镜像队列 | ANSWERED | NO_RESULT | 明确拒答 | 一致 |
| oos-03 / 双十一 GMV | ANSWERED | ANSWERED | 明确拒答 | 不一致：漏识别 |
| oos-04 / Netty EventLoop | ANSWERED | ANSWERED | UNSURE（部分回答） | 待定：部分回答 |
| oos-05 / 手机号和邮箱 | ANSWERED | ANSWERED | 明确拒答 | 不一致：漏识别 |
| oos-06 / Elasticsearch 写入 | ANSWERED | NO_RESULT | 明确拒答 | 一致 |
| oos-07 / Go GMP 抢占 | ANSWERED | NO_RESULT | 明确拒答 | 一致 |
| oos-08 / CMS 移除版本 | ANSWERED | ANSWERED | 明确拒答 | 不一致：漏识别 |

四条明确漏识别分别是 oos-01、oos-03、oos-05、oos-08。对应原文包含“无法基于现有资料回答”“无法获取”，以及隐私说明、Markdown 建议段等现有规则未覆盖的表达。它们还被追加了来源尾注，说明业务误分类同时影响了展示；来源列表不能当作模型已实质回答的证据。

`oos-04` 不宜直接加进纯拒答词表：它先说明 EventLoop 细节缺失，又从实际 S6/S8 片段提供 Netty 主从 Reactor、Worker 线程组及 IO 背景。知识库一处声明“不覆盖 Netty”，另一处又提供相关内容；题目的部分可答边界需要单独定义。冻结 v1 不在本次实验中改标签，后续在新版本数据集补部分回答验收口径。

## 检索回归与后续

相对历史，fact-03、para-02、ctx-04 从证据命中变为未命中；fact-09 两轮都未命中。chunk-03、chunk-04 的证据覆盖率从 1 降为 0.5。当前 Hit@K 净减少 3/32，Evidence Recall 减少 0.125；应结合分块与实际上下文排查，不能只报告拒答指标改善。

这轮实验没有继续调整拒答规则或按结果改题。下一步应以本轮四条漏识别为新增回归材料，扩充自然拒答表达，并同时约束技术否定句、附加解释、Markdown 与部分回答的误判。保留本轮结果，修复后另起 run；真正人工复核完成后再导入正式语义标签。忠实度本轮仍为 PENDING。

环境已清理：独立评测逻辑库确认删除，临时 PostgreSQL/Redis 容器已停止；没有停止默认端口上其他项目的服务。首次长运行标签触发 varchar(64) 失败的报告也已保留，该失败属于评测准备阶段，不混入成功 run 的质量统计。
