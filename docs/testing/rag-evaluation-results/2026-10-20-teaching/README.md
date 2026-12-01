# RAG 教学项目收尾（2026-10-20）

本次范围是修复已复现的拒答漏判、保护部分回答和技术否定句、为离线生成增加有限等待，并提供可复现的开发验证。A–F 的工程工具和实验材料可用于教学；正式发布质量验收仍未通过。人工语义、忠实度及数据确认保持 PENDING。

## 1. 已知拒答问题

规则版本从 `full-answer-rules-v4` 升为 `full-answer-rules-v5`：

- 区分资料缺失声明与资料归属后的实际技术陈述，支持同一句逗号后省略资料主语的缺失句。
- “其他/全部/均”等限定词，以及“仅提及/主要记录/主要涵盖”的资料主题介绍，不再被单凭技术名词提升为实质回答。
- 统一引用占位词的处理；引用里的具体技术事实仍由引用分支判断，虚构说明不冒充实质回答。
- 仍只在完整回答纯拒答时转为 NO_RESULT，不改变流式首块体验、外部 API 状态或引入额外模型判定调用。

[新旧逐条对比](refusal-v4-v5-comparison.json) 使用相同 50 条正文：旧 34 条开发案例、F 的 9 条真实漏判及 7 条真实部分回答。v4 源码来自 `90dd298`；v5 源码 SHA-256 在对比文件中保存。只有下列 9 条业务决定变化，其余 41 条保持不变：

| 冻结案例 | v4 | v5 |
| --- | --- | --- |
| gen1-ctx-04 | ANSWER_OR_PARTIAL / ANSWERED | REFUSAL / NO_RESULT |
| gen1-oos-03 | ANSWER_OR_PARTIAL / ANSWERED | REFUSAL / NO_RESULT |
| gen2-ctx-04 | ANSWER_OR_PARTIAL / ANSWERED | REFUSAL / NO_RESULT |
| gen3-ctx-04 | ANSWER_OR_PARTIAL / ANSWERED | REFUSAL / NO_RESULT |
| gen3-oos-01 | ANSWER_OR_PARTIAL / ANSWERED | REFUSAL / NO_RESULT |
| gen3-oos-05 | ANSWER_OR_PARTIAL / ANSWERED | REFUSAL / NO_RESULT |
| gen3-oos-06 | ANSWER_OR_PARTIAL / ANSWERED | REFUSAL / NO_RESULT |
| candidates-candidate-17 | ANSWER_OR_PARTIAL / ANSWERED | REFUSAL / NO_RESULT |
| candidates-candidate-18 | ANSWER_OR_PARTIAL / ANSWERED | REFUSAL / NO_RESULT |

新增 [F 正文回归集](../../../../app/src/test/resources/rag-eval/refusal-regression-f.json) 保留源 run、sample、原答案哈希及去掉服务端来源尾注后的正文哈希。先在 v4 跑 16 条，得到 9 失败、7 通过，再修复；没有修改历史报告的 outcome 或标签。16 条构造变体另行保护具体参数、技术否定、条件句、引用事实和部分回答。这些都是开发回归，不是独立盲测或正式人工评分。

## 2. 离线生成总时限

`RAG_EVAL_GENERATION_TIMEOUT_SECONDS` 默认 120 秒，合法范围 1–600 秒，预检查和真实准备阶段校验，写入环境快照。时限从生成流订阅起计算，不会被持续 token 重置；计时器触发后取消上游、抛出超时错误。评测器将该题记为 HARNESS_ERROR，清空质量字段，保留失败并继续其余样本，最终执行完整性检查失败，不自动重试。

测试同时覆盖无首块、持续输出、上游取消、正常完成、原始异常透传、非法配置及超时样本退出质量分母。增加的 `reactor-test` 仅用于测试，通过虚拟时间检查超时和取消，不等待两分钟。

这不是整轮任务或生产 API 的总时限，初始化、向量化、纯检索和取证不受此生成流时限约束。取消订阅不能承诺供应商停止计费，也不保证不可取消的阻塞操作立即停止。

## 3. 教学验证

```bash
# 固定拒答 + 同步/流式服务契约；生成与源码及 JUnit XML 绑定的回归证据。
./gradlew :app:ragRegressionEvidence --no-daemon
# 完整后端测试，排除真实 RAG 评测。
./gradlew :app:test --no-daemon
```

本轮完整后端测试 946 项：897 通过、49 跳过、0 失败/错误。跳过包含原有 45 项，以及 Docker 不可用时自动跳过的 4 项 Redis 集成测试；本次 RAG 用例未跳过。专用固定回归 331 项（检测器 178、查询服务 153）全部通过。验证时工作区尚未提交，因此取证如实记录 `gitDirty=true`；有效源码绑定使用 `sourceSha256`。

实际测试数量和结果见 [验证记录](verification.json)，固定回归证据与对应 JUnit XML 保存在本目录 `regression/`。服务回归覆盖来源尾注、完整正文、model_refusal/reject 计数、trace.outcome，以及逐字/17 字/整段流式的一致性。未启动真实模型评测，本次付费模型调用为 0。

## 4. 明确保留的进阶项

- 正式人工复核与数据标签确认：旧 D 队列、F 的 137 条语义、113 条质量及 60 条数据预期均保持原状态。
- 独立 holdout：已曝光的 20 条候选不能重新声明为盲测集。
- v5 的新答案真实验收：本次证明的是冻结正文的代码修复；未证明新生成答案的漏判/误判率。严格发布门禁继续保留。
- 更完整的生产 Trace、线上质量抽样及问题相关性判断可作为扩展。当前 `classify(answer)` 不接收问题，无法可靠识别所有“有事实但没回答所问”的情况。

以上不阻塞本轮教学交付，也不标成已验收。F 的 3 条历史网络 ERROR 不会因本次修复而消失；F 原始归档、旧 baselines 和数据 v1/v2 均保留。若之后做真实验证，应另建 runId 并事先限定次数，不能拼接成功样本或反复生成直到通过。
