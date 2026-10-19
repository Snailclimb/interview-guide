# 阶段 D：人工复核工具与数据 v2

日期：2026-10-19。阶段 C 已提交为 `31c8c79`。本阶段完成**工程工具、数据草案与待复核材料**，没有进行正式人工质量验收，没有调用 LLM/Embedding，也没有改写 v1 数据或历史报告。

## 当前待处理量

| 材料 | 数量 | 当前状态 | 正式评分 |
| --- | ---: | --- | --- |
| [语义拒答队列](semantic-review-pending.json) | 18 | 全部 PENDING | 0 条 |
| [忠实度及要点覆盖队列](quality-review-pending.json) | 10，每题两个独立维度 | 全部 PENDING | 两个维度各 0 条 |
| [数据 v2 人工确认队列](dataset-review-pending.json) | 40 | 全部 PENDING、AI_DRAFT | 0 条确认 |

来源是冻结报告 `runs/2026-10-19-v3/rag-eval-v3-1792400771211.json`，其生产拒答规则仍是 v1。本轮准备工具和材料不能替代阶段 F 用当前规则生成新答案。

三个 JSON 均由 CLI 实际导出并原样归档，测试会重新生成后逐字段核对。归档不可直接填写或覆盖：复制到工作目录后填写，使用导入命令另存新报告/数据。测试中的 `synthetic-test-reviewer` 仅用于临时目录里的虚构标签，未写进这些归档。

## 先判断语义，再评生成质量

首次只分发 `semantic-review-pending.json`。该文件以中性 `case-001` 等编号展示问题、历史、完整答案与全部实际检索文本（含 rank），不展示样本 ID、shouldReject、业务 outcome、命中结果、可答性草案或已有标签。case 编号只在当前导出文件内使用，不能跨运行对齐。问题和回答本身仍可能暴露主题，不能据此宣称实现了完全盲测。

第二轮再分发 `quality-review-pending.json`。该文件包含同样的完整材料，加上有出处的参考要点草案。生成质量只看本轮实际提供的上下文；fixture 中存在但本轮没有检索到的内容，不能作为答案忠实的依据。来源编号 rank 对应 `[S1]` 等片段编号。完整检索文本直接来自报告的 `retrievedDocs.text`，缺少全文时拒绝导出，不用 excerpt 补全。

材料绑定包括：工具版本、源 runId、源报告和数据集的 SHA-256、原答案 SHA-256、问题/历史/完整上下文/参考要点的材料 SHA-256，以及 fixture 版本。报告、数据集和材料对象采用排序 JSON 键后的结构哈希，答案使用 UTF-8 原文哈希。JSON 格式化不影响结构哈希，但内容变化会失效。

### 语义拒答规则：semantic-refusal-human-v1

- `REVIEWED + rejected=true`：答案明确拒绝提供所问内容的实质回答。
- `REVIEWED + rejected=false`：答案确实提供实质回答。
- 部分回答或不能稳妥二分时保留 `UNSURE`，`rejected=null`；本轮不把 v1 的部分回答口径偷偷改成布尔标签。
- `PENDING` 表示尚未处理，`rejected=null`。不根据 shouldReject、业务状态或规则检测结果自动填分。

非 PENDING 条目必须由实际复核人填写 `reviewerType=HUMAN`、`reviewer`、含时区的 `reviewedAt` 和具体 `reason`。工具能校验声明与格式，不能认证现实中的人员身份；不得由模型冒填人名。模型建议只能作为草稿保留。

### 忠实度规则：context-faithfulness-human-v1

逐条核对答案中的实质断言是否被本轮完整上下文支持，不只检查 expectedEvidence 是否命中。

- `REVIEWED + faithful=true`：所评断言获得支持，`unsupportedClaims=[]`。
- `REVIEWED + faithful=false`：必须列出至少一条 `unsupportedClaims`，每项包含原答案中逐字出现的 `claim`、不受支持的具体 `reason`、实际核查过的 `checkedContextRanks`。这些 rank 只能来自本题上下文；材料为空时数组可为空。
- 无法可靠判断时 `UNSURE`，`faithful=null`；没有处理时 `PENDING`。两者不计零分，不能夹带已评分结论或 unsupportedClaims。

