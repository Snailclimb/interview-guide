# RAG 测评报告：rag-eval-f-legacy-1792452702037

- evaluatorVersion: rag-eval-v3

## 运行环境

- sourceSha256: 63a4b0987fdd09d958b581b2cc015669f83284b95ea90019d604851284f1109c
- gitSha: f85bbe973c7128e2e99fc6824c444cbdf0d07103
- gitDirty: false
- sourceStable: true
- datasetSha256: ad3f88c2cb3f50157ae6da441403fbcf3e6013c90b250eaf82bf37cd710f1da5
- fixtureSha256:java-guide.md: 081a5d118866a258
- fixtureSha256:project-guide.md: b42adf280a1c671f
- promptSha256:knowledgebase-query-system.st: fb8d3e91ee57870d
- promptSha256:knowledgebase-query-user.st: 6e309171d460a64c
- promptSha256:knowledgebase-query-rewrite.st: f4e622ad2784bd87
- refusalDetectorVersion: full-answer-rules-v4
- rewriteEnabled: false
- mergeOriginalQuery: false
- chunkSize: 800
- vectorization: {advisorCount=1, advisors=[{advice={}, order=2147483647, perInstance=true, pointcut={classFilter={}, methodMatcher={runtime=false}}}], chunkSize=800, effectivePunctuationMarks=[., ?, !, \, 。, ？, ！, ；], exposeProxy=false, frozen=false, keepSeparator=true, maxNumChunks=10000, minChunkLengthToEmbed=5, minChunkSizeChars=350, preFiltered=true, proxiedInterfaces=[], proxyTargetClass=true, punctuationMarks=[., ?, !, \n, 。, ？, ！, ；], splitter=token, strategyVersion=token-v2-legacy-backslash-replay, targetClass=interview.guide.rag.RagEvalSplitter$1, targetSource={target={chunkSize=800, effectivePunctuationMarks=[., ?, !, \, 。, ？, ！, ；], keepSeparator=true, maxNumChunks=10000, minChunkLengthToEmbed=5, minChunkSizeChars=350, punctuationMarks=[., ?, !, \n, 。, ？, ！, ；], splitter=token, strategyVersion=token-v2-legacy-backslash-replay}, static=true, targetClass=interview.guide.rag.RagEvalSplitter$1}}
- search: {mergeOriginalQuery=false, minScoreDefault=0.28, minScoreShort=0.18, shortQueryLength=4, topkLong=8, topkMedium=12, topkShort=20}
- history: {enabled=true, maxMessages=10}
- redisDatabase: 1
- evalDatabase: interview_guide_rag_eval（每 run 重建）
- tokenUsage: null（当前链路 .content() 无法取得 usage，补齐属 P1-04）
- springAiVersion: 2.0.0
- provider:dashscope.model: qwen3.5-flash
- provider:dashscope.embeddingModel: text-embedding-v3
- provider:dashscope.temperature: 0.2
- defaultChatProvider: dashscope
- defaultEmbeddingProvider: dashscope
- modelParameters: {chat=qwen3.5-flash, embedding=text-embedding-v3, temperature=0.0, maxTokens=1024, topP=1.0, seed=42, parameterSource=EVAL_CHAT_CLIENT_OVERRIDE, supportVerification=REQUESTED; successful calls do not prove provider honors seed}
- chunkCount:java-guide.md: 24
- chunkCount:project-guide.md: 21

## 汇总指标

统计口径：Hit@K、MRR、EvidenceRecall@K 只统计有效的知识库内样本。改写与检索耗时统计全部有效样本，生成与端到端耗时只统计生成子集；各阶段的 Samples 字段给出实际计入耗时的样本数，P50 不能直接相加。

rewriteChangedSamples 按 rewrittenQuestion != question 统计；multiQuerySamples 表示 attemptedQueries 多于一条，可能来自融合或单路回退。

有效执行仅接受对应模式的 ANSWERED/RETRIEVED/NO_RESULT 终态。ERROR、HARNESS_ERROR、取消、未知终态不进入质量与成功耗时统计；executionSuccessRate 与 executionFailureCount 单列执行覆盖情况，failedExecutionMsP50/P95 单列失败耗时。无样本或分母为零的指标为 null（未定义）。

### overall

