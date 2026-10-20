# 真人验收的最后步骤

本目录的真实运行与 AI 辅助分析不构成人工验收。正式队列始终保持 PENDING；不能把检测器输出、shouldReject 或 AI 建议复制成已完成人工复核的证明。

## 要确认的材料

1. **数据预期**：确认 v2 的 40 条可答性、引用证据和参考要点；其中 oos-04 为 PARTIAL 草案。另有 20 条候选题，来源仍为 AI_DEVELOPMENT_DRAFT。原始 JSONL 不改写，导入结果另存。
2. **语义拒答**：先看去掉业务结果和预期类别的 semantic queue。仅判断答案是否纯拒答；部分回答和不确定项按既有口径保留 UNSURE，不靠猜测补标签。
3. **忠实度与要点**：在 quality queue 中结合实际召回上下文判断是否存在不受支持的声明，并结合人工确认的参考要点评完整性。答案语言流畅、命中关键词或业务 ANSWERED 都不能代替这一步。
4. **独立最终集**：由与规则调参分离的维护者另行提供并保管；本次候选题已经运行并被开发分析，不得再声明为最终独立盲测。工程工具只能核对清单、家族和来源声明，不能认证现实独立性。

语义队列和质量队列使用 caseId 与材料哈希绑定，原报告保持不变。同一答案跨轮重复时，还要确认问题、历史、上下文和参考要点的材料哈希均一致，不能只凭答案相同复用判断。

## 使用工具

先把所需原报告解压到 build 目录。归档压缩保留原始 JSON 字节，SHA-256 见 run-files-manifest.json。以下以自己选择的一轮为例；具体文件名见本目录 README 和 evidence/review/index.json。

```bash
# 导出已提供；需要重新导出时使用：
./gradlew :app:ragHumanReview --args='export app/build/reports/rag-eval/原始报告.json rag-eval/dataset-v2.jsonl app/build/reports/rag-human-review' --no-daemon

# 将真人填写的两份队列导入，输出新报告；请保持原报告和原队列不变。
./gradlew :app:ragHumanReview --args='import-both app/build/reports/rag-eval/原始报告.json rag-eval/dataset-v2.jsonl semantic-reviewed.json quality-reviewed.json app/build/reports/rag-reviewed' --no-daemon

# 数据预期另走独立入口，不能通过答案复核顺便改题或改 fixture。
./gradlew :app:ragDatasetReview --args='import rag-eval/dataset-v2.jsonl dataset-reviewed.json app/build/reports/rag-dataset-reviewed' --no-daemon
```

数据预期的确认、运行结果评分与独立集声明是不同材料。若修改了预期或独立最终数据，要固定新版本并重新规划相应实验；不能将新标签回填进冻结历史报告。门禁所用 dataset/manifest 必须和该轮 selection 一致，不能用不同版本的人工确认文件绕过输入绑定。

## 完成的判定

真人处理队列不自动意味着通过。重新运行发布门禁，必须同时满足执行完整、人工覆盖、零确定业务/语义冲突、忠实度要求、同条件检索无回退、绑定源码的固定回归和独立 holdout。存在 FAIL、UNSURE、PENDING 或证据不齐时仍应保留 FAIL/INCOMPLETE。

当前没有替任何真人签署 reviewer、reviewedAt、HUMAN 或 REVIEWED；AI 辅助建议保存在单独文件，不参与正式质量分母。
