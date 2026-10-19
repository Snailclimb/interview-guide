# 阶段 E：选择、比较与分级门禁

2026-10-20。阶段 D 已提交 `8e753ca`。本目录是 E 的工程实现和开发候选材料；**独立盲测、人工验收、真实模型验证均未完成**。工具全部在测试源码中，不改变生产拒答规则。

## 数据与 split

| 文件 | 用途 | 当前状态 |
| --- | --- | --- |
| `splits-v1.json` | 60 个 ID 的问题/历史/fixture 哈希、题目家族和暴露记录 | 40 条历史题全归 dev；20 条候选归 holdout，但未独立 |
| `holdout-candidates-v2.jsonl` | 10 FULL、5 PARTIAL、5 NONE；含多轮与同领域干扰 | AI_DRAFT/PENDING，全部参考要点待确认 |
| `gate-policy-v1.json` | 初始项目门禁、版本与理由 | 不允许用同版本文件静默降低阈值 |
| `historical-comparison.json` | 本地工具对两轮冻结历史的描述性比较 | 不是受控 A/B，也不是新 run |

旧数据文件及其原有 split 没有修改。新运行使用 sidecar 清单中的有效 split，旧 10 条 holdout 已暴露且存在跨侧同义家族，故统一作为开发回归。默认运行 dev，现有 v1/v2 均选中 40 条；不能再把其中旧 holdout 的分组分数称为盲测。

候选题由实施代理起草，生成时已看过开发材料；`AI_DEVELOPMENT_DRAFT` 不可通过独立性门禁。不能把候选的 PENDING 改成 REVIEWED 就宣称独立。最终题目应由未参与调参的维护者另行创建和保管，避免与登记家族重叠。工具只检测声明的家族跨 split，不自动证明两道自然语言题在语义上独立。

| 环境变量 | 合法值与默认值 |
| --- | --- |
| `RAG_EVAL_DATASET` | `v1`（默认）或 `v2` |
| `RAG_EVAL_DATASET_FILE` | 可选外部 JSONL；覆盖内置数据选择 |
| `RAG_EVAL_MANIFEST` | 外部清单路径；默认本目录 `splits-v1.json` |
| `RAG_EVAL_SPLIT` | `dev`（默认）、`holdout`、`all` |
| `RAG_EVAL_GENERATION` | `dataset`（默认，沿用逐题开关）、`all`（全部生成）、`none`（只检索） |
| `RAG_EVAL_EXPERIMENT_FILE` | 可选，运行前创建的实验声明 |

所有参数、全量家族与输入哈希在数据库操作前验证。未登记/重复 ID、变化的问题/历史、跨 split 家族、非法参数、空选择均失败。报告保存预期 ID、选择后的完整输入哈希、清单哈希和独立性状态。

候选数据可直接使用 D 的复核工具；不会自动生成任何人工结论：

```bash
./gradlew :app:ragDatasetReview --args='export rag-eval/evaluation-e/holdout-candidates-v2.jsonl app/build/reports/rag-review-e' --no-daemon
```

独立清单需登记每题 `identitySha256`（question/history/fixture 的规范 JSON SHA-256）、family、split 与 exposure。最终 exposure 为 `INDEPENDENT_HELDOUT`；顶层 independence 需有 HUMAN 的 reviewerType、reviewer、reviewedAt、authorType、REVIEWED 状态及 `heldOutFromTuning=true`。`datasetSha256` 绑定 `RagHumanReview.hash(selection.rows())`，确认时间早于运行。工程校验能检查这些声明与材料一致性，不能认证现实人员身份或证实其确实未参与调参；这一步仍由人负责。

发布门禁要求 holdout 全部生成，至少 10 FULL/5 PARTIAL/5 NONE，数据预期经过正式确认。只跑 NONE 或关闭生成不能绕过质量要求。建议人工维护私有最终集，不把其答案纳入开发规则优化。

## 本地比较与实验声明

```bash
./gradlew :app:ragEvalCompare --args='baseline.json candidate.json app/build/reports/rag-comparison' --no-daemon
```

输出使用安全 UUID 新文件，不覆盖输入。工具按 ID 对齐，重新从逐题记录计算指标，不信任报告缓存汇总。第一版缺少完整召回正文，工具仅对哈希完全一致的冻结原报告使用 C 重建正文；其他无法重建的节选报告不计检索质量。输出包含增删样本、缺失条件、声明内/声明外差异、逐题 Hit/Recall 得失、执行覆盖率、PENDING/UNSURE/无效标签及空分母。没有已明确语义标签时一致性为 `UNEVALUATED`，而不是因 mismatch=0 宣称通过。

检查范围包括 dataset/fixture/Prompt 哈希、模型及显式参数、有效 splitter、search/history、重写开关、评分/拒答版本、git SHA/dirty、源码哈希和运行期间源码是否变化。源码哈希覆盖 `app/src/main`、`app/src/test`、`gradle` 及构建脚本（不存在的可选根脚本记 MISSING），不读取 `.env`。同 ID 的问题、历史、预期变化也会降级。

仅无缺失条件且差异全部符合运行前声明时标 `CONTROLLED`；这个标记只说明工具所检查的条件满足约束，**不证明供应商服务没有变化或单轮提升统计显著**。否则为 `DESCRIPTIVE_ONLY`。默认生产调用的 topP/maxTokens/seed 未显式固定，快照记 `UNPINNED_PROVIDER_DEFAULT`，因此不能据此给出受控提升结论；F 已提供仅评测生效的显式参数文件入口，见 [执行说明](../execution-f/README.md)；供应商支持仍需核对，不能补写猜测值。