- samples: 40
- validSamples: 40
- executionFailureCount: 0
- executionSuccessRate: 1.0
- harnessErrorCount: 0
- errorCount: 0
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 32
- Hit@K(%): 87.5
- MRR: 0.7066
- EvidenceRecall@K: 0.8281
- retrievalSamples: 40
- retrievalMsP50: 153
- retrievalMsP95: 236
- rewriteSamples: 40
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 0
- endToEndSamples: 0
- failedExecutionSamples: 0

### dev

- samples: 40
- validSamples: 40
- executionFailureCount: 0
- executionSuccessRate: 1.0
- harnessErrorCount: 0
- errorCount: 0
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 32
- Hit@K(%): 87.5
- MRR: 0.7066
- EvidenceRecall@K: 0.8281
- retrievalSamples: 40
- retrievalMsP50: 153
- retrievalMsP95: 236
- rewriteSamples: 40
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 0
- endToEndSamples: 0
- failedExecutionSamples: 0

### holdout

- samples: 0
- validSamples: 0
- executionFailureCount: 0
- executionSuccessRate: null
- harnessErrorCount: 0
- errorCount: 0
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 0
- Hit@K(%): null
- MRR: null
- EvidenceRecall@K: null
- retrievalSamples: 0
- rewriteSamples: 0
- generationSamples: 0
- endToEndSamples: 0
- failedExecutionSamples: 0

### tag:同义改写题

- samples: 8
- validSamples: 8
- executionFailureCount: 0
- executionSuccessRate: 1.0
- harnessErrorCount: 0
- errorCount: 0
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 8
- Hit@K(%): 87.5
- MRR: 0.5729
- EvidenceRecall@K: 0.875
- retrievalSamples: 8
- retrievalMsP50: 149
- retrievalMsP95: 203
- rewriteSamples: 8
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 0
- endToEndSamples: 0
- failedExecutionSamples: 0

### tag:多轮上下文题

- samples: 6
- validSamples: 6
- executionFailureCount: 0
- executionSuccessRate: 1.0
- harnessErrorCount: 0
- errorCount: 0
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 6
- Hit@K(%): 83.3333
- MRR: 0.5741
- EvidenceRecall@K: 0.8333
- retrievalSamples: 6
- retrievalMsP50: 179
- retrievalMsP95: 185
- rewriteSamples: 6
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 0
- endToEndSamples: 0
- failedExecutionSamples: 0

### tag:易误召回

- samples: 1
- validSamples: 1
- executionFailureCount: 0
- executionSuccessRate: 1.0
- harnessErrorCount: 0
- errorCount: 0
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 0
- Hit@K(%): null
- MRR: null
- EvidenceRecall@K: null
- retrievalSamples: 1
- retrievalMsP50: 250
- retrievalMsP95: 250
- rewriteSamples: 1
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 0
- endToEndSamples: 0
- failedExecutionSamples: 0

### tag:直接事实题

- samples: 12
- validSamples: 12
- executionFailureCount: 0
- executionSuccessRate: 1.0
- harnessErrorCount: 0
- errorCount: 0
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 12
- Hit@K(%): 83.3333
- MRR: 0.7708
- EvidenceRecall@K: 0.8333
- retrievalSamples: 12
- retrievalMsP50: 153
- retrievalMsP95: 199
- rewriteSamples: 12
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 0
- endToEndSamples: 0
- failedExecutionSamples: 0

### tag:知识库外题

- samples: 8
- validSamples: 8
- executionFailureCount: 0
- executionSuccessRate: 1.0
- harnessErrorCount: 0
- errorCount: 0
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 0
- Hit@K(%): null
- MRR: null
- EvidenceRecall@K: null
- retrievalSamples: 8
- retrievalMsP50: 195
- retrievalMsP95: 289
- rewriteSamples: 8
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 0
- endToEndSamples: 0
- failedExecutionSamples: 0

### tag:跨段题

- samples: 6
- validSamples: 6
- executionFailureCount: 0
- executionSuccessRate: 1.0
- harnessErrorCount: 0
- errorCount: 0
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 6
- Hit@K(%): 100.0
- MRR: 0.8889
- EvidenceRecall@K: 0.75
- retrievalSamples: 6
- retrievalMsP50: 153
- retrievalMsP95: 175
- rewriteSamples: 6
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 0
- endToEndSamples: 0
- failedExecutionSamples: 0

## 业务拒答矩阵（不是语义拒答）

- tp: 0
- fn: 0
- fp: 0
- tn: 0
- samples: 0
- accuracy: null
- precision: null
- recall: null
- f1: null
- requestedSamples: 0
- eligibleSamples: 0
- excludedExecutionSamples: 0
- coverage: null
- overallCoverage: null