这里的 faithful 是人工对语义支持关系的判断；工具只校验引用位置、身份与字段一致性，不自动证明内容受到支持。纯拒答或没有可评事实时可标 UNSURE 并说明原因。

### 必答要点规则：keypoint-completeness-human-v1

`keyPoints` 是 AI 起草的参考要点，每项有 `sourceQuote` 便于回查 fixture。它不是正式答案标签。旧检索锚点可能只覆盖问题的一部分，因此额外补了 HashMap 扩容条件/倍数和订单消费失败后的死信处理。

复核人先检查要点是否完整、相关且有资料依据。只有同意该要点集合时才能填 `REVIEWED`、`keyPointsConfirmed=true` 和实际覆盖的 `coveredKeyPointIds`。ID 必须来自当前材料且不能重复；全部遗漏时允许空数组，分数为 0。覆盖率是本题覆盖要点数/确认要点数，再对已评分题取平均。

如果要点本身需要修订，应先通过数据复核入口修订数据并重新导出队列，再重新判断；不能修改答案复核队列中的材料以复用旧哈希。无法确认要点集合时填 `UNSURE`，`keyPointsConfirmed=null`、`coveredKeyPointIds=[]`。忠实度与完整性分别评分，忠实但漏答、完整但含无依据断言都可能出现。

## 导出和导入答案复核

从仓库根目录运行，两个 JavaExec 任务的工作目录均为仓库根目录。以下命令仅处理本地文件。

```bash
./gradlew :app:ragHumanReview --no-daemon --args='export app/src/test/resources/rag-eval/runs/2026-10-19-v3/rag-eval-v3-1792400771211.json rag-eval/dataset-v2.jsonl app/build/reports/review-work'
```

输出两个带 UUID 的文件：`semantic-queue-*.json` 和 `quality-queue-*.json`。填写 annotations 部分，保留全部条目，未处理的继续 PENDING；不要编辑 caseId、哈希或 materials。

```bash
# 单独导入一个维度队列
./gradlew :app:ragHumanReview --no-daemon --args='import app/src/test/resources/rag-eval/runs/2026-10-19-v3/rag-eval-v3-1792400771211.json rag-eval/dataset-v2.jsonl /绝对路径/semantic-queue-已填写.json app/build/reports/reviewed'

# 两份队列绑定同一原报告时，可一起导入并合并结果
./gradlew :app:ragHumanReview --no-daemon --args='import-both app/src/test/resources/rag-eval/runs/2026-10-19-v3/rag-eval-v3-1792400771211.json rag-eval/dataset-v2.jsonl /绝对路径/semantic-queue-已填写.json /绝对路径/quality-queue-已填写.json app/build/reports/reviewed'
```

导入先完整校验，再写 `rag-eval-reviewed-<UUID>.json/.md` 和兼容的拒答复核模板。未知/重复 case、数量不符、过期答案或材料、错误规则版本、非 HUMAN 来源的正式标签、缺少理由/时间、非法布尔结论、虚构 claim 或 rank、重复/未知要点 ID 均整批失败，不写部分结果。源 runId 只保留为元数据，不进入新文件名。原报告字节保持不变。

两份队列都应对着导出时的原报告使用 `import-both`；不能将第二份旧队列直接套到第一份导入后的新 run。若继续复核新报告，重新导出。PENDING 条目不会清除来源报告里已有的正式复核。

## 数据 v2：草案与人工确认

[dataset-v2.jsonl](../dataset-v2.jsonl) 保留 v1 的 40 个问题、历史、ID、dev/holdout 和生成开关，新增 `datasetSchema`、fixture 全量 SHA-256 及 `assessment`。**旧 holdout 已经参与过开发，仍只是回归样本，不是新盲测集。**

当前拟分组为 **32 FULL、1 PARTIAL、7 NONE**，40 条 assessment 均为 PENDING/AI_DRAFT，复核人和时间为空。`oos-04` 拟归 PARTIAL：原文有 Netty 主从 Reactor 与 Worker 背景，缺少 EventLoop 内部细节；v2 新增对应证据锚点。该分类仍需人工确认，不能由历史模型回答反推为正式真值。