预先准备 changes.json，字段路径对应比较结果中的 path，例如：

```json
{
  "environment.search.topK": {"from": 8, "to": 10}
}
```

```bash
# 必须在候选运行之前生成；baseline 必须是将要比较的同一份报告。
./gradlew :app:ragEvalCompare --args='prepare baseline.json changes.json app/build/reports/rag-experiment' --no-daemon
# 后续真实运行通过 RAG_EVAL_EXPERIMENT_FILE 指向返回文件；本轮没有运行真实评测。
./gradlew :app:ragEvalCompare --args='baseline.json candidate.json app/build/reports/rag-comparison experiment.json' --no-daemon
```

新生成报告记录 `runKind=END_TO_END`。冻结答案重放报告必须标 `FROZEN_ANSWER_REPLAY`；比较会额外核对原问题、历史、完整答案及上下文不变，不能混同真实生成。此模式仍不可通过发布前真实运行门禁。历史报告未追补 runKind，条件不全时保留描述性状态。

## 固定回归证据

```bash
./gradlew :app:ragRegressionEvidence --no-daemon
```

任务先保存源码快照，强制重新运行 `RagRefusalDetectorTest` 与 `KnowledgeBaseQueryServiceTest*`，再读取专用目录的实际 JUnit XML。禁止用 `--tests` 缩小范围；关闭测试缓存复用。缺少套件、旧 XML、失败、错误、跳过、前后源码不一致均不形成 PASS 证据。XML 禁止外部实体。新证据输出在 `app/build/reports/rag-regression/`，含源码哈希、每套件测试数量和 XML 哈希。

这是一套可信本地工作流的可追溯记录，不是防篡改签名或远程证明。门禁要求证据的源码哈希与候选 run 一致；不能拿别的版本测试通过充数。修改评测资源或测试源码后也需重取证。报告存档在 `app/src/test/resources` 会改变源码指纹，应在运行/取证前冻结存档，或将运行产物保存在 build 目录。

## 诊断与发布门禁

```bash
./gradlew :app:ragQualityGate --args='diagnostic candidate.json baseline.json confirmed-dataset.jsonl splits.json regression-evidence.json rag-eval/evaluation-e/gate-policy-v1.json app/build/reports/rag-gate experiment.json' --no-daemon

# release 仅改变退出行为：FAIL/INCOMPLETE 均在保存报告后返回非零。
./gradlew :app:ragQualityGate --args='release candidate.json baseline.json confirmed-dataset.jsonl splits.json regression-evidence.json rag-eval/evaluation-e/gate-policy-v1.json app/build/reports/rag-gate experiment.json' --no-daemon
```

最后的 experiment.json 可省略。缺少回归证据时该参数填 `-`，结果为 INCOMPLETE，不能当通过。输入 JSON/数据/策略本身无效会在校验时拒绝；对于可计算的质量失败或未完成，始终先写门禁报告再按发布模式失败。

输出拆为 `executionPassed` 与 `qualityStatus=PASS/FAIL/INCOMPLETE`：

- 执行：从独立提供的数据和清单计算期望集，检查缺少/多余/重复/输入改变及无效终态；ERROR/CANCEL 不计质量。
- 覆盖：数据 v2 预期已确认，全部生成样本的语义标签具有人类来源；适用的忠实度和要点覆盖均有有效正式标注。
- 一致性：明确的业务/语义冲突为 0；零已评分为未评估。同一答案先前已有冲突，后续改成 UNSURE/PENDING 仍列未解决冲突。
- 忠实度：任一有效 FAIL 导致失败；UNSURE/PENDING/无效材料不默认通过。要点覆盖率单独报告，未擅自新增完整性分数阈值。
- 检索：同条件、相同冻结数据及 fixture 的 Hit/Recall 不低于基准；逐题退步即使被平均数掩盖也保留在比较明细。无分母或条件不全为 INCOMPLETE。
- 固定回归与独立性：必须提供本版本测试证据，以及满足独立维护声明的最终 holdout。
- 性能与费用：报告 P50/P95、样本数、模型和 usage 可得性。usage 未记录时不估算费用；未确定 SLO，暂不设置毫秒门槛。

当前 UNSURE 策略保守地保持 INCOMPLETE，没有自动豁免入口。如未来需要人工例外，必须另定版本、范围与审计要求，不能把确定冲突改成不确定以绕过门禁。

## 验证与剩余项

工程测试覆盖：全 PENDING 零覆盖、执行成功但质量失败、缺失/失败/取消/无终态、UNSURE 与已知冲突、忠实度 FAIL、检索退步、事后实验声明、未知模型参数、冻结答案变化、家族泄漏、过期测试证据及落盘后失败。所有合成 REVIEWED 身份仅出现在测试的内存/临时目录，不是人工验收数据。

最终测试结果见上级 README 的阶段 E 记录。真实模型/Embedding 未调用。剩余项为 D 的人工复核、独立维护的最终 holdout、F 的独立环境实测、供应商参数支持验证、固定条件真实生成及检索对照（参数及取证工具已提供，见 execution-f）；不能宣称发布质量通过。