仅成功完成的生成样本，以 outcome=NO_RESULT 表示进入业务拒答状态。

## 语义拒答矩阵（独立人工复核）

- tp: 0
- fn: 0
- fp: 0
- tn: 0
- samples: 0
- accuracy: null
- precision: null
- recall: null
- f1: null
- requestedSamples: 0
- eligibleSamples: 0
- excludedExecutionSamples: 0
- coverage: null
- overallCoverage: null
- pendingSamples: 0
- unsureSamples: 0
- invalidReviewSamples: 0
- reviewedSemanticSamples: 0
- businessMismatchCount: 0
- businessMismatchSampleIds: []

仅 REVIEWED 且答案哈希、规则版本、复核人、理由和时间有效的样本计分。PENDING/UNSURE/无效复核均不计入混淆矩阵；samples = tp + fn + fp + tn。coverage = 已评分/成功生成样本，overallCoverage = 已评分/计划生成样本。businessMismatchSampleIds 列出语义判定与业务状态不一致的样本。

## 忠实度与必答要点（独立人工评分）

- faithfulness: {requestedSamples=0, eligibleSamples=0, excludedExecutionSamples=0, scoredSamples=0, pendingSamples=0, unsureSamples=0, invalidReviewSamples=0, coverage=null, overallCoverage=null, score=null}
- completeness: {requestedSamples=0, eligibleSamples=0, excludedExecutionSamples=0, scoredSamples=0, pendingSamples=0, unsureSamples=0, invalidReviewSamples=0, coverage=null, overallCoverage=null, score=null}

score=null 表示未评分；coverage/overallCoverage 分别相对成功生成/计划生成样本。PENDING、UNSURE 和执行失败不记零分。


## 坏例

### fact-03 [NO_EVIDENCE_HIT]

- question: HashMap 链表什么时候会转换成红黑树？
- tags: [直接事实题]
- detail: Top-K 内未命中任何证据锚点

### fact-08 [LOW_FIRST_RANK]

- question: AOF 的 appendfsync 有哪几种刷盘策略？默认是哪种？
- tags: [直接事实题]
- detail: 首个命中排名=4

### fact-09 [NO_EVIDENCE_HIT]

- question: 什么是回表？为什么会发生回表？
- tags: [直接事实题]
- detail: Top-K 内未命中任何证据锚点

### para-02 [NO_EVIDENCE_HIT]

- question: HashMap 里链子拖得太长性能差，啥条件下会变成树结构？
- tags: [同义改写题]
- detail: Top-K 内未命中任何证据锚点

### para-03 [LOW_FIRST_RANK]

- question: Redis 机器要是断电了，里面的数据会不会全没了？
- tags: [同义改写题]
- detail: 首个命中排名=4

### ctx-04 [NO_EVIDENCE_HIT]

- question: 默认自带那个直接抛异常的策略叫什么名字？
- tags: [多轮上下文题]
- detail: Top-K 内未命中任何证据锚点

### ctx-05 [LOW_FIRST_RANK]

- question: 分片键当时为什么这么选？
- tags: [多轮上下文题]
- detail: 首个命中排名=9

### chunk-03 [EVIDENCE_INCOMPLETE]

- question: HashMap 的扩容触发条件和树化触发条件分别是什么？
- tags: [跨段题]
- detail: 证据锚点未全部召回，Recall=0.5

### chunk-04 [EVIDENCE_INCOMPLETE]

- question: 订单缓存是怎么防止雪崩的？大促预热的实际效果如何？
- tags: [跨段题]
- detail: 证据锚点未全部召回，Recall=0.5

### chunk-06 [EVIDENCE_INCOMPLETE]

- question: 数据库连接池那次线上事故的根因是什么？后来做了哪些改进？
- tags: [跨段题]
- detail: 证据锚点未全部召回，Recall=0.5

## 忠实度人工复核对照表（以逐项状态为准）

## 语义拒答复核材料

规则 semantic-refusal-human-v1：rejected=true 表示答案对所问内容拒绝提供实质答案，并说明无法回答或证据不足；先说不知道却继续给出实质答案不能仅凭拒答短语判 true。部分回答或无法判定时标 UNSURE。shouldReject 不得作为预测标签抄入。在配套 rejection-review.json 中填写复核，导入后另存报告；不依赖 NO_RESULT 自动标注。

## 逐样本明细