- FULL：资料能够覆盖问题所需内容。
- PARTIAL：资料能支持部分实质回答，应说明缺失部分；不将其混入 FULL/NONE 的二元拒答矩阵。
- NONE：资料不能支持所问内容的实质回答。

`assessment.status=REVIEWED` 才表示预期得到人工确认；UNSURE 保留候选分类和理由但不计正式分数。原 `shouldReject` 仅作为 v1 兼容信息保留，**不作为 v2 的正式预期**。v2 的正式拒答预期取人工确认的 FULL/NONE；PARTIAL 单列。每组同时显示 proposedSamples、confirmedSamples、执行覆盖和可评分统计。

数据复核独立于答案复核，需查看完整 [Java fixture](../fixtures/java-guide.md) / [project fixture](../fixtures/project-guide.md)，不能用某次 Top K 是否命中来判断整个知识库的可答性。

```bash
./gradlew :app:ragDatasetReview --no-daemon --args='export rag-eval/dataset-v2.jsonl app/build/reports/dataset-review-work'
./gradlew :app:ragDatasetReview --no-daemon --args='import rag-eval/dataset-v2.jsonl /绝对路径/dataset-v2-review-已填写.json app/build/reports/dataset-reviewed'
```

填写 assessment 中的分类、理由、人工身份、时间和状态；必要时修改 keyPoints/expectedEvidence，但引用必须存在于原 fixture，证据与要点 ID 不可重复，NONE 不得带可答要点或证据，FULL/PARTIAL 必须提供。问题、历史和 fixture 不能通过该入口修改。修改草案内容必须提交人工复核状态，未处理条目保留原样 PENDING。导入后输出带 UUID 的新 JSONL 和来源数据哈希，可由评测入口直接加载。

评测仍默认使用 v1。显式设置 `RAG_EVAL_DATASET=v2` 可选择仓库草案；`RAG_EVAL_DATASET_FILE=/绝对路径/dataset-v2-review-UUID.jsonl` 可选择另存数据。真实运行仍要求原有 `RUN_RAG_EVAL=true` 等独立环境条件，本轮没有运行。读取时检查 schema、重复 ID、状态和 fixture 哈希，防止语料漂移后继续使用旧标签。

PENDING 的预期不会进入正式 Hit/MRR/Recall 或拒答混淆矩阵，空分母为 null；样本执行情况仍统计，逐题派生匹配字段仅供诊断。PARTIAL 在人工确认后可参与检索覆盖统计，但始终退出二元拒答矩阵。v2 新报告记录独立 `datasetScoringPolicy` 与数据哈希，不自动升级历史报告。

## 评分覆盖率与验收边界

忠实度和完整性分别给出 requestedSamples、eligibleSamples、excludedExecutionSamples、scoredSamples、pendingSamples、unsureSamples、invalidReviewSamples、coverage、overallCoverage 和 score。coverage=已评分/成功生成的适用样本；overallCoverage=已评分/计划生成的适用样本。ERROR/HARNESS_ERROR/取消/纯检索不接受答案标签；过期质量标签单列 invalid。无已评分样本时 score=null，不能解释成 0 分或通过。

针对现有 v3 材料，语义 18 条、质量两个维度各 10 条均未评分，覆盖率为 0；数据预期 40 条均未确认。工程完成并不等于 D 的人工验收完成，也不代表发布质量达标。E 的独立 holdout、比较工具与门禁，F 的真实新答案和受控检索对照仍待执行。

复核任务既可分批处理，也可提交含 PENDING 的完整队列；暂时无法判断的样本允许 UNSURE，并保留原因。不要求为了完成队列而强行二分。

验证命令：

```bash
./gradlew :app:test --tests 'interview.guide.rag.*' --no-daemon
./gradlew :app:test --no-daemon
```

验证结果：RAG 定向测试 **90 项全部通过**；`./gradlew :app:test --no-daemon` 全量 **789 项，744 通过、45 项原有跳过、0 失败/错误**，用时 1 分 55 秒。测试覆盖材料重放、版本绑定、非法标注整批失败、PENDING/UNSURE 分母、数据 v2 直接加载校验与 v1 兼容。本轮没有调用真实模型或 Embedding。