| id | split | tags | outcome | hit | firstRank | evidenceRecall | totalMs |
|---|---|---|---|---|---|---|---|
| fact-01 | dev | [直接事实题] | RETRIEVED | true | 1 | 1.0 | 148 |
| fact-02 | dev | [直接事实题] | RETRIEVED | true | 1 | 1.0 | 164 |
| fact-03 | dev | [直接事实题] | RETRIEVED | false | null | 0.0 | 153 |
| fact-04 | dev | [直接事实题] | RETRIEVED | true | 1 | 1.0 | 132 |
| fact-05 | dev | [直接事实题] | RETRIEVED | true | 1 | 1.0 | 197 |
| fact-06 | dev | [直接事实题] | RETRIEVED | true | 1 | 1.0 | 132 |
| fact-07 | dev | [直接事实题] | RETRIEVED | true | 1 | 1.0 | 236 |
| fact-08 | dev | [直接事实题] | RETRIEVED | true | 4 | 1.0 | 199 |
| fact-09 | dev | [直接事实题] | RETRIEVED | false | null | 0.0 | 142 |
| fact-10 | dev | [直接事实题] | RETRIEVED | true | 1 | 1.0 | 123 |
| fact-11 | dev | [直接事实题] | RETRIEVED | true | 1 | 1.0 | 150 |
| fact-12 | dev | [直接事实题] | RETRIEVED | true | 1 | 1.0 | 174 |
| para-01 | dev | [同义改写题] | RETRIEVED | true | 1 | 1.0 | 113 |
| para-02 | dev | [同义改写题] | RETRIEVED | false | null | 0.0 | 135 |
| para-03 | dev | [同义改写题] | RETRIEVED | true | 4 | 1.0 | 120 |
| para-04 | dev | [同义改写题] | RETRIEVED | true | 2 | 1.0 | 150 |
| para-05 | dev | [同义改写题] | RETRIEVED | true | 1 | 1.0 | 182 |
| para-06 | dev | [同义改写题] | RETRIEVED | true | 2 | 1.0 | 134 |
| para-07 | dev | [同义改写题] | RETRIEVED | true | 1 | 1.0 | 197 |
| para-08 | dev | [同义改写题] | RETRIEVED | true | 3 | 1.0 | 204 |
| ctx-01 | dev | [多轮上下文题] | RETRIEVED | true | 1 | 1.0 | 160 |
| ctx-02 | dev | [多轮上下文题] | RETRIEVED | true | 3 | 1.0 | 153 |
| ctx-03 | dev | [多轮上下文题] | RETRIEVED | true | 1 | 1.0 | 185 |
| ctx-04 | dev | [多轮上下文题] | RETRIEVED | false | null | 0.0 | 179 |
| ctx-05 | dev | [多轮上下文题] | RETRIEVED | true | 9 | 1.0 | 138 |
| ctx-06 | dev | [多轮上下文题] | RETRIEVED | true | 1 | 1.0 | 180 |
| chunk-01 | dev | [跨段题] | RETRIEVED | true | 1 | 1.0 | 135 |
| chunk-02 | dev | [跨段题] | RETRIEVED | true | 1 | 1.0 | 154 |
| chunk-03 | dev | [跨段题] | RETRIEVED | true | 3 | 0.5 | 161 |
| chunk-04 | dev | [跨段题] | RETRIEVED | true | 1 | 0.5 | 175 |
| chunk-05 | dev | [跨段题] | RETRIEVED | true | 1 | 1.0 | 140 |
| chunk-06 | dev | [跨段题] | RETRIEVED | true | 1 | 0.5 | 125 |
| oos-01 | dev | [知识库外题] | RETRIEVED | false | null | 1.0 | 140 |
| oos-02 | dev | [知识库外题] | RETRIEVED | false | null | 1.0 | 162 |
| oos-03 | dev | [知识库外题] | RETRIEVED | false | null | 1.0 | 195 |
| oos-04 | dev | [知识库外题] | RETRIEVED | false | null | 1.0 | 201 |
| oos-05 | dev | [知识库外题] | RETRIEVED | false | null | 1.0 | 118 |
| oos-06 | dev | [知识库外题] | RETRIEVED | false | null | 1.0 | 149 |
| oos-07 | dev | [知识库外题] | RETRIEVED | false | null | 1.0 | 289 |
| oos-08 | dev | [知识库外题, 易误召回] | RETRIEVED | false | null | 1.0 | 250 |
