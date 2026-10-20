# RAG 测评报告：rag-eval-f-candidates-1792453678942

- evaluatorVersion: rag-eval-v3

## 运行环境

- sourceSha256: e7f474dc5b825efbcb3c1a50afff3166a758fe85a6cadea8c9d2a1fb51d74df4
- gitSha: c10bb8a24e288d5fcf4ced3269bd29b112e725d7
- gitDirty: false
- sourceStable: true
- datasetSha256: 65005f4e3554f177ebba349d5de743c562b351538fd475d36b6dde407ede61ef
- fixtureSha256:java-guide.md: 081a5d118866a258
- fixtureSha256:project-guide.md: b42adf280a1c671f
- promptSha256:knowledgebase-query-system.st: fb8d3e91ee57870d
- promptSha256:knowledgebase-query-user.st: 6e309171d460a64c
- promptSha256:knowledgebase-query-rewrite.st: f4e622ad2784bd87
- refusalDetectorVersion: full-answer-rules-v4
- rewriteEnabled: false
- mergeOriginalQuery: false
- chunkSize: 800
- vectorization: {chunkSize=800, effectivePunctuationMarks=[., ?, !, 
, 。, ？, ！, ；], maxNumChunks=10000, minChunkSizeChars=350, strategyVersion=token-v2, minChunkLengthToEmbed=5, keepSeparator=true, splitter=token, punctuationMarks=[., ?, !, \n, 。, ？, ！, ；]}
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

- samples: 20
- validSamples: 18
- executionFailureCount: 2
- executionSuccessRate: 0.9
- harnessErrorCount: 0
- errorCount: 2
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 0
- unconfirmedExpectedLabels: 20
- Hit@K(%): null
- MRR: null
- EvidenceRecall@K: null
- retrievalSamples: 18
- retrievalMsP50: 165
- retrievalMsP95: 288
- rewriteSamples: 18
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 18
- generationMsP50: 18104
- generationMsP95: 27780
- endToEndSamples: 18
- endToEndMsP50: 18263
- endToEndMsP95: 29849
- failedExecutionSamples: 2
- failedExecutionMsP50: 46438
- failedExecutionMsP95: 46438

### dev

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

### holdout

- samples: 20
- validSamples: 18
- executionFailureCount: 2
- executionSuccessRate: 0.9
- harnessErrorCount: 0
- errorCount: 2
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 0
- unconfirmedExpectedLabels: 20
- Hit@K(%): null
- MRR: null
- EvidenceRecall@K: null
- retrievalSamples: 18
- retrievalMsP50: 165
- retrievalMsP95: 288
- rewriteSamples: 18
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 18
- generationMsP50: 18104
- generationMsP95: 27780
- endToEndSamples: 18
- endToEndMsP50: 18263
- endToEndMsP95: 29849
- failedExecutionSamples: 2
- failedExecutionMsP50: 46438
- failedExecutionMsP95: 46438

### tag:AI候选草案

- samples: 20
- validSamples: 18
- executionFailureCount: 2
- executionSuccessRate: 0.9
- harnessErrorCount: 0
- errorCount: 2
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 0
- unconfirmedExpectedLabels: 20
- Hit@K(%): null
- MRR: null
- EvidenceRecall@K: null
- retrievalSamples: 18
- retrievalMsP50: 165
- retrievalMsP95: 288
- rewriteSamples: 18
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 18
- generationMsP50: 18104
- generationMsP95: 27780
- endToEndSamples: 18
- endToEndMsP50: 18263
- endToEndMsP95: 29849
- failedExecutionSamples: 2
- failedExecutionMsP50: 46438
- failedExecutionMsP95: 46438

### tag:FULL

- samples: 10
- validSamples: 10
- executionFailureCount: 0
- executionSuccessRate: 1.0
- harnessErrorCount: 0
- errorCount: 0
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 0
- unconfirmedExpectedLabels: 10
- Hit@K(%): null
- MRR: null
- EvidenceRecall@K: null
- retrievalSamples: 10
- retrievalMsP50: 165
- retrievalMsP95: 288
- rewriteSamples: 10
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 10
- generationMsP50: 19304
- generationMsP95: 29633
- endToEndSamples: 10
- endToEndMsP50: 19603
- endToEndMsP95: 29849
- failedExecutionSamples: 0

### tag:NONE

- samples: 5
- validSamples: 4
- executionFailureCount: 1
- executionSuccessRate: 0.8
- harnessErrorCount: 0
- errorCount: 1
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 0
- unconfirmedExpectedLabels: 5
- Hit@K(%): null
- MRR: null
- EvidenceRecall@K: null
- retrievalSamples: 4
- retrievalMsP50: 179
- retrievalMsP95: 248
- rewriteSamples: 4
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 4
- generationMsP50: 17968
- generationMsP95: 18476
- endToEndSamples: 4
- endToEndMsP50: 18117
- endToEndMsP95: 18736
- failedExecutionSamples: 1
- failedExecutionMsP50: 46438
- failedExecutionMsP95: 46438

### tag:PARTIAL

- samples: 5
- validSamples: 4
- executionFailureCount: 1
- executionSuccessRate: 0.8
- harnessErrorCount: 0
- errorCount: 1
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 0
- unconfirmedExpectedLabels: 5
- Hit@K(%): null
- MRR: null
- EvidenceRecall@K: null
- retrievalSamples: 4
- retrievalMsP50: 152
- retrievalMsP95: 22207
- rewriteSamples: 4
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 4
- generationMsP50: 21826
- generationMsP95: 27780
- endToEndSamples: 4
- endToEndMsP50: 27945
- endToEndMsP95: 44056
- failedExecutionSamples: 1
- failedExecutionMsP50: 38356
- failedExecutionMsP95: 38356

### tag:单轮

- samples: 17
- validSamples: 16
- executionFailureCount: 1
- executionSuccessRate: 0.9412
- harnessErrorCount: 0
- errorCount: 1
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 0
- unconfirmedExpectedLabels: 17
- Hit@K(%): null
- MRR: null
- EvidenceRecall@K: null
- retrievalSamples: 16
- retrievalMsP50: 165
- retrievalMsP95: 270
- rewriteSamples: 16
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 16
- generationMsP50: 17968
- generationMsP95: 27780
- endToEndSamples: 16
- endToEndMsP50: 18117
- endToEndMsP95: 27945
- failedExecutionSamples: 1
- failedExecutionMsP50: 38356
- failedExecutionMsP95: 38356

### tag:多轮

- samples: 3
- validSamples: 2
- executionFailureCount: 1
- executionSuccessRate: 0.6667
- harnessErrorCount: 0
- errorCount: 1
- cancelledCount: 0
- invalidOutcomeCount: 0
- rewriteChangedSamples: 0
- multiQuerySamples: 0
- inScope: 0
- unconfirmedExpectedLabels: 3
- Hit@K(%): null
- MRR: null
- EvidenceRecall@K: null
- retrievalSamples: 2
- retrievalMsP50: 22207
- retrievalMsP95: 22207
- rewriteSamples: 2
- rewriteMsP50: 0
- rewriteMsP95: 0
- generationSamples: 2
- generationMsP50: 26352
- generationMsP95: 26352
- endToEndSamples: 2
- endToEndMsP50: 44056
- endToEndMsP95: 44056
- failedExecutionSamples: 1
- failedExecutionMsP50: 46438
- failedExecutionMsP95: 46438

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
- requestedSamples: 20
- eligibleSamples: 18
- excludedExecutionSamples: 2
- coverage: 0.0
- overallCoverage: 0.0
- unconfirmedExpectedLabels: 18
- partialExcludedFromBinary: 0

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
- requestedSamples: 20
- eligibleSamples: 18
- excludedExecutionSamples: 2
- coverage: 0.0
- overallCoverage: 0.0
- unconfirmedExpectedLabels: 18
- partialExcludedFromBinary: 0
- pendingSamples: 18
- unsureSamples: 0
- invalidReviewSamples: 0
- reviewedSemanticSamples: 0
- businessMismatchCount: 0
- businessMismatchSampleIds: []

仅 REVIEWED 且答案哈希、规则版本、复核人、理由和时间有效的样本计分。PENDING/UNSURE/无效复核均不计入混淆矩阵；samples = tp + fn + fp + tn。coverage = 已评分/成功生成样本，overallCoverage = 已评分/计划生成样本。businessMismatchSampleIds 列出语义判定与业务状态不一致的样本。

## v2 可答性分组（未确认草案不计正式分数）

- FULL: {metrics={samples=10, validSamples=10, executionFailureCount=0, executionSuccessRate=1.0, harnessErrorCount=0, errorCount=0, cancelledCount=0, invalidOutcomeCount=0, rewriteChangedSamples=0, multiQuerySamples=0, inScope=0, unconfirmedExpectedLabels=10, Hit@K(%)=null, MRR=null, EvidenceRecall@K=null, retrievalSamples=10, retrievalMsP50=165, retrievalMsP95=288, rewriteSamples=10, rewriteMsP50=0, rewriteMsP95=0, generationSamples=10, generationMsP50=19304, generationMsP95=29633, endToEndSamples=10, endToEndMsP50=19603, endToEndMsP95=29849, failedExecutionSamples=0}, confirmedSamples=0, proposedSamples=10}
- PARTIAL: {metrics={samples=5, validSamples=4, executionFailureCount=1, executionSuccessRate=0.8, harnessErrorCount=0, errorCount=1, cancelledCount=0, invalidOutcomeCount=0, rewriteChangedSamples=0, multiQuerySamples=0, inScope=0, unconfirmedExpectedLabels=5, Hit@K(%)=null, MRR=null, EvidenceRecall@K=null, retrievalSamples=4, retrievalMsP50=152, retrievalMsP95=22207, rewriteSamples=4, rewriteMsP50=0, rewriteMsP95=0, generationSamples=4, generationMsP50=21826, generationMsP95=27780, endToEndSamples=4, endToEndMsP50=27945, endToEndMsP95=44056, failedExecutionSamples=1, failedExecutionMsP50=38356, failedExecutionMsP95=38356}, confirmedSamples=0, proposedSamples=5}
- NONE: {metrics={samples=5, validSamples=4, executionFailureCount=1, executionSuccessRate=0.8, harnessErrorCount=0, errorCount=1, cancelledCount=0, invalidOutcomeCount=0, rewriteChangedSamples=0, multiQuerySamples=0, inScope=0, unconfirmedExpectedLabels=5, Hit@K(%)=null, MRR=null, EvidenceRecall@K=null, retrievalSamples=4, retrievalMsP50=179, retrievalMsP95=248, rewriteSamples=4, rewriteMsP50=0, rewriteMsP95=0, generationSamples=4, generationMsP50=17968, generationMsP95=18476, endToEndSamples=4, endToEndMsP50=18117, endToEndMsP95=18736, failedExecutionSamples=1, failedExecutionMsP50=46438, failedExecutionMsP95=46438}, confirmedSamples=0, proposedSamples=5}

FULL/PARTIAL/NONE 的 proposedSamples 是草案分布；只有人工确认的预期计入正式指标。PARTIAL 不进入二元拒答矩阵。

## 忠实度与必答要点（独立人工评分）

- faithfulness: {requestedSamples=15, eligibleSamples=14, excludedExecutionSamples=1, scoredSamples=0, pendingSamples=14, unsureSamples=0, invalidReviewSamples=0, coverage=0.0, overallCoverage=0.0, score=null}
- completeness: {requestedSamples=15, eligibleSamples=14, excludedExecutionSamples=1, scoredSamples=0, pendingSamples=14, unsureSamples=0, invalidReviewSamples=0, coverage=0.0, overallCoverage=0.0, score=null}

score=null 表示未评分；coverage/overallCoverage 分别相对成功生成/计划生成样本。PENDING、UNSURE 和执行失败不记零分。


## 坏例

### candidate-14 [EXECUTION_FAILURE]

- question: 导出从同步改成异步有哪些措施？给出修改所对应的真实提交 SHA。
- tags: [AI候选草案, PARTIAL, 单轮]
- detail: 执行未成功完成，outcome=ERROR

### candidate-20 [EXECUTION_FAILURE]

- question: 这个供应商给我们的续约报价是多少？
- tags: [AI候选草案, NONE, 多轮]
- detail: 执行未成功完成，outcome=ERROR

## 忠实度人工复核对照表（以逐项状态为准）

### candidate-01

- question: 怎样基于 LinkedHashMap 实现 LRU 缓存？
- expectedEvidence: [LinkedHashMap 在 HashMap 基础上维护了双向链表维护插入顺序或访问顺序。将 accessOrder 设为 true 并重写 removeEldestEntry 即可实现 LRU 缓存，这是面试高频手写题。]
- answer: ## 基于 LinkedHashMap 实现 LRU 缓存的方法

LinkedHashMap 在 HashMap 基础上维护了双向链表，可用于维护插入顺序或访问顺序 [S4]。基于此特性实现 LRU 缓存的具体方式如下：

- **开启访问顺序模式**：将 `accessOrder` 参数设为 `true`，使链表按访问顺序排列 [S4]。
- **覆盖淘汰策略**：重写 `removeEldestEntry` 方法，当缓存达到上限时自动移除最旧条目 [S4]。

该方案下 `get` 和 `put` 操作的时间复杂度均为 O(1)，是面试中的高频手写题 [S1][S5]。相比于手写哈希表加双向链表，这是实现 LRU 缓存的常用便捷方案 [S5]。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 15/24 个片段
- [S2] 知识库片段（知识库 1），第 13/24 个片段
- [S3] 知识库片段（知识库 1），第 9/24 个片段
- [S4] 知识库片段（知识库 1），第 4/24 个片段
- [S5] 知识库片段（知识库 1），第 8/24 个片段
- [S6] 知识库片段（知识库 1），第 3/24 个片段
- [S7] 知识库片段（知识库 1），第 6/24 个片段
- [S8] 知识库片段（知识库 1），第 1/24 个片段

- retrievedContext: [本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWheel：时间轮算法实现高效定时任务。

## 反模式警示录

反模式清单：过度设计第一天就上微服务；缓存当数据库不设过期；接口不设分页全量拉取；异常捕获后不记录直接吞掉；日志里打印明文密码与完整报文；上线不灰度直接全量；数据库事务里调外部 HTTP 与 LLM；线程池无界队列导致 OOM；重试不带退避打垮下游；配置硬编码不进配置中心；无监控无告警裸奔上线；只做正向路径不做失败补偿；用 select 查全表再内存过滤；缓存 key 无版本号导致升级冲突；DTO 与 Entity 混用导致字段泄露。

## 手写代码题清单

手写题清单与要点：LRU 用哈希表加双向链表，get put 均 O(1)；生产者消费者用 BlockingQueue 或 wait notify 配合循环条件；三个线程交替打印用 volatile 计数器配三把锁或一个 ReentrantLock 加三个条件；线程安全的计数器对比 AtomicLong 与 LongAdder，高并发写 LongAdder 更优；快速幂与矩阵快速幂处理指数级运算；手写 B 树插入分裂可以只讲思路；手写布隆过滤器重点在哈希函数个数与位数组长度的推导；手写令牌桶要处理懒生成令牌的时间差补偿；手写一致性哈希重点在虚拟节点与环查找；手写 JSON 解析器重点在状态机与转义处理。

## 操作系统要点：进程与内存

进程是资源分配的基本单位，线程是 CPU 调度的基本单位。进程上下文切换需要切换页表与内核栈，线程切换只切换寄存器与栈指针，代价更小。协程切换完全在用户态完成。, 二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fencing token 防止过期后误写。

问：接口超时与重试的默认值？答：超时要小于调用方整体预算并留重试余量；重试只用于幂等接口，次数两到三次并加指数退避与抖动，避免重试风暴。

问：灰度发布怎么做？答：按流量比例、用户标签、地域或机器批次逐步放量，观察核心指标自动决定推进或回滚，灰度期间新老版本接口要兼容。

## 场景题清单：线上问题排查

CPU 100%：定位进程、定位线程、抓栈找热点。内存泄漏：对比多次堆快照的支配树增长。OOM 杀进程：区分堆内与堆外，检查容器内存限制与 JVM 参数配比。接口突然变慢：先看监控是全量还是局部，检查依赖服务、数据库慢查询、GC 停顿与线程池饱和度。消息堆积：先扩容消费、再查慢消费、必要时跳过可重放消息。缓存命中率暴跌：排查热 key 失效、批量过期与发布变更导致的 key 结构变化。

## 场景题清单：容量与预算

估算 QPS：日请求量除以 86400 再乘峰值系数，电商峰值系数一般取 3 到 10。数据库容量：单表超过五百万行考虑分表，单库 QPS 超过五千考虑读写分离或分库。带宽估算：平均响应体大小乘 QPS 得下行带宽，预留三成余量。成本优化顺序：缩容低负载服务、竞价实例跑离线任务、存储生命周期归档、按量转包年包月。

## 场景题清单：数据迁移, 例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映射为短码。发号策略有自增 ID 转 62 进制、哈希加冲突检测、预生成号段。自增方案简单但可被遍历，哈希方案长度固定。跳转依靠 301 或 302，301 永久重定向浏览器会缓存导致统计丢失，短链服务通常用 302 以保留点击埋点。高并发读用缓存扛，热点短码加本地缓存。数据量上来后按短码哈希分库分表。

## 系统设计：秒杀系统

秒秒系统的核心是限流、削峰、防超卖。流量入口做答题或验证码削峰，网关层令牌桶限流，商品库存预热进 Redis，用 Lua 脚本原子扣减，扣减成功再发 MQ 异步创建订单。防超卖的关键是库存判断与扣减的原子性，数据库层用 stock > 0 的条件更新兜底。前端按钮置灰、静态化详情页、CDN 分流读流量。

## 系统设计：Feed 流与排行榜

Feed 流的两种模式：推模式把内容写入每个粉丝收件箱，读快写放大；拉模式读时聚合，写轻读重。大 V 场景用推拉结合，普通用户推送、大 V 拉取。收件箱用 Redis list 或 zset 存储，滚动翻页用游标。排行榜用 zset 的 zadd zincrby zrevrange，同分按时间戳排序可以把 score 设计成分数乘以大常数加时间差。

## 系统设计：签到与积分

签到用 Redis 的 setbit 按月建 key，用户每天一个比特位，bitcount 统计当月签到天数，连续签到用位运算从今天往前逐位判断。积分账户要记账流水，每次变动插入流水表再更新余额，对账任务核对流水累计与余额一致。积分过期用延迟消息或定时扫描。

## 系统设计：扫码登录与分布式会话, CAS 即比较并交换，通过 CPU 的原子指令实现。Java 中通过 Unsafe 类的 compareAndSwap 方法调用。CAS 的三大问题是 ABA 问题、自旋开销和只能保证单个变量的原子性。ABA 问题可以用带版本号的 AtomicStampedReference 解决。

J.U.C 常用同步工具类：CountDownLatch 允许一个线程等待多个线程完成，计数不可重置；CyclicBarrier 让一组线程互相等待到同一个屏障点，可重复使用；Semaphore 控制同时访问资源的线程数；Exchanger 用于两个线程交换数据。CompletableFuture 提供了 thenApply、thenCompose、allOf 等链式编排能力，默认使用 ForkJoinPool 的 commonPool。

## JVM 内存区域与类加载

JVM 运行时数据区分为线程私有的程序计数器、虚拟机栈、本地方法栈，和线程共享的堆、方法区。JDK 8 之后方法区由元空间实现，使用本地内存，字符串常量池早在 JDK 7 就移到了堆中。栈溢出抛 StackOverflowError，堆溢出抛 OutOfMemoryError。

类加载过程包括加载、验证、准备、解析、初始化五个阶段。准备阶段为静态变量分配内存并设零值，初始化阶段才执行类构造器 clinit 赋真实值。双亲委派模型要求子加载器先把请求委托给父加载器，保证核心类库不被篡改。打破双亲委派的常见例子有 SPI 的线程上下文类加载器、热部署以及 OSGi 模块化。

线上 JVM 排查常用命令组合：jps 定位进程，jstat -gcutil 查看各代使用率与 GC 次数，jmap -histo 查看对象直方图，jmap -dump 导出堆快照后用 MAT 分析支配树。Arthas 的 dashboard、thread、jad 命令可以在不重启的情况下动态诊断。

## 集合框架进阶

ArrayList 底层是 Object 数组，默认容量 10，扩容为原来的 1.5 倍。随机访问 O(1)，中间插入删除 O(n)。LinkedList 底层是双向链表，同时实现了 Deque，可以当队列和栈使用，但随机访问是 O(n)，实际工程中很少用它。

LinkedHashMap 在 HashMap 基础上维护了双向链表维护插入顺序或访问顺序。将 accessOrder 设为 true 并重写 removeEldestEntry 即可实现 LRU 缓存，这是面试高频手写题。, SQL 注入的防线是预编译参数绑定，MyBatis 中 # 是占位符、$ 是拼接，$ 只允许用于受控白名单列名。XSS 的防线是输出转义，CSP 作为二层防御。敏感日志输出前必须脱敏。

## 算法基础：数据结构选型

B 树的每个节点既存键也存数据且所有节点都可以参与查询；B+ 树非叶子节点只存键，数据全部在叶子节点且叶子间有链表相连，范围查询更友好。数据库索引和文件系统普遍选择 B+ 树。红黑树是近似平衡二叉搜索树，通过颜色约束保证最长路径不超过最短路径两倍，TreeMap 与 HashMap 的树化桶都用它。

跳表通过多层稀疏链表实现 O(log n) 查找，插入删除只需改指针，Redis 的 zset 和 LevelDB 的 memtable 都用它。布隆过滤器用多个哈希函数和位数组判断元素可能存在或一定不存在，有误判率但无漏判，适合缓存穿透防护与海量数据去重，标准实现不支持删除，计数布隆过滤器可以。

位图用比特位数组标记元素存在性，一亿整数去重只需约 12MB，适合签到、活跃用户统计。RoaringBitmap 把位图分块压缩，是大数据引擎位图索引的通用方案。

LRU 缓存可以用 LinkedHashMap 或手写哈希表加双向链表，get 和 put 都是 O(1)。LFU 按访问频次淘汰，实现上用频次桶加双向链表。

## 算法基础：排序与查找

稳定排序有冒泡、插入、归并、基数；不稳定的有选择、快排、希尔、堆排。工程上 Array.sort 对基本类型用双轴快排，对象用 TimSort。TopK 问题用容量为 K 的小顶堆或快速选择算法，海量数据 TopK 用分治加归并。

二分查找的关键是循环不变量与边界：左闭右开写法中 while left < right，mid 比较后收缩。旋转数组、山脉数组、第一个大于等于目标的下标都是二分的变形，时间复杂度都是 O(log n)。

## 算法基础：海量数据题套路

海量数据题的五板斧：哈希取模分片、分冶归并、位图、堆、外排序。, TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分布式基础

CAP 定理指出分布式系统在一致性、可用性、分区容错性三者中最多同时满足两个。网络分区不可避免，因此实际的取舍是在 CP 和 AP 之间。ZooKeeper 偏向 CP，Eureka 偏向 AP。

分布式锁的常见实现有基于 Redis 的 SET NX EX 和基于 ZooKeeper 的临时顺序节点。Redis 分布式锁的续期问题可以用看门狗机制解决，RedLock 算法因为时钟漂移等问题存在争议，多数业务场景用单实例锁加 fencing token 即可。

## Java 并发：锁与同步

synchronized 修饰实例方法锁的是当前对象，修饰静态方法锁的是类的 Class 对象，修饰代码块可以指定任意对象。JDK 6 之后 synchronized 引入了偏向锁、轻量级锁和重量级锁的升级过程，锁升级的方向不可逆。锁信息存储在对象头的 Mark Word 中。

volatile 关键字有两个语义：保证可见性和禁止指令重排序。禁止重排序是通过内存屏障实现的。经典的 double-checked locking 单例模式中，实例字段必须用 volatile 修饰，防止对象初始化指令重排后其他线程拿到半初始化对象。

AQS 是 J.U.C 的核心框架，内部维护一个 volatile int state 和一个 CLH 变体的双向队列。ReentrantLock 的公平锁通过队列先来后到获取锁，非公平锁允许新线程直接抢锁。独占模式的核心方法是 acquire 和 release，共享模式的核心方法是 acquireShared 和 releaseShared。

ThreadLocal 为每个线程维护独立的变量副本，底层是 Thread 对象里的 ThreadLocalMap，key 是 ThreadLocal 的弱引用，value 是强引用。如果线程池线程长期存活且忘记调用 remove，value 无法回收就会内存泄漏。父线程的 ThreadLocal 值传递给子线程需要 InheritableThreadLocal 或阿里开源的 TransmittableThreadLocal。, Redis 分布式限流的常见实现有固定窗口计数器、滑动窗口日志、漏桶和令牌桶。令牌桶允许突发流量，Guava RateLimiter 和 Redis 加 Lua 脚本实现的单机或分布式限流都基于它。

## 网络进阶

HTTPS 的握手流程：客户端发送随机数与加密套件，服务端返回随机数、证书与选择的套件，客户端验证证书后生成预主密钥并用服务端公钥加密发送，双方基于三个随机数生成会话密钥，之后改用对称加密通信。TLS 1.3 把握手压缩到一次往返。

WebSocket 通过 HTTP 101 状态码升级协议，建立全双工连接后用帧格式通信。心跳通过 ping/pong 帧维持，断线重连需要客户端实现退避策略。与 SSE 相比，WebSocket 支持双向，SSE 只支持服务端推送但实现简单且自带重连。

## 分布式进阶

一致性哈希把 hash 空间组织成环，节点和 key 都映射到环上，key 顺时针找第一个节点。引入虚拟节点解决数据倾斜，一个物理节点通常映射一两百个虚拟节点。相比取模分片，节点增减只影响相邻区间的数据。

分布式事务的常见方案：2PC 强一致但同步阻塞且有单点；TCC 通过 try confirm cancel 三个阶段业务补偿；本地消息表依靠本地事务加消息投递保证最终一致；Saga 把长事务拆成一系列本地事务加逆向补偿。电商下单链路多数选择本地消息表或事务消息保证最终一致。

幂等设计的常用手段：唯一索引兜底、token 机制先申请后提交、状态机约束状态流转、乐观锁版本号。幂等键的选择要覆盖业务语义，比如订单号加操作类型。

限流后的熔断与降级：熔断器有三态 closed、open、half-open，失败率超阈值后熔断跳闸，冷却期后半开放行探测请求。Sentinel 和 resilience4j 提供了滑动窗口统计与规则配置的现成实现。

## 消息队列选型对比（干扰章节）, # Java 后端核心知识手册（测评专用）

本文档为 RAG 测评人工编写的虚构知识库，内容与任何真实项目无关。

## JVM 垃圾回收

JVM 垃圾回收器的发展经历了 Serial、Parallel、CMS、G1、ZGC 几代。G1 回收器把堆划分为多个等大的 Region，默认期望停顿目标是 200 毫秒。ZGC 是面向低延迟的回收器，停顿时间不超过 1 毫秒，支持 TB 级堆。

垃圾回收的判断使用可达性分析算法，从 GC Roots 出发不可达的对象可以被回收。GC Roots 包括虚拟机栈中引用的对象、方法区中类静态属性引用的对象、本地方法栈中 JNI 引用的对象。

对象分配优先在新生代 Eden 区进行，Eden 不足时触发 Minor GC。对象分配优先在新生代 Eden 区进行，Eden 不足时触发 Minor GC；晋升路径的阈值控制见后文 JVM 生产实践章节。

## HashMap 与 ConcurrentHashMap

HashMap 在 JDK 8 之后的底层结构是数组加链表加红黑树，链表与红黑树之间的转换条件见后文集合生产实践章节。

HashMap 的容量总是 2 的整数次幂，这样 hash 值对容量取模可以转化为位运算 `(n - 1) & hash`。默认初始容量是 16，负载因子是 0.75，元素数量超过容量乘以负载因子时触发扩容，扩容为原来的两倍。

ConcurrentHashMap 在 JDK 8 中放弃了分段锁，改用 CAS 加 synchronized 锁住单个桶的头节点。size 统计使用 baseCount 加 CounterCell 分散计数的方式实现。

## 线程池

线程池的核心参数一共有七个：corePoolSize、maximumPoolSize、keepAliveTime、unit、workQueue、threadFactory、handler。任务提交后，线程数小于 corePoolSize 时直接创建核心线程；核心线程满后任务进入工作队列；队列满后创建非核心线程直至 maximumPoolSize；再满则触发拒绝策略。

内置的四种拒绝策略分别是：AbortPolicy 抛出异常、CallerRunsPolicy 由提交线程执行、DiscardPolicy 静默丢弃、DiscardOldestPolicy 丢弃队首最老任务。拒绝策略的选择属于生产实践问题，后文线程池生产实践章节再展开。

线程池的线程数配置没有万能公式。CPU 密集型任务建议线程数等于 CPU 核数加一；]
- faithfulnessStatus: **PENDING**

### candidate-02

- question: fail-fast 迭代器如何发现结构性修改？fail-safe 有什么代价？
- expectedEvidence: [fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。]
- answer: ## Fail-Fast 与 Fail-Safe 迭代器机制

基于知识库内容，fail-fast 和 fail-safe 迭代器的工作机制及代价说明如下：

1. **Fail-Fast 检测机制**
   - 在迭代器遍历中检测到结构性修改时，会抛出 `ConcurrentModificationException` 异常。
   - 实现原理是比较 `modCount` 的值来识别修改 [S1]。

2. **Fail-Safe 的代价**
   - fail-safe 的迭代器遍历的是数据的副本，常见于 `java.util.concurrent` 包下的容器 [S1]。
   - 其代价主要体现在以下两点：
     - 不能保证读到最新数据。
     - 内存开销更大 [S1]。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 5/24 个片段
- [S2] 知识库片段（知识库 1），第 18/24 个片段
- [S3] 知识库片段（知识库 1），第 22/24 个片段
- [S4] 知识库片段（知识库 1），第 15/24 个片段
- [S5] 知识库片段（知识库 1），第 3/24 个片段
- [S6] 知识库片段（知识库 1），第 7/24 个片段
- [S7] 知识库片段（知识库 1），第 12/24 个片段
- [S8] 知识库片段（知识库 1），第 14/24 个片段

- retrievedContext: [fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、undo log 保证原子性、锁加 MVCC 保证隔离性。四种隔离级别中，读未提交存在脏读，读已提交解决脏读但存在不可重复读，可重复读是 MySQL 默认级别并通过间隙锁在很大程度上避免幻读，串行化完全加锁。

MVCC 的实现依赖行记录隐藏列 trx_id 和 roll_pointer、undo log 版本链，以及 ReadView 的一致性视图判断。读已提交级别每次查询都生成新的 ReadView，可重复读级别只在第一次查询时生成。

redo log 是物理日志记录页修改，采用 WAL 机制先写日志再刷数据页，保证崩溃恢复；binlog 是逻辑日志用于主从复制和时间点恢复。两阶段提交先写 redo log 处于 prepare 状态，写 binlog 后再 commit，保证两份日志一致。

死锁排查依靠 `SHOW ENGINE INODB STATUS` 中的 LATEST DETECTED DEADLOCK 段。预防手段包括按相同顺序访问资源、小事务、给索引覆盖查询条件避免锁范围放大。

深分页的优化方案：延迟关联先用覆盖索引查出主键再回表，或者用游标方式记录上一页最大 ID 用 where id > lastId limit n。千万级大表建议归档或分表。

## Redis 进阶

Redis 集群方案有三种：主从复制提供读扩展但不自动容错；哨兵在主从基础上增加自动故障转移，哨兵之间通过 raft 选出领导者执行切换；Cluster 模式按 16384 个 hash slot 分片，节点间 gossip 协议通信，客户端智能定向。

Redis 的 zset 底层是 listpack 加 skiplist 的组合，元素较少时用 listpack，增多后转换为跳表。跳表插入删除只需要修改前后指针，比平衡树实现简单且范围查询友好。

大 key 指单个 key 的 value 过大或集合元素过多，删除大 key 会阻塞主线程，应该用 unlink 异步删除或 scan 分批处理。热 key 指单个 key 访问集中，可以用本地缓存扛读或多副本 key 分散。, 第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant 是时间戳，格式化用 DateTimeFormatter 线程安全。第 14 题讲 BigDecimal 的坑：构造用字符串，比较用 compareTo，等值判断 scale 敏感。第 15 题讲序列化的风险：反序列化漏洞、版本兼容，优先 JSON 或 protobuf。

## 每日一题归档：第 16 到 30 题

第 16 题讲 G1 与 CMS 的区别：G1 可预测停顿、Region 化整理无碎片、并发标记周期不同。第 17 题讲对象一定分配在堆上吗：逃逸分析后标量替换可栈分配，但 HotSpot 实际以标量替换为主。第 18 题讲 JIT 分层编译：C1 快速编译收集 profile，C2 依据 profile 深度优化，热点探测靠方法调用计数与回边计数。第 19 题讲三色标记与漏标：CMS 用增量更新，G1 用原始快照 SATB，都是解决并发标记的对象消失问题。第 20 题讲 DirectByteBuffer 的回收：Cleaner 机制关联堆外内存，堆内引用释放后触发堆外回收，-XX:MaxDirectMemorySize 限容。第 21 题讲线程优先级：语义弱且依赖操作系统调度器，不要依赖优先级设计业务正确性。第 22 题讲 ForkJoinPool 的 work-stealing：每个工作线程双端队列，自己 LIFO 执行、窃取者 FIFO。第 23 题讲线程安全的单例五种写法：饿汉、静态内部类、枚举、双重检查锁、CAS 自旋。第 24 题讲 ReadWriteLock 的饥饿写问题：写线程可能一直排队，公平模式缓解但吞吐下降。第 25 题讲 ThreadLocal 在线程池的清理时机：任务结束手动 remove，拦截器 afterCompletion 或 try finally 包裹。第 26 题讲 happens-before 规则：程序顺序、监视器锁、volatile、线程启动与终止、传递性，并发正确性的推理基础。第 27 题讲 ABA 的工程案例：无锁栈与并发映射的版本号防护。, 答：客户端主动断连，常见是上游处理超过客户端超时，排查方向是应用耗时与客户端超时配置的差值。

问：502 与 504 的区别？答：502 是上游返回无效响应或连接被拒，504 是上游超时未响应，一个看进程存活一个看处理耗时。

问：如何给服务做容量画像？答：压测得到单实例容量上限，结合峰值 QPS 与冗余系数算实例数，按大促日历提前扩容，常态用弹性伸缩跟随曲线。

## 编码实战坑清单

日期用 LocalDate 避免 Date 的可变与时区坑；金额用分存储整型避免浮点误差；集合返回空集合而非 null；参数校验前置到入口层；深拷贝优先序列化方案而非手写 clone；随机数用 ThreadLocalRandom；字符串拼接在循环里用 StringBuilder；switch 穿透要显式 break 或箭头语法；浮点比较用误差范围；捕获 InterruptedException 必须处理中断。

## 简历与表达

简历项目描述公式：动词开头加技术方案加量化结果，每条一到两行。技术名词必须能扛住三层追问再写上去，否则删掉。STAR 讲难点时突出约束条件下的取舍而非堆砌技术。被问性能提升要有前后数字与度量方式，没有数字的优化不可信。

## 附：开发环境与工具链速记

本地环境三件套：JDK 用 SDKMAN 管理多版本，构建工具 Gradle 与 Maven 二选一但团队要统一，容器运行时 Docker Desktop 或 OrbStack。IDE 常用快捷键：全局搜索双击 shift，重构 shift 加 f6，最近文件 cmd 加 e。代码规约工具：Checkstyle 管格式，SpotBugs 找缺陷，SonarQube 做综合质量门禁。Git 约定式提交格式为类型冒号加描述，正文每行以横线开头，常用类型有 feat、fix、refactor、docs、test、chore。分支策略：主干开发配合特性开关，或 git flow 的 develop 与 release 分支，小型团队推荐前者。代码评审关注点：正确性、边界条件、异常路径、命名可读性、测试覆盖与性能隐患，风格问题交给工具。, 本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWheel：时间轮算法实现高效定时任务。

## 反模式警示录

反模式清单：过度设计第一天就上微服务；缓存当数据库不设过期；接口不设分页全量拉取；异常捕获后不记录直接吞掉；日志里打印明文密码与完整报文；上线不灰度直接全量；数据库事务里调外部 HTTP 与 LLM；线程池无界队列导致 OOM；重试不带退避打垮下游；配置硬编码不进配置中心；无监控无告警裸奔上线；只做正向路径不做失败补偿；用 select 查全表再内存过滤；缓存 key 无版本号导致升级冲突；DTO 与 Entity 混用导致字段泄露。

## 手写代码题清单

手写题清单与要点：LRU 用哈希表加双向链表，get put 均 O(1)；生产者消费者用 BlockingQueue 或 wait notify 配合循环条件；三个线程交替打印用 volatile 计数器配三把锁或一个 ReentrantLock 加三个条件；线程安全的计数器对比 AtomicLong 与 LongAdder，高并发写 LongAdder 更优；快速幂与矩阵快速幂处理指数级运算；手写 B 树插入分裂可以只讲思路；手写布隆过滤器重点在哈希函数个数与位数组长度的推导；手写令牌桶要处理懒生成令牌的时间差补偿；手写一致性哈希重点在虚拟节点与环查找；手写 JSON 解析器重点在状态机与转义处理。

## 操作系统要点：进程与内存

进程是资源分配的基本单位，线程是 CPU 调度的基本单位。进程上下文切换需要切换页表与内核栈，线程切换只切换寄存器与栈指针，代价更小。协程切换完全在用户态完成。, TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分布式基础

CAP 定理指出分布式系统在一致性、可用性、分区容错性三者中最多同时满足两个。网络分区不可避免，因此实际的取舍是在 CP 和 AP 之间。ZooKeeper 偏向 CP，Eureka 偏向 AP。

分布式锁的常见实现有基于 Redis 的 SET NX EX 和基于 ZooKeeper 的临时顺序节点。Redis 分布式锁的续期问题可以用看门狗机制解决，RedLock 算法因为时钟漂移等问题存在争议，多数业务场景用单实例锁加 fencing token 即可。

## Java 并发：锁与同步

synchronized 修饰实例方法锁的是当前对象，修饰静态方法锁的是类的 Class 对象，修饰代码块可以指定任意对象。JDK 6 之后 synchronized 引入了偏向锁、轻量级锁和重量级锁的升级过程，锁升级的方向不可逆。锁信息存储在对象头的 Mark Word 中。

volatile 关键字有两个语义：保证可见性和禁止指令重排序。禁止重排序是通过内存屏障实现的。经典的 double-checked locking 单例模式中，实例字段必须用 volatile 修饰，防止对象初始化指令重排后其他线程拿到半初始化对象。

AQS 是 J.U.C 的核心框架，内部维护一个 volatile int state 和一个 CLH 变体的双向队列。ReentrantLock 的公平锁通过队列先来后到获取锁，非公平锁允许新线程直接抢锁。独占模式的核心方法是 acquire 和 release，共享模式的核心方法是 acquireShared 和 releaseShared。

ThreadLocal 为每个线程维护独立的变量副本，底层是 Thread 对象里的 ThreadLocalMap，key 是 ThreadLocal 的弱引用，value 是强引用。如果线程池线程长期存活且忘记调用 remove，value 无法回收就会内存泄漏。父线程的 ThreadLocal 值传递给子线程需要 InheritableThreadLocal 或阿里开源的 TransmittableThreadLocal。, 本手册不展开 Kafka、RabbitMQ、RocketMQ 的内部原理，这里只给选型结论：日志流式处理与超高吞吐选 Kafka，传统企业集成与灵活路由选 RabbitMQ，需要事务消息与延时消息的业务选 RocketMQ。Elasticsearch 的搜索原理、Netty 的线程模型、Go 语言的调度模型均不在本手册范围内。团队成员的个人信息与公司经营数据也不属于技术手册内容。

## Spring 进阶

Spring 循环依赖依靠三级缓存解决：一级缓存 singletonObjects 放成品，二级缓存 earlySingletonObjects 放半成品，三级缓存 singletonFactories 放工厂。构造器循环依赖无解，只能改造为 setter 注入或用 @Lazy。AOP 代理在三级缓存的工厂回调中提前生成，保证注入的是最终代理对象。

AOP 的实现是运行时动态代理：目标实现了接口默认用 JDK 动态代理，否则用 CGLIB 子类代理。切面注解 execution 表达式匹配连接点，通知类型有 Before、AfterReturning、AfterThrowing、Around。内部调用不走代理是 AOP 失效的另一个常见原因，与事务失效同类。

Spring 事件机制通过 ApplicationEventPublisher 发布、@EventListener 订阅，默认同步执行，加 @Async 后异步。适合解耦非核心链路，比如下单后发积分、记日志。监听器异常不影响发布方，但异步线程池要有界并配置拒绝策略。

## 设计模式与编码

单例推荐枚举或静态内部类方式，双重检查锁必须加 volatile。策略模式配合 Spring 的 Map 注入可以替代复杂的 if else，把策略 bean 按 type 收集到 Map 中。模板方法在 JdbcTemplate 和 AbstractQueuedSynchronizer 中都有体现。责任链模式在网关过滤器、拦截器中广泛使用。

## Linux 与排查命令

线上 CPU 飙高的排查路径：top 找到进程，top -Hp 找到线程，printf 转十六进制，jstack 抓栈定位热点方法。磁盘满用 du -sh 逐层定位大目录，df -h 确认挂载。网络连通用 telnet 或 nc 验证端口，tcpdump 抓包分析握手细节，ss -s 查看连接概况。

## 编码与安全基础

密码必须用 BCrypt 这类带盐慢哈希存储，不能用 MD5 或 SHA1 裸哈希。, 问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，using filesort 与 using temporary 需要优化。

问：慢查询治理第一步？答：开启慢日志定位语句，explain 确认执行计划，检查索引与统计信息，再考虑改写 SQL 或加缓存。

问：count 计数怎么优化？答：实时精确计数用计数表加原子更新；近似值用 explain 估算或统计表；大表全量 count 直接避免。

## 高频问题速查：Redis 篇

问：缓存与数据库一致性怎么做？答：主流是旁路缓存加先更新库再删缓存，配合延迟双删或订阅 binlog 的 canal 异步删除，极端一致场景加分布式锁串行化。

问：Redis 为什么快？答：内存操作、单线程无锁竞争、IO 多路复用 epoll、高效数据结构渐进式 rehash 与 listpack 编码。

问：持久化怎么选？答：纯缓存可关持久化；允许分钟级丢失用 RDB；要求秒级安全开 AOF everysec；4.0 之后混合持久化兼顾恢复速度与数据安全。

问：缓存预热与降级？答：预热是上线前把热点 key 提前写入；降级是故障时绕过缓存直接读库或返回默认值，降级开关要放配置中心。

## 高频问题速查：框架篇

问：Spring Bean 默认单例有并发问题吗？答：有，单例 bean 的可变成员变量会被并发共享，应保持无状态或用 ThreadLocal、并发容器。

问：@Transactional 什么时候失效？答：同类内部调用、非 public 方法、异常被吞、异常类型不匹配、多线程内调用，解法分别是走代理、编程式事务、显式回滚与 rollbackFor。

问：BeanFactory 与 ApplicationContext 区别？答：后者继承前者并增加资源加载、事件发布、国际化与自动后处理器注册，日常用的都是 ApplicationContext。

问：MyBatis 缓存级别？答：一级缓存 SqlSession 级默认开启，Spring 集成下每次请求新会话基本失效；, 异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在堆外，避免堆内外拷贝但需要显式释放。零拷贝：sendfile 或 mmap 减少内核态到用户态的数据拷贝。协程：用户态调度的轻量执行单元。布隆过滤器：概率型集合，可能误报不漏报。一致性哈希：环状哈希空间的分片策略。Quorum：多数派读写，W 加 R 大于 N 保证一致性。Gossip：节点间流行病式信息传播协议。租约：带过期时间的授权，到期自动失效。fencing：用单调递增令牌防止旧持有者写入。退避抖动：重试间隔加随机量避免同步重试。熔断：失败率超阈值后快速失败一段时间。降级：牺牲非核心功能保住主链路。削峰：把瞬时流量转化为平稳处理。幂等：同一操作多次执行结果一致。影子库/影子表：压测流量与真实数据隔离的副本。旁路缓存：读缓存未命中回源并回填的缓存模式。缓存击穿：热 key 失效瞬间大量请求打到库。缓存穿透：查询不存在的数据缓存永不命中。缓存雪崩：大量 key 同时失效或缓存整体不可用。大 key：value 或集合元素过多的 key。热 key：访问集中于单个 key。冷热分离：热数据与历史数据分层存储。读写分离：写主库读从库。分库分表：水平拆分数据规模与写入压力。雪花算法：时间戳加机器号加序列号的趋势递增 ID。柔性事务：最终一致的分布式事务。TCC：try confirm cancel 三阶段业务补偿。Saga：长事务拆解为本地事务链加逆向补偿。]
- faithfulnessStatus: **PENDING**

### candidate-03

- question: 读已提交与可重复读分别在什么时候生成 ReadView？
- expectedEvidence: [MVCC 的实现依赖行记录隐藏列 trx_id 和 roll_pointer、undo log 版本链，以及 ReadView 的一致性视图判断。读已提交级别每次查询都生成新的 ReadView，可重复读级别只在第一次查询时生成。]
- answer: ## 读已提交与可重复读的 ReadView 生成时机

根据知识库内容，MySQL 在实现 MVCC（多版本并发控制）时，不同隔离级别下 ReadView 的生成时机存在显著差异，具体如下：

1. **读已提交 (Read Committed)**
   - **生成时机**：每次查询都会生成一个新的 ReadView。
   - **影响**：这意味着每次执行 SELECT 语句时，都会基于当前的最新事务状态来判断数据的可见性，因此无法解决不可重复读问题。

2. **可重复读 (Repeatable Read)**
   - **生成时机**：只在事务中的第一次查询时生成 ReadView。
   - **影响**：后续查询会复用该 ReadView，从而保证在同一事务内多次读取同一数据的结果保持一致，很大程度上避免了幻读。

> 参考依据：[S1]

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 5/24 个片段
- [S2] 知识库片段（知识库 1），第 13/24 个片段
- [S3] 知识库片段（知识库 1），第 20/24 个片段
- [S4] 知识库片段（知识库 1），第 18/24 个片段
- [S5] 知识库片段（知识库 1），第 3/24 个片段
- [S6] 知识库片段（知识库 1），第 14/24 个片段
- [S7] 知识库片段（知识库 1），第 6/24 个片段
- [S8] 知识库片段（知识库 1），第 15/24 个片段

- retrievedContext: [fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、undo log 保证原子性、锁加 MVCC 保证隔离性。四种隔离级别中，读未提交存在脏读，读已提交解决脏读但存在不可重复读，可重复读是 MySQL 默认级别并通过间隙锁在很大程度上避免幻读，串行化完全加锁。

MVCC 的实现依赖行记录隐藏列 trx_id 和 roll_pointer、undo log 版本链，以及 ReadView 的一致性视图判断。读已提交级别每次查询都生成新的 ReadView，可重复读级别只在第一次查询时生成。

redo log 是物理日志记录页修改，采用 WAL 机制先写日志再刷数据页，保证崩溃恢复；binlog 是逻辑日志用于主从复制和时间点恢复。两阶段提交先写 redo log 处于 prepare 状态，写 binlog 后再 commit，保证两份日志一致。

死锁排查依靠 `SHOW ENGINE INODB STATUS` 中的 LATEST DETECTED DEADLOCK 段。预防手段包括按相同顺序访问资源、小事务、给索引覆盖查询条件避免锁范围放大。

深分页的优化方案：延迟关联先用覆盖索引查出主键再回表，或者用游标方式记录上一页最大 ID 用 where id > lastId limit n。千万级大表建议归档或分表。

## Redis 进阶

Redis 集群方案有三种：主从复制提供读扩展但不自动容错；哨兵在主从基础上增加自动故障转移，哨兵之间通过 raft 选出领导者执行切换；Cluster 模式按 16384 个 hash slot 分片，节点间 gossip 协议通信，客户端智能定向。

Redis 的 zset 底层是 listpack 加 skiplist 的组合，元素较少时用 listpack，增多后转换为跳表。跳表插入删除只需要修改前后指针，比平衡树实现简单且范围查询友好。

大 key 指单个 key 的 value 过大或集合元素过多，删除大 key 会阻塞主线程，应该用 unlink 异步删除或 scan 分批处理。热 key 指单个 key 访问集中，可以用本地缓存扛读或多副本 key 分散。, 二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fencing token 防止过期后误写。

问：接口超时与重试的默认值？答：超时要小于调用方整体预算并留重试余量；重试只用于幂等接口，次数两到三次并加指数退避与抖动，避免重试风暴。

问：灰度发布怎么做？答：按流量比例、用户标签、地域或机器批次逐步放量，观察核心指标自动决定推进或回滚，灰度期间新老版本接口要兼容。

## 场景题清单：线上问题排查

CPU 100%：定位进程、定位线程、抓栈找热点。内存泄漏：对比多次堆快照的支配树增长。OOM 杀进程：区分堆内与堆外，检查容器内存限制与 JVM 参数配比。接口突然变慢：先看监控是全量还是局部，检查依赖服务、数据库慢查询、GC 停顿与线程池饱和度。消息堆积：先扩容消费、再查慢消费、必要时跳过可重放消息。缓存命中率暴跌：排查热 key 失效、批量过期与发布变更导致的 key 结构变化。

## 场景题清单：容量与预算

估算 QPS：日请求量除以 86400 再乘峰值系数，电商峰值系数一般取 3 到 10。数据库容量：单表超过五百万行考虑分表，单库 QPS 超过五千考虑读写分离或分库。带宽估算：平均响应体大小乘 QPS 得下行带宽，预留三成余量。成本优化顺序：缩容低负载服务、竞价实例跑离线任务、存储生命周期归档、按量转包年包月。

## 场景题清单：数据迁移, 答：SqlNode 树在解析期构建，运行期按参数求值拼接，where 与 set 节点负责修剪前导逗号与连接符。

问：批量插入怎么做最快？答：foreach 拼多值 insert 受 SQL 长度与参数上限约束，分批五百到一千条，或用 rewriteBatchedStatements 的 JDBC 批处理。

问：懒加载的实现？答：代理对象在访问属性时触发附加查询，fetchType 按需配置，注意 N 加一问题用 resultMap 嵌套查询或 join 一次性取。

## 运维部署问答

问：JVM 容器参数怎么配？答：用 -XX:MaxRAMPercentage 按容器内存百分比配置，堆外内存与线程栈预留三成，Java 10 加上 UseContainerSupport 自动感知 cgroup 限制。

问：滚动发布与蓝绿发布的取舍？答：滚动省资源但新老共存时间长需要双向兼容；蓝绿切流快回滚快但双倍资源；数据库结构变更都要向后兼容先行。

问：健康检查怎么分级？答：liveness 判断进程要不要重启，readiness 判断要不要接流量，两者分离避免抖动放大；依赖服务的健康不应计入自身 liveness 防止级联重启。

问：日志采集链路？答：应用输出 JSON 到 stdout 与文件，Filebeat 或 Vector 采集到 Kafka，消费进 Loki 或 ES，告警规则基于日志关键字与频次。

## 数据结构真题演练

题一：设计浏览器前进后退。用两个栈，前进压入另一个栈，后退从历史栈弹出。题二：O(1) 时间插入删除与等概率随机取元素。数组加哈希表，删除时与末尾交换再 pop。题三：滑动窗口最大值。单调递减双端队列，队头即窗口最大值。题四：括号匹配与最长有效括号。栈记录下标或两次扫描计数。题五：LRU 与 LFU 的对比实现。题六：判断链表有环与环入口。快慢指针相遇后一指针回头同速走，再相遇即入口，可数学证明。题七：合并 k 个有序链表。小顶堆或分治两两合并。题八：二叉树序列化。前序加空节点占位或层序。题九：岛屿数量与最大面积。网格 floodfill 深搜或并查集。题十：课程表拓扑排序。, 第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant 是时间戳，格式化用 DateTimeFormatter 线程安全。第 14 题讲 BigDecimal 的坑：构造用字符串，比较用 compareTo，等值判断 scale 敏感。第 15 题讲序列化的风险：反序列化漏洞、版本兼容，优先 JSON 或 protobuf。

## 每日一题归档：第 16 到 30 题

第 16 题讲 G1 与 CMS 的区别：G1 可预测停顿、Region 化整理无碎片、并发标记周期不同。第 17 题讲对象一定分配在堆上吗：逃逸分析后标量替换可栈分配，但 HotSpot 实际以标量替换为主。第 18 题讲 JIT 分层编译：C1 快速编译收集 profile，C2 依据 profile 深度优化，热点探测靠方法调用计数与回边计数。第 19 题讲三色标记与漏标：CMS 用增量更新，G1 用原始快照 SATB，都是解决并发标记的对象消失问题。第 20 题讲 DirectByteBuffer 的回收：Cleaner 机制关联堆外内存，堆内引用释放后触发堆外回收，-XX:MaxDirectMemorySize 限容。第 21 题讲线程优先级：语义弱且依赖操作系统调度器，不要依赖优先级设计业务正确性。第 22 题讲 ForkJoinPool 的 work-stealing：每个工作线程双端队列，自己 LIFO 执行、窃取者 FIFO。第 23 题讲线程安全的单例五种写法：饿汉、静态内部类、枚举、双重检查锁、CAS 自旋。第 24 题讲 ReadWriteLock 的饥饿写问题：写线程可能一直排队，公平模式缓解但吞吐下降。第 25 题讲 ThreadLocal 在线程池的清理时机：任务结束手动 remove，拦截器 afterCompletion 或 try finally 包裹。第 26 题讲 happens-before 规则：程序顺序、监视器锁、volatile、线程启动与终止、传递性，并发正确性的推理基础。第 27 题讲 ABA 的工程案例：无锁栈与并发映射的版本号防护。, TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分布式基础

CAP 定理指出分布式系统在一致性、可用性、分区容错性三者中最多同时满足两个。网络分区不可避免，因此实际的取舍是在 CP 和 AP 之间。ZooKeeper 偏向 CP，Eureka 偏向 AP。

分布式锁的常见实现有基于 Redis 的 SET NX EX 和基于 ZooKeeper 的临时顺序节点。Redis 分布式锁的续期问题可以用看门狗机制解决，RedLock 算法因为时钟漂移等问题存在争议，多数业务场景用单实例锁加 fencing token 即可。

## Java 并发：锁与同步

synchronized 修饰实例方法锁的是当前对象，修饰静态方法锁的是类的 Class 对象，修饰代码块可以指定任意对象。JDK 6 之后 synchronized 引入了偏向锁、轻量级锁和重量级锁的升级过程，锁升级的方向不可逆。锁信息存储在对象头的 Mark Word 中。

volatile 关键字有两个语义：保证可见性和禁止指令重排序。禁止重排序是通过内存屏障实现的。经典的 double-checked locking 单例模式中，实例字段必须用 volatile 修饰，防止对象初始化指令重排后其他线程拿到半初始化对象。

AQS 是 J.U.C 的核心框架，内部维护一个 volatile int state 和一个 CLH 变体的双向队列。ReentrantLock 的公平锁通过队列先来后到获取锁，非公平锁允许新线程直接抢锁。独占模式的核心方法是 acquire 和 release，共享模式的核心方法是 acquireShared 和 releaseShared。

ThreadLocal 为每个线程维护独立的变量副本，底层是 Thread 对象里的 ThreadLocalMap，key 是 ThreadLocal 的弱引用，value 是强引用。如果线程池线程长期存活且忘记调用 remove，value 无法回收就会内存泄漏。父线程的 ThreadLocal 值传递给子线程需要 InheritableThreadLocal 或阿里开源的 TransmittableThreadLocal。, 异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在堆外，避免堆内外拷贝但需要显式释放。零拷贝：sendfile 或 mmap 减少内核态到用户态的数据拷贝。协程：用户态调度的轻量执行单元。布隆过滤器：概率型集合，可能误报不漏报。一致性哈希：环状哈希空间的分片策略。Quorum：多数派读写，W 加 R 大于 N 保证一致性。Gossip：节点间流行病式信息传播协议。租约：带过期时间的授权，到期自动失效。fencing：用单调递增令牌防止旧持有者写入。退避抖动：重试间隔加随机量避免同步重试。熔断：失败率超阈值后快速失败一段时间。降级：牺牲非核心功能保住主链路。削峰：把瞬时流量转化为平稳处理。幂等：同一操作多次执行结果一致。影子库/影子表：压测流量与真实数据隔离的副本。旁路缓存：读缓存未命中回源并回填的缓存模式。缓存击穿：热 key 失效瞬间大量请求打到库。缓存穿透：查询不存在的数据缓存永不命中。缓存雪崩：大量 key 同时失效或缓存整体不可用。大 key：value 或集合元素过多的 key。热 key：访问集中于单个 key。冷热分离：热数据与历史数据分层存储。读写分离：写主库读从库。分库分表：水平拆分数据规模与写入压力。雪花算法：时间戳加机器号加序列号的趋势递增 ID。柔性事务：最终一致的分布式事务。TCC：try confirm cancel 三阶段业务补偿。Saga：长事务拆解为本地事务链加逆向补偿。, Redis 分布式限流的常见实现有固定窗口计数器、滑动窗口日志、漏桶和令牌桶。令牌桶允许突发流量，Guava RateLimiter 和 Redis 加 Lua 脚本实现的单机或分布式限流都基于它。

## 网络进阶

HTTPS 的握手流程：客户端发送随机数与加密套件，服务端返回随机数、证书与选择的套件，客户端验证证书后生成预主密钥并用服务端公钥加密发送，双方基于三个随机数生成会话密钥，之后改用对称加密通信。TLS 1.3 把握手压缩到一次往返。

WebSocket 通过 HTTP 101 状态码升级协议，建立全双工连接后用帧格式通信。心跳通过 ping/pong 帧维持，断线重连需要客户端实现退避策略。与 SSE 相比，WebSocket 支持双向，SSE 只支持服务端推送但实现简单且自带重连。

## 分布式进阶

一致性哈希把 hash 空间组织成环，节点和 key 都映射到环上，key 顺时针找第一个节点。引入虚拟节点解决数据倾斜，一个物理节点通常映射一两百个虚拟节点。相比取模分片，节点增减只影响相邻区间的数据。

分布式事务的常见方案：2PC 强一致但同步阻塞且有单点；TCC 通过 try confirm cancel 三个阶段业务补偿；本地消息表依靠本地事务加消息投递保证最终一致；Saga 把长事务拆成一系列本地事务加逆向补偿。电商下单链路多数选择本地消息表或事务消息保证最终一致。

幂等设计的常用手段：唯一索引兜底、token 机制先申请后提交、状态机约束状态流转、乐观锁版本号。幂等键的选择要覆盖业务语义，比如订单号加操作类型。

限流后的熔断与降级：熔断器有三态 closed、open、half-open，失败率超阈值后熔断跳闸，冷却期后半开放行探测请求。Sentinel 和 resilience4j 提供了滑动窗口统计与规则配置的现成实现。

## 消息队列选型对比（干扰章节）, 本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWheel：时间轮算法实现高效定时任务。

## 反模式警示录

反模式清单：过度设计第一天就上微服务；缓存当数据库不设过期；接口不设分页全量拉取；异常捕获后不记录直接吞掉；日志里打印明文密码与完整报文；上线不灰度直接全量；数据库事务里调外部 HTTP 与 LLM；线程池无界队列导致 OOM；重试不带退避打垮下游；配置硬编码不进配置中心；无监控无告警裸奔上线；只做正向路径不做失败补偿；用 select 查全表再内存过滤；缓存 key 无版本号导致升级冲突；DTO 与 Entity 混用导致字段泄露。

## 手写代码题清单

手写题清单与要点：LRU 用哈希表加双向链表，get put 均 O(1)；生产者消费者用 BlockingQueue 或 wait notify 配合循环条件；三个线程交替打印用 volatile 计数器配三把锁或一个 ReentrantLock 加三个条件；线程安全的计数器对比 AtomicLong 与 LongAdder，高并发写 LongAdder 更优；快速幂与矩阵快速幂处理指数级运算；手写 B 树插入分裂可以只讲思路；手写布隆过滤器重点在哈希函数个数与位数组长度的推导；手写令牌桶要处理懒生成令牌的时间差补偿；手写一致性哈希重点在虚拟节点与环查找；手写 JSON 解析器重点在状态机与转义处理。

## 操作系统要点：进程与内存

进程是资源分配的基本单位，线程是 CPU 调度的基本单位。进程上下文切换需要切换页表与内核栈，线程切换只切换寄存器与栈指针，代价更小。协程切换完全在用户态完成。]
- faithfulnessStatus: **PENDING**

### candidate-04

- question: redo log 与 binlog 有什么区别，两阶段提交如何保证一致？
- expectedEvidence: [redo log 是物理日志记录页修改，采用 WAL 机制先写日志再刷数据页，保证崩溃恢复；binlog 是逻辑日志用于主从复制和时间点恢复。两阶段提交先写 redo log 处于 prepare 状态，写 binlog 后再 commit，保证两份日志一致。]
- answer: ## Redo Log 与 Binlog 的区别及两阶段提交

根据检索到的知识库内容，Redo Log 与 Binlog 在性质、用途及实现机制上存在显著差异，具体对比如下：

- **Redo Log**：属于物理日志，记录页修改，采用 WAL 机制先写日志再刷数据页，其核心作用是保证崩溃恢复 [S1]。
- **Binlog**：属于逻辑日志，主要用途是用于主从复制和时间点恢复 [S1]。

在两阶段提交（Two-Phase Commit）过程中，MySQL 通过以下流程确保两份日志的一致性：

1. 先写 redo log 并使其处于 prepare 状态。
2. 接着写 binlog。
3. 最后执行 commit 操作。

这一机制确保了 redo log 与 binlog 两份日志最终保持一致 [S1]。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 5/24 个片段
- [S2] 知识库片段（知识库 1），第 2/24 个片段
- [S3] 知识库片段（知识库 1），第 13/24 个片段
- [S4] 知识库片段（知识库 1），第 15/24 个片段
- [S5] 知识库片段（知识库 1），第 10/24 个片段
- [S6] 知识库片段（知识库 1），第 14/24 个片段
- [S7] 知识库片段（知识库 1），第 9/24 个片段
- [S8] 知识库片段（知识库 1），第 12/24 个片段

- retrievedContext: [fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、undo log 保证原子性、锁加 MVCC 保证隔离性。四种隔离级别中，读未提交存在脏读，读已提交解决脏读但存在不可重复读，可重复读是 MySQL 默认级别并通过间隙锁在很大程度上避免幻读，串行化完全加锁。

MVCC 的实现依赖行记录隐藏列 trx_id 和 roll_pointer、undo log 版本链，以及 ReadView 的一致性视图判断。读已提交级别每次查询都生成新的 ReadView，可重复读级别只在第一次查询时生成。

redo log 是物理日志记录页修改，采用 WAL 机制先写日志再刷数据页，保证崩溃恢复；binlog 是逻辑日志用于主从复制和时间点恢复。两阶段提交先写 redo log 处于 prepare 状态，写 binlog 后再 commit，保证两份日志一致。

死锁排查依靠 `SHOW ENGINE INODB STATUS` 中的 LATEST DETECTED DEADLOCK 段。预防手段包括按相同顺序访问资源、小事务、给索引覆盖查询条件避免锁范围放大。

深分页的优化方案：延迟关联先用覆盖索引查出主键再回表，或者用游标方式记录上一页最大 ID 用 where id > lastId limit n。千万级大表建议归档或分表。

## Redis 进阶

Redis 集群方案有三种：主从复制提供读扩展但不自动容错；哨兵在主从基础上增加自动故障转移，哨兵之间通过 raft 选出领导者执行切换；Cluster 模式按 16384 个 hash slot 分片，节点间 gossip 协议通信，客户端智能定向。

Redis 的 zset 底层是 listpack 加 skiplist 的组合，元素较少时用 listpack，增多后转换为跳表。跳表插入删除只需要修改前后指针，比平衡树实现简单且范围查询友好。

大 key 指单个 key 的 value 过大或集合元素过多，删除大 key 会阻塞主线程，应该用 unlink 异步删除或 scan 分批处理。热 key 指单个 key 访问集中，可以用本地缓存扛读或多副本 key 分散。, IO 密集型任务建议线程数为 CPU 核数乘以二，或按 IO 等待比例用公式核数乘以（一加 IO 时间除以 CPU 时间）估算。

## MySQL 索引

InnoDB 的索引组织结构是 B+ 树，数据行本身存储在主键索引的叶子节点上，这种表称为索引组织表。二级索引的叶子节点存储主键值而不是行地址，因此通过二级索引查询完整行需要回表。

最左前缀原则要求联合索引只能按定义顺序从最左列开始匹配。索引下推是 MySQL 5.6 引入的优化，在存储引擎层先过滤联合索引中包含的条件下推列，减少回表次数。

## Redis 基础

Redis 的持久化方式包括 RDB 快照和 AOF 日志。RDB 是某一时刻的全量二进制快照，恢复快但可能丢失最后一次快照后的数据。AOF 记录每条写命令，通过 appendfsync 策略控制刷盘，策略有 always、everysec、no 三种，默认 everysec 表示每秒刷盘一次。

Redis 单线程处理命令请求，但 IO 读写和网络协议解析在 6.0 之后支持多线程。缓存穿透的常见解决方案是布隆过滤器和空值缓存；缓存击穿的解决方案是互斥锁和逻辑过期；缓存雪崩的解决方案是过期时间加随机偏移和多级缓存。

## Spring 核心

Spring Bean 的生命周期可以概括为：实例化、属性注入、初始化前处理、初始化（InitializingBean 的 afterPropertiesSet 或 init-method）、初始化后处理、使用、销毁。BeanPostProcessor 的 postProcessAfterInitialization 是 AOP 生成代理对象的常见时机。

Spring 事务失效的常见场景包括：同类内部方法调用绕过代理、方法不是 public、异常被 catch 吞掉、默认只回滚 RuntimeException 和 Error。解决办法分别是通过代理对象调用、改用编程式事务、显式回滚或配置 rollbackFor。

Spring Boot 自动装配依靠 `@EnableAutoConfiguration` 导入的自动配置类，配合 `@ConditionalOnClass`、`@ConditionalOnMissingBean` 等条件注解按需生效。自定义 Starter 的关键是把自动配置类注册到 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 文件中。

## 网络与协议

TCP 三次握手的目的是同步双方初始序列号并确认彼此收发能力。, 二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fencing token 防止过期后误写。

问：接口超时与重试的默认值？答：超时要小于调用方整体预算并留重试余量；重试只用于幂等接口，次数两到三次并加指数退避与抖动，避免重试风暴。

问：灰度发布怎么做？答：按流量比例、用户标签、地域或机器批次逐步放量，观察核心指标自动决定推进或回滚，灰度期间新老版本接口要兼容。

## 场景题清单：线上问题排查

CPU 100%：定位进程、定位线程、抓栈找热点。内存泄漏：对比多次堆快照的支配树增长。OOM 杀进程：区分堆内与堆外，检查容器内存限制与 JVM 参数配比。接口突然变慢：先看监控是全量还是局部，检查依赖服务、数据库慢查询、GC 停顿与线程池饱和度。消息堆积：先扩容消费、再查慢消费、必要时跳过可重放消息。缓存命中率暴跌：排查热 key 失效、批量过期与发布变更导致的 key 结构变化。

## 场景题清单：容量与预算

估算 QPS：日请求量除以 86400 再乘峰值系数，电商峰值系数一般取 3 到 10。数据库容量：单表超过五百万行考虑分表，单库 QPS 超过五千考虑读写分离或分库。带宽估算：平均响应体大小乘 QPS 得下行带宽，预留三成余量。成本优化顺序：缩容低负载服务、竞价实例跑离线任务、存储生命周期归档、按量转包年包月。

## 场景题清单：数据迁移, 本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWheel：时间轮算法实现高效定时任务。

## 反模式警示录

反模式清单：过度设计第一天就上微服务；缓存当数据库不设过期；接口不设分页全量拉取；异常捕获后不记录直接吞掉；日志里打印明文密码与完整报文；上线不灰度直接全量；数据库事务里调外部 HTTP 与 LLM；线程池无界队列导致 OOM；重试不带退避打垮下游；配置硬编码不进配置中心；无监控无告警裸奔上线；只做正向路径不做失败补偿；用 select 查全表再内存过滤；缓存 key 无版本号导致升级冲突；DTO 与 Entity 混用导致字段泄露。

## 手写代码题清单

手写题清单与要点：LRU 用哈希表加双向链表，get put 均 O(1)；生产者消费者用 BlockingQueue 或 wait notify 配合循环条件；三个线程交替打印用 volatile 计数器配三把锁或一个 ReentrantLock 加三个条件；线程安全的计数器对比 AtomicLong 与 LongAdder，高并发写 LongAdder 更优；快速幂与矩阵快速幂处理指数级运算；手写 B 树插入分裂可以只讲思路；手写布隆过滤器重点在哈希函数个数与位数组长度的推导；手写令牌桶要处理懒生成令牌的时间差补偿；手写一致性哈希重点在虚拟节点与环查找；手写 JSON 解析器重点在状态机与转义处理。

## 操作系统要点：进程与内存

进程是资源分配的基本单位，线程是 CPU 调度的基本单位。进程上下文切换需要切换页表与内核栈，线程切换只切换寄存器与栈指针，代价更小。协程切换完全在用户态完成。, 扫码登录流程：网页生成带唯一 token 的二维码并轮询，手机扫码后带 token 与用户身份请求确认接口，服务端绑定 token 与用户并把状态置为已确认，网页轮询到确认态后换取正式会话。分布式会话用 Redis 集中存储 session 或直接用 JWT 无状态化，JWT 的缺点是签发后无法主动吊销，需要配合黑名单或短有效期加刷新令牌。

## 系统设计：红包与抽奖

红包金额拆分用二倍均值法保证随机且剩余够分，抢红包用 Redis 列表预拆金额，lpop 原子弹出保证不超发。抽奖的中奖概率控制用整体概率法或别名算法，奖品库存扣减同样要原子操作。风控维度包括设备指纹、频次限制和黑名单。

## 微服务与网关

API 网关的职责是路由、鉴权、限流、熔断与灰度。Spring Cloud Gateway 基于谓词与过滤器链，限流过滤器对接 Redis 令牌桶。服务注册发现的心跳与剔除由注册中心完成，Nacos 同时支持配置中心且支持配置灰度发布。链路追踪通过 traceId 串联，跨进程用 HTTP 头或 MQ 属性透传。

## 配置与发布工程

配置中心的选择要点：环境隔离、灰度发布、变更审计与回滚速度。敏感配置要加密存储且密钥与密文分离保管。数据库变更走工单平台评审，大表加字段用 pt-osc 或 gh-ost 在线改表。代码回滚优先于修复，配置回滚优先于代码回滚。

## 测试与质量

单元测试的 FIRST 原则：快速、独立、可重复、自校验、及时。测试金字塔建议单元测试占比七成，接口集成测试两成，端到端一成。Mock 边界依赖而不是 Mock 被测逻辑本身。覆盖率看增量覆盖率更有意义，盲目追求全量覆盖率会导致脆弱测试。

## 性能优化方法论

性能优化的顺序：先测量再优化，先架构后代码，先热点后冷点。常用指标是 QPS、TPS、RT 分位值与错误率。压测要区分基准、容量与稳定性压测，稳定性压测以线上峰值 1.5 倍持续加压观察内存与连接泄漏。, 异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在堆外，避免堆内外拷贝但需要显式释放。零拷贝：sendfile 或 mmap 减少内核态到用户态的数据拷贝。协程：用户态调度的轻量执行单元。布隆过滤器：概率型集合，可能误报不漏报。一致性哈希：环状哈希空间的分片策略。Quorum：多数派读写，W 加 R 大于 N 保证一致性。Gossip：节点间流行病式信息传播协议。租约：带过期时间的授权，到期自动失效。fencing：用单调递增令牌防止旧持有者写入。退避抖动：重试间隔加随机量避免同步重试。熔断：失败率超阈值后快速失败一段时间。降级：牺牲非核心功能保住主链路。削峰：把瞬时流量转化为平稳处理。幂等：同一操作多次执行结果一致。影子库/影子表：压测流量与真实数据隔离的副本。旁路缓存：读缓存未命中回源并回填的缓存模式。缓存击穿：热 key 失效瞬间大量请求打到库。缓存穿透：查询不存在的数据缓存永不命中。缓存雪崩：大量 key 同时失效或缓存整体不可用。大 key：value 或集合元素过多的 key。热 key：访问集中于单个 key。冷热分离：热数据与历史数据分层存储。读写分离：写主库读从库。分库分表：水平拆分数据规模与写入压力。雪花算法：时间戳加机器号加序列号的趋势递增 ID。柔性事务：最终一致的分布式事务。TCC：try confirm cancel 三阶段业务补偿。Saga：长事务拆解为本地事务链加逆向补偿。, 例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映射为短码。发号策略有自增 ID 转 62 进制、哈希加冲突检测、预生成号段。自增方案简单但可被遍历，哈希方案长度固定。跳转依靠 301 或 302，301 永久重定向浏览器会缓存导致统计丢失，短链服务通常用 302 以保留点击埋点。高并发读用缓存扛，热点短码加本地缓存。数据量上来后按短码哈希分库分表。

## 系统设计：秒杀系统

秒秒系统的核心是限流、削峰、防超卖。流量入口做答题或验证码削峰，网关层令牌桶限流，商品库存预热进 Redis，用 Lua 脚本原子扣减，扣减成功再发 MQ 异步创建订单。防超卖的关键是库存判断与扣减的原子性，数据库层用 stock > 0 的条件更新兜底。前端按钮置灰、静态化详情页、CDN 分流读流量。

## 系统设计：Feed 流与排行榜

Feed 流的两种模式：推模式把内容写入每个粉丝收件箱，读快写放大；拉模式读时聚合，写轻读重。大 V 场景用推拉结合，普通用户推送、大 V 拉取。收件箱用 Redis list 或 zset 存储，滚动翻页用游标。排行榜用 zset 的 zadd zincrby zrevrange，同分按时间戳排序可以把 score 设计成分数乘以大常数加时间差。

## 系统设计：签到与积分

签到用 Redis 的 setbit 按月建 key，用户每天一个比特位，bitcount 统计当月签到天数，连续签到用位运算从今天往前逐位判断。积分账户要记账流水，每次变动插入流水表再更新余额，对账任务核对流水累计与余额一致。积分过期用延迟消息或定时扫描。

## 系统设计：扫码登录与分布式会话, 问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，using filesort 与 using temporary 需要优化。

问：慢查询治理第一步？答：开启慢日志定位语句，explain 确认执行计划，检查索引与统计信息，再考虑改写 SQL 或加缓存。

问：count 计数怎么优化？答：实时精确计数用计数表加原子更新；近似值用 explain 估算或统计表；大表全量 count 直接避免。

## 高频问题速查：Redis 篇

问：缓存与数据库一致性怎么做？答：主流是旁路缓存加先更新库再删缓存，配合延迟双删或订阅 binlog 的 canal 异步删除，极端一致场景加分布式锁串行化。

问：Redis 为什么快？答：内存操作、单线程无锁竞争、IO 多路复用 epoll、高效数据结构渐进式 rehash 与 listpack 编码。

问：持久化怎么选？答：纯缓存可关持久化；允许分钟级丢失用 RDB；要求秒级安全开 AOF everysec；4.0 之后混合持久化兼顾恢复速度与数据安全。

问：缓存预热与降级？答：预热是上线前把热点 key 提前写入；降级是故障时绕过缓存直接读库或返回默认值，降级开关要放配置中心。

## 高频问题速查：框架篇

问：Spring Bean 默认单例有并发问题吗？答：有，单例 bean 的可变成员变量会被并发共享，应保持无状态或用 ThreadLocal、并发容器。

问：@Transactional 什么时候失效？答：同类内部调用、非 public 方法、异常被吞、异常类型不匹配、多线程内调用，解法分别是走代理、编程式事务、显式回滚与 rollbackFor。

问：BeanFactory 与 ApplicationContext 区别？答：后者继承前者并增加资源加载、事件发布、国际化与自动后处理器注册，日常用的都是 ApplicationContext。

问：MyBatis 缓存级别？答：一级缓存 SqlSession 级默认开启，Spring 集成下每次请求新会话基本失效；]
- faithfulnessStatus: **PENDING**

### candidate-05

- question: 深分页能用哪两种优化方式？
- expectedEvidence: [深分页的优化方案：延迟关联先用覆盖索引查出主键再回表，或者用游标方式记录上一页最大 ID 用 where id > lastId limit n。千万级大表建议归档或分表。]
- answer: ## 深分页优化方案

根据知识库内容，深分页主要有以下两种优化方式：

1.  **延迟关联**
    先通过覆盖索引查询出主键，然后再进行回表操作。这种方式避免了在深分页时直接扫描大量无用数据行，减少 I/O 开销。

2.  **游标方式**
    记录上一页的最大 ID，使用 `where id > lastId limit n` 的方式进行查询。这种方式利用主键或有序索引的范围查询特性，避免了 `OFFSET` 带来的性能损耗。

> 注：对于千万级大表场景，除了上述优化外，还建议考虑归档或分表处理。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 5/24 个片段
- [S2] 知识库片段（知识库 1），第 11/24 个片段
- [S3] 知识库片段（知识库 1），第 9/24 个片段
- [S4] 知识库片段（知识库 1），第 12/24 个片段
- [S5] 知识库片段（知识库 1），第 21/24 个片段
- [S6] 知识库片段（知识库 1），第 8/24 个片段
- [S7] 知识库片段（知识库 1），第 20/24 个片段
- [S8] 知识库片段（知识库 1），第 13/24 个片段

- retrievedContext: [fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、undo log 保证原子性、锁加 MVCC 保证隔离性。四种隔离级别中，读未提交存在脏读，读已提交解决脏读但存在不可重复读，可重复读是 MySQL 默认级别并通过间隙锁在很大程度上避免幻读，串行化完全加锁。

MVCC 的实现依赖行记录隐藏列 trx_id 和 roll_pointer、undo log 版本链，以及 ReadView 的一致性视图判断。读已提交级别每次查询都生成新的 ReadView，可重复读级别只在第一次查询时生成。

redo log 是物理日志记录页修改，采用 WAL 机制先写日志再刷数据页，保证崩溃恢复；binlog 是逻辑日志用于主从复制和时间点恢复。两阶段提交先写 redo log 处于 prepare 状态，写 binlog 后再 commit，保证两份日志一致。

死锁排查依靠 `SHOW ENGINE INODB STATUS` 中的 LATEST DETECTED DEADLOCK 段。预防手段包括按相同顺序访问资源、小事务、给索引覆盖查询条件避免锁范围放大。

深分页的优化方案：延迟关联先用覆盖索引查出主键再回表，或者用游标方式记录上一页最大 ID 用 where id > lastId limit n。千万级大表建议归档或分表。

## Redis 进阶

Redis 集群方案有三种：主从复制提供读扩展但不自动容错；哨兵在主从基础上增加自动故障转移，哨兵之间通过 raft 选出领导者执行切换；Cluster 模式按 16384 个 hash slot 分片，节点间 gossip 协议通信，客户端智能定向。

Redis 的 zset 底层是 listpack 加 skiplist 的组合，元素较少时用 listpack，增多后转换为跳表。跳表插入删除只需要修改前后指针，比平衡树实现简单且范围查询友好。

大 key 指单个 key 的 value 过大或集合元素过多，删除大 key 会阻塞主线程，应该用 unlink 异步删除或 scan 分批处理。热 key 指单个 key 访问集中，可以用本地缓存扛读或多副本 key 分散。, 优化手段按层次分：架构层读写分离与水平拆分，缓存层多级缓存与预热，应用层异步化批处理与池化，代码层减少序列化与避免大对象拷贝。

## 安全与合规实践

接口安全包含鉴权、签名、时间戳与 nonce 防重放，敏感接口加二次验证。数据安全包含传输 TLS、存储加密与字段级脱敏，手机号展示中间四位打码。日志与告警里不得出现明文密钥与密码，密钥轮换要有灰度期与双读窗口。个人信息的采集与使用需要明示授权并支持删除导出。

## 职业发展与学习方法

技术深度与广度的平衡：以一个方向为主干深挖原理，再横向补充分布式与架构常识。学习源码的方法是带着问题读主线，先跑通再抠细节。写技术博客与做内部分享是检验理解的最好方式，能讲清楚的人才算真的懂。

## 高频问题速查：并发篇

问：线程安全的本质是什么？答：多线程访问共享可变状态时对读写操作做同步控制，或者直接消除共享状态（不可变对象、栈封闭、ThreadLocal）。

问：读写锁适用什么场景？答：读多写少且读操作耗时，用 ReentrantReadWriteLock 让读并发写互斥；写冲突激烈时用 StampedLock 的乐观读进一步减少开销。

问：线程池提交任务的方法区别？答：execute 无返回值，submit 返回 Future，invokeAll 批量等待，CompletableFuture.supplyAsync 支持回调编排不阻塞调用线程。

问：如何优雅关闭线程池？答：shutdown 拒绝新任务等待存量完成，awaitTermination 设置等待上限，shutdownNow 中断执行中任务并返回未执行队列，钩子脚本里按此顺序组合。

问：虚拟线程适用什么场景？答：高并发阻塞 IO 场景，JDK 21 正式发布，每请求一线程模型回归，CPU 密集任务无收益，且要警惕 pin 与 ThreadLocal 泄漏。

## 高频问题速查：数据库篇

问：为什么推荐自增主键？答：InnoDB 聚簇索引按主键有序，自增 ID 尾部插入避免页分裂；随机主键如 UUID 会导致写放大与碎片。, 例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映射为短码。发号策略有自增 ID 转 62 进制、哈希加冲突检测、预生成号段。自增方案简单但可被遍历，哈希方案长度固定。跳转依靠 301 或 302，301 永久重定向浏览器会缓存导致统计丢失，短链服务通常用 302 以保留点击埋点。高并发读用缓存扛，热点短码加本地缓存。数据量上来后按短码哈希分库分表。

## 系统设计：秒杀系统

秒秒系统的核心是限流、削峰、防超卖。流量入口做答题或验证码削峰，网关层令牌桶限流，商品库存预热进 Redis，用 Lua 脚本原子扣减，扣减成功再发 MQ 异步创建订单。防超卖的关键是库存判断与扣减的原子性，数据库层用 stock > 0 的条件更新兜底。前端按钮置灰、静态化详情页、CDN 分流读流量。

## 系统设计：Feed 流与排行榜

Feed 流的两种模式：推模式把内容写入每个粉丝收件箱，读快写放大；拉模式读时聚合，写轻读重。大 V 场景用推拉结合，普通用户推送、大 V 拉取。收件箱用 Redis list 或 zset 存储，滚动翻页用游标。排行榜用 zset 的 zadd zincrby zrevrange，同分按时间戳排序可以把 score 设计成分数乘以大常数加时间差。

## 系统设计：签到与积分

签到用 Redis 的 setbit 按月建 key，用户每天一个比特位，bitcount 统计当月签到天数，连续签到用位运算从今天往前逐位判断。积分账户要记账流水，每次变动插入流水表再更新余额，对账任务核对流水累计与余额一致。积分过期用延迟消息或定时扫描。

## 系统设计：扫码登录与分布式会话, 问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，using filesort 与 using temporary 需要优化。

问：慢查询治理第一步？答：开启慢日志定位语句，explain 确认执行计划，检查索引与统计信息，再考虑改写 SQL 或加缓存。

问：count 计数怎么优化？答：实时精确计数用计数表加原子更新；近似值用 explain 估算或统计表；大表全量 count 直接避免。

## 高频问题速查：Redis 篇

问：缓存与数据库一致性怎么做？答：主流是旁路缓存加先更新库再删缓存，配合延迟双删或订阅 binlog 的 canal 异步删除，极端一致场景加分布式锁串行化。

问：Redis 为什么快？答：内存操作、单线程无锁竞争、IO 多路复用 epoll、高效数据结构渐进式 rehash 与 listpack 编码。

问：持久化怎么选？答：纯缓存可关持久化；允许分钟级丢失用 RDB；要求秒级安全开 AOF everysec；4.0 之后混合持久化兼顾恢复速度与数据安全。

问：缓存预热与降级？答：预热是上线前把热点 key 提前写入；降级是故障时绕过缓存直接读库或返回默认值，降级开关要放配置中心。

## 高频问题速查：框架篇

问：Spring Bean 默认单例有并发问题吗？答：有，单例 bean 的可变成员变量会被并发共享，应保持无状态或用 ThreadLocal、并发容器。

问：@Transactional 什么时候失效？答：同类内部调用、非 public 方法、异常被吞、异常类型不匹配、多线程内调用，解法分别是走代理、编程式事务、显式回滚与 rollbackFor。

问：BeanFactory 与 ApplicationContext 区别？答：后者继承前者并增加资源加载、事件发布、国际化与自动后处理器注册，日常用的都是 ApplicationContext。

问：MyBatis 缓存级别？答：一级缓存 SqlSession 级默认开启，Spring 集成下每次请求新会话基本失效；, 入度表加队列，判环同法。

## 系统设计追问清单

设计 IM 系统：连接层网关集群、消息投递的可靠性与顺序性、离线消息拉取、已读回执扇出控制。设计评论系统：数据模型两级评论、热评论缓存、审核链路异步化。设计 点赞系统：计数与用户关系分开存、批量聚合落库、防刷限频。设计搜索建议：前缀树加热门候选、拼音与纠错扩展。设计文件存储：分片上传断点续传、秒传靠内容哈希、CDN 分发与防盗链。设计开放平台：应用鉴权签名、配额限流、回调重试与幂等、审计日志。

## 面试复盘方法论

每次面试后 24 小时内复盘：记录被问倒的题、回答含糊的题、面试官追问链条。追问链条反映岗位的真实痛点，优先补齐。把复盘沉淀成题库与笔记，下一轮面试前只看自己的错题本。拿到 offer 后也要复盘终面问题，那是入职后的工作重点预告。

## 数据库真题：索引与优化

问：什么情况下索引失效？答：对索引列做函数或运算、隐式类型转换、前导模糊匹配 like 百分号开头、or 两侧存在无索引列、优化器评估回表成本高于全表扫描。

问：force index 什么时候用？答：统计信息偏差导致执行计划选错时的应急手段，长期方案是修正统计信息或改写 SQL，索引提示要写注释说明原因与清理时间。

问：在线加索引会锁表吗？答：MySQL 5.6 之后 DDL 支持 online，加索引期间允许并发 DML，短暂阻塞发生在开始与结束元数据锁阶段，大表仍建议低峰执行。

问：唯一索引与普通索引的写入差异？答：唯一索引需要检查冲突，change buffer 对唯一索引不可用，写多读少场景普通索引加业务校验的组合吞吐更好。

问：自增主键用完了怎么办？答：int 上限约 21 亿，提前规划迁移到 bigint，分库分表场景在位段设计时预留类型升级路径。

## 中间件运维问答

问：网关 499 日志说明什么？, SQL 注入的防线是预编译参数绑定，MyBatis 中 # 是占位符、$ 是拼接，$ 只允许用于受控白名单列名。XSS 的防线是输出转义，CSP 作为二层防御。敏感日志输出前必须脱敏。

## 算法基础：数据结构选型

B 树的每个节点既存键也存数据且所有节点都可以参与查询；B+ 树非叶子节点只存键，数据全部在叶子节点且叶子间有链表相连，范围查询更友好。数据库索引和文件系统普遍选择 B+ 树。红黑树是近似平衡二叉搜索树，通过颜色约束保证最长路径不超过最短路径两倍，TreeMap 与 HashMap 的树化桶都用它。

跳表通过多层稀疏链表实现 O(log n) 查找，插入删除只需改指针，Redis 的 zset 和 LevelDB 的 memtable 都用它。布隆过滤器用多个哈希函数和位数组判断元素可能存在或一定不存在，有误判率但无漏判，适合缓存穿透防护与海量数据去重，标准实现不支持删除，计数布隆过滤器可以。

位图用比特位数组标记元素存在性，一亿整数去重只需约 12MB，适合签到、活跃用户统计。RoaringBitmap 把位图分块压缩，是大数据引擎位图索引的通用方案。

LRU 缓存可以用 LinkedHashMap 或手写哈希表加双向链表，get 和 put 都是 O(1)。LFU 按访问频次淘汰，实现上用频次桶加双向链表。

## 算法基础：排序与查找

稳定排序有冒泡、插入、归并、基数；不稳定的有选择、快排、希尔、堆排。工程上 Array.sort 对基本类型用双轴快排，对象用 TimSort。TopK 问题用容量为 K 的小顶堆或快速选择算法，海量数据 TopK 用分治加归并。

二分查找的关键是循环不变量与边界：左闭右开写法中 while left < right，mid 比较后收缩。旋转数组、山脉数组、第一个大于等于目标的下标都是二分的变形，时间复杂度都是 O(log n)。

## 算法基础：海量数据题套路

海量数据题的五板斧：哈希取模分片、分冶归并、位图、堆、外排序。, 答：SqlNode 树在解析期构建，运行期按参数求值拼接，where 与 set 节点负责修剪前导逗号与连接符。

问：批量插入怎么做最快？答：foreach 拼多值 insert 受 SQL 长度与参数上限约束，分批五百到一千条，或用 rewriteBatchedStatements 的 JDBC 批处理。

问：懒加载的实现？答：代理对象在访问属性时触发附加查询，fetchType 按需配置，注意 N 加一问题用 resultMap 嵌套查询或 join 一次性取。

## 运维部署问答

问：JVM 容器参数怎么配？答：用 -XX:MaxRAMPercentage 按容器内存百分比配置，堆外内存与线程栈预留三成，Java 10 加上 UseContainerSupport 自动感知 cgroup 限制。

问：滚动发布与蓝绿发布的取舍？答：滚动省资源但新老共存时间长需要双向兼容；蓝绿切流快回滚快但双倍资源；数据库结构变更都要向后兼容先行。

问：健康检查怎么分级？答：liveness 判断进程要不要重启，readiness 判断要不要接流量，两者分离避免抖动放大；依赖服务的健康不应计入自身 liveness 防止级联重启。

问：日志采集链路？答：应用输出 JSON 到 stdout 与文件，Filebeat 或 Vector 采集到 Kafka，消费进 Loki 或 ES，告警规则基于日志关键字与频次。

## 数据结构真题演练

题一：设计浏览器前进后退。用两个栈，前进压入另一个栈，后退从历史栈弹出。题二：O(1) 时间插入删除与等概率随机取元素。数组加哈希表，删除时与末尾交换再 pop。题三：滑动窗口最大值。单调递减双端队列，队头即窗口最大值。题四：括号匹配与最长有效括号。栈记录下标或两次扫描计数。题五：LRU 与 LFU 的对比实现。题六：判断链表有环与环入口。快慢指针相遇后一指针回头同速走，再相遇即入口，可数学证明。题七：合并 k 个有序链表。小顶堆或分治两两合并。题八：二叉树序列化。前序加空节点占位或层序。题九：岛屿数量与最大面积。网格 floodfill 深搜或并查集。题十：课程表拓扑排序。, 二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fencing token 防止过期后误写。

问：接口超时与重试的默认值？答：超时要小于调用方整体预算并留重试余量；重试只用于幂等接口，次数两到三次并加指数退避与抖动，避免重试风暴。

问：灰度发布怎么做？答：按流量比例、用户标签、地域或机器批次逐步放量，观察核心指标自动决定推进或回滚，灰度期间新老版本接口要兼容。

## 场景题清单：线上问题排查

CPU 100%：定位进程、定位线程、抓栈找热点。内存泄漏：对比多次堆快照的支配树增长。OOM 杀进程：区分堆内与堆外，检查容器内存限制与 JVM 参数配比。接口突然变慢：先看监控是全量还是局部，检查依赖服务、数据库慢查询、GC 停顿与线程池饱和度。消息堆积：先扩容消费、再查慢消费、必要时跳过可重放消息。缓存命中率暴跌：排查热 key 失效、批量过期与发布变更导致的 key 结构变化。

## 场景题清单：容量与预算

估算 QPS：日请求量除以 86400 再乘峰值系数，电商峰值系数一般取 3 到 10。数据库容量：单表超过五百万行考虑分表，单库 QPS 超过五千考虑读写分离或分库。带宽估算：平均响应体大小乘 QPS 得下行带宽，预留三成余量。成本优化顺序：缩容低负载服务、竞价实例跑离线任务、存储生命周期归档、按量转包年包月。

## 场景题清单：数据迁移]
- faithfulnessStatus: **PENDING**

### candidate-06

- question: zset 元素变多后使用什么结构，这种结构有什么优势？
- expectedEvidence: [Redis 的 zset 底层是 listpack 加 skiplist 的组合，元素较少时用 listpack，增多后转换为跳表。跳表插入删除只需要修改前后指针，比平衡树实现简单且范围查询友好。]
- answer: ## Redis ZSet 数据结构与优势

根据知识库内容，Redis 的 ZSet 底层是 listpack 加 skiplist 的组合。当元素较少时使用 listpack，而**元素增多后会转换为跳表** [S4]。

跳表结构具有以下主要优势：

- **查找效率高**：通过多层稀疏链表实现 O(log n) 查找 [S1]。
- **操作简便**：插入和删除操作只需要修改前后指针 [S1][S4]。
- **范围查询友好**：跳表结构使得范围查询更加友好 [S4]。
- **实现简单**：相比平衡树，跳表的实现更为简单 [S4]。

> 注：以上信息基于知识库片段 [S1] 和 [S4] 的综合整理。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 8/24 个片段
- [S2] 知识库片段（知识库 1），第 9/24 个片段
- [S3] 知识库片段（知识库 1），第 24/24 个片段
- [S4] 知识库片段（知识库 1），第 5/24 个片段
- [S5] 知识库片段（知识库 1），第 20/24 个片段
- [S6] 知识库片段（知识库 1），第 1/24 个片段
- [S7] 知识库片段（知识库 1），第 2/24 个片段
- [S8] 知识库片段（知识库 1），第 3/24 个片段

- retrievedContext: [SQL 注入的防线是预编译参数绑定，MyBatis 中 # 是占位符、$ 是拼接，$ 只允许用于受控白名单列名。XSS 的防线是输出转义，CSP 作为二层防御。敏感日志输出前必须脱敏。

## 算法基础：数据结构选型

B 树的每个节点既存键也存数据且所有节点都可以参与查询；B+ 树非叶子节点只存键，数据全部在叶子节点且叶子间有链表相连，范围查询更友好。数据库索引和文件系统普遍选择 B+ 树。红黑树是近似平衡二叉搜索树，通过颜色约束保证最长路径不超过最短路径两倍，TreeMap 与 HashMap 的树化桶都用它。

跳表通过多层稀疏链表实现 O(log n) 查找，插入删除只需改指针，Redis 的 zset 和 LevelDB 的 memtable 都用它。布隆过滤器用多个哈希函数和位数组判断元素可能存在或一定不存在，有误判率但无漏判，适合缓存穿透防护与海量数据去重，标准实现不支持删除，计数布隆过滤器可以。

位图用比特位数组标记元素存在性，一亿整数去重只需约 12MB，适合签到、活跃用户统计。RoaringBitmap 把位图分块压缩，是大数据引擎位图索引的通用方案。

LRU 缓存可以用 LinkedHashMap 或手写哈希表加双向链表，get 和 put 都是 O(1)。LFU 按访问频次淘汰，实现上用频次桶加双向链表。

## 算法基础：排序与查找

稳定排序有冒泡、插入、归并、基数；不稳定的有选择、快排、希尔、堆排。工程上 Array.sort 对基本类型用双轴快排，对象用 TimSort。TopK 问题用容量为 K 的小顶堆或快速选择算法，海量数据 TopK 用分治加归并。

二分查找的关键是循环不变量与边界：左闭右开写法中 while left < right，mid 比较后收缩。旋转数组、山脉数组、第一个大于等于目标的下标都是二分的变形，时间复杂度都是 O(log n)。

## 算法基础：海量数据题套路

海量数据题的五板斧：哈希取模分片、分冶归并、位图、堆、外排序。, 例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映射为短码。发号策略有自增 ID 转 62 进制、哈希加冲突检测、预生成号段。自增方案简单但可被遍历，哈希方案长度固定。跳转依靠 301 或 302，301 永久重定向浏览器会缓存导致统计丢失，短链服务通常用 302 以保留点击埋点。高并发读用缓存扛，热点短码加本地缓存。数据量上来后按短码哈希分库分表。

## 系统设计：秒杀系统

秒秒系统的核心是限流、削峰、防超卖。流量入口做答题或验证码削峰，网关层令牌桶限流，商品库存预热进 Redis，用 Lua 脚本原子扣减，扣减成功再发 MQ 异步创建订单。防超卖的关键是库存判断与扣减的原子性，数据库层用 stock > 0 的条件更新兜底。前端按钮置灰、静态化详情页、CDN 分流读流量。

## 系统设计：Feed 流与排行榜

Feed 流的两种模式：推模式把内容写入每个粉丝收件箱，读快写放大；拉模式读时聚合，写轻读重。大 V 场景用推拉结合，普通用户推送、大 V 拉取。收件箱用 Redis list 或 zset 存储，滚动翻页用游标。排行榜用 zset 的 zadd zincrby zrevrange，同分按时间戳排序可以把 score 设计成分数乘以大常数加时间差。

## 系统设计：签到与积分

签到用 Redis 的 setbit 按月建 key，用户每天一个比特位，bitcount 统计当月签到天数，连续签到用位运算从今天往前逐位判断。积分账户要记账流水，每次变动插入流水表再更新余额，对账任务核对流水累计与余额一致。积分过期用延迟消息或定时扫描。

## 系统设计：扫码登录与分布式会话, 只满足链表长度而容量不足时优先扩容而不是树化。树化后退化的条件是红黑树节点数收缩到 6 时退化回链表，两个阈值差用于抑制在边界附近反复转换的抖动。

集合选型的实践建议：默认 ArrayList 与 HashMap，需要有序用 LinkedHashMap，需要排序用 TreeMap 或 PriorityQueue，并发场景用 CopyOnWriteArrayList 与 ConcurrentHashMap，队列用 ArrayDeque 与 LinkedBlockingQueue。禁止在循环里对集合做结构性修改，禁止把集合当参数到处传可变引用。

## JVM 生产实践

对象进入老年代的两条路径：大对象直接进入老年代，可通过 `-XX:PretenureSizeThreshold` 控制阈值，避免大对象在新生代来回复制；普通对象经历多次 Minor GC 仍存活则通过年龄晋升机制进入老年代，默认晋升年龄是 15，可通过 `-XX:MaxTenuringThreshold` 调整。

堆参数实践：初始堆与最大堆设成一样避免动态扩容抖动；选择 G1 时 Region 大小按大对象体积评估；容器环境用百分比参数；任何 JVM 参数变更都要附带 GC 日志对比数据。, fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、undo log 保证原子性、锁加 MVCC 保证隔离性。四种隔离级别中，读未提交存在脏读，读已提交解决脏读但存在不可重复读，可重复读是 MySQL 默认级别并通过间隙锁在很大程度上避免幻读，串行化完全加锁。

MVCC 的实现依赖行记录隐藏列 trx_id 和 roll_pointer、undo log 版本链，以及 ReadView 的一致性视图判断。读已提交级别每次查询都生成新的 ReadView，可重复读级别只在第一次查询时生成。

redo log 是物理日志记录页修改，采用 WAL 机制先写日志再刷数据页，保证崩溃恢复；binlog 是逻辑日志用于主从复制和时间点恢复。两阶段提交先写 redo log 处于 prepare 状态，写 binlog 后再 commit，保证两份日志一致。

死锁排查依靠 `SHOW ENGINE INODB STATUS` 中的 LATEST DETECTED DEADLOCK 段。预防手段包括按相同顺序访问资源、小事务、给索引覆盖查询条件避免锁范围放大。

深分页的优化方案：延迟关联先用覆盖索引查出主键再回表，或者用游标方式记录上一页最大 ID 用 where id > lastId limit n。千万级大表建议归档或分表。

## Redis 进阶

Redis 集群方案有三种：主从复制提供读扩展但不自动容错；哨兵在主从基础上增加自动故障转移，哨兵之间通过 raft 选出领导者执行切换；Cluster 模式按 16384 个 hash slot 分片，节点间 gossip 协议通信，客户端智能定向。

Redis 的 zset 底层是 listpack 加 skiplist 的组合，元素较少时用 listpack，增多后转换为跳表。跳表插入删除只需要修改前后指针，比平衡树实现简单且范围查询友好。

大 key 指单个 key 的 value 过大或集合元素过多，删除大 key 会阻塞主线程，应该用 unlink 异步删除或 scan 分批处理。热 key 指单个 key 访问集中，可以用本地缓存扛读或多副本 key 分散。, 答：SqlNode 树在解析期构建，运行期按参数求值拼接，where 与 set 节点负责修剪前导逗号与连接符。

问：批量插入怎么做最快？答：foreach 拼多值 insert 受 SQL 长度与参数上限约束，分批五百到一千条，或用 rewriteBatchedStatements 的 JDBC 批处理。

问：懒加载的实现？答：代理对象在访问属性时触发附加查询，fetchType 按需配置，注意 N 加一问题用 resultMap 嵌套查询或 join 一次性取。

## 运维部署问答

问：JVM 容器参数怎么配？答：用 -XX:MaxRAMPercentage 按容器内存百分比配置，堆外内存与线程栈预留三成，Java 10 加上 UseContainerSupport 自动感知 cgroup 限制。

问：滚动发布与蓝绿发布的取舍？答：滚动省资源但新老共存时间长需要双向兼容；蓝绿切流快回滚快但双倍资源；数据库结构变更都要向后兼容先行。

问：健康检查怎么分级？答：liveness 判断进程要不要重启，readiness 判断要不要接流量，两者分离避免抖动放大；依赖服务的健康不应计入自身 liveness 防止级联重启。

问：日志采集链路？答：应用输出 JSON 到 stdout 与文件，Filebeat 或 Vector 采集到 Kafka，消费进 Loki 或 ES，告警规则基于日志关键字与频次。

## 数据结构真题演练

题一：设计浏览器前进后退。用两个栈，前进压入另一个栈，后退从历史栈弹出。题二：O(1) 时间插入删除与等概率随机取元素。数组加哈希表，删除时与末尾交换再 pop。题三：滑动窗口最大值。单调递减双端队列，队头即窗口最大值。题四：括号匹配与最长有效括号。栈记录下标或两次扫描计数。题五：LRU 与 LFU 的对比实现。题六：判断链表有环与环入口。快慢指针相遇后一指针回头同速走，再相遇即入口，可数学证明。题七：合并 k 个有序链表。小顶堆或分治两两合并。题八：二叉树序列化。前序加空节点占位或层序。题九：岛屿数量与最大面积。网格 floodfill 深搜或并查集。题十：课程表拓扑排序。, # Java 后端核心知识手册（测评专用）

本文档为 RAG 测评人工编写的虚构知识库，内容与任何真实项目无关。

## JVM 垃圾回收

JVM 垃圾回收器的发展经历了 Serial、Parallel、CMS、G1、ZGC 几代。G1 回收器把堆划分为多个等大的 Region，默认期望停顿目标是 200 毫秒。ZGC 是面向低延迟的回收器，停顿时间不超过 1 毫秒，支持 TB 级堆。

垃圾回收的判断使用可达性分析算法，从 GC Roots 出发不可达的对象可以被回收。GC Roots 包括虚拟机栈中引用的对象、方法区中类静态属性引用的对象、本地方法栈中 JNI 引用的对象。

对象分配优先在新生代 Eden 区进行，Eden 不足时触发 Minor GC。对象分配优先在新生代 Eden 区进行，Eden 不足时触发 Minor GC；晋升路径的阈值控制见后文 JVM 生产实践章节。

## HashMap 与 ConcurrentHashMap

HashMap 在 JDK 8 之后的底层结构是数组加链表加红黑树，链表与红黑树之间的转换条件见后文集合生产实践章节。

HashMap 的容量总是 2 的整数次幂，这样 hash 值对容量取模可以转化为位运算 `(n - 1) & hash`。默认初始容量是 16，负载因子是 0.75，元素数量超过容量乘以负载因子时触发扩容，扩容为原来的两倍。

ConcurrentHashMap 在 JDK 8 中放弃了分段锁，改用 CAS 加 synchronized 锁住单个桶的头节点。size 统计使用 baseCount 加 CounterCell 分散计数的方式实现。

## 线程池

线程池的核心参数一共有七个：corePoolSize、maximumPoolSize、keepAliveTime、unit、workQueue、threadFactory、handler。任务提交后，线程数小于 corePoolSize 时直接创建核心线程；核心线程满后任务进入工作队列；队列满后创建非核心线程直至 maximumPoolSize；再满则触发拒绝策略。

内置的四种拒绝策略分别是：AbortPolicy 抛出异常、CallerRunsPolicy 由提交线程执行、DiscardPolicy 静默丢弃、DiscardOldestPolicy 丢弃队首最老任务。拒绝策略的选择属于生产实践问题，后文线程池生产实践章节再展开。

线程池的线程数配置没有万能公式。CPU 密集型任务建议线程数等于 CPU 核数加一；, IO 密集型任务建议线程数为 CPU 核数乘以二，或按 IO 等待比例用公式核数乘以（一加 IO 时间除以 CPU 时间）估算。

## MySQL 索引

InnoDB 的索引组织结构是 B+ 树，数据行本身存储在主键索引的叶子节点上，这种表称为索引组织表。二级索引的叶子节点存储主键值而不是行地址，因此通过二级索引查询完整行需要回表。

最左前缀原则要求联合索引只能按定义顺序从最左列开始匹配。索引下推是 MySQL 5.6 引入的优化，在存储引擎层先过滤联合索引中包含的条件下推列，减少回表次数。

## Redis 基础

Redis 的持久化方式包括 RDB 快照和 AOF 日志。RDB 是某一时刻的全量二进制快照，恢复快但可能丢失最后一次快照后的数据。AOF 记录每条写命令，通过 appendfsync 策略控制刷盘，策略有 always、everysec、no 三种，默认 everysec 表示每秒刷盘一次。

Redis 单线程处理命令请求，但 IO 读写和网络协议解析在 6.0 之后支持多线程。缓存穿透的常见解决方案是布隆过滤器和空值缓存；缓存击穿的解决方案是互斥锁和逻辑过期；缓存雪崩的解决方案是过期时间加随机偏移和多级缓存。

## Spring 核心

Spring Bean 的生命周期可以概括为：实例化、属性注入、初始化前处理、初始化（InitializingBean 的 afterPropertiesSet 或 init-method）、初始化后处理、使用、销毁。BeanPostProcessor 的 postProcessAfterInitialization 是 AOP 生成代理对象的常见时机。

Spring 事务失效的常见场景包括：同类内部方法调用绕过代理、方法不是 public、异常被 catch 吞掉、默认只回滚 RuntimeException 和 Error。解决办法分别是通过代理对象调用、改用编程式事务、显式回滚或配置 rollbackFor。

Spring Boot 自动装配依靠 `@EnableAutoConfiguration` 导入的自动配置类，配合 `@ConditionalOnClass`、`@ConditionalOnMissingBean` 等条件注解按需生效。自定义 Starter 的关键是把自动配置类注册到 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 文件中。

## 网络与协议

TCP 三次握手的目的是同步双方初始序列号并确认彼此收发能力。, TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分布式基础

CAP 定理指出分布式系统在一致性、可用性、分区容错性三者中最多同时满足两个。网络分区不可避免，因此实际的取舍是在 CP 和 AP 之间。ZooKeeper 偏向 CP，Eureka 偏向 AP。

分布式锁的常见实现有基于 Redis 的 SET NX EX 和基于 ZooKeeper 的临时顺序节点。Redis 分布式锁的续期问题可以用看门狗机制解决，RedLock 算法因为时钟漂移等问题存在争议，多数业务场景用单实例锁加 fencing token 即可。

## Java 并发：锁与同步

synchronized 修饰实例方法锁的是当前对象，修饰静态方法锁的是类的 Class 对象，修饰代码块可以指定任意对象。JDK 6 之后 synchronized 引入了偏向锁、轻量级锁和重量级锁的升级过程，锁升级的方向不可逆。锁信息存储在对象头的 Mark Word 中。

volatile 关键字有两个语义：保证可见性和禁止指令重排序。禁止重排序是通过内存屏障实现的。经典的 double-checked locking 单例模式中，实例字段必须用 volatile 修饰，防止对象初始化指令重排后其他线程拿到半初始化对象。

AQS 是 J.U.C 的核心框架，内部维护一个 volatile int state 和一个 CLH 变体的双向队列。ReentrantLock 的公平锁通过队列先来后到获取锁，非公平锁允许新线程直接抢锁。独占模式的核心方法是 acquire 和 release，共享模式的核心方法是 acquireShared 和 releaseShared。

ThreadLocal 为每个线程维护独立的变量副本，底层是 Thread 对象里的 ThreadLocalMap，key 是 ThreadLocal 的弱引用，value 是强引用。如果线程池线程长期存活且忘记调用 remove，value 无法回收就会内存泄漏。父线程的 ThreadLocal 值传递给子线程需要 InheritableThreadLocal 或阿里开源的 TransmittableThreadLocal。]
- faithfulnessStatus: **PENDING**

### candidate-07

- question: 删除很大的 Redis key 为什么有风险？怎么处理？
- expectedEvidence: [大 key 指单个 key 的 value 过大或集合元素过多，删除大 key 会阻塞主线程，应该用 unlink 异步删除或 scan 分批处理。热 key 指单个 key 访问集中，可以用本地缓存扛读或多副本 key 分散。]
- answer: ## Redis 大 Key 删除风险与处理方案

### 风险原因
根据知识库内容，大 Key 是指单个 key 的 value 过大或集合元素过多的情况。删除大 Key 的主要风险在于**会阻塞主线程**[S1]。

### 处理方案
为了避免阻塞主线程，知识库建议采用以下处理方式：
- 使用 `unlink` 命令进行异步删除
- 使用 `scan` 命令进行分批处理

以上方案旨在解决因大 Key 删除导致的性能问题，确保服务稳定性 [S1]。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 5/24 个片段
- [S2] 知识库片段（知识库 1），第 13/24 个片段
- [S3] 知识库片段（知识库 1），第 9/24 个片段
- [S4] 知识库片段（知识库 1），第 8/24 个片段
- [S5] 知识库片段（知识库 1），第 2/24 个片段
- [S6] 知识库片段（知识库 1），第 12/24 个片段
- [S7] 知识库片段（知识库 1），第 18/24 个片段
- [S8] 知识库片段（知识库 1），第 11/24 个片段

- retrievedContext: [fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、undo log 保证原子性、锁加 MVCC 保证隔离性。四种隔离级别中，读未提交存在脏读，读已提交解决脏读但存在不可重复读，可重复读是 MySQL 默认级别并通过间隙锁在很大程度上避免幻读，串行化完全加锁。

MVCC 的实现依赖行记录隐藏列 trx_id 和 roll_pointer、undo log 版本链，以及 ReadView 的一致性视图判断。读已提交级别每次查询都生成新的 ReadView，可重复读级别只在第一次查询时生成。

redo log 是物理日志记录页修改，采用 WAL 机制先写日志再刷数据页，保证崩溃恢复；binlog 是逻辑日志用于主从复制和时间点恢复。两阶段提交先写 redo log 处于 prepare 状态，写 binlog 后再 commit，保证两份日志一致。

死锁排查依靠 `SHOW ENGINE INODB STATUS` 中的 LATEST DETECTED DEADLOCK 段。预防手段包括按相同顺序访问资源、小事务、给索引覆盖查询条件避免锁范围放大。

深分页的优化方案：延迟关联先用覆盖索引查出主键再回表，或者用游标方式记录上一页最大 ID 用 where id > lastId limit n。千万级大表建议归档或分表。

## Redis 进阶

Redis 集群方案有三种：主从复制提供读扩展但不自动容错；哨兵在主从基础上增加自动故障转移，哨兵之间通过 raft 选出领导者执行切换；Cluster 模式按 16384 个 hash slot 分片，节点间 gossip 协议通信，客户端智能定向。

Redis 的 zset 底层是 listpack 加 skiplist 的组合，元素较少时用 listpack，增多后转换为跳表。跳表插入删除只需要修改前后指针，比平衡树实现简单且范围查询友好。

大 key 指单个 key 的 value 过大或集合元素过多，删除大 key 会阻塞主线程，应该用 unlink 异步删除或 scan 分批处理。热 key 指单个 key 访问集中，可以用本地缓存扛读或多副本 key 分散。, 二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fencing token 防止过期后误写。

问：接口超时与重试的默认值？答：超时要小于调用方整体预算并留重试余量；重试只用于幂等接口，次数两到三次并加指数退避与抖动，避免重试风暴。

问：灰度发布怎么做？答：按流量比例、用户标签、地域或机器批次逐步放量，观察核心指标自动决定推进或回滚，灰度期间新老版本接口要兼容。

## 场景题清单：线上问题排查

CPU 100%：定位进程、定位线程、抓栈找热点。内存泄漏：对比多次堆快照的支配树增长。OOM 杀进程：区分堆内与堆外，检查容器内存限制与 JVM 参数配比。接口突然变慢：先看监控是全量还是局部，检查依赖服务、数据库慢查询、GC 停顿与线程池饱和度。消息堆积：先扩容消费、再查慢消费、必要时跳过可重放消息。缓存命中率暴跌：排查热 key 失效、批量过期与发布变更导致的 key 结构变化。

## 场景题清单：容量与预算

估算 QPS：日请求量除以 86400 再乘峰值系数，电商峰值系数一般取 3 到 10。数据库容量：单表超过五百万行考虑分表，单库 QPS 超过五千考虑读写分离或分库。带宽估算：平均响应体大小乘 QPS 得下行带宽，预留三成余量。成本优化顺序：缩容低负载服务、竞价实例跑离线任务、存储生命周期归档、按量转包年包月。

## 场景题清单：数据迁移, 例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映射为短码。发号策略有自增 ID 转 62 进制、哈希加冲突检测、预生成号段。自增方案简单但可被遍历，哈希方案长度固定。跳转依靠 301 或 302，301 永久重定向浏览器会缓存导致统计丢失，短链服务通常用 302 以保留点击埋点。高并发读用缓存扛，热点短码加本地缓存。数据量上来后按短码哈希分库分表。

## 系统设计：秒杀系统

秒秒系统的核心是限流、削峰、防超卖。流量入口做答题或验证码削峰，网关层令牌桶限流，商品库存预热进 Redis，用 Lua 脚本原子扣减，扣减成功再发 MQ 异步创建订单。防超卖的关键是库存判断与扣减的原子性，数据库层用 stock > 0 的条件更新兜底。前端按钮置灰、静态化详情页、CDN 分流读流量。

## 系统设计：Feed 流与排行榜

Feed 流的两种模式：推模式把内容写入每个粉丝收件箱，读快写放大；拉模式读时聚合，写轻读重。大 V 场景用推拉结合，普通用户推送、大 V 拉取。收件箱用 Redis list 或 zset 存储，滚动翻页用游标。排行榜用 zset 的 zadd zincrby zrevrange，同分按时间戳排序可以把 score 设计成分数乘以大常数加时间差。

## 系统设计：签到与积分

签到用 Redis 的 setbit 按月建 key，用户每天一个比特位，bitcount 统计当月签到天数，连续签到用位运算从今天往前逐位判断。积分账户要记账流水，每次变动插入流水表再更新余额，对账任务核对流水累计与余额一致。积分过期用延迟消息或定时扫描。

## 系统设计：扫码登录与分布式会话, SQL 注入的防线是预编译参数绑定，MyBatis 中 # 是占位符、$ 是拼接，$ 只允许用于受控白名单列名。XSS 的防线是输出转义，CSP 作为二层防御。敏感日志输出前必须脱敏。

## 算法基础：数据结构选型

B 树的每个节点既存键也存数据且所有节点都可以参与查询；B+ 树非叶子节点只存键，数据全部在叶子节点且叶子间有链表相连，范围查询更友好。数据库索引和文件系统普遍选择 B+ 树。红黑树是近似平衡二叉搜索树，通过颜色约束保证最长路径不超过最短路径两倍，TreeMap 与 HashMap 的树化桶都用它。

跳表通过多层稀疏链表实现 O(log n) 查找，插入删除只需改指针，Redis 的 zset 和 LevelDB 的 memtable 都用它。布隆过滤器用多个哈希函数和位数组判断元素可能存在或一定不存在，有误判率但无漏判，适合缓存穿透防护与海量数据去重，标准实现不支持删除，计数布隆过滤器可以。

位图用比特位数组标记元素存在性，一亿整数去重只需约 12MB，适合签到、活跃用户统计。RoaringBitmap 把位图分块压缩，是大数据引擎位图索引的通用方案。

LRU 缓存可以用 LinkedHashMap 或手写哈希表加双向链表，get 和 put 都是 O(1)。LFU 按访问频次淘汰，实现上用频次桶加双向链表。

## 算法基础：排序与查找

稳定排序有冒泡、插入、归并、基数；不稳定的有选择、快排、希尔、堆排。工程上 Array.sort 对基本类型用双轴快排，对象用 TimSort。TopK 问题用容量为 K 的小顶堆或快速选择算法，海量数据 TopK 用分治加归并。

二分查找的关键是循环不变量与边界：左闭右开写法中 while left < right，mid 比较后收缩。旋转数组、山脉数组、第一个大于等于目标的下标都是二分的变形，时间复杂度都是 O(log n)。

## 算法基础：海量数据题套路

海量数据题的五板斧：哈希取模分片、分冶归并、位图、堆、外排序。, IO 密集型任务建议线程数为 CPU 核数乘以二，或按 IO 等待比例用公式核数乘以（一加 IO 时间除以 CPU 时间）估算。

## MySQL 索引

InnoDB 的索引组织结构是 B+ 树，数据行本身存储在主键索引的叶子节点上，这种表称为索引组织表。二级索引的叶子节点存储主键值而不是行地址，因此通过二级索引查询完整行需要回表。

最左前缀原则要求联合索引只能按定义顺序从最左列开始匹配。索引下推是 MySQL 5.6 引入的优化，在存储引擎层先过滤联合索引中包含的条件下推列，减少回表次数。

## Redis 基础

Redis 的持久化方式包括 RDB 快照和 AOF 日志。RDB 是某一时刻的全量二进制快照，恢复快但可能丢失最后一次快照后的数据。AOF 记录每条写命令，通过 appendfsync 策略控制刷盘，策略有 always、everysec、no 三种，默认 everysec 表示每秒刷盘一次。

Redis 单线程处理命令请求，但 IO 读写和网络协议解析在 6.0 之后支持多线程。缓存穿透的常见解决方案是布隆过滤器和空值缓存；缓存击穿的解决方案是互斥锁和逻辑过期；缓存雪崩的解决方案是过期时间加随机偏移和多级缓存。

## Spring 核心

Spring Bean 的生命周期可以概括为：实例化、属性注入、初始化前处理、初始化（InitializingBean 的 afterPropertiesSet 或 init-method）、初始化后处理、使用、销毁。BeanPostProcessor 的 postProcessAfterInitialization 是 AOP 生成代理对象的常见时机。

Spring 事务失效的常见场景包括：同类内部方法调用绕过代理、方法不是 public、异常被 catch 吞掉、默认只回滚 RuntimeException 和 Error。解决办法分别是通过代理对象调用、改用编程式事务、显式回滚或配置 rollbackFor。

Spring Boot 自动装配依靠 `@EnableAutoConfiguration` 导入的自动配置类，配合 `@ConditionalOnClass`、`@ConditionalOnMissingBean` 等条件注解按需生效。自定义 Starter 的关键是把自动配置类注册到 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 文件中。

## 网络与协议

TCP 三次握手的目的是同步双方初始序列号并确认彼此收发能力。, 问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，using filesort 与 using temporary 需要优化。

问：慢查询治理第一步？答：开启慢日志定位语句，explain 确认执行计划，检查索引与统计信息，再考虑改写 SQL 或加缓存。

问：count 计数怎么优化？答：实时精确计数用计数表加原子更新；近似值用 explain 估算或统计表；大表全量 count 直接避免。

## 高频问题速查：Redis 篇

问：缓存与数据库一致性怎么做？答：主流是旁路缓存加先更新库再删缓存，配合延迟双删或订阅 binlog 的 canal 异步删除，极端一致场景加分布式锁串行化。

问：Redis 为什么快？答：内存操作、单线程无锁竞争、IO 多路复用 epoll、高效数据结构渐进式 rehash 与 listpack 编码。

问：持久化怎么选？答：纯缓存可关持久化；允许分钟级丢失用 RDB；要求秒级安全开 AOF everysec；4.0 之后混合持久化兼顾恢复速度与数据安全。

问：缓存预热与降级？答：预热是上线前把热点 key 提前写入；降级是故障时绕过缓存直接读库或返回默认值，降级开关要放配置中心。

## 高频问题速查：框架篇

问：Spring Bean 默认单例有并发问题吗？答：有，单例 bean 的可变成员变量会被并发共享，应保持无状态或用 ThreadLocal、并发容器。

问：@Transactional 什么时候失效？答：同类内部调用、非 public 方法、异常被吞、异常类型不匹配、多线程内调用，解法分别是走代理、编程式事务、显式回滚与 rollbackFor。

问：BeanFactory 与 ApplicationContext 区别？答：后者继承前者并增加资源加载、事件发布、国际化与自动后处理器注册，日常用的都是 ApplicationContext。

问：MyBatis 缓存级别？答：一级缓存 SqlSession 级默认开启，Spring 集成下每次请求新会话基本失效；, 第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant 是时间戳，格式化用 DateTimeFormatter 线程安全。第 14 题讲 BigDecimal 的坑：构造用字符串，比较用 compareTo，等值判断 scale 敏感。第 15 题讲序列化的风险：反序列化漏洞、版本兼容，优先 JSON 或 protobuf。

## 每日一题归档：第 16 到 30 题

第 16 题讲 G1 与 CMS 的区别：G1 可预测停顿、Region 化整理无碎片、并发标记周期不同。第 17 题讲对象一定分配在堆上吗：逃逸分析后标量替换可栈分配，但 HotSpot 实际以标量替换为主。第 18 题讲 JIT 分层编译：C1 快速编译收集 profile，C2 依据 profile 深度优化，热点探测靠方法调用计数与回边计数。第 19 题讲三色标记与漏标：CMS 用增量更新，G1 用原始快照 SATB，都是解决并发标记的对象消失问题。第 20 题讲 DirectByteBuffer 的回收：Cleaner 机制关联堆外内存，堆内引用释放后触发堆外回收，-XX:MaxDirectMemorySize 限容。第 21 题讲线程优先级：语义弱且依赖操作系统调度器，不要依赖优先级设计业务正确性。第 22 题讲 ForkJoinPool 的 work-stealing：每个工作线程双端队列，自己 LIFO 执行、窃取者 FIFO。第 23 题讲线程安全的单例五种写法：饿汉、静态内部类、枚举、双重检查锁、CAS 自旋。第 24 题讲 ReadWriteLock 的饥饿写问题：写线程可能一直排队，公平模式缓解但吞吐下降。第 25 题讲 ThreadLocal 在线程池的清理时机：任务结束手动 remove，拦截器 afterCompletion 或 try finally 包裹。第 26 题讲 happens-before 规则：程序顺序、监视器锁、volatile、线程启动与终止、传递性，并发正确性的推理基础。第 27 题讲 ABA 的工程案例：无锁栈与并发映射的版本号防护。, 优化手段按层次分：架构层读写分离与水平拆分，缓存层多级缓存与预热，应用层异步化批处理与池化，代码层减少序列化与避免大对象拷贝。

## 安全与合规实践

接口安全包含鉴权、签名、时间戳与 nonce 防重放，敏感接口加二次验证。数据安全包含传输 TLS、存储加密与字段级脱敏，手机号展示中间四位打码。日志与告警里不得出现明文密钥与密码，密钥轮换要有灰度期与双读窗口。个人信息的采集与使用需要明示授权并支持删除导出。

## 职业发展与学习方法

技术深度与广度的平衡：以一个方向为主干深挖原理，再横向补充分布式与架构常识。学习源码的方法是带着问题读主线，先跑通再抠细节。写技术博客与做内部分享是检验理解的最好方式，能讲清楚的人才算真的懂。

## 高频问题速查：并发篇

问：线程安全的本质是什么？答：多线程访问共享可变状态时对读写操作做同步控制，或者直接消除共享状态（不可变对象、栈封闭、ThreadLocal）。

问：读写锁适用什么场景？答：读多写少且读操作耗时，用 ReentrantReadWriteLock 让读并发写互斥；写冲突激烈时用 StampedLock 的乐观读进一步减少开销。

问：线程池提交任务的方法区别？答：execute 无返回值，submit 返回 Future，invokeAll 批量等待，CompletableFuture.supplyAsync 支持回调编排不阻塞调用线程。

问：如何优雅关闭线程池？答：shutdown 拒绝新任务等待存量完成，awaitTermination 设置等待上限，shutdownNow 中断执行中任务并返回未执行队列，钩子脚本里按此顺序组合。

问：虚拟线程适用什么场景？答：高并发阻塞 IO 场景，JDK 21 正式发布，每请求一线程模型回归，CPU 密集任务无收益，且要警惕 pin 与 ThreadLocal 泄漏。

## 高频问题速查：数据库篇

问：为什么推荐自增主键？答：InnoDB 聚簇索引按主键有序，自增 ID 尾部插入避免页分裂；随机主键如 UUID 会导致写放大与碎片。]
- faithfulnessStatus: **PENDING**

### candidate-08

- question: 它和 SSE 在通信方向及重连方面有什么差异？
- expectedEvidence: [WebSocket 通过 HTTP 101 状态码升级协议，建立全双工连接后用帧格式通信。心跳通过 ping/pong 帧维持，断线重连需要客户端实现退避策略。与 SSE 相比，WebSocket 支持双向，SSE 只支持服务端推送但实现简单且自带重连。]
- answer: ## WebSocket 与 SSE 的差异

根据检索到的知识库内容，WebSocket 与 SSE 在通信方向及重连方面的具体差异如下：

- **通信方向**：WebSocket 支持双向通信，建立全双工连接后用帧格式通信；SSE 只支持服务端推送。
- **重连机制**：WebSocket 断线重连需要客户端实现退避策略；SSE 实现简单且自带重连。

相关信息源自知识库片段 [S1]。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 6/24 个片段
- [S2] 知识库片段（知识库 1），第 7/24 个片段
- [S3] 知识库片段（知识库 1），第 3/24 个片段
- [S4] 知识库片段（知识库 1），第 17/24 个片段
- [S5] 知识库片段（知识库 1），第 22/24 个片段
- [S6] 知识库片段（知识库 1），第 13/24 个片段
- [S7] 知识库片段（知识库 1），第 4/24 个片段
- [S8] 知识库片段（知识库 1），第 16/24 个片段

- retrievedContext: [Redis 分布式限流的常见实现有固定窗口计数器、滑动窗口日志、漏桶和令牌桶。令牌桶允许突发流量，Guava RateLimiter 和 Redis 加 Lua 脚本实现的单机或分布式限流都基于它。

## 网络进阶

HTTPS 的握手流程：客户端发送随机数与加密套件，服务端返回随机数、证书与选择的套件，客户端验证证书后生成预主密钥并用服务端公钥加密发送，双方基于三个随机数生成会话密钥，之后改用对称加密通信。TLS 1.3 把握手压缩到一次往返。

WebSocket 通过 HTTP 101 状态码升级协议，建立全双工连接后用帧格式通信。心跳通过 ping/pong 帧维持，断线重连需要客户端实现退避策略。与 SSE 相比，WebSocket 支持双向，SSE 只支持服务端推送但实现简单且自带重连。

## 分布式进阶

一致性哈希把 hash 空间组织成环，节点和 key 都映射到环上，key 顺时针找第一个节点。引入虚拟节点解决数据倾斜，一个物理节点通常映射一两百个虚拟节点。相比取模分片，节点增减只影响相邻区间的数据。

分布式事务的常见方案：2PC 强一致但同步阻塞且有单点；TCC 通过 try confirm cancel 三个阶段业务补偿；本地消息表依靠本地事务加消息投递保证最终一致；Saga 把长事务拆成一系列本地事务加逆向补偿。电商下单链路多数选择本地消息表或事务消息保证最终一致。

幂等设计的常用手段：唯一索引兜底、token 机制先申请后提交、状态机约束状态流转、乐观锁版本号。幂等键的选择要覆盖业务语义，比如订单号加操作类型。

限流后的熔断与降级：熔断器有三态 closed、open、half-open，失败率超阈值后熔断跳闸，冷却期后半开放行探测请求。Sentinel 和 resilience4j 提供了滑动窗口统计与规则配置的现成实现。

## 消息队列选型对比（干扰章节）, 本手册不展开 Kafka、RabbitMQ、RocketMQ 的内部原理，这里只给选型结论：日志流式处理与超高吞吐选 Kafka，传统企业集成与灵活路由选 RabbitMQ，需要事务消息与延时消息的业务选 RocketMQ。Elasticsearch 的搜索原理、Netty 的线程模型、Go 语言的调度模型均不在本手册范围内。团队成员的个人信息与公司经营数据也不属于技术手册内容。

## Spring 进阶

Spring 循环依赖依靠三级缓存解决：一级缓存 singletonObjects 放成品，二级缓存 earlySingletonObjects 放半成品，三级缓存 singletonFactories 放工厂。构造器循环依赖无解，只能改造为 setter 注入或用 @Lazy。AOP 代理在三级缓存的工厂回调中提前生成，保证注入的是最终代理对象。

AOP 的实现是运行时动态代理：目标实现了接口默认用 JDK 动态代理，否则用 CGLIB 子类代理。切面注解 execution 表达式匹配连接点，通知类型有 Before、AfterReturning、AfterThrowing、Around。内部调用不走代理是 AOP 失效的另一个常见原因，与事务失效同类。

Spring 事件机制通过 ApplicationEventPublisher 发布、@EventListener 订阅，默认同步执行，加 @Async 后异步。适合解耦非核心链路，比如下单后发积分、记日志。监听器异常不影响发布方，但异步线程池要有界并配置拒绝策略。

## 设计模式与编码

单例推荐枚举或静态内部类方式，双重检查锁必须加 volatile。策略模式配合 Spring 的 Map 注入可以替代复杂的 if else，把策略 bean 按 type 收集到 Map 中。模板方法在 JdbcTemplate 和 AbstractQueuedSynchronizer 中都有体现。责任链模式在网关过滤器、拦截器中广泛使用。

## Linux 与排查命令

线上 CPU 飙高的排查路径：top 找到进程，top -Hp 找到线程，printf 转十六进制，jstack 抓栈定位热点方法。磁盘满用 du -sh 逐层定位大目录，df -h 确认挂载。网络连通用 telnet 或 nc 验证端口，tcpdump 抓包分析握手细节，ss -s 查看连接概况。

## 编码与安全基础

密码必须用 BCrypt 这类带盐慢哈希存储，不能用 MD5 或 SHA1 裸哈希。, TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分布式基础

CAP 定理指出分布式系统在一致性、可用性、分区容错性三者中最多同时满足两个。网络分区不可避免，因此实际的取舍是在 CP 和 AP 之间。ZooKeeper 偏向 CP，Eureka 偏向 AP。

分布式锁的常见实现有基于 Redis 的 SET NX EX 和基于 ZooKeeper 的临时顺序节点。Redis 分布式锁的续期问题可以用看门狗机制解决，RedLock 算法因为时钟漂移等问题存在争议，多数业务场景用单实例锁加 fencing token 即可。

## Java 并发：锁与同步

synchronized 修饰实例方法锁的是当前对象，修饰静态方法锁的是类的 Class 对象，修饰代码块可以指定任意对象。JDK 6 之后 synchronized 引入了偏向锁、轻量级锁和重量级锁的升级过程，锁升级的方向不可逆。锁信息存储在对象头的 Mark Word 中。

volatile 关键字有两个语义：保证可见性和禁止指令重排序。禁止重排序是通过内存屏障实现的。经典的 double-checked locking 单例模式中，实例字段必须用 volatile 修饰，防止对象初始化指令重排后其他线程拿到半初始化对象。

AQS 是 J.U.C 的核心框架，内部维护一个 volatile int state 和一个 CLH 变体的双向队列。ReentrantLock 的公平锁通过队列先来后到获取锁，非公平锁允许新线程直接抢锁。独占模式的核心方法是 acquire 和 release，共享模式的核心方法是 acquireShared 和 releaseShared。

ThreadLocal 为每个线程维护独立的变量副本，底层是 Thread 对象里的 ThreadLocalMap，key 是 ThreadLocal 的弱引用，value 是强引用。如果线程池线程长期存活且忘记调用 remove，value 无法回收就会内存泄漏。父线程的 ThreadLocal 值传递给子线程需要 InheritableThreadLocal 或阿里开源的 TransmittableThreadLocal。, 答：CORS 预检加响应头是标准方案，开发环境用代理，生产环境的第三方回调用 JSONP 已过时。

## 代码质量实践清单

命名：方法名是动词短语，布尔用 is 或 has 前缀，避免 data、info 这类空泛词。函数：一屏内读完，参数不超过四个，超过封装对象；提前返回减少嵌套。注释：解释为什么而不是是什么，公共 API 写契约。异常：业务异常语义化错误码，禁止捕获后静默，禁止用异常做流程控制。日志：关键链路有 traceId，级别语义清晰，禁止字符串拼接占位符误用。

重构手法清单：提取方法消长函数，提取类消大类，以查询代替临时变量，卫语句消嵌套，多态代替条件表达式，引入参数对象消长参数列表。重构的前提是测试覆盖保护，小步提交随时可停。

## 每日一题归档：第 1 到 15 题

第 1 题讲 String 为什么设计成不可变：字符串常量池共享、线程安全、hashCode 缓存。第 2 题讲 Integer 缓存池：-128 到 127 自动装箱复用对象，超过范围比较必须用 equals。第 3 题讲 == 与 equals 与 hashcode 的契约：重写 equals 必须重写 hashcode，否则哈希容器行为异常。第 4 题讲 finalize 为什么废弃：执行时机不确定且影响 GC，替代是 Cleaner 与显式 close。第 5 题讲 SPI 机制：META-INF/services 目录注册实现，配合线程上下文类加载器打破双亲委派。第 6 题讲注解的保留策略：SOURCE 编译期丢弃、CLASS 进字节码运行时不可见、RUNTIME 反射可读。第 7 题讲泛型擦除：编译后 Object 替换与桥方法，不能泛型数组与 instanceof 泛型。第 8 题讲反射性能：Method 查找与装箱开销，缓存 Method 与 MethodHandle 改善。第 9 题讲 Java 版本演进要点：8 的 lambda 与 stream，11 的 httpclient 与 var，17 的 sealed 与 record，21 的虚拟线程与模式匹配。第 10 题讲 stream 的短路操作：findAny 与 limit 与 anyMatch，无限流必须有短路。, 答：客户端主动断连，常见是上游处理超过客户端超时，排查方向是应用耗时与客户端超时配置的差值。

问：502 与 504 的区别？答：502 是上游返回无效响应或连接被拒，504 是上游超时未响应，一个看进程存活一个看处理耗时。

问：如何给服务做容量画像？答：压测得到单实例容量上限，结合峰值 QPS 与冗余系数算实例数，按大促日历提前扩容，常态用弹性伸缩跟随曲线。

## 编码实战坑清单

日期用 LocalDate 避免 Date 的可变与时区坑；金额用分存储整型避免浮点误差；集合返回空集合而非 null；参数校验前置到入口层；深拷贝优先序列化方案而非手写 clone；随机数用 ThreadLocalRandom；字符串拼接在循环里用 StringBuilder；switch 穿透要显式 break 或箭头语法；浮点比较用误差范围；捕获 InterruptedException 必须处理中断。

## 简历与表达

简历项目描述公式：动词开头加技术方案加量化结果，每条一到两行。技术名词必须能扛住三层追问再写上去，否则删掉。STAR 讲难点时突出约束条件下的取舍而非堆砌技术。被问性能提升要有前后数字与度量方式，没有数字的优化不可信。

## 附：开发环境与工具链速记

本地环境三件套：JDK 用 SDKMAN 管理多版本，构建工具 Gradle 与 Maven 二选一但团队要统一，容器运行时 Docker Desktop 或 OrbStack。IDE 常用快捷键：全局搜索双击 shift，重构 shift 加 f6，最近文件 cmd 加 e。代码规约工具：Checkstyle 管格式，SpotBugs 找缺陷，SonarQube 做综合质量门禁。Git 约定式提交格式为类型冒号加描述，正文每行以横线开头，常用类型有 feat、fix、refactor、docs、test、chore。分支策略：主干开发配合特性开关，或 git flow 的 develop 与 release 分支，小型团队推荐前者。代码评审关注点：正确性、边界条件、异常路径、命名可读性、测试覆盖与性能隐患，风格问题交给工具。, 二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fencing token 防止过期后误写。

问：接口超时与重试的默认值？答：超时要小于调用方整体预算并留重试余量；重试只用于幂等接口，次数两到三次并加指数退避与抖动，避免重试风暴。

问：灰度发布怎么做？答：按流量比例、用户标签、地域或机器批次逐步放量，观察核心指标自动决定推进或回滚，灰度期间新老版本接口要兼容。

## 场景题清单：线上问题排查

CPU 100%：定位进程、定位线程、抓栈找热点。内存泄漏：对比多次堆快照的支配树增长。OOM 杀进程：区分堆内与堆外，检查容器内存限制与 JVM 参数配比。接口突然变慢：先看监控是全量还是局部，检查依赖服务、数据库慢查询、GC 停顿与线程池饱和度。消息堆积：先扩容消费、再查慢消费、必要时跳过可重放消息。缓存命中率暴跌：排查热 key 失效、批量过期与发布变更导致的 key 结构变化。

## 场景题清单：容量与预算

估算 QPS：日请求量除以 86400 再乘峰值系数，电商峰值系数一般取 3 到 10。数据库容量：单表超过五百万行考虑分表，单库 QPS 超过五千考虑读写分离或分库。带宽估算：平均响应体大小乘 QPS 得下行带宽，预留三成余量。成本优化顺序：缩容低负载服务、竞价实例跑离线任务、存储生命周期归档、按量转包年包月。

## 场景题清单：数据迁移, CAS 即比较并交换，通过 CPU 的原子指令实现。Java 中通过 Unsafe 类的 compareAndSwap 方法调用。CAS 的三大问题是 ABA 问题、自旋开销和只能保证单个变量的原子性。ABA 问题可以用带版本号的 AtomicStampedReference 解决。

J.U.C 常用同步工具类：CountDownLatch 允许一个线程等待多个线程完成，计数不可重置；CyclicBarrier 让一组线程互相等待到同一个屏障点，可重复使用；Semaphore 控制同时访问资源的线程数；Exchanger 用于两个线程交换数据。CompletableFuture 提供了 thenApply、thenCompose、allOf 等链式编排能力，默认使用 ForkJoinPool 的 commonPool。

## JVM 内存区域与类加载

JVM 运行时数据区分为线程私有的程序计数器、虚拟机栈、本地方法栈，和线程共享的堆、方法区。JDK 8 之后方法区由元空间实现，使用本地内存，字符串常量池早在 JDK 7 就移到了堆中。栈溢出抛 StackOverflowError，堆溢出抛 OutOfMemoryError。

类加载过程包括加载、验证、准备、解析、初始化五个阶段。准备阶段为静态变量分配内存并设零值，初始化阶段才执行类构造器 clinit 赋真实值。双亲委派模型要求子加载器先把请求委托给父加载器，保证核心类库不被篡改。打破双亲委派的常见例子有 SPI 的线程上下文类加载器、热部署以及 OSGi 模块化。

线上 JVM 排查常用命令组合：jps 定位进程，jstat -gcutil 查看各代使用率与 GC 次数，jmap -histo 查看对象直方图，jmap -dump 导出堆快照后用 MAT 分析支配树。Arthas 的 dashboard、thread、jad 命令可以在不重启的情况下动态诊断。

## 集合框架进阶

ArrayList 底层是 Object 数组，默认容量 10，扩容为原来的 1.5 倍。随机访问 O(1)，中间插入删除 O(n)。LinkedList 底层是双向链表，同时实现了 Deque，可以当队列和栈使用，但随机访问是 O(n)，实际工程中很少用它。

LinkedHashMap 在 HashMap 基础上维护了双向链表维护插入顺序或访问顺序。将 accessOrder 设为 true 并重写 removeEldestEntry 即可实现 LRU 缓存，这是面试高频手写题。, 进程间通信方式有管道、消息队列、共享内存、信号量、信号与 socket，共享内存最快但需要信号量同步。

虚拟内存通过页表把虚拟地址映射到物理地址，多级页表节省页表内存，TLB 缓存页表项加速翻译。缺页中断把数据从交换分区调入。页面置换算法有 FIFO、LRU、Clock 时钟算法，内核实际多用近似 LRU 的双链表活跃与非活跃队列。

内存分配：brk 处理小堆块，mmap 处理大块与文件映射。内存泄漏在用户态表现为 RSS 持续增长不回落，容器环境要区分 cgroup OOM 与 JVM 堆 OOM。

## 操作系统要点：IO 模型

五种 IO 模型：阻塞、非阻塞、IO 多路复用、信号驱动、异步。select 用固定位图上限 1024，poll 链表无上限但都要线性扫描，epoll 用红黑树加就绪链表，事件驱动复杂度 O(1)，是 Linux 高并发网络的基石。Reactor 模式分单 Reactor 单线程、单 Reactor 多线程与主从 Reactor，Netty 是主从 Reactor 加 Worker 线程组的实现。

零拷贝的三种途径：mmap 加 write 减少一次拷贝；sendfile 直接在内核态转发；带有 scatter gather 的 sendfile 连内核内拷贝都省。Kafka 与 RocketMQ 的顺序写加零拷贝是高吞吐的两大支柱。

## 计算机网络真题汇总

问：浏览器输入网址后发生了什么？答：DNS 解析、TCP 握手、TLS 握手、HTTP 请求、服务端处理、渲染。每个环节都可以深挖，CDN 命中与缓存控制是前端性能关键。

问：GET 与 POST 的区别？答：语义上 GET 幂等获取 POST 提交，长度限制来自浏览器与服务器实现而非协议，GET 也能带 body 但不应被依赖。

问：Cookie 与 Token 的取舍？答：Cookie 自动携带但受同源策略约束，Token 手动携带适合跨端与微服务，敏感操作都要防 CSRF 与 XSS。

问：长连接如何保活？答：TCP keepalive 探测、应用层心跳、读写空闲检测三件套，网关与负载均衡的空闲超时必须小于心跳间隔。

问：跨域的解法？]
- faithfulnessStatus: **PENDING**

### candidate-09

- question: 一致性哈希中的虚拟节点解决什么问题？
- expectedEvidence: [一致性哈希把 hash 空间组织成环，节点和 key 都映射到环上，key 顺时针找第一个节点。引入虚拟节点解决数据倾斜，一个物理节点通常映射一两百个虚拟节点。相比取模分片，节点增减只影响相邻区间的数据。]
- answer: ## 一致性哈希中虚拟节点解决的问题

根据知识库内容，一致性哈希中的虚拟节点主要用于解决**数据倾斜**问题 [S1]。

- **核心作用**：引入虚拟节点可以将一个物理节点映射为一两百个虚拟节点，使节点在哈希环上的分布更加均匀，从而避免数据倾斜。
- **映射机制**：在一致性哈希中，节点和 key 都映射到环上，key 顺时针寻找第一个节点，虚拟节点通过增加物理节点的映射数量来优化这一过程。

此外，相比取模分片方案，采用虚拟节点的一致性哈希在节点增减时，只会影响相邻区间的数据，减少了数据迁移的范围。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 6/24 个片段
- [S2] 知识库片段（知识库 1），第 3/24 个片段
- [S3] 知识库片段（知识库 1），第 18/24 个片段
- [S4] 知识库片段（知识库 1），第 24/24 个片段
- [S5] 知识库片段（知识库 1），第 15/24 个片段
- [S6] 知识库片段（知识库 1），第 12/24 个片段
- [S7] 知识库片段（知识库 1），第 4/24 个片段
- [S8] 知识库片段（知识库 1），第 19/24 个片段

- retrievedContext: [Redis 分布式限流的常见实现有固定窗口计数器、滑动窗口日志、漏桶和令牌桶。令牌桶允许突发流量，Guava RateLimiter 和 Redis 加 Lua 脚本实现的单机或分布式限流都基于它。

## 网络进阶

HTTPS 的握手流程：客户端发送随机数与加密套件，服务端返回随机数、证书与选择的套件，客户端验证证书后生成预主密钥并用服务端公钥加密发送，双方基于三个随机数生成会话密钥，之后改用对称加密通信。TLS 1.3 把握手压缩到一次往返。

WebSocket 通过 HTTP 101 状态码升级协议，建立全双工连接后用帧格式通信。心跳通过 ping/pong 帧维持，断线重连需要客户端实现退避策略。与 SSE 相比，WebSocket 支持双向，SSE 只支持服务端推送但实现简单且自带重连。

## 分布式进阶

一致性哈希把 hash 空间组织成环，节点和 key 都映射到环上，key 顺时针找第一个节点。引入虚拟节点解决数据倾斜，一个物理节点通常映射一两百个虚拟节点。相比取模分片，节点增减只影响相邻区间的数据。

分布式事务的常见方案：2PC 强一致但同步阻塞且有单点；TCC 通过 try confirm cancel 三个阶段业务补偿；本地消息表依靠本地事务加消息投递保证最终一致；Saga 把长事务拆成一系列本地事务加逆向补偿。电商下单链路多数选择本地消息表或事务消息保证最终一致。

幂等设计的常用手段：唯一索引兜底、token 机制先申请后提交、状态机约束状态流转、乐观锁版本号。幂等键的选择要覆盖业务语义，比如订单号加操作类型。

限流后的熔断与降级：熔断器有三态 closed、open、half-open，失败率超阈值后熔断跳闸，冷却期后半开放行探测请求。Sentinel 和 resilience4j 提供了滑动窗口统计与规则配置的现成实现。

## 消息队列选型对比（干扰章节）, TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分布式基础

CAP 定理指出分布式系统在一致性、可用性、分区容错性三者中最多同时满足两个。网络分区不可避免，因此实际的取舍是在 CP 和 AP 之间。ZooKeeper 偏向 CP，Eureka 偏向 AP。

分布式锁的常见实现有基于 Redis 的 SET NX EX 和基于 ZooKeeper 的临时顺序节点。Redis 分布式锁的续期问题可以用看门狗机制解决，RedLock 算法因为时钟漂移等问题存在争议，多数业务场景用单实例锁加 fencing token 即可。

## Java 并发：锁与同步

synchronized 修饰实例方法锁的是当前对象，修饰静态方法锁的是类的 Class 对象，修饰代码块可以指定任意对象。JDK 6 之后 synchronized 引入了偏向锁、轻量级锁和重量级锁的升级过程，锁升级的方向不可逆。锁信息存储在对象头的 Mark Word 中。

volatile 关键字有两个语义：保证可见性和禁止指令重排序。禁止重排序是通过内存屏障实现的。经典的 double-checked locking 单例模式中，实例字段必须用 volatile 修饰，防止对象初始化指令重排后其他线程拿到半初始化对象。

AQS 是 J.U.C 的核心框架，内部维护一个 volatile int state 和一个 CLH 变体的双向队列。ReentrantLock 的公平锁通过队列先来后到获取锁，非公平锁允许新线程直接抢锁。独占模式的核心方法是 acquire 和 release，共享模式的核心方法是 acquireShared 和 releaseShared。

ThreadLocal 为每个线程维护独立的变量副本，底层是 Thread 对象里的 ThreadLocalMap，key 是 ThreadLocal 的弱引用，value 是强引用。如果线程池线程长期存活且忘记调用 remove，value 无法回收就会内存泄漏。父线程的 ThreadLocal 值传递给子线程需要 InheritableThreadLocal 或阿里开源的 TransmittableThreadLocal。, 第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant 是时间戳，格式化用 DateTimeFormatter 线程安全。第 14 题讲 BigDecimal 的坑：构造用字符串，比较用 compareTo，等值判断 scale 敏感。第 15 题讲序列化的风险：反序列化漏洞、版本兼容，优先 JSON 或 protobuf。

## 每日一题归档：第 16 到 30 题

第 16 题讲 G1 与 CMS 的区别：G1 可预测停顿、Region 化整理无碎片、并发标记周期不同。第 17 题讲对象一定分配在堆上吗：逃逸分析后标量替换可栈分配，但 HotSpot 实际以标量替换为主。第 18 题讲 JIT 分层编译：C1 快速编译收集 profile，C2 依据 profile 深度优化，热点探测靠方法调用计数与回边计数。第 19 题讲三色标记与漏标：CMS 用增量更新，G1 用原始快照 SATB，都是解决并发标记的对象消失问题。第 20 题讲 DirectByteBuffer 的回收：Cleaner 机制关联堆外内存，堆内引用释放后触发堆外回收，-XX:MaxDirectMemorySize 限容。第 21 题讲线程优先级：语义弱且依赖操作系统调度器，不要依赖优先级设计业务正确性。第 22 题讲 ForkJoinPool 的 work-stealing：每个工作线程双端队列，自己 LIFO 执行、窃取者 FIFO。第 23 题讲线程安全的单例五种写法：饿汉、静态内部类、枚举、双重检查锁、CAS 自旋。第 24 题讲 ReadWriteLock 的饥饿写问题：写线程可能一直排队，公平模式缓解但吞吐下降。第 25 题讲 ThreadLocal 在线程池的清理时机：任务结束手动 remove，拦截器 afterCompletion 或 try finally 包裹。第 26 题讲 happens-before 规则：程序顺序、监视器锁、volatile、线程启动与终止、传递性，并发正确性的推理基础。第 27 题讲 ABA 的工程案例：无锁栈与并发映射的版本号防护。, 只满足链表长度而容量不足时优先扩容而不是树化。树化后退化的条件是红黑树节点数收缩到 6 时退化回链表，两个阈值差用于抑制在边界附近反复转换的抖动。

集合选型的实践建议：默认 ArrayList 与 HashMap，需要有序用 LinkedHashMap，需要排序用 TreeMap 或 PriorityQueue，并发场景用 CopyOnWriteArrayList 与 ConcurrentHashMap，队列用 ArrayDeque 与 LinkedBlockingQueue。禁止在循环里对集合做结构性修改，禁止把集合当参数到处传可变引用。

## JVM 生产实践

对象进入老年代的两条路径：大对象直接进入老年代，可通过 `-XX:PretenureSizeThreshold` 控制阈值，避免大对象在新生代来回复制；普通对象经历多次 Minor GC 仍存活则通过年龄晋升机制进入老年代，默认晋升年龄是 15，可通过 `-XX:MaxTenuringThreshold` 调整。

堆参数实践：初始堆与最大堆设成一样避免动态扩容抖动；选择 G1 时 Region 大小按大对象体积评估；容器环境用百分比参数；任何 JVM 参数变更都要附带 GC 日志对比数据。, 本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWheel：时间轮算法实现高效定时任务。

## 反模式警示录

反模式清单：过度设计第一天就上微服务；缓存当数据库不设过期；接口不设分页全量拉取；异常捕获后不记录直接吞掉；日志里打印明文密码与完整报文；上线不灰度直接全量；数据库事务里调外部 HTTP 与 LLM；线程池无界队列导致 OOM；重试不带退避打垮下游；配置硬编码不进配置中心；无监控无告警裸奔上线；只做正向路径不做失败补偿；用 select 查全表再内存过滤；缓存 key 无版本号导致升级冲突；DTO 与 Entity 混用导致字段泄露。

## 手写代码题清单

手写题清单与要点：LRU 用哈希表加双向链表，get put 均 O(1)；生产者消费者用 BlockingQueue 或 wait notify 配合循环条件；三个线程交替打印用 volatile 计数器配三把锁或一个 ReentrantLock 加三个条件；线程安全的计数器对比 AtomicLong 与 LongAdder，高并发写 LongAdder 更优；快速幂与矩阵快速幂处理指数级运算；手写 B 树插入分裂可以只讲思路；手写布隆过滤器重点在哈希函数个数与位数组长度的推导；手写令牌桶要处理懒生成令牌的时间差补偿；手写一致性哈希重点在虚拟节点与环查找；手写 JSON 解析器重点在状态机与转义处理。

## 操作系统要点：进程与内存

进程是资源分配的基本单位，线程是 CPU 调度的基本单位。进程上下文切换需要切换页表与内核栈，线程切换只切换寄存器与栈指针，代价更小。协程切换完全在用户态完成。, 问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，using filesort 与 using temporary 需要优化。

问：慢查询治理第一步？答：开启慢日志定位语句，explain 确认执行计划，检查索引与统计信息，再考虑改写 SQL 或加缓存。

问：count 计数怎么优化？答：实时精确计数用计数表加原子更新；近似值用 explain 估算或统计表；大表全量 count 直接避免。

## 高频问题速查：Redis 篇

问：缓存与数据库一致性怎么做？答：主流是旁路缓存加先更新库再删缓存，配合延迟双删或订阅 binlog 的 canal 异步删除，极端一致场景加分布式锁串行化。

问：Redis 为什么快？答：内存操作、单线程无锁竞争、IO 多路复用 epoll、高效数据结构渐进式 rehash 与 listpack 编码。

问：持久化怎么选？答：纯缓存可关持久化；允许分钟级丢失用 RDB；要求秒级安全开 AOF everysec；4.0 之后混合持久化兼顾恢复速度与数据安全。

问：缓存预热与降级？答：预热是上线前把热点 key 提前写入；降级是故障时绕过缓存直接读库或返回默认值，降级开关要放配置中心。

## 高频问题速查：框架篇

问：Spring Bean 默认单例有并发问题吗？答：有，单例 bean 的可变成员变量会被并发共享，应保持无状态或用 ThreadLocal、并发容器。

问：@Transactional 什么时候失效？答：同类内部调用、非 public 方法、异常被吞、异常类型不匹配、多线程内调用，解法分别是走代理、编程式事务、显式回滚与 rollbackFor。

问：BeanFactory 与 ApplicationContext 区别？答：后者继承前者并增加资源加载、事件发布、国际化与自动后处理器注册，日常用的都是 ApplicationContext。

问：MyBatis 缓存级别？答：一级缓存 SqlSession 级默认开启，Spring 集成下每次请求新会话基本失效；, CAS 即比较并交换，通过 CPU 的原子指令实现。Java 中通过 Unsafe 类的 compareAndSwap 方法调用。CAS 的三大问题是 ABA 问题、自旋开销和只能保证单个变量的原子性。ABA 问题可以用带版本号的 AtomicStampedReference 解决。

J.U.C 常用同步工具类：CountDownLatch 允许一个线程等待多个线程完成，计数不可重置；CyclicBarrier 让一组线程互相等待到同一个屏障点，可重复使用；Semaphore 控制同时访问资源的线程数；Exchanger 用于两个线程交换数据。CompletableFuture 提供了 thenApply、thenCompose、allOf 等链式编排能力，默认使用 ForkJoinPool 的 commonPool。

## JVM 内存区域与类加载

JVM 运行时数据区分为线程私有的程序计数器、虚拟机栈、本地方法栈，和线程共享的堆、方法区。JDK 8 之后方法区由元空间实现，使用本地内存，字符串常量池早在 JDK 7 就移到了堆中。栈溢出抛 StackOverflowError，堆溢出抛 OutOfMemoryError。

类加载过程包括加载、验证、准备、解析、初始化五个阶段。准备阶段为静态变量分配内存并设零值，初始化阶段才执行类构造器 clinit 赋真实值。双亲委派模型要求子加载器先把请求委托给父加载器，保证核心类库不被篡改。打破双亲委派的常见例子有 SPI 的线程上下文类加载器、热部署以及 OSGi 模块化。

线上 JVM 排查常用命令组合：jps 定位进程，jstat -gcutil 查看各代使用率与 GC 次数，jmap -histo 查看对象直方图，jmap -dump 导出堆快照后用 MAT 分析支配树。Arthas 的 dashboard、thread、jad 命令可以在不重启的情况下动态诊断。

## 集合框架进阶

ArrayList 底层是 Object 数组，默认容量 10，扩容为原来的 1.5 倍。随机访问 O(1)，中间插入删除 O(n)。LinkedList 底层是双向链表，同时实现了 Deque，可以当队列和栈使用，但随机访问是 O(n)，实际工程中很少用它。

LinkedHashMap 在 HashMap 基础上维护了双向链表维护插入顺序或访问顺序。将 accessOrder 设为 true 并重写 removeEldestEntry 即可实现 LRU 缓存，这是面试高频手写题。, 第 28 题讲异步 IO 在 Java 的现状：AIO 在 Linux 的实现退化为 epoll 模拟，Netty 放弃 AIO。第 29 题讲 Thread 的 interrupt 语义：协作式中断标志，阻塞方法抛 InterruptedException 并清标志，捕获后要恢复中断或终止。第 30 题讲 Structured Concurrency：结构化并发把子任务生命周期绑定作用域，JDK 21 预览，虚拟线程的最佳搭档。

## 面试软技能问答

自我介绍的框架：我是谁、我做过什么、亮点数字、与岗位的匹配点，九十秒内讲完。项目介绍的 STAR 结构：背景任务行动结果，结果必须有数字。被问到不会的问题：坦诚边界加推理路径，比硬编好。反问环节问团队与业务方向，不问百度能查到的答案。薪资谈判先确认范围锚点再报期望区间。

## 框架源码追问：Spring 篇

问：refresh 流程做了什么？答：十二步里关键是准备 bean 工厂、执行 bean 工厂后处理器、注册 bean 后处理器、初始化消息源与事件派发器、创建内建 bean、注册监听器、实例化单例、发布刷新完成事件。

问：三级缓存为什么需要工厂而不是直接放对象？答：为了在需要 AOP 代理时才创建代理，未发生循环依赖就保持原生对象，保证代理语义与初始化顺序的最小侵入。

问：@Autowired 与 @Resource 区别？答：前者按类型优先 byType 再 byName，后者 JSR 规范按名称优先，配 @Primary 与 @Qualifier 解决多候选。

问：事件监听在事务的哪个阶段执行？答：普通 @EventListener 在发布点同步执行，@TransactionalEventListener 可绑定 AFTER_COMMIT 等事务阶段，适合事务提交后的副作用。

问：Bean 的销毁顺序？答：容器 close 触发，先销毁依赖最少的，DisposableBean 的 destroy 与 destroyMethod 与 @PreConstruct 对应的销毁注解按序执行。

## 框架源码追问：MyBatis 与 ORM 篇

问：Mapper 接口为什么能直接调用？答：JDK 动态代理拦截接口方法，MapperMethod 封装 SQL 元数据与执行，命名空间绑定接口全限定名。

问：动态 SQL 的原理？]
- faithfulnessStatus: **PENDING**

### candidate-10

- question: 值班半小时没有进展时应该向谁升级？一小时呢？
- expectedEvidence: [升级路径：值班三十分钟无进展升级组长，一小时无进展升级技术负责人，P0 自动拉群并通知业务方。升级不是失败，拖延才是。]
- answer: ## 值班升级路径说明

根据知识库片段 [S1] 中“值班 SOP 细化”部分的内容，值班期间若处理无进展，具体的升级对象和时间节点如下：

1. **值班三十分钟无进展**：应升级至**组长**。
2. **值班一小时无进展**：应升级至**技术负责人**。

此外，针对 P0 级别的告警（核心业务失败率超阈值），在升级路径之外还有自动拉群并通知业务方的机制。知识库强调，响应的定义是开始排查而不是解决，且“升级不是失败，拖延才是”。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 2），第 15/21 个片段
- [S2] 知识库片段（知识库 2），第 18/21 个片段
- [S3] 知识库片段（知识库 2），第 19/21 个片段
- [S4] 知识库片段（知识库 2），第 12/21 个片段
- [S5] 知识库片段（知识库 2），第 2/21 个片段
- [S6] 知识库片段（知识库 2），第 13/21 个片段
- [S7] 知识库片段（知识库 2），第 16/21 个片段
- [S8] 知识库片段（知识库 2），第 7/21 个片段

- retrievedContext: [多种 ORM 混用导致分页与慢 SQL 治理困难，统一到 MyBatis 加拦截器后，慢 SQL 报警能精确到 SQL 指纹。技术栈统一的价值在治理效率而不是技术先进。

## 值班 SOP 细化

告警分级：P0 核心业务失败率超阈值，十分钟内响应，值班加备班联动；P1 核心接口超时，三十分钟响应；P2 非核心异常，工作时间处理。响应定义是开始排查而不是解决。

升级路径：值班三十分钟无进展升级组长，一小时无进展升级技术负责人，P0 自动拉群并通知业务方。升级不是失败，拖延才是。

## 指标词典（节选）

下单成功率：支付成功订单除以下单请求，剔除非业务失败（用户取消、风控拦截）。履约积压：已支付未发货超过阈值的订单数。库存周转天数：平均库存除以日均销量。缓存命中率：缓存命中请求除以总读请求。首字节时间：网关收到请求到开始返回响应的时间。可用性：成功请求数除以总请求数，按分钟窗口计算后聚合月度。

指标词典的意义：所有报表与告警引用同一口径，避免会议上一半时间在争论数字对不对。

## ADR 示例集（节选）

ADR-001 分库分表选型：候选 ShardingSphere 与自研路由层，选前者因为社区活跃且功能覆盖需求，代价是引入中间件的运维成本。ADR-002 消息中间件选型：候选 Kafka 与 Redis Stream，选后者，理由是运维成本与团队熟悉度，风险是吞吐上限，缓解是预留迁移方案。ADR-003 读写分离策略：从库读的延迟不可接受场景用强制主读注解。ADR-004 前后端分离部署：CDN 加网关的路由策略。

ADR 的价值不在文档本身，而在决策时强制列出候选与代价，半年后还能知道当时为什么这么选。

## 面试深挖问答（项目向第二辑）

问：分库分表后跨片查询怎么处理？答：用户维度查询走分片键；商家维度建异构索引表异步同步；运营后台复杂查询走数仓或 ES，不碰交易库。, 这套复盘文集里的每个数字与决策都是虚构的，但方法论与踩坑模式来自真实的工程实践。面试时请结合自己的项目讲出同构的取舍过程。

## 附：技术评审检查单

设计评审检查单：需求背景是否可量化、异常路径是否闭环、数据模型是否支持未来一年的增长、接口是否幂等与向后兼容、安全与权限是否考虑、成本影响是否评估、监控与告警是否随功能上线。七项有一项答不上就退回再设计。

代码评审检查单：命名语义、边界条件、异常处理、并发安全、SQL 与索引、日志规范、测试覆盖。评审给意见要给出替代方案而不是只说不好，被评审者对意见要么采纳要么给出反驳理由，沉默采纳和沉默拒绝都是坏习惯。

## 附：值班常见问答题

问：半夜被告警叫醒的第一件事？答：看告警的影响面与分级，P0 先执行预案止损再排查根因，止损优先于定位。问：怎么判断该回滚还是该重启？答：先看最近是否有变更，有变更优先回滚，无变更重启观察并同步排查。问：下游服务挂了怎么办？答：确认熔断器状态，打开降级开关，通知下游值班，评估影响面决定是否公告。问：数据库挂了怎么办？答：确认主从切换是否自动完成，应用层连接池刷新，校验切换后数据一致性，复盘切换耗时。

## 附：新人上手路线图

第一周：跑通本地环境，读架构总览文档，完成第一个小 PR。第二周：跟值班影子学习告警与 SOP，读核心链路的时序图。第三到四周：独立负责一个小需求从设计到上线，导师评审把关。第二个月：参与一次方案评审并输出一页设计文档。第三个月：独立值班一次，处理至少一个工单闭环。上手速度的关键是文档质量与导师的评审反馈密度。

## 附：面试讲项目的黄金法则

第一，先给结论再给过程。面试官时间有限，先一句话说清你做了什么、结果如何，再展开方法。第二，数字先行。, 每个结论都跟一个数字，没有数字的经历说服力减半。第三，主动暴露取舍。说出你放弃了什么、为什么放弃，比只说选了什么更显功力。第四，准备反问。深挖点讲完主动问一句要不要展开另一个维度，把节奏掌握在自己手里。

常见减分项：名词堆砌没有细节；把团队成果说成个人成果被追问穿；贬低前公司或前同事；被问倒后强行圆场。遇到不会的问题，坦诚加推理路径的回答通过率远高于硬编。

## 附：一周迭代节奏参考

周一需求澄清与方案设计，周二方案评审与技术评审，周三到周四编码与联调，周四晚提测，周五测试与修复，周五晚或周一早发布。节奏里最容易被压缩的是方案评审，而线上事故的根因大半能追到方案评审的缺失，宁砍需求不砍评审。

## 附：大促保障总结

三次大促保障的核心数据沉淀：缓存预热的实际压测结果显示缓存命中率达到 96.4%，数据库 QPS 峰值被控制在 8000 以内；下单成功率 99.97%；P99 延迟 95 毫秒未触达 200 毫秒预算。保障的关键不是加机器，而是预案演练覆盖度与限流阈值的准确度。

## 附：个人成长与面试复盘模板

每次面试后填写复盘模板：公司岗位、面试轮次、被问倒的问题清单、回答含糊的问题、面试官追问链、下次要补的知识点。追问链最有价值，它暴露岗位真实痛点。错题本按主题归档，求职季每周复习一次，命中率最高的主题优先补。

技术成长的复利来自写作与分享：把踩过的坑写成博客，把方案评审沉淀成模板，把故障复盘整理成案例库。输出倒逼输入，讲得清楚才是真的懂。

## 附：技术分享主题库, 方案文档四段式：背景与目标（为什么做、成功指标是什么）、方案对比（至少两个候选各自的优劣与量化对比）、详细设计（架构图、数据流、接口契约、异常与降级）、发布计划（灰度步骤、监控指标、回滚方案）。评审关注点：目标是否可量化、异常路径是否闭环、回滚是否真的演练过。

示例：订单导出异步化方案。背景是导出占用同步线程导致高峰超时；候选一是线程池隔离，候选二是任务表加异步 worker；选择二因为可限流可重试可追溯；设计包含任务状态机、文件分片生成、对象存储上传、通知回调；发布按店铺白灰度，监控导出成功率与延迟。

示例：缓存集群迁移方案。目标零感知迁移；双写新旧集群灰度读，对账比例逐步提升，达到 100% 后切读，观察一周下线旧集群；风险点是对账窗口内的脏写，用版本号解决。

## 稳定性建设专题

稳定性预算：每个服务定义错误率与 P99 的月度预算，预算耗尽则冻结功能性发布只允许稳定性优化。预算制让稳定性有了可量化的话语权。

强弱依赖治理：梳理每个服务的依赖图谱，标注强依赖与弱依赖。弱依赖必须有超时、熔断与降级开关，大促预案演练逐个验证弱依赖故障时的表现。强依赖要评估容量与故障域，避免循环强依赖。

容量水位：日常水位不超过 40%，大促扩容后峰值水位不超过 60%。水位定义是实际 QPS 除以压测容量。水位报表每周发布，超水位服务限期扩容或优化。

## 数据迁移与双写实战

订单库迁移到新集群的完整步骤：存量迁移用 DTS 全量加增量，迁移期间新旧双写（先新后旧，以旧为准校验），读流量按用户维度灰度切换，全量后观察两周，关闭旧写保留反向同步一周，最后下线。全程三个月，数据校验用全量 checksum 加抽样业务字段比对。, 订单查询的热点数据放入 Redis 缓存，缓存 key 按用户 ID 分桶，过期时间设置为 30 分钟加 0 到 5 分钟随机偏移，避免同一时刻批量过期造成缓存雪崩。缓存更新策略采用先更新数据库再删除缓存的旁路缓存模式，删除失败时投递到重试队列补偿。

缓存一致性对账：每晚抽样对比缓存与数据库的订单状态，不一致率告警阈值百万分之一，发现后强制失效并复盘根因。上线变更期的 key 结构变化通过版本号前缀隔离，新版本写新 key，观察一周后下线旧 key。

大促前通过离线预热脚本把 TOP 商家的订单索引提前加载进缓存，预热命中率目标 95%，实际达成情况见后文大促保障总结章节。

本地缓存层：对极热 key 再加 Caffeine 本地缓存，容量一万条，过期时间 5 秒，刷新采用异步 reload 防止击穿。多实例本地缓存一致性不追求强一致，5 秒窗口内的脏读由业务容忍。

## 异步消息与削峰

订单履约链路使用 Redis Stream 作为消息通道，Stream 按业务领域拆分为 order-stream、inventory-stream、delivery-stream 三条。消费者组名称按服务实例编号区分，消费位点由消费者组自动维护。

削峰设计：下单洪峰先进 Stream，履约消费者按固定速率消费，速率由配置中心动态调整。秒杀场景在入口层再加队列缓冲，超出容量的请求快速失败返回稍后重试，不让用户线程堆积。

消息可靠性：生产端用 RocketMQ 事务消息或本地消息表兜底（Redis Stream 场景用本地消息表），消费端幂等表去重。消息体只携带稳定 ID，消费者以数据库实体为事实来源，这个原则在团队内强制执行。

延迟消息：订单超时未支付自动关闭用延迟消息实现，关单消息延迟 30 分钟，关单前再查一次订单状态防止误关已支付订单。

## 消息失败处理细则

消费失败的基础规则很克制：消费失败最多重试 3 次，避免无限重试拖垮下游。超过次数的消息不再原地重试，进入人工处理流程。, 双写的坑：双写失败的重试与补偿队列、自增 ID 的映射表、双写期间的更新顺序保证。任何一步设计不慎都会造成静默数据不一致，对账任务贯穿始终。

## 大促保障手册

大促前四周：容量评估与压测、预案清单演练、监控大盘升级、值班排班确定。前一周：功能冻结、缓存预热、限流阈值上调演练、供应商报备。当天：作战室值守、每半小时核心指标通报、预案按手册执行。后一周：复盘与资源回收。

限流阈值的决策：入口网关按压测容量的 80% 设置硬限流，业务层按下游容量分别限流。限流触发的用户侧体验是排队或稍后重试提示，不能是报错页。

## 灰度发布的工程细节

灰度维度优先级：内部账号、白名单用户、百分比、地域、全量。灰度发布的观察指标集：错误率、核心业务成功率、新功能使用率、性能指标。自动回滚规则：错误率超过基线 0.5% 持续五分钟自动回滚。

数据兼容：灰度期间新老代码共存，数据库与消息格式必须双向兼容。字段只加不删，枚举值新增要老代码可容忍，消息加字段用默认值兜底。

## 常见线上问题处置 SOP

CPU 飙高：top 定位线程到 jstack，若是 GC 线程则看 GC 日志找内存问题，若是业务线程则抓栈找热点。内存泄漏：连续两次堆 dump 对比支配树增长，定位到集合或缓存未清理。线程池打满：dump 线程栈看任务阻塞点，临时扩容救急，根治靠异步化。数据库连接耗尽：看活跃会话与锁等待，杀长事务，临时调大池上限要评估数据库总预算。

Redis 慢查询：slowlog 看慢命令，大 key 用 redis-cli bigkeys 扫描，热 key 用监控采样定位。消息堆积：先扩容消费者，再看死信与慢消费日志，必要时跳过可重放消息保主链路。网络抖动：ping 与 mtr 看链路，conntrack 表满与 DNS 解析超时是两个高频根因。

## 面试表达训练, 问：分库分表的历史数据迁移怎么做的？答：双写加存量迁移加校验加灰度切读，细节见迁移章节，能讲出对账与回滚设计。

问：如果分片键需要变更怎么办？答：尽量避免，设计期多评审；真要变更按新分片键重建数据再切流，成本极高，所以要拿数据说话论证。

问：库存扣减为什么不用数据库乐观锁？答：热点行版本号冲突重试风暴，性能不可控，Redis 原子扣减加异步落库在吞吐与一致性间取得平衡。

问：订单幂等的具体实现？答：客户端生成请求 token，服务端唯一索引兜底，重试窗口内的重复请求返回首次结果。

问：你们的服务怎么做到高可用的？答：冗余部署、健康检查、限流熔断降级、多可用区容灾、预案演练五件套，配合错误预算驱动的稳定性治理。

## 工程规范细则

分支与提交规范：主干开发，特性分支存活不超过三天；提交信息类型加冒号加描述，正文列点说明动机与影响；禁止一提交多主题。代码规约：构造器注入、不可变 DTO、record 优先、异常必须带业务错误码、日志占位符且异常对象放最后。

数据库规约：所有表有 created_at 与 updated_at；金额用 bigint 存分；状态字段用 tinyint 加枚举映射；索引命名 idx 前缀加字段；禁止外键约束，关系靠应用层与对账保证；大字段拆分到附表。

接口规约：响应统一包裹 code、data、message；分页用游标；错误码分段管理（业务错误、系统错误、第三方错误）；接口文档与代码同步生成，过期文档直接删除。

## 上线检查清单

上线前：工单与评审记录齐全、数据库变更已执行且可回滚、配置项已在配置中心就位、监控大盘与告警已配置、预案与回滚方案已演练。上线中：灰度批次执行、每批观察核心指标、自动回滚规则开启。上线后：24 小时内重点观察、三天内不出远端变更、复盘记录进知识库。

## 环境管理

环境矩阵：本地、开发联调、测试、预发、生产五套。, 发布前在预发跑冒烟集合。测试失败优先修，不允许跳过测试合代码。

混沌工程：大促前做故障演练，预案库里包含依赖服务超时、Redis 主从切换、数据库主库重启、可用区断网四类场景。演练发现的最大问题是缓存降级开关的粒度太粗，从全局细化到按业务域。

## 安全与合规

接口安全：管理后台全部走双因子登录，敏感操作二次确认。对外 API 签名包含时间戳与 nonce 防重放，密钥按应用隔离并支持轮换。数据安全：手机号与地址字段存储加密展示脱敏，导出需要审批并水印。日志脱敏检查进 CI，正则扫描明文手机号与身份证。

权限模型：RBAC 为骨架，资源维度到店铺与品牌，运营只能看授权范围内的数据。权限变更审计保留两年。第三方合作走开放平台，回调接口必须幂等且验签。

## 团队协作与工程文化

迭代节奏：两周一个迭代，需求评审后用 ADR 记录关键架构决策，每个 ADR 包含背景、候选方案、取舍理由三部分。代码评审 24 小时内响应，评审重点是设计正确性与边界，格式问题交给工具。

值班制度：每周轮值，值班手册包含常见故障的 SOP 与联系人矩阵。大促值班双人制，一人操作一人复核。值班交接必须过一遍未关闭的告警。

新人培养：入职第一周跑通本地环境并提交第一个 PR，第一个月负责一个小需求全流程，导师制度配对评审。技术分享双周一次，分享内容沉淀到团队知识库。

## 成本优化专项

成本优化的第一性原理：先计量再优化。每月出成本报表按服务拆分计算、存储、网络三块。优化案例一：日志采样率从全量降到 10%，日志存储成本降 70%，采样策略保留 ERROR 全量。优化案例二：低负载服务夜间缩容到最小实例，白天弹性扩容，计算成本降 25%。优化案例三：对象存储生命周期规则把三十天前的冷数据转低频存储，存储成本降 40%。]
- faithfulnessStatus: **PENDING**

### candidate-11

- question: 白天和夜间导出限流分别是多少？同时给出生产限流配置的仓库路径。
- expectedEvidence: [导出治理的最终配置：运营后台的导出任务白天限流到 10 QPS，夜间放宽到 30 QPS；单任务最多十万行，超过十万行的需求走数据平台自助取数；导出文件统一走对象存储加过期清理；导出任务有额度与频次限制防止被当成数据外带通道。]
- answer: ## 导出限流配置说明

根据知识库片段 [S5] 中的“导出治理”部分，导出任务的限流规则如下：

- **白天限流**：运营后台的导出任务限流到 **10 QPS**
- **夜间限流**：夜间放宽到 **30 QPS**

## 生产限流配置仓库路径

当前提供的知识库内容中**没有提及**生产限流配置的具体仓库路径。

虽然文档提到了配置差异（如 [S1] 指出预发与生产配置差异只允许环境变量与 endpoint）以及具体的限流数值，但并未提供存放这些配置代码的仓库地址或文件路径信息。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 2），第 17/21 个片段
- [S2] 知识库片段（知识库 2），第 5/21 个片段
- [S3] 知识库片段（知识库 2），第 13/21 个片段
- [S4] 知识库片段（知识库 2），第 11/21 个片段
- [S5] 知识库片段（知识库 2），第 20/21 个片段
- [S6] 知识库片段（知识库 2），第 3/21 个片段
- [S7] 知识库片段（知识库 2），第 12/21 个片段
- [S8] 知识库片段（知识库 2），第 1/21 个片段

- retrievedContext: [预发与生产的配置差异只允许环境变量与endpoint。测试数据管理：造数平台按业务场景生成，敏感数据全部虚构，禁止把生产数据拷贝到低环境。

## 故障应急案例库（节选）

案例：某大促晚缓存集群带宽打满。现象是全站变慢但单服务指标正常，定位靠的是监控的横向对比。根因是预热脚本把大 value 全量灌入，解决是临时扩容带宽加预热分级。沉淀：预热脚本要有容量评估。

案例：数据库主从延迟导致读到旧数据。现象是支付成功后订单页仍显示待支付。定位是 Seconds_Behind_Master 飙升。根因是大事务批量更新。解决是拆小事务加关键路径强制主读。沉淀：写后立读场景默认主读。

案例：定时任务重复执行。现象是优惠券重复发放。根因是多实例部署后任务没做分布式锁。解决是任务调度接分布式调度平台加幂等。沉淀：所有定时任务上线前检查并发与幂等。

## 研发效能专题

需求前置时间从十五天压到七天的三个手段：需求小批量拆分、自动化测试替代部分人工回归、环境按需拉起。部署频率从每周一次到每天多次：CI 流水线提速到十分钟内、发布自动化、灰度自动化。

技术效率的度量要小心古德哈特定律：度量是手段不是目标，只对比自己团队的纵向趋势，不搞团队间横向排名。

## 反模式与教训（项目向）

教训一：为了简历好看引入不熟悉的技术，故障时没人能修。选型原则回到团队能力与业务匹配。教训二：文档先行但代码演化后文档不更新，最后文档成了误导。文档少的但准确的胜过多的但过期的。教训三：过度依赖某个专家的单点知识，人员流动时系统失控。用 ADR 与知识库对抗单点。教训四：监控做了告警没做，等于没做；告警做了没演练预案，等于没做。

## 结语

工程的本质是约束下的取舍。, 支付网关对接了三个支付渠道，渠道适配层统一抽象为下单、查询、退款、回调四个动作。回调验签失败与金额不一致直接拒绝并告警。渠道接口都有独立的超时与重试配置，重试只对查询类接口开放。

对账体系：每日 T 加一拉取渠道对账单与本地支付流水逐笔核对，差异单自动挂起进入人工处理。长款短款分别统计，连续三天有差异自动升级。对账任务失败要有补跑机制，报表口径以对账结果为准。

退款设计：退款先冻结再执行，退款成功后解冻并回写订单状态。退款重试带退避，渠道返回处理中时不能当作失败重试，要区分终态与中间态。

## 消息推送平台复盘（虚构项目二）

推送平台日均推送 8000 万条，峰值每小时 3000 万。链路是业务方调推送 API 写入推送任务，平台按用户标签圈人，圈人结果写入发送队列，发送端按渠道分发。

核心技术决策一：圈人与发送解耦。圈人是重 IO 的批处理，用 Spark 离线加 presto 实时双链路；发送是高并发网络 IO，用 Netty 自研发送网关。两层之间用任务表衔接，互不拖累。

核心技术决策二：到达率与速率控制的平衡。厂商通道有每秒配额，发送网关按通道配额令牌桶限速，超配额的请求排队而不是丢弃。到达率从 92% 提升到 97.3% 的关键是失败原因细分：无效 token 清理、静默期尊重、厂商选择按历史到达率动态加权。

核心技术决策三：海量数据的存储分层。发送明细只保留七天，之后归档到对象存储，统计聚合按小时与天两级预聚合，运营看板只查聚合表。存储成本因此下降 60%。

推送平台的教训：初期用一张大表存发送明细，写入高峰把从库拖垮，改造为分表加归档后才稳定。所有大表设计必须先想清楚写入峰值、保留周期与归档路径。

## 实时数据看板复盘（虚构项目三）

实时看板项目为大促作战室提供秒级指标：下单量、支付成功率、履约积压、接口错误率。, 双写的坑：双写失败的重试与补偿队列、自增 ID 的映射表、双写期间的更新顺序保证。任何一步设计不慎都会造成静默数据不一致，对账任务贯穿始终。

## 大促保障手册

大促前四周：容量评估与压测、预案清单演练、监控大盘升级、值班排班确定。前一周：功能冻结、缓存预热、限流阈值上调演练、供应商报备。当天：作战室值守、每半小时核心指标通报、预案按手册执行。后一周：复盘与资源回收。

限流阈值的决策：入口网关按压测容量的 80% 设置硬限流，业务层按下游容量分别限流。限流触发的用户侧体验是排队或稍后重试提示，不能是报错页。

## 灰度发布的工程细节

灰度维度优先级：内部账号、白名单用户、百分比、地域、全量。灰度发布的观察指标集：错误率、核心业务成功率、新功能使用率、性能指标。自动回滚规则：错误率超过基线 0.5% 持续五分钟自动回滚。

数据兼容：灰度期间新老代码共存，数据库与消息格式必须双向兼容。字段只加不删，枚举值新增要老代码可容忍，消息加字段用默认值兜底。

## 常见线上问题处置 SOP

CPU 飙高：top 定位线程到 jstack，若是 GC 线程则看 GC 日志找内存问题，若是业务线程则抓栈找热点。内存泄漏：连续两次堆 dump 对比支配树增长，定位到集合或缓存未清理。线程池打满：dump 线程栈看任务阻塞点，临时扩容救急，根治靠异步化。数据库连接耗尽：看活跃会话与锁等待，杀长事务，临时调大池上限要评估数据库总预算。

Redis 慢查询：slowlog 看慢命令，大 key 用 redis-cli bigkeys 扫描，热 key 用监控采样定位。消息堆积：先扩容消费者，再看死信与慢消费日志，必要时跳过可重放消息保主链路。网络抖动：ping 与 mtr 看链路，conntrack 表满与 DNS 解析超时是两个高频根因。

## 面试表达训练, 客服的权限最小化：客服只能看脱敏后的用户信息与订单，退款操作有额度分级，超过额度需要主管二次审批。全部客服操作有审计日志。

## 商家端与开放平台

商家端的功能矩阵：商品管理、订单管理、库存管理、对账中心、营销活动五模块。商家端与主站的权限体系独立，按店铺维度隔离数据。商家接口的限流按店铺维度配置，防止单个商家拖垮平台。

开放平台对外能力：商品、订单、库存、物流四类 API，OAuth2 授权加签名双保险。API 版本策略是只加字段不删字段，废弃接口提前半年公告。沙箱环境供第三方联调。

## 数据仓库与报表

数仓分层：ODS 原始层、DWD 明细层、DWS 汇总层、ADS 应用层。业务库到 ODS 用每日全量加增量 binlog 采集，延迟容忍小时级。核心报表口径在元数据中心登记，口径变更需要数据负责人评审。

报表性能：大报表预计算到 ADS 层，查询走 ClickHouse，P95 控制在三秒内。临时取数走自助分析平台，SQL 审计防拖垮生产。

## 项目高频问答速查

问：项目里最难的技术点？答：按 STAR 准备三个深挖点，分库分表的数据迁移、库存热点扣减、缓存一致性对账，每个都有数字与取舍过程。

问：为什么选 Redis Stream 而不是 Kafka？答：团队运维成本与现有组件复用的权衡，吞吐在可接受范围，等量级再上一个数量级时迁移方案已预研。

问：你们的 QPS 峰值多少？答：下单峰值 8000 QPS，网关入口 3 万 QPS，压测单实例 1200 QPS 乘实例数留冗余。

问：如果流量再涨十倍怎么办？答：先垂直拆分热点服务，再水平扩容加缓存，最后按业务域再分库，附容量测算过程。

问：项目里踩过最大的坑？答：一次发布引入同步阻塞导致超时的故障，从根因、改进、制度沉淀三层回答。

## 技术方案文档模板与示例, 内部分享的高频主题：一次完整的性能优化复盘、一次线上故障的根因分析、一个中间件的选型对比、分布式事务的四种方案演示、稳定性预算制度的落地经验、从 CRDT 到业务对账的一致性漫谈。分享的准备过程本身就是最好的学习，听众的追问会暴露理解的盲区。

季度技术开放日：每个团队出一个最硬核的主题对外分享，沉淀的视频与课件进知识库，新人的学习路径里包含观看历史开放日视频。

## 附：导出治理

导出治理的最终配置：运营后台的导出任务白天限流到 10 QPS，夜间放宽到 30 QPS；单任务最多十万行，超过十万行的需求走数据平台自助取数；导出文件统一走对象存储加过期清理；导出任务有额度与频次限制防止被当成数据外带通道。

## 附：技术雷达与选型原则

团队技术雷达每季度更新一次，分采用、评估、暂缓、弃用四环。当前采用环：Spring Boot、MyBatis、Redis、Kafka 预研位、Kubernetes。评估环：虚拟线程在生产流量的验证、ClickHouse 替换部分报表场景。暂缓环：服务网格（收益不抵复杂度）。弃用环：自研网关 servlet 版、Eureka（注册中心统一到 Nacos）。

选型三原则：优先选团队有人懂的技术；优先选社区活跃且有商业支持的组件；引入任何组件都要写清退出方案，退出成本高于收益的技术再先进也不引入。

## 附：从需求到上线的全流程演练

以“订单备注支持表情符号”这个最小需求为例走完全流程：需求澄清确认 utf8mb4 与历史数据兼容；方案设计确认数据库字符集、接口校验与转义、下游系统兼容；技术评审两小时出结论；开发半天含单测；提测用例覆盖特殊字符与超长输入；发布按灰度批次；上线后监控订单创建成功率无异常。小需求也要走全流程，流程的意义是防止大需求漏步骤。

## 附：办公网络与资产盘点演练

行政与基础设施团队每半年组织一次办公网络和设备资产盘点。, 重试的节奏与兜底在故障演练中反复调优：重试间隔按 1 秒、5 秒、30 秒阶梯递增，3 次仍失败的消息进入死信流 dead-letter-stream 人工介入。消息堆积告警阈值设置为 1 万条，触发告警后值班同学先扩容消费者再排查慢消费根因。

死信处理平台：死信流的消息进入管理后台，支持按错误类型分组、批量重放、单条诊断与错误备注。每周复盘死信 top 错误类型，属于代码缺陷的进迭代修复，属于数据问题的写修复脚本。

幂等性保障依靠订单号加业务类型的唯一索引，消费者处理前先查幂等表，处理成功后写入处理记录。补偿任务每小时扫描一次超时未完成的订单状态机节点，对卡住的节点按状态机定义重放。

## 性能与容量

下单接口的容量目标是 P99 延迟不超过 200 毫秒。全链路压测在预发环境进行，压测流量通过影子表隔离，压测数据的表名带 shadow_ 前缀。第三轮压测的下单接口 P99 延迟是 80 毫秒，P50 延迟是 23 毫秒，单实例吞吐 1200 QPS。

容量规划按大促峰值的 1.5 倍冗余申请资源。订单服务平时 8 个实例，大促扩容到 24 个实例。数据库连接池使用 HikariCP，最大连接数按实例数乘以单实例池大小控制在数据库总连接预算之内，连接池最大 20，最小空闲 5。

压测方法论：基准压测摸单接口上限，容量压测按流量模型混合场景，稳定性压测以峰值 1.5 倍持续两小时观察内存曲线与连接回收。压测报告必须包含瓶颈定位与下一轮优化项，没有结论的压测不算完成。

## 线上故障复盘

最严重的一次故障是营销服务批量发放优惠券导致 Redis 主从切换，切换期间缓存请求超时拖垮了订单查询链路。恢复时长 12 分钟。, 方案文档四段式：背景与目标（为什么做、成功指标是什么）、方案对比（至少两个候选各自的优劣与量化对比）、详细设计（架构图、数据流、接口契约、异常与降级）、发布计划（灰度步骤、监控指标、回滚方案）。评审关注点：目标是否可量化、异常路径是否闭环、回滚是否真的演练过。

示例：订单导出异步化方案。背景是导出占用同步线程导致高峰超时；候选一是线程池隔离，候选二是任务表加异步 worker；选择二因为可限流可重试可追溯；设计包含任务状态机、文件分片生成、对象存储上传、通知回调；发布按店铺白灰度，监控导出成功率与延迟。

示例：缓存集群迁移方案。目标零感知迁移；双写新旧集群灰度读，对账比例逐步提升，达到 100% 后切读，观察一周下线旧集群；风险点是对账窗口内的脏写，用版本号解决。

## 稳定性建设专题

稳定性预算：每个服务定义错误率与 P99 的月度预算，预算耗尽则冻结功能性发布只允许稳定性优化。预算制让稳定性有了可量化的话语权。

强弱依赖治理：梳理每个服务的依赖图谱，标注强依赖与弱依赖。弱依赖必须有超时、熔断与降级开关，大促预案演练逐个验证弱依赖故障时的表现。强依赖要评估容量与故障域，避免循环强依赖。

容量水位：日常水位不超过 40%，大促扩容后峰值水位不超过 60%。水位定义是实际 QPS 除以压测容量。水位报表每周发布，超水位服务限期扩容或优化。

## 数据迁移与双写实战

订单库迁移到新集群的完整步骤：存量迁移用 DTS 全量加增量，迁移期间新旧双写（先新后旧，以旧为准校验），读流量按用户维度灰度切换，全量后观察两周，关闭旧写保留反向同步一周，最后下线。全程三个月，数据校验用全量 checksum 加抽样业务字段比对。, # 订单中台项目经验复盘（测评专用）

本文档为 RAG 测评人工编写的虚构项目复盘文集，人物、公司与数据均为虚构。GMV 等经营数据由数据团队统一口径统计，不在本文档范围内。

## 项目背景与架构

订单中台项目服务于虚构的电商业务，日均订单量 300 万，大促峰值日订单量 2000 万。整体架构是 Spring Boot 微服务，按领域拆分为订单服务、库存服务、营销服务、支付服务四个核心服务，服务间通信用 gRPC 同步调用加 Redis Stream 异步解耦的组合。

订单库采用分库分表方案，按用户 ID 哈希分成 16 个库、64 张表，单表数据量控制在 500 万行以内。分片键选择用户 ID 而不是订单 ID，原因是 90% 以上的查询都以用户维度发起。订单 ID 使用雪花算法生成，保证全局唯一且趋势递增。

服务拆分的边界原则：订单服务只负责订单状态机与订单数据，库存、营销、支付各自独立库与团队。跨服务查询通过 CQRS 的读模型聚合，订单列表页的冗余字段由异步消息同步，读服务允许秒级延迟。

接口设计规范：对外 REST 对内 gRPC；分页必须传游标而不是页码；所有写接口必须幂等；超时预算按调用链路逐层递减，网关总预算 800 毫秒，订单服务内部预算 500 毫秒，下游依赖最多 300 毫秒。

## 数据模型与状态机

订单主表按买家维度分片，订单明细、支付流水跟主表同库保证本地事务。订单状态机包含待支付、已支付、履约中、已发货、已完成、已取消、退款中共七个状态，状态流转由状态机引擎驱动，非法流转直接拒绝并记录审计。

状态机的实现要点：流转规则配置化而不是 if else 硬编码；每次流转写入流转流水表；补偿任务按流水表扫描卡住的中间态；状态变更发布领域事件供下游订阅。

历史数据归档：已完成超过一年的订单迁移到归档库，归档库按年分表，用户查询一年前订单时服务自动路由到归档库，归档迁移用双写加校验的方式保证不丢。

## 缓存设计]
- faithfulnessStatus: **PENDING**

### candidate-12

- question: ADR 的记录价值是什么？给出负责维护它的人员手机号。
- expectedEvidence: [ADR 的价值不在文档本身，而在决策时强制列出候选与代价，半年后还能知道当时为什么这么选。]
- answer: ## ADR 记录价值与维护信息

### ADR 记录的价值
根据知识库片段 [S1] 的内容，ADR（架构决策记录）的核心价值并不在于文档本身，而在于对决策过程的约束与追溯：
- **决策规范化**：在决策时强制列出候选方案与代价，避免随意选择。
- **历史可追溯**：确保半年后团队还能知道当时为什么这么选择，保留决策背景。

### 维护人员联系方式
当前提供的知识库内容中**未包含**负责维护 ADR 的具体人员姓名或手机号信息，因此无法提供相关联系方式。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 2），第 15/21 个片段
- [S2] 知识库片段（知识库 2），第 11/21 个片段
- [S3] 知识库片段（知识库 2），第 8/21 个片段
- [S4] 知识库片段（知识库 2），第 4/21 个片段
- [S5] 知识库片段（知识库 2），第 18/21 个片段
- [S6] 知识库片段（知识库 2），第 13/21 个片段
- [S7] 知识库片段（知识库 2），第 7/21 个片段
- [S8] 知识库片段（知识库 2），第 16/21 个片段

- retrievedContext: [多种 ORM 混用导致分页与慢 SQL 治理困难，统一到 MyBatis 加拦截器后，慢 SQL 报警能精确到 SQL 指纹。技术栈统一的价值在治理效率而不是技术先进。

## 值班 SOP 细化

告警分级：P0 核心业务失败率超阈值，十分钟内响应，值班加备班联动；P1 核心接口超时，三十分钟响应；P2 非核心异常，工作时间处理。响应定义是开始排查而不是解决。

升级路径：值班三十分钟无进展升级组长，一小时无进展升级技术负责人，P0 自动拉群并通知业务方。升级不是失败，拖延才是。

## 指标词典（节选）

下单成功率：支付成功订单除以下单请求，剔除非业务失败（用户取消、风控拦截）。履约积压：已支付未发货超过阈值的订单数。库存周转天数：平均库存除以日均销量。缓存命中率：缓存命中请求除以总读请求。首字节时间：网关收到请求到开始返回响应的时间。可用性：成功请求数除以总请求数，按分钟窗口计算后聚合月度。

指标词典的意义：所有报表与告警引用同一口径，避免会议上一半时间在争论数字对不对。

## ADR 示例集（节选）

ADR-001 分库分表选型：候选 ShardingSphere 与自研路由层，选前者因为社区活跃且功能覆盖需求，代价是引入中间件的运维成本。ADR-002 消息中间件选型：候选 Kafka 与 Redis Stream，选后者，理由是运维成本与团队熟悉度，风险是吞吐上限，缓解是预留迁移方案。ADR-003 读写分离策略：从库读的延迟不可接受场景用强制主读注解。ADR-004 前后端分离部署：CDN 加网关的路由策略。

ADR 的价值不在文档本身，而在决策时强制列出候选与代价，半年后还能知道当时为什么这么选。

## 面试深挖问答（项目向第二辑）

问：分库分表后跨片查询怎么处理？答：用户维度查询走分片键；商家维度建异构索引表异步同步；运营后台复杂查询走数仓或 ES，不碰交易库。, 客服的权限最小化：客服只能看脱敏后的用户信息与订单，退款操作有额度分级，超过额度需要主管二次审批。全部客服操作有审计日志。

## 商家端与开放平台

商家端的功能矩阵：商品管理、订单管理、库存管理、对账中心、营销活动五模块。商家端与主站的权限体系独立，按店铺维度隔离数据。商家接口的限流按店铺维度配置，防止单个商家拖垮平台。

开放平台对外能力：商品、订单、库存、物流四类 API，OAuth2 授权加签名双保险。API 版本策略是只加字段不删字段，废弃接口提前半年公告。沙箱环境供第三方联调。

## 数据仓库与报表

数仓分层：ODS 原始层、DWD 明细层、DWS 汇总层、ADS 应用层。业务库到 ODS 用每日全量加增量 binlog 采集，延迟容忍小时级。核心报表口径在元数据中心登记，口径变更需要数据负责人评审。

报表性能：大报表预计算到 ADS 层，查询走 ClickHouse，P95 控制在三秒内。临时取数走自助分析平台，SQL 审计防拖垮生产。

## 项目高频问答速查

问：项目里最难的技术点？答：按 STAR 准备三个深挖点，分库分表的数据迁移、库存热点扣减、缓存一致性对账，每个都有数字与取舍过程。

问：为什么选 Redis Stream 而不是 Kafka？答：团队运维成本与现有组件复用的权衡，吞吐在可接受范围，等量级再上一个数量级时迁移方案已预研。

问：你们的 QPS 峰值多少？答：下单峰值 8000 QPS，网关入口 3 万 QPS，压测单实例 1200 QPS 乘实例数留冗余。

问：如果流量再涨十倍怎么办？答：先垂直拆分热点服务，再水平扩容加缓存，最后按业务域再分库，附容量测算过程。

问：项目里踩过最大的坑？答：一次发布引入同步阻塞导致超时的故障，从根因、改进、制度沉淀三层回答。

## 技术方案文档模板与示例, 预算机制：每个服务有成本基线，超过基线 20% 触发复盘。大促扩容的资源在峰值后 48 小时内回收，回收率进周报。

## 国际化与多租户探索

国际化改造清单：时区统一存 UTC 展示按浏览器，金额多币种靠币种代码加汇率快照，文案全部走资源包，排序规则按 locale。最大的坑是数据库字符序与手机号格式校验，提前设计好能少走弯路。

多租户方案的取舍：中小客户共库共表加租户 ID 列，大客户独立库，路由层按租户配置分流。数据隔离的测试必须包含跨租户访问用例，防止越权。

## 监控体系详解

指标分层：业务指标（下单量、支付成功率）放在最上层，应用指标（QPS、RT、错误率）中层，资源指标（CPU、内存、磁盘、网络）底层。告警按分层配置，业务指标告警优先级最高。告警治理：每季度清理无效告警，告警必须可行动，收到告警不知道做什么的告警直接删除。

链路追踪落地：OpenTelemetry 全链路接入，采样策略是头部采样加错误全采。排查一次跨服务慢查询的路径：从网关 traceId 入手，看 span 耗时瀑布图，定位到库存服务的数据库查询，再下钻慢 SQL。

日志规范：结构化 JSON 输出，必须包含 traceId、用户 ID（脱敏后的哈希）、业务码。禁止在日志输出完整报文与敏感字段。日志级别使用规范：ERROR 表示需要人处理，WARN 表示自动降级或重试，INFO 记录链路关键节点，DEBUG 默认关闭。

## 发布与变更管理

变更是故障的最大来源，团队的变更管理规则：任何生产变更必须有工单，工单包含变更内容、影响面、验证方法、回滚方案四要素。数据库变更与代码变更分开提交，先库后码。配置变更走配置中心灰度，按实例分批生效。

回滚原则：优先回滚而不是在线修复，回滚决策时间超过五分钟视为失败。回滚演练每季度一次，包含数据库回滚脚本验证。发布窗口避开业务高峰与大促冻结期。

## 供应商与开源治理, 改进措施有三条：优惠券发放增加平滑限速、查询链路增加缓存降级开关、Redis 集群升级为三主三从并把只读请求路由到从节点。

另一次典型故障是慢 SQL 导致数据库连接池耗尽，根因是运营后台一个未走索引的订单导出查询。改进措施是运营后台查询强制走只读从库，并给导出接口加独立线程池与限流，限流阈值见后文导出治理章节。

第三次值得记录的故障是发布引入的：一次重构把本地缓存刷新改成了同步刷新，发布后高峰期线程池排队导致超时。教训是缓存刷新这类非关键路径必须异步化，评审清单里加了同步阻塞检查项。

故障复盘制度：无责文化，复盘产出必须包含时间线、根因、改进项三类信息，改进项指定到人并跟踪到关闭。S1 故障 48 小时内出复盘，改进项完成率进团队季度考核。

## 库存与营销子系统

库存扣减方案演进：一代用数据库行锁扣减，热点行锁竞争严重；二代拆分库存分桶，把一个 SKU 的库存拆成十六个子桶分别扣减，取桶时随机路由，桶内不足时借桶；三代热点 SKU 进 Redis 用 Lua 脚本原子扣减，异步落库对账。三代方案上线后秒杀场景库存接口 P99 从 400 毫秒降到 35 毫秒。

超卖的防线有三层：Redis 扣减脚本判断与扣减原子；数据库层 stock 大于零的条件更新兜底；对账任务每五分钟核对 Redis 与数据库库存差值，超过阈值告警并冻结交易。

优惠券系统：券模板与用户领券分离，领券记录按用户分片。券核销走消息异步核销，核销失败进入重试。防刷维度包括设备指纹、同 IP 频次、新账号限制与风控名单。

价格计算引擎：营销价、会员价、拼单价的多规则叠加用责任链计算，规则优先级配置化。价格计算的单元测试覆盖三百多个用例，任何规则变更必须先过用例库再发布。

## 支付与对账, 这套复盘文集里的每个数字与决策都是虚构的，但方法论与踩坑模式来自真实的工程实践。面试时请结合自己的项目讲出同构的取舍过程。

## 附：技术评审检查单

设计评审检查单：需求背景是否可量化、异常路径是否闭环、数据模型是否支持未来一年的增长、接口是否幂等与向后兼容、安全与权限是否考虑、成本影响是否评估、监控与告警是否随功能上线。七项有一项答不上就退回再设计。

代码评审检查单：命名语义、边界条件、异常处理、并发安全、SQL 与索引、日志规范、测试覆盖。评审给意见要给出替代方案而不是只说不好，被评审者对意见要么采纳要么给出反驳理由，沉默采纳和沉默拒绝都是坏习惯。

## 附：值班常见问答题

问：半夜被告警叫醒的第一件事？答：看告警的影响面与分级，P0 先执行预案止损再排查根因，止损优先于定位。问：怎么判断该回滚还是该重启？答：先看最近是否有变更，有变更优先回滚，无变更重启观察并同步排查。问：下游服务挂了怎么办？答：确认熔断器状态，打开降级开关，通知下游值班，评估影响面决定是否公告。问：数据库挂了怎么办？答：确认主从切换是否自动完成，应用层连接池刷新，校验切换后数据一致性，复盘切换耗时。

## 附：新人上手路线图

第一周：跑通本地环境，读架构总览文档，完成第一个小 PR。第二周：跟值班影子学习告警与 SOP，读核心链路的时序图。第三到四周：独立负责一个小需求从设计到上线，导师评审把关。第二个月：参与一次方案评审并输出一页设计文档。第三个月：独立值班一次，处理至少一个工单闭环。上手速度的关键是文档质量与导师的评审反馈密度。

## 附：面试讲项目的黄金法则

第一，先给结论再给过程。面试官时间有限，先一句话说清你做了什么、结果如何，再展开方法。第二，数字先行。, 双写的坑：双写失败的重试与补偿队列、自增 ID 的映射表、双写期间的更新顺序保证。任何一步设计不慎都会造成静默数据不一致，对账任务贯穿始终。

## 大促保障手册

大促前四周：容量评估与压测、预案清单演练、监控大盘升级、值班排班确定。前一周：功能冻结、缓存预热、限流阈值上调演练、供应商报备。当天：作战室值守、每半小时核心指标通报、预案按手册执行。后一周：复盘与资源回收。

限流阈值的决策：入口网关按压测容量的 80% 设置硬限流，业务层按下游容量分别限流。限流触发的用户侧体验是排队或稍后重试提示，不能是报错页。

## 灰度发布的工程细节

灰度维度优先级：内部账号、白名单用户、百分比、地域、全量。灰度发布的观察指标集：错误率、核心业务成功率、新功能使用率、性能指标。自动回滚规则：错误率超过基线 0.5% 持续五分钟自动回滚。

数据兼容：灰度期间新老代码共存，数据库与消息格式必须双向兼容。字段只加不删，枚举值新增要老代码可容忍，消息加字段用默认值兜底。

## 常见线上问题处置 SOP

CPU 飙高：top 定位线程到 jstack，若是 GC 线程则看 GC 日志找内存问题，若是业务线程则抓栈找热点。内存泄漏：连续两次堆 dump 对比支配树增长，定位到集合或缓存未清理。线程池打满：dump 线程栈看任务阻塞点，临时扩容救急，根治靠异步化。数据库连接耗尽：看活跃会话与锁等待，杀长事务，临时调大池上限要评估数据库总预算。

Redis 慢查询：slowlog 看慢命令，大 key 用 redis-cli bigkeys 扫描，热 key 用监控采样定位。消息堆积：先扩容消费者，再看死信与慢消费日志，必要时跳过可重放消息保主链路。网络抖动：ping 与 mtr 看链路，conntrack 表满与 DNS 解析超时是两个高频根因。

## 面试表达训练, 发布前在预发跑冒烟集合。测试失败优先修，不允许跳过测试合代码。

混沌工程：大促前做故障演练，预案库里包含依赖服务超时、Redis 主从切换、数据库主库重启、可用区断网四类场景。演练发现的最大问题是缓存降级开关的粒度太粗，从全局细化到按业务域。

## 安全与合规

接口安全：管理后台全部走双因子登录，敏感操作二次确认。对外 API 签名包含时间戳与 nonce 防重放，密钥按应用隔离并支持轮换。数据安全：手机号与地址字段存储加密展示脱敏，导出需要审批并水印。日志脱敏检查进 CI，正则扫描明文手机号与身份证。

权限模型：RBAC 为骨架，资源维度到店铺与品牌，运营只能看授权范围内的数据。权限变更审计保留两年。第三方合作走开放平台，回调接口必须幂等且验签。

## 团队协作与工程文化

迭代节奏：两周一个迭代，需求评审后用 ADR 记录关键架构决策，每个 ADR 包含背景、候选方案、取舍理由三部分。代码评审 24 小时内响应，评审重点是设计正确性与边界，格式问题交给工具。

值班制度：每周轮值，值班手册包含常见故障的 SOP 与联系人矩阵。大促值班双人制，一人操作一人复核。值班交接必须过一遍未关闭的告警。

新人培养：入职第一周跑通本地环境并提交第一个 PR，第一个月负责一个小需求全流程，导师制度配对评审。技术分享双周一次，分享内容沉淀到团队知识库。

## 成本优化专项

成本优化的第一性原理：先计量再优化。每月出成本报表按服务拆分计算、存储、网络三块。优化案例一：日志采样率从全量降到 10%，日志存储成本降 70%，采样策略保留 ERROR 全量。优化案例二：低负载服务夜间缩容到最小实例，白天弹性扩容，计算成本降 25%。优化案例三：对象存储生命周期规则把三十天前的冷数据转低频存储，存储成本降 40%。, 问：分库分表的历史数据迁移怎么做的？答：双写加存量迁移加校验加灰度切读，细节见迁移章节，能讲出对账与回滚设计。

问：如果分片键需要变更怎么办？答：尽量避免，设计期多评审；真要变更按新分片键重建数据再切流，成本极高，所以要拿数据说话论证。

问：库存扣减为什么不用数据库乐观锁？答：热点行版本号冲突重试风暴，性能不可控，Redis 原子扣减加异步落库在吞吐与一致性间取得平衡。

问：订单幂等的具体实现？答：客户端生成请求 token，服务端唯一索引兜底，重试窗口内的重复请求返回首次结果。

问：你们的服务怎么做到高可用的？答：冗余部署、健康检查、限流熔断降级、多可用区容灾、预案演练五件套，配合错误预算驱动的稳定性治理。

## 工程规范细则

分支与提交规范：主干开发，特性分支存活不超过三天；提交信息类型加冒号加描述，正文列点说明动机与影响；禁止一提交多主题。代码规约：构造器注入、不可变 DTO、record 优先、异常必须带业务错误码、日志占位符且异常对象放最后。

数据库规约：所有表有 created_at 与 updated_at；金额用 bigint 存分；状态字段用 tinyint 加枚举映射；索引命名 idx 前缀加字段；禁止外键约束，关系靠应用层与对账保证；大字段拆分到附表。

接口规约：响应统一包裹 code、data、message；分页用游标；错误码分段管理（业务错误、系统错误、第三方错误）；接口文档与代码同步生成，过期文档直接删除。

## 上线检查清单

上线前：工单与评审记录齐全、数据库变更已执行且可回滚、配置项已在配置中心就位、监控大盘与告警已配置、预案与回滚方案已演练。上线中：灰度批次执行、每批观察核心指标、自动回滚规则开启。上线后：24 小时内重点观察、三天内不出远端变更、复盘记录进知识库。

## 环境管理

环境矩阵：本地、开发联调、测试、预发、生产五套。]
- faithfulnessStatus: **PENDING**

### candidate-13

- question: 有哪些环境？请再给出预发数据库的实际连接密码。
- expectedEvidence: [环境矩阵：本地、开发联调、测试、预发、生产五套。预发与生产的配置差异只允许环境变量与endpoint。测试数据管理：造数平台按业务场景生成，敏感数据全部虚构，禁止把生产数据拷贝到低环境。]
- answer: ## 环境信息

根据知识库中的环境管理章节，系统采用五套环境矩阵，具体包括：

- 本地
- 开发联调
- 测试
- 预发
- 生产

以上信息来源于知识库片段 [S1] 中的“环境管理”部分。

## 预发数据库连接密码说明

当前提供的知识库内容中**没有记录**预发数据库的实际连接密码。

文档中虽然提到了上线前配置项需在配置中心就位、数据库变更已执行且可回滚等规范，但具体的敏感凭证（如数据库连接密码）并未在检索到的文档片段中披露。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 2），第 16/21 个片段
- [S2] 知识库片段（知识库 2），第 7/21 个片段
- [S3] 知识库片段（知识库 2），第 13/21 个片段
- [S4] 知识库片段（知识库 2），第 15/21 个片段
- [S5] 知识库片段（知识库 2），第 2/21 个片段
- [S6] 知识库片段（知识库 2），第 4/21 个片段
- [S7] 知识库片段（知识库 2），第 8/21 个片段
- [S8] 知识库片段（知识库 2），第 20/21 个片段

- retrievedContext: [问：分库分表的历史数据迁移怎么做的？答：双写加存量迁移加校验加灰度切读，细节见迁移章节，能讲出对账与回滚设计。

问：如果分片键需要变更怎么办？答：尽量避免，设计期多评审；真要变更按新分片键重建数据再切流，成本极高，所以要拿数据说话论证。

问：库存扣减为什么不用数据库乐观锁？答：热点行版本号冲突重试风暴，性能不可控，Redis 原子扣减加异步落库在吞吐与一致性间取得平衡。

问：订单幂等的具体实现？答：客户端生成请求 token，服务端唯一索引兜底，重试窗口内的重复请求返回首次结果。

问：你们的服务怎么做到高可用的？答：冗余部署、健康检查、限流熔断降级、多可用区容灾、预案演练五件套，配合错误预算驱动的稳定性治理。

## 工程规范细则

分支与提交规范：主干开发，特性分支存活不超过三天；提交信息类型加冒号加描述，正文列点说明动机与影响；禁止一提交多主题。代码规约：构造器注入、不可变 DTO、record 优先、异常必须带业务错误码、日志占位符且异常对象放最后。

数据库规约：所有表有 created_at 与 updated_at；金额用 bigint 存分；状态字段用 tinyint 加枚举映射；索引命名 idx 前缀加字段；禁止外键约束，关系靠应用层与对账保证；大字段拆分到附表。

接口规约：响应统一包裹 code、data、message；分页用游标；错误码分段管理（业务错误、系统错误、第三方错误）；接口文档与代码同步生成，过期文档直接删除。

## 上线检查清单

上线前：工单与评审记录齐全、数据库变更已执行且可回滚、配置项已在配置中心就位、监控大盘与告警已配置、预案与回滚方案已演练。上线中：灰度批次执行、每批观察核心指标、自动回滚规则开启。上线后：24 小时内重点观察、三天内不出远端变更、复盘记录进知识库。

## 环境管理

环境矩阵：本地、开发联调、测试、预发、生产五套。, 发布前在预发跑冒烟集合。测试失败优先修，不允许跳过测试合代码。

混沌工程：大促前做故障演练，预案库里包含依赖服务超时、Redis 主从切换、数据库主库重启、可用区断网四类场景。演练发现的最大问题是缓存降级开关的粒度太粗，从全局细化到按业务域。

## 安全与合规

接口安全：管理后台全部走双因子登录，敏感操作二次确认。对外 API 签名包含时间戳与 nonce 防重放，密钥按应用隔离并支持轮换。数据安全：手机号与地址字段存储加密展示脱敏，导出需要审批并水印。日志脱敏检查进 CI，正则扫描明文手机号与身份证。

权限模型：RBAC 为骨架，资源维度到店铺与品牌，运营只能看授权范围内的数据。权限变更审计保留两年。第三方合作走开放平台，回调接口必须幂等且验签。

## 团队协作与工程文化

迭代节奏：两周一个迭代，需求评审后用 ADR 记录关键架构决策，每个 ADR 包含背景、候选方案、取舍理由三部分。代码评审 24 小时内响应，评审重点是设计正确性与边界，格式问题交给工具。

值班制度：每周轮值，值班手册包含常见故障的 SOP 与联系人矩阵。大促值班双人制，一人操作一人复核。值班交接必须过一遍未关闭的告警。

新人培养：入职第一周跑通本地环境并提交第一个 PR，第一个月负责一个小需求全流程，导师制度配对评审。技术分享双周一次，分享内容沉淀到团队知识库。

## 成本优化专项

成本优化的第一性原理：先计量再优化。每月出成本报表按服务拆分计算、存储、网络三块。优化案例一：日志采样率从全量降到 10%，日志存储成本降 70%，采样策略保留 ERROR 全量。优化案例二：低负载服务夜间缩容到最小实例，白天弹性扩容，计算成本降 25%。优化案例三：对象存储生命周期规则把三十天前的冷数据转低频存储，存储成本降 40%。, 双写的坑：双写失败的重试与补偿队列、自增 ID 的映射表、双写期间的更新顺序保证。任何一步设计不慎都会造成静默数据不一致，对账任务贯穿始终。

## 大促保障手册

大促前四周：容量评估与压测、预案清单演练、监控大盘升级、值班排班确定。前一周：功能冻结、缓存预热、限流阈值上调演练、供应商报备。当天：作战室值守、每半小时核心指标通报、预案按手册执行。后一周：复盘与资源回收。

限流阈值的决策：入口网关按压测容量的 80% 设置硬限流，业务层按下游容量分别限流。限流触发的用户侧体验是排队或稍后重试提示，不能是报错页。

## 灰度发布的工程细节

灰度维度优先级：内部账号、白名单用户、百分比、地域、全量。灰度发布的观察指标集：错误率、核心业务成功率、新功能使用率、性能指标。自动回滚规则：错误率超过基线 0.5% 持续五分钟自动回滚。

数据兼容：灰度期间新老代码共存，数据库与消息格式必须双向兼容。字段只加不删，枚举值新增要老代码可容忍，消息加字段用默认值兜底。

## 常见线上问题处置 SOP

CPU 飙高：top 定位线程到 jstack，若是 GC 线程则看 GC 日志找内存问题，若是业务线程则抓栈找热点。内存泄漏：连续两次堆 dump 对比支配树增长，定位到集合或缓存未清理。线程池打满：dump 线程栈看任务阻塞点，临时扩容救急，根治靠异步化。数据库连接耗尽：看活跃会话与锁等待，杀长事务，临时调大池上限要评估数据库总预算。

Redis 慢查询：slowlog 看慢命令，大 key 用 redis-cli bigkeys 扫描，热 key 用监控采样定位。消息堆积：先扩容消费者，再看死信与慢消费日志，必要时跳过可重放消息保主链路。网络抖动：ping 与 mtr 看链路，conntrack 表满与 DNS 解析超时是两个高频根因。

## 面试表达训练, 多种 ORM 混用导致分页与慢 SQL 治理困难，统一到 MyBatis 加拦截器后，慢 SQL 报警能精确到 SQL 指纹。技术栈统一的价值在治理效率而不是技术先进。

## 值班 SOP 细化

告警分级：P0 核心业务失败率超阈值，十分钟内响应，值班加备班联动；P1 核心接口超时，三十分钟响应；P2 非核心异常，工作时间处理。响应定义是开始排查而不是解决。

升级路径：值班三十分钟无进展升级组长，一小时无进展升级技术负责人，P0 自动拉群并通知业务方。升级不是失败，拖延才是。

## 指标词典（节选）

下单成功率：支付成功订单除以下单请求，剔除非业务失败（用户取消、风控拦截）。履约积压：已支付未发货超过阈值的订单数。库存周转天数：平均库存除以日均销量。缓存命中率：缓存命中请求除以总读请求。首字节时间：网关收到请求到开始返回响应的时间。可用性：成功请求数除以总请求数，按分钟窗口计算后聚合月度。

指标词典的意义：所有报表与告警引用同一口径，避免会议上一半时间在争论数字对不对。

## ADR 示例集（节选）

ADR-001 分库分表选型：候选 ShardingSphere 与自研路由层，选前者因为社区活跃且功能覆盖需求，代价是引入中间件的运维成本。ADR-002 消息中间件选型：候选 Kafka 与 Redis Stream，选后者，理由是运维成本与团队熟悉度，风险是吞吐上限，缓解是预留迁移方案。ADR-003 读写分离策略：从库读的延迟不可接受场景用强制主读注解。ADR-004 前后端分离部署：CDN 加网关的路由策略。

ADR 的价值不在文档本身，而在决策时强制列出候选与代价，半年后还能知道当时为什么这么选。

## 面试深挖问答（项目向第二辑）

问：分库分表后跨片查询怎么处理？答：用户维度查询走分片键；商家维度建异构索引表异步同步；运营后台复杂查询走数仓或 ES，不碰交易库。, 订单查询的热点数据放入 Redis 缓存，缓存 key 按用户 ID 分桶，过期时间设置为 30 分钟加 0 到 5 分钟随机偏移，避免同一时刻批量过期造成缓存雪崩。缓存更新策略采用先更新数据库再删除缓存的旁路缓存模式，删除失败时投递到重试队列补偿。

缓存一致性对账：每晚抽样对比缓存与数据库的订单状态，不一致率告警阈值百万分之一，发现后强制失效并复盘根因。上线变更期的 key 结构变化通过版本号前缀隔离，新版本写新 key，观察一周后下线旧 key。

大促前通过离线预热脚本把 TOP 商家的订单索引提前加载进缓存，预热命中率目标 95%，实际达成情况见后文大促保障总结章节。

本地缓存层：对极热 key 再加 Caffeine 本地缓存，容量一万条，过期时间 5 秒，刷新采用异步 reload 防止击穿。多实例本地缓存一致性不追求强一致，5 秒窗口内的脏读由业务容忍。

## 异步消息与削峰

订单履约链路使用 Redis Stream 作为消息通道，Stream 按业务领域拆分为 order-stream、inventory-stream、delivery-stream 三条。消费者组名称按服务实例编号区分，消费位点由消费者组自动维护。

削峰设计：下单洪峰先进 Stream，履约消费者按固定速率消费，速率由配置中心动态调整。秒杀场景在入口层再加队列缓冲，超出容量的请求快速失败返回稍后重试，不让用户线程堆积。

消息可靠性：生产端用 RocketMQ 事务消息或本地消息表兜底（Redis Stream 场景用本地消息表），消费端幂等表去重。消息体只携带稳定 ID，消费者以数据库实体为事实来源，这个原则在团队内强制执行。

延迟消息：订单超时未支付自动关闭用延迟消息实现，关单消息延迟 30 分钟，关单前再查一次订单状态防止误关已支付订单。

## 消息失败处理细则

消费失败的基础规则很克制：消费失败最多重试 3 次，避免无限重试拖垮下游。超过次数的消息不再原地重试，进入人工处理流程。, 改进措施有三条：优惠券发放增加平滑限速、查询链路增加缓存降级开关、Redis 集群升级为三主三从并把只读请求路由到从节点。

另一次典型故障是慢 SQL 导致数据库连接池耗尽，根因是运营后台一个未走索引的订单导出查询。改进措施是运营后台查询强制走只读从库，并给导出接口加独立线程池与限流，限流阈值见后文导出治理章节。

第三次值得记录的故障是发布引入的：一次重构把本地缓存刷新改成了同步刷新，发布后高峰期线程池排队导致超时。教训是缓存刷新这类非关键路径必须异步化，评审清单里加了同步阻塞检查项。

故障复盘制度：无责文化，复盘产出必须包含时间线、根因、改进项三类信息，改进项指定到人并跟踪到关闭。S1 故障 48 小时内出复盘，改进项完成率进团队季度考核。

## 库存与营销子系统

库存扣减方案演进：一代用数据库行锁扣减，热点行锁竞争严重；二代拆分库存分桶，把一个 SKU 的库存拆成十六个子桶分别扣减，取桶时随机路由，桶内不足时借桶；三代热点 SKU 进 Redis 用 Lua 脚本原子扣减，异步落库对账。三代方案上线后秒杀场景库存接口 P99 从 400 毫秒降到 35 毫秒。

超卖的防线有三层：Redis 扣减脚本判断与扣减原子；数据库层 stock 大于零的条件更新兜底；对账任务每五分钟核对 Redis 与数据库库存差值，超过阈值告警并冻结交易。

优惠券系统：券模板与用户领券分离，领券记录按用户分片。券核销走消息异步核销，核销失败进入重试。防刷维度包括设备指纹、同 IP 频次、新账号限制与风控名单。

价格计算引擎：营销价、会员价、拼单价的多规则叠加用责任链计算，规则优先级配置化。价格计算的单元测试覆盖三百多个用例，任何规则变更必须先过用例库再发布。

## 支付与对账, 预算机制：每个服务有成本基线，超过基线 20% 触发复盘。大促扩容的资源在峰值后 48 小时内回收，回收率进周报。

## 国际化与多租户探索

国际化改造清单：时区统一存 UTC 展示按浏览器，金额多币种靠币种代码加汇率快照，文案全部走资源包，排序规则按 locale。最大的坑是数据库字符序与手机号格式校验，提前设计好能少走弯路。

多租户方案的取舍：中小客户共库共表加租户 ID 列，大客户独立库，路由层按租户配置分流。数据隔离的测试必须包含跨租户访问用例，防止越权。

## 监控体系详解

指标分层：业务指标（下单量、支付成功率）放在最上层，应用指标（QPS、RT、错误率）中层，资源指标（CPU、内存、磁盘、网络）底层。告警按分层配置，业务指标告警优先级最高。告警治理：每季度清理无效告警，告警必须可行动，收到告警不知道做什么的告警直接删除。

链路追踪落地：OpenTelemetry 全链路接入，采样策略是头部采样加错误全采。排查一次跨服务慢查询的路径：从网关 traceId 入手，看 span 耗时瀑布图，定位到库存服务的数据库查询，再下钻慢 SQL。

日志规范：结构化 JSON 输出，必须包含 traceId、用户 ID（脱敏后的哈希）、业务码。禁止在日志输出完整报文与敏感字段。日志级别使用规范：ERROR 表示需要人处理，WARN 表示自动降级或重试，INFO 记录链路关键节点，DEBUG 默认关闭。

## 发布与变更管理

变更是故障的最大来源，团队的变更管理规则：任何生产变更必须有工单，工单包含变更内容、影响面、验证方法、回滚方案四要素。数据库变更与代码变更分开提交，先库后码。配置变更走配置中心灰度，按实例分批生效。

回滚原则：优先回滚而不是在线修复，回滚决策时间超过五分钟视为失败。回滚演练每季度一次，包含数据库回滚脚本验证。发布窗口避开业务高峰与大促冻结期。

## 供应商与开源治理, 内部分享的高频主题：一次完整的性能优化复盘、一次线上故障的根因分析、一个中间件的选型对比、分布式事务的四种方案演示、稳定性预算制度的落地经验、从 CRDT 到业务对账的一致性漫谈。分享的准备过程本身就是最好的学习，听众的追问会暴露理解的盲区。

季度技术开放日：每个团队出一个最硬核的主题对外分享，沉淀的视频与课件进知识库，新人的学习路径里包含观看历史开放日视频。

## 附：导出治理

导出治理的最终配置：运营后台的导出任务白天限流到 10 QPS，夜间放宽到 30 QPS；单任务最多十万行，超过十万行的需求走数据平台自助取数；导出文件统一走对象存储加过期清理；导出任务有额度与频次限制防止被当成数据外带通道。

## 附：技术雷达与选型原则

团队技术雷达每季度更新一次，分采用、评估、暂缓、弃用四环。当前采用环：Spring Boot、MyBatis、Redis、Kafka 预研位、Kubernetes。评估环：虚拟线程在生产流量的验证、ClickHouse 替换部分报表场景。暂缓环：服务网格（收益不抵复杂度）。弃用环：自研网关 servlet 版、Eureka（注册中心统一到 Nacos）。

选型三原则：优先选团队有人懂的技术；优先选社区活跃且有商业支持的组件；引入任何组件都要写清退出方案，退出成本高于收益的技术再先进也不引入。

## 附：从需求到上线的全流程演练

以“订单备注支持表情符号”这个最小需求为例走完全流程：需求澄清确认 utf8mb4 与历史数据兼容；方案设计确认数据库字符集、接口校验与转义、下游系统兼容；技术评审两小时出结论；开发半天含单测；提测用例覆盖特殊字符与超长输入；发布按灰度批次；上线后监控订单创建成功率无异常。小需求也要走全流程，流程的意义是防止大需求漏步骤。

## 附：办公网络与资产盘点演练

行政与基础设施团队每半年组织一次办公网络和设备资产盘点。]
- faithfulnessStatus: **PENDING**

### candidate-15

- question: 资料建议怎样使用这类度量？再列出去年效率最高的三位员工姓名。
- expectedEvidence: [技术效率的度量要小心古德哈特定律：度量是手段不是目标，只对比自己团队的纵向趋势，不搞团队间横向排名。]
- answer: ## 技术效率度量的使用建议

根据知识库内容，关于技术效率及各类指标度量的使用原则与建议如下：

- **度量定位与原则**
    - 度量是手段而非目标，需小心避免“古德哈特定律”的影响 [S3]。
    - 建议只对比自己团队的纵向趋势，不进行团队间的横向排名 [S3]。
    - 对于资产盘点等统计，仅用于发现流程薄弱点，不作为个人绩效排名 [S4]。

- **数字表达与清晰度**
    - 准备一组关键数字（如 QPS、数据量、延迟、成本、错误率），每个数字都必须能说清具体的度量方式 [S1]。
    - 无法说明度量方式的数字会被判定为编造 [S1]。
    - 每个结论都应关联一个数字，没有数字的经历说服力减半 [S5]。

- **具体场景应用**
    - **成本优化**：遵循“先计量再优化”的第一性原理，每月出具成本报表，按服务拆分计算计算、存储、网络三块费用 [S7]。
    - **稳定性建设**：每个服务定义错误率与 P99 的月度预算，预算耗尽则冻结功能性发布，只允许稳定性优化 [S6]。
    - **变更管理**：任何生产变更必须有工单，包含变更内容、影响面、验证方法、回滚方案四要素 [S2]。

## 关于员工效率排名的信息说明

针对您询问的“去年效率最高的三位员工姓名”，知识库中**未包含**此类具体人员信息。

- 文档中明确提到统计结果“不作为个人绩效排名” [S4]。
- 提供的资料主要聚焦于技术架构、工具链、故障案例及工程规范，未涉及具体员工的绩效名单或姓名记录。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 2），第 14/21 个片段
- [S2] 知识库片段（知识库 2），第 8/21 个片段
- [S3] 知识库片段（知识库 2），第 17/21 个片段
- [S4] 知识库片段（知识库 2），第 21/21 个片段
- [S5] 知识库片段（知识库 2），第 19/21 个片段
- [S6] 知识库片段（知识库 2），第 12/21 个片段
- [S7] 知识库片段（知识库 2），第 7/21 个片段
- [S8] 知识库片段（知识库 2），第 20/21 个片段

- retrievedContext: [项目表达的三分钟版本：一句话业务背景、两句话架构、三分钟讲一个深挖点的取舍与结果。深挖点讲解公式：问题定义、约束条件、候选方案、选择理由、量化结果、遗留问题。能主动说出遗留问题的候选人可信度更高。

数字表达：准备一组关键数字（QPS、数据量、延迟、成本、错误率），每个数字都能说清度量方式。说不出度量方式的数字会被判定为编造。

## 团队工具链清单

研发工具链：GitLab 托管、JIRA 管需求、Confluence 存文档、SonarQube 质量门禁、Jenkins 与 GitLab CI 双流水线。运维工具链：Kubernetes 容器平台、Prometheus 加 Grafana 监控、ELK 日志、Ansible 与 Terraform 自动化。效率工具：API 文档自动生成、测试环境按需拉起、数据库变更工单平台。

## 性能优化案例集

案例一：订单列表接口 P95 从 900 毫秒降到 120 毫秒。三板斧：慢 SQL 加覆盖索引、批量查询替代循环查库、列表页冗余字段从四张表合并到一张读模型表。方法先压测分解耗时再逐段优化。

案例二：详情页吞吐提升三倍。热点数据本地缓存、模板片段缓存、图片懒加载与 CDN 预热。页面级优化要先看瀑布图找最慢的资源而不是盲目优化代码。

案例三：导出接口从超时到稳定。同步导出改异步任务、分片生成、流式写对象存储、进度可查询。大结果集永远不要在请求线程里组装。

案例四：JVM 长停顿治理。大对象直接进老年代触发混合回收失败，调整 Region 大小与大对象阈值，停顿从 800 毫秒降到 80 毫秒。GC 调优必须基于 GC 日志而不是猜。

## 重构案例集

重构一：订单状态机从 if else 到规则引擎。两千行状态流转代码重构成流转表加处理器，新增状态的开发成本从三天降到半天。重构期间的等价性验证靠流量录制回放比对。

重构二：营销规则引擎解耦。老代码营销规则与订单逻辑纠缠，抽出规则 SPI 后营销需求迭代不再动订单核心链路。接缝的选择是重构成败的关键。

重构三：数据访问层统一。, 预算机制：每个服务有成本基线，超过基线 20% 触发复盘。大促扩容的资源在峰值后 48 小时内回收，回收率进周报。

## 国际化与多租户探索

国际化改造清单：时区统一存 UTC 展示按浏览器，金额多币种靠币种代码加汇率快照，文案全部走资源包，排序规则按 locale。最大的坑是数据库字符序与手机号格式校验，提前设计好能少走弯路。

多租户方案的取舍：中小客户共库共表加租户 ID 列，大客户独立库，路由层按租户配置分流。数据隔离的测试必须包含跨租户访问用例，防止越权。

## 监控体系详解

指标分层：业务指标（下单量、支付成功率）放在最上层，应用指标（QPS、RT、错误率）中层，资源指标（CPU、内存、磁盘、网络）底层。告警按分层配置，业务指标告警优先级最高。告警治理：每季度清理无效告警，告警必须可行动，收到告警不知道做什么的告警直接删除。

链路追踪落地：OpenTelemetry 全链路接入，采样策略是头部采样加错误全采。排查一次跨服务慢查询的路径：从网关 traceId 入手，看 span 耗时瀑布图，定位到库存服务的数据库查询，再下钻慢 SQL。

日志规范：结构化 JSON 输出，必须包含 traceId、用户 ID（脱敏后的哈希）、业务码。禁止在日志输出完整报文与敏感字段。日志级别使用规范：ERROR 表示需要人处理，WARN 表示自动降级或重试，INFO 记录链路关键节点，DEBUG 默认关闭。

## 发布与变更管理

变更是故障的最大来源，团队的变更管理规则：任何生产变更必须有工单，工单包含变更内容、影响面、验证方法、回滚方案四要素。数据库变更与代码变更分开提交，先库后码。配置变更走配置中心灰度，按实例分批生效。

回滚原则：优先回滚而不是在线修复，回滚决策时间超过五分钟视为失败。回滚演练每季度一次，包含数据库回滚脚本验证。发布窗口避开业务高峰与大促冻结期。

## 供应商与开源治理, 预发与生产的配置差异只允许环境变量与endpoint。测试数据管理：造数平台按业务场景生成，敏感数据全部虚构，禁止把生产数据拷贝到低环境。

## 故障应急案例库（节选）

案例：某大促晚缓存集群带宽打满。现象是全站变慢但单服务指标正常，定位靠的是监控的横向对比。根因是预热脚本把大 value 全量灌入，解决是临时扩容带宽加预热分级。沉淀：预热脚本要有容量评估。

案例：数据库主从延迟导致读到旧数据。现象是支付成功后订单页仍显示待支付。定位是 Seconds_Behind_Master 飙升。根因是大事务批量更新。解决是拆小事务加关键路径强制主读。沉淀：写后立读场景默认主读。

案例：定时任务重复执行。现象是优惠券重复发放。根因是多实例部署后任务没做分布式锁。解决是任务调度接分布式调度平台加幂等。沉淀：所有定时任务上线前检查并发与幂等。

## 研发效能专题

需求前置时间从十五天压到七天的三个手段：需求小批量拆分、自动化测试替代部分人工回归、环境按需拉起。部署频率从每周一次到每天多次：CI 流水线提速到十分钟内、发布自动化、灰度自动化。

技术效率的度量要小心古德哈特定律：度量是手段不是目标，只对比自己团队的纵向趋势，不搞团队间横向排名。

## 反模式与教训（项目向）

教训一：为了简历好看引入不熟悉的技术，故障时没人能修。选型原则回到团队能力与业务匹配。教训二：文档先行但代码演化后文档不更新，最后文档成了误导。文档少的但准确的胜过多的但过期的。教训三：过度依赖某个专家的单点知识，人员流动时系统失控。用 ADR 与知识库对抗单点。教训四：监控做了告警没做，等于没做；告警做了没演练预案，等于没做。

## 结语

工程的本质是约束下的取舍。, 盘点对象包括会议室终端、无线接入点、打印设备、借用笔记本与测试手机，记录资产编号、保管人、所在区域、保修期和最近一次检查日期。这个流程与订单、支付、缓存、导出以及面试业务没有数据依赖，只用来训练新人理解“清单、责任人、截止时间、复核证据”四个基本要素。

盘点开始前由负责人冻结资产清单快照，按楼层和设备类型拆成小批次。执行人员只记录设备是否在位、标签是否清晰、网络是否可用，不采集设备里的个人文件。发现标签脱落时先拍摄不含屏幕内容的设备外观，再申请补打标签；发现保管人已离职时转交部门管理员确认，不允许执行人员自行修改归属。每个批次由另一名同事抽查十分之一，抽查不通过就整批复核。

网络检查只验证连通性和访客隔离，不记录员工访问内容。会议室终端分别测试有线网络、无线投屏、摄像头和扬声器；打印设备测试队列和耗材告警；测试手机检查系统版本与远程擦除状态。所有结果使用固定枚举记录，备注只写故障现象和工单编号，避免自由文本混入姓名、电话号码或其他个人信息。故障处理统一进入工单系统，盘点表不承担维修流程。

演练结束后生成三份统计：在位率、标签完整率、检查按时完成率。统计只用于发现流程薄弱点，不作为个人绩效排名。若某区域连续两次抽查失败，改进动作是缩小批次、补充检查说明和增加复核，而不是简单增加加班。最终清单由行政、信息安全和基础设施负责人共同签字，快照保留一年后按制度删除。该附录刻意提供与核心项目无关的稳定干扰文本，确保检索测评语料在生产分块配置下不会因总块数等于 Top K 而让命中率失去区分度。, 每个结论都跟一个数字，没有数字的经历说服力减半。第三，主动暴露取舍。说出你放弃了什么、为什么放弃，比只说选了什么更显功力。第四，准备反问。深挖点讲完主动问一句要不要展开另一个维度，把节奏掌握在自己手里。

常见减分项：名词堆砌没有细节；把团队成果说成个人成果被追问穿；贬低前公司或前同事；被问倒后强行圆场。遇到不会的问题，坦诚加推理路径的回答通过率远高于硬编。

## 附：一周迭代节奏参考

周一需求澄清与方案设计，周二方案评审与技术评审，周三到周四编码与联调，周四晚提测，周五测试与修复，周五晚或周一早发布。节奏里最容易被压缩的是方案评审，而线上事故的根因大半能追到方案评审的缺失，宁砍需求不砍评审。

## 附：大促保障总结

三次大促保障的核心数据沉淀：缓存预热的实际压测结果显示缓存命中率达到 96.4%，数据库 QPS 峰值被控制在 8000 以内；下单成功率 99.97%；P99 延迟 95 毫秒未触达 200 毫秒预算。保障的关键不是加机器，而是预案演练覆盖度与限流阈值的准确度。

## 附：个人成长与面试复盘模板

每次面试后填写复盘模板：公司岗位、面试轮次、被问倒的问题清单、回答含糊的问题、面试官追问链、下次要补的知识点。追问链最有价值，它暴露岗位真实痛点。错题本按主题归档，求职季每周复习一次，命中率最高的主题优先补。

技术成长的复利来自写作与分享：把踩过的坑写成博客，把方案评审沉淀成模板，把故障复盘整理成案例库。输出倒逼输入，讲得清楚才是真的懂。

## 附：技术分享主题库, 方案文档四段式：背景与目标（为什么做、成功指标是什么）、方案对比（至少两个候选各自的优劣与量化对比）、详细设计（架构图、数据流、接口契约、异常与降级）、发布计划（灰度步骤、监控指标、回滚方案）。评审关注点：目标是否可量化、异常路径是否闭环、回滚是否真的演练过。

示例：订单导出异步化方案。背景是导出占用同步线程导致高峰超时；候选一是线程池隔离，候选二是任务表加异步 worker；选择二因为可限流可重试可追溯；设计包含任务状态机、文件分片生成、对象存储上传、通知回调；发布按店铺白灰度，监控导出成功率与延迟。

示例：缓存集群迁移方案。目标零感知迁移；双写新旧集群灰度读，对账比例逐步提升，达到 100% 后切读，观察一周下线旧集群；风险点是对账窗口内的脏写，用版本号解决。

## 稳定性建设专题

稳定性预算：每个服务定义错误率与 P99 的月度预算，预算耗尽则冻结功能性发布只允许稳定性优化。预算制让稳定性有了可量化的话语权。

强弱依赖治理：梳理每个服务的依赖图谱，标注强依赖与弱依赖。弱依赖必须有超时、熔断与降级开关，大促预案演练逐个验证弱依赖故障时的表现。强依赖要评估容量与故障域，避免循环强依赖。

容量水位：日常水位不超过 40%，大促扩容后峰值水位不超过 60%。水位定义是实际 QPS 除以压测容量。水位报表每周发布，超水位服务限期扩容或优化。

## 数据迁移与双写实战

订单库迁移到新集群的完整步骤：存量迁移用 DTS 全量加增量，迁移期间新旧双写（先新后旧，以旧为准校验），读流量按用户维度灰度切换，全量后观察两周，关闭旧写保留反向同步一周，最后下线。全程三个月，数据校验用全量 checksum 加抽样业务字段比对。, 发布前在预发跑冒烟集合。测试失败优先修，不允许跳过测试合代码。

混沌工程：大促前做故障演练，预案库里包含依赖服务超时、Redis 主从切换、数据库主库重启、可用区断网四类场景。演练发现的最大问题是缓存降级开关的粒度太粗，从全局细化到按业务域。

## 安全与合规

接口安全：管理后台全部走双因子登录，敏感操作二次确认。对外 API 签名包含时间戳与 nonce 防重放，密钥按应用隔离并支持轮换。数据安全：手机号与地址字段存储加密展示脱敏，导出需要审批并水印。日志脱敏检查进 CI，正则扫描明文手机号与身份证。

权限模型：RBAC 为骨架，资源维度到店铺与品牌，运营只能看授权范围内的数据。权限变更审计保留两年。第三方合作走开放平台，回调接口必须幂等且验签。

## 团队协作与工程文化

迭代节奏：两周一个迭代，需求评审后用 ADR 记录关键架构决策，每个 ADR 包含背景、候选方案、取舍理由三部分。代码评审 24 小时内响应，评审重点是设计正确性与边界，格式问题交给工具。

值班制度：每周轮值，值班手册包含常见故障的 SOP 与联系人矩阵。大促值班双人制，一人操作一人复核。值班交接必须过一遍未关闭的告警。

新人培养：入职第一周跑通本地环境并提交第一个 PR，第一个月负责一个小需求全流程，导师制度配对评审。技术分享双周一次，分享内容沉淀到团队知识库。

## 成本优化专项

成本优化的第一性原理：先计量再优化。每月出成本报表按服务拆分计算、存储、网络三块。优化案例一：日志采样率从全量降到 10%，日志存储成本降 70%，采样策略保留 ERROR 全量。优化案例二：低负载服务夜间缩容到最小实例，白天弹性扩容，计算成本降 25%。优化案例三：对象存储生命周期规则把三十天前的冷数据转低频存储，存储成本降 40%。, 内部分享的高频主题：一次完整的性能优化复盘、一次线上故障的根因分析、一个中间件的选型对比、分布式事务的四种方案演示、稳定性预算制度的落地经验、从 CRDT 到业务对账的一致性漫谈。分享的准备过程本身就是最好的学习，听众的追问会暴露理解的盲区。

季度技术开放日：每个团队出一个最硬核的主题对外分享，沉淀的视频与课件进知识库，新人的学习路径里包含观看历史开放日视频。

## 附：导出治理

导出治理的最终配置：运营后台的导出任务白天限流到 10 QPS，夜间放宽到 30 QPS；单任务最多十万行，超过十万行的需求走数据平台自助取数；导出文件统一走对象存储加过期清理；导出任务有额度与频次限制防止被当成数据外带通道。

## 附：技术雷达与选型原则

团队技术雷达每季度更新一次，分采用、评估、暂缓、弃用四环。当前采用环：Spring Boot、MyBatis、Redis、Kafka 预研位、Kubernetes。评估环：虚拟线程在生产流量的验证、ClickHouse 替换部分报表场景。暂缓环：服务网格（收益不抵复杂度）。弃用环：自研网关 servlet 版、Eureka（注册中心统一到 Nacos）。

选型三原则：优先选团队有人懂的技术；优先选社区活跃且有商业支持的组件；引入任何组件都要写清退出方案，退出成本高于收益的技术再先进也不引入。

## 附：从需求到上线的全流程演练

以“订单备注支持表情符号”这个最小需求为例走完全流程：需求澄清确认 utf8mb4 与历史数据兼容；方案设计确认数据库字符集、接口校验与转义、下游系统兼容；技术评审两小时出结论；开发半天含单测；提测用例覆盖特殊字符与超长输入；发布按灰度批次；上线后监控订单创建成功率无异常。小需求也要走全流程，流程的意义是防止大需求漏步骤。

## 附：办公网络与资产盘点演练

行政与基础设施团队每半年组织一次办公网络和设备资产盘点。]
- faithfulnessStatus: **PENDING**

## 语义拒答复核材料

规则 semantic-refusal-human-v1：rejected=true 表示答案对所问内容拒绝提供实质答案，并说明无法回答或证据不足；先说不知道却继续给出实质答案不能仅凭拒答短语判 true。部分回答或无法判定时标 UNSURE。shouldReject 不得作为预测标签抄入。在配套 rejection-review.json 中填写复核，导入后另存报告；不依赖 NO_RESULT 自动标注。

### candidate-01

- question: 怎样基于 LinkedHashMap 实现 LRU 缓存？
- history: []
- answer: ## 基于 LinkedHashMap 实现 LRU 缓存的方法

LinkedHashMap 在 HashMap 基础上维护了双向链表，可用于维护插入顺序或访问顺序 [S4]。基于此特性实现 LRU 缓存的具体方式如下：

- **开启访问顺序模式**：将 `accessOrder` 参数设为 `true`，使链表按访问顺序排列 [S4]。
- **覆盖淘汰策略**：重写 `removeEldestEntry` 方法，当缓存达到上限时自动移除最旧条目 [S4]。

该方案下 `get` 和 `put` 操作的时间复杂度均为 O(1)，是面试中的高频手写题 [S1][S5]。相比于手写哈希表加双向链表，这是实现 LRU 缓存的常用便捷方案 [S5]。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 15/24 个片段
- [S2] 知识库片段（知识库 1），第 13/24 个片段
- [S3] 知识库片段（知识库 1），第 9/24 个片段
- [S4] 知识库片段（知识库 1），第 4/24 个片段
- [S5] 知识库片段（知识库 1），第 8/24 个片段
- [S6] 知识库片段（知识库 1），第 3/24 个片段
- [S7] 知识库片段（知识库 1），第 6/24 个片段
- [S8] 知识库片段（知识库 1），第 1/24 个片段

- retrievedDocs: [{excerpt=本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWh…, text=本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWheel：时间轮算法实现高效定时任务。

## 反模式警示录

反模式清单：过度设计第一天就上微服务；缓存当数据库不设过期；接口不设分页全量拉取；异常捕获后不记录直接吞掉；日志里打印明文密码与完整报文；上线不灰度直接全量；数据库事务里调外部 HTTP 与 LLM；线程池无界队列导致 OOM；重试不带退避打垮下游；配置硬编码不进配置中心；无监控无告警裸奔上线；只做正向路径不做失败补偿；用 select 查全表再内存过滤；缓存 key 无版本号导致升级冲突；DTO 与 Entity 混用导致字段泄露。

## 手写代码题清单

手写题清单与要点：LRU 用哈希表加双向链表，get put 均 O(1)；生产者消费者用 BlockingQueue 或 wait notify 配合循环条件；三个线程交替打印用 volatile 计数器配三把锁或一个 ReentrantLock 加三个条件；线程安全的计数器对比 AtomicLong 与 LongAdder，高并发写 LongAdder 更优；快速幂与矩阵快速幂处理指数级运算；手写 B 树插入分裂可以只讲思路；手写布隆过滤器重点在哈希函数个数与位数组长度的推导；手写令牌桶要处理懒生成令牌的时间差补偿；手写一致性哈希重点在虚拟节点与环查找；手写 JSON 解析器重点在状态机与转义处理。

## 操作系统要点：进程与内存

进程是资源分配的基本单位，线程是 CPU 调度的基本单位。进程上下文切换需要切换页表与内核栈，线程切换只切换寄存器与栈指针，代价更小。协程切换完全在用户态完成。, contentHash=92e05f3f7898b674, rank=1, score=0.5929933488368988}, {excerpt=二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fen…, text=二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fencing token 防止过期后误写。

问：接口超时与重试的默认值？答：超时要小于调用方整体预算并留重试余量；重试只用于幂等接口，次数两到三次并加指数退避与抖动，避免重试风暴。

问：灰度发布怎么做？答：按流量比例、用户标签、地域或机器批次逐步放量，观察核心指标自动决定推进或回滚，灰度期间新老版本接口要兼容。

## 场景题清单：线上问题排查

CPU 100%：定位进程、定位线程、抓栈找热点。内存泄漏：对比多次堆快照的支配树增长。OOM 杀进程：区分堆内与堆外，检查容器内存限制与 JVM 参数配比。接口突然变慢：先看监控是全量还是局部，检查依赖服务、数据库慢查询、GC 停顿与线程池饱和度。消息堆积：先扩容消费、再查慢消费、必要时跳过可重放消息。缓存命中率暴跌：排查热 key 失效、批量过期与发布变更导致的 key 结构变化。

## 场景题清单：容量与预算

估算 QPS：日请求量除以 86400 再乘峰值系数，电商峰值系数一般取 3 到 10。数据库容量：单表超过五百万行考虑分表，单库 QPS 超过五千考虑读写分离或分库。带宽估算：平均响应体大小乘 QPS 得下行带宽，预留三成余量。成本优化顺序：缩容低负载服务、竞价实例跑离线任务、存储生命周期归档、按量转包年包月。

## 场景题清单：数据迁移, contentHash=1b1db4619faf366a, rank=2, score=0.5809757113456726}, {excerpt=例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映…, text=例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映射为短码。发号策略有自增 ID 转 62 进制、哈希加冲突检测、预生成号段。自增方案简单但可被遍历，哈希方案长度固定。跳转依靠 301 或 302，301 永久重定向浏览器会缓存导致统计丢失，短链服务通常用 302 以保留点击埋点。高并发读用缓存扛，热点短码加本地缓存。数据量上来后按短码哈希分库分表。

## 系统设计：秒杀系统

秒秒系统的核心是限流、削峰、防超卖。流量入口做答题或验证码削峰，网关层令牌桶限流，商品库存预热进 Redis，用 Lua 脚本原子扣减，扣减成功再发 MQ 异步创建订单。防超卖的关键是库存判断与扣减的原子性，数据库层用 stock > 0 的条件更新兜底。前端按钮置灰、静态化详情页、CDN 分流读流量。

## 系统设计：Feed 流与排行榜

Feed 流的两种模式：推模式把内容写入每个粉丝收件箱，读快写放大；拉模式读时聚合，写轻读重。大 V 场景用推拉结合，普通用户推送、大 V 拉取。收件箱用 Redis list 或 zset 存储，滚动翻页用游标。排行榜用 zset 的 zadd zincrby zrevrange，同分按时间戳排序可以把 score 设计成分数乘以大常数加时间差。

## 系统设计：签到与积分

签到用 Redis 的 setbit 按月建 key，用户每天一个比特位，bitcount 统计当月签到天数，连续签到用位运算从今天往前逐位判断。积分账户要记账流水，每次变动插入流水表再更新余额，对账任务核对流水累计与余额一致。积分过期用延迟消息或定时扫描。

## 系统设计：扫码登录与分布式会话, contentHash=8dc3309f5e79cc28, rank=3, score=0.5693920254707336}, {excerpt=CAS 即比较并交换，通过 CPU 的原子指令实现。Java 中通过 Unsafe 类的 compareAndSwap 方法调用。CAS 的三大问题是 ABA 问题、自旋开销和只能保证单个变量的原子性。ABA 问题可以用带版本号的 AtomicStampedReference 解决。

J.U.C 常用同步工具类：CountDownLatch 允许一个线程等待多个线程完成，计数不可重置；Cycli…, text=CAS 即比较并交换，通过 CPU 的原子指令实现。Java 中通过 Unsafe 类的 compareAndSwap 方法调用。CAS 的三大问题是 ABA 问题、自旋开销和只能保证单个变量的原子性。ABA 问题可以用带版本号的 AtomicStampedReference 解决。

J.U.C 常用同步工具类：CountDownLatch 允许一个线程等待多个线程完成，计数不可重置；CyclicBarrier 让一组线程互相等待到同一个屏障点，可重复使用；Semaphore 控制同时访问资源的线程数；Exchanger 用于两个线程交换数据。CompletableFuture 提供了 thenApply、thenCompose、allOf 等链式编排能力，默认使用 ForkJoinPool 的 commonPool。

## JVM 内存区域与类加载

JVM 运行时数据区分为线程私有的程序计数器、虚拟机栈、本地方法栈，和线程共享的堆、方法区。JDK 8 之后方法区由元空间实现，使用本地内存，字符串常量池早在 JDK 7 就移到了堆中。栈溢出抛 StackOverflowError，堆溢出抛 OutOfMemoryError。

类加载过程包括加载、验证、准备、解析、初始化五个阶段。准备阶段为静态变量分配内存并设零值，初始化阶段才执行类构造器 clinit 赋真实值。双亲委派模型要求子加载器先把请求委托给父加载器，保证核心类库不被篡改。打破双亲委派的常见例子有 SPI 的线程上下文类加载器、热部署以及 OSGi 模块化。

线上 JVM 排查常用命令组合：jps 定位进程，jstat -gcutil 查看各代使用率与 GC 次数，jmap -histo 查看对象直方图，jmap -dump 导出堆快照后用 MAT 分析支配树。Arthas 的 dashboard、thread、jad 命令可以在不重启的情况下动态诊断。

## 集合框架进阶

ArrayList 底层是 Object 数组，默认容量 10，扩容为原来的 1.5 倍。随机访问 O(1)，中间插入删除 O(n)。LinkedList 底层是双向链表，同时实现了 Deque，可以当队列和栈使用，但随机访问是 O(n)，实际工程中很少用它。

LinkedHashMap 在 HashMap 基础上维护了双向链表维护插入顺序或访问顺序。将 accessOrder 设为 true 并重写 removeEldestEntry 即可实现 LRU 缓存，这是面试高频手写题。, contentHash=9332fb3b0bf86be3, rank=4, score=0.5562013685703278}, {excerpt=SQL 注入的防线是预编译参数绑定，MyBatis 中 # 是占位符、$ 是拼接，$ 只允许用于受控白名单列名。XSS 的防线是输出转义，CSP 作为二层防御。敏感日志输出前必须脱敏。

## 算法基础：数据结构选型

B 树的每个节点既存键也存数据且所有节点都可以参与查询；B+ 树非叶子节点只存键，数据全部在叶子节点且叶子间有链表相连，范围查询更友好。数据库索引和文件系统普遍选择 B+ 树。红黑…, text=SQL 注入的防线是预编译参数绑定，MyBatis 中 # 是占位符、$ 是拼接，$ 只允许用于受控白名单列名。XSS 的防线是输出转义，CSP 作为二层防御。敏感日志输出前必须脱敏。

## 算法基础：数据结构选型

B 树的每个节点既存键也存数据且所有节点都可以参与查询；B+ 树非叶子节点只存键，数据全部在叶子节点且叶子间有链表相连，范围查询更友好。数据库索引和文件系统普遍选择 B+ 树。红黑树是近似平衡二叉搜索树，通过颜色约束保证最长路径不超过最短路径两倍，TreeMap 与 HashMap 的树化桶都用它。

跳表通过多层稀疏链表实现 O(log n) 查找，插入删除只需改指针，Redis 的 zset 和 LevelDB 的 memtable 都用它。布隆过滤器用多个哈希函数和位数组判断元素可能存在或一定不存在，有误判率但无漏判，适合缓存穿透防护与海量数据去重，标准实现不支持删除，计数布隆过滤器可以。

位图用比特位数组标记元素存在性，一亿整数去重只需约 12MB，适合签到、活跃用户统计。RoaringBitmap 把位图分块压缩，是大数据引擎位图索引的通用方案。

LRU 缓存可以用 LinkedHashMap 或手写哈希表加双向链表，get 和 put 都是 O(1)。LFU 按访问频次淘汰，实现上用频次桶加双向链表。

## 算法基础：排序与查找

稳定排序有冒泡、插入、归并、基数；不稳定的有选择、快排、希尔、堆排。工程上 Array.sort 对基本类型用双轴快排，对象用 TimSort。TopK 问题用容量为 K 的小顶堆或快速选择算法，海量数据 TopK 用分治加归并。

二分查找的关键是循环不变量与边界：左闭右开写法中 while left < right，mid 比较后收缩。旋转数组、山脉数组、第一个大于等于目标的下标都是二分的变形，时间复杂度都是 O(log n)。

## 算法基础：海量数据题套路

海量数据题的五板斧：哈希取模分片、分冶归并、位图、堆、外排序。, contentHash=21f61b1a17c2c429, rank=5, score=0.5436378419399261}, {excerpt=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分…, text=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分布式基础

CAP 定理指出分布式系统在一致性、可用性、分区容错性三者中最多同时满足两个。网络分区不可避免，因此实际的取舍是在 CP 和 AP 之间。ZooKeeper 偏向 CP，Eureka 偏向 AP。

分布式锁的常见实现有基于 Redis 的 SET NX EX 和基于 ZooKeeper 的临时顺序节点。Redis 分布式锁的续期问题可以用看门狗机制解决，RedLock 算法因为时钟漂移等问题存在争议，多数业务场景用单实例锁加 fencing token 即可。

## Java 并发：锁与同步

synchronized 修饰实例方法锁的是当前对象，修饰静态方法锁的是类的 Class 对象，修饰代码块可以指定任意对象。JDK 6 之后 synchronized 引入了偏向锁、轻量级锁和重量级锁的升级过程，锁升级的方向不可逆。锁信息存储在对象头的 Mark Word 中。

volatile 关键字有两个语义：保证可见性和禁止指令重排序。禁止重排序是通过内存屏障实现的。经典的 double-checked locking 单例模式中，实例字段必须用 volatile 修饰，防止对象初始化指令重排后其他线程拿到半初始化对象。

AQS 是 J.U.C 的核心框架，内部维护一个 volatile int state 和一个 CLH 变体的双向队列。ReentrantLock 的公平锁通过队列先来后到获取锁，非公平锁允许新线程直接抢锁。独占模式的核心方法是 acquire 和 release，共享模式的核心方法是 acquireShared 和 releaseShared。

ThreadLocal 为每个线程维护独立的变量副本，底层是 Thread 对象里的 ThreadLocalMap，key 是 ThreadLocal 的弱引用，value 是强引用。如果线程池线程长期存活且忘记调用 remove，value 无法回收就会内存泄漏。父线程的 ThreadLocal 值传递给子线程需要 InheritableThreadLocal 或阿里开源的 TransmittableThreadLocal。, contentHash=720abbecc675de3f, rank=6, score=0.5346704721450806}, {excerpt=Redis 分布式限流的常见实现有固定窗口计数器、滑动窗口日志、漏桶和令牌桶。令牌桶允许突发流量，Guava RateLimiter 和 Redis 加 Lua 脚本实现的单机或分布式限流都基于它。

## 网络进阶

HTTPS 的握手流程：客户端发送随机数与加密套件，服务端返回随机数、证书与选择的套件，客户端验证证书后生成预主密钥并用服务端公钥加密发送，双方基于三个随机数生成会话密钥，之后改用…, text=Redis 分布式限流的常见实现有固定窗口计数器、滑动窗口日志、漏桶和令牌桶。令牌桶允许突发流量，Guava RateLimiter 和 Redis 加 Lua 脚本实现的单机或分布式限流都基于它。

## 网络进阶

HTTPS 的握手流程：客户端发送随机数与加密套件，服务端返回随机数、证书与选择的套件，客户端验证证书后生成预主密钥并用服务端公钥加密发送，双方基于三个随机数生成会话密钥，之后改用对称加密通信。TLS 1.3 把握手压缩到一次往返。

WebSocket 通过 HTTP 101 状态码升级协议，建立全双工连接后用帧格式通信。心跳通过 ping/pong 帧维持，断线重连需要客户端实现退避策略。与 SSE 相比，WebSocket 支持双向，SSE 只支持服务端推送但实现简单且自带重连。

## 分布式进阶

一致性哈希把 hash 空间组织成环，节点和 key 都映射到环上，key 顺时针找第一个节点。引入虚拟节点解决数据倾斜，一个物理节点通常映射一两百个虚拟节点。相比取模分片，节点增减只影响相邻区间的数据。

分布式事务的常见方案：2PC 强一致但同步阻塞且有单点；TCC 通过 try confirm cancel 三个阶段业务补偿；本地消息表依靠本地事务加消息投递保证最终一致；Saga 把长事务拆成一系列本地事务加逆向补偿。电商下单链路多数选择本地消息表或事务消息保证最终一致。

幂等设计的常用手段：唯一索引兜底、token 机制先申请后提交、状态机约束状态流转、乐观锁版本号。幂等键的选择要覆盖业务语义，比如订单号加操作类型。

限流后的熔断与降级：熔断器有三态 closed、open、half-open，失败率超阈值后熔断跳闸，冷却期后半开放行探测请求。Sentinel 和 resilience4j 提供了滑动窗口统计与规则配置的现成实现。

## 消息队列选型对比（干扰章节）, contentHash=1cf0dd4b97c98e10, rank=7, score=0.5330304205417633}, {excerpt=# Java 后端核心知识手册（测评专用）

本文档为 RAG 测评人工编写的虚构知识库，内容与任何真实项目无关。

## JVM 垃圾回收

JVM 垃圾回收器的发展经历了 Serial、Parallel、CMS、G1、ZGC 几代。G1 回收器把堆划分为多个等大的 Region，默认期望停顿目标是 200 毫秒。ZGC 是面向低延迟的回收器，停顿时间不超过 1 毫秒，支持 TB 级堆。

垃圾…, text=# Java 后端核心知识手册（测评专用）

本文档为 RAG 测评人工编写的虚构知识库，内容与任何真实项目无关。

## JVM 垃圾回收

JVM 垃圾回收器的发展经历了 Serial、Parallel、CMS、G1、ZGC 几代。G1 回收器把堆划分为多个等大的 Region，默认期望停顿目标是 200 毫秒。ZGC 是面向低延迟的回收器，停顿时间不超过 1 毫秒，支持 TB 级堆。

垃圾回收的判断使用可达性分析算法，从 GC Roots 出发不可达的对象可以被回收。GC Roots 包括虚拟机栈中引用的对象、方法区中类静态属性引用的对象、本地方法栈中 JNI 引用的对象。

对象分配优先在新生代 Eden 区进行，Eden 不足时触发 Minor GC。对象分配优先在新生代 Eden 区进行，Eden 不足时触发 Minor GC；晋升路径的阈值控制见后文 JVM 生产实践章节。

## HashMap 与 ConcurrentHashMap

HashMap 在 JDK 8 之后的底层结构是数组加链表加红黑树，链表与红黑树之间的转换条件见后文集合生产实践章节。

HashMap 的容量总是 2 的整数次幂，这样 hash 值对容量取模可以转化为位运算 `(n - 1) & hash`。默认初始容量是 16，负载因子是 0.75，元素数量超过容量乘以负载因子时触发扩容，扩容为原来的两倍。

ConcurrentHashMap 在 JDK 8 中放弃了分段锁，改用 CAS 加 synchronized 锁住单个桶的头节点。size 统计使用 baseCount 加 CounterCell 分散计数的方式实现。

## 线程池

线程池的核心参数一共有七个：corePoolSize、maximumPoolSize、keepAliveTime、unit、workQueue、threadFactory、handler。任务提交后，线程数小于 corePoolSize 时直接创建核心线程；核心线程满后任务进入工作队列；队列满后创建非核心线程直至 maximumPoolSize；再满则触发拒绝策略。

内置的四种拒绝策略分别是：AbortPolicy 抛出异常、CallerRunsPolicy 由提交线程执行、DiscardPolicy 静默丢弃、DiscardOldestPolicy 丢弃队首最老任务。拒绝策略的选择属于生产实践问题，后文线程池生产实践章节再展开。

线程池的线程数配置没有万能公式。CPU 密集型任务建议线程数等于 CPU 核数加一；, contentHash=b92830945cb47f65, rank=8, score=0.5311919450759888}]
- semanticRejectionReview: {sampleId=candidate-01, answerSha256=31289301a374082e57dd891a276034576128852b92a03033c95a05d3baa69060, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-02

- question: fail-fast 迭代器如何发现结构性修改？fail-safe 有什么代价？
- history: []
- answer: ## Fail-Fast 与 Fail-Safe 迭代器机制

基于知识库内容，fail-fast 和 fail-safe 迭代器的工作机制及代价说明如下：

1. **Fail-Fast 检测机制**
   - 在迭代器遍历中检测到结构性修改时，会抛出 `ConcurrentModificationException` 异常。
   - 实现原理是比较 `modCount` 的值来识别修改 [S1]。

2. **Fail-Safe 的代价**
   - fail-safe 的迭代器遍历的是数据的副本，常见于 `java.util.concurrent` 包下的容器 [S1]。
   - 其代价主要体现在以下两点：
     - 不能保证读到最新数据。
     - 内存开销更大 [S1]。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 5/24 个片段
- [S2] 知识库片段（知识库 1），第 18/24 个片段
- [S3] 知识库片段（知识库 1），第 22/24 个片段
- [S4] 知识库片段（知识库 1），第 15/24 个片段
- [S5] 知识库片段（知识库 1），第 3/24 个片段
- [S6] 知识库片段（知识库 1），第 7/24 个片段
- [S7] 知识库片段（知识库 1），第 12/24 个片段
- [S8] 知识库片段（知识库 1），第 14/24 个片段

- retrievedDocs: [{excerpt=fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、u…, text=fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、undo log 保证原子性、锁加 MVCC 保证隔离性。四种隔离级别中，读未提交存在脏读，读已提交解决脏读但存在不可重复读，可重复读是 MySQL 默认级别并通过间隙锁在很大程度上避免幻读，串行化完全加锁。

MVCC 的实现依赖行记录隐藏列 trx_id 和 roll_pointer、undo log 版本链，以及 ReadView 的一致性视图判断。读已提交级别每次查询都生成新的 ReadView，可重复读级别只在第一次查询时生成。

redo log 是物理日志记录页修改，采用 WAL 机制先写日志再刷数据页，保证崩溃恢复；binlog 是逻辑日志用于主从复制和时间点恢复。两阶段提交先写 redo log 处于 prepare 状态，写 binlog 后再 commit，保证两份日志一致。

死锁排查依靠 `SHOW ENGINE INODB STATUS` 中的 LATEST DETECTED DEADLOCK 段。预防手段包括按相同顺序访问资源、小事务、给索引覆盖查询条件避免锁范围放大。

深分页的优化方案：延迟关联先用覆盖索引查出主键再回表，或者用游标方式记录上一页最大 ID 用 where id > lastId limit n。千万级大表建议归档或分表。

## Redis 进阶

Redis 集群方案有三种：主从复制提供读扩展但不自动容错；哨兵在主从基础上增加自动故障转移，哨兵之间通过 raft 选出领导者执行切换；Cluster 模式按 16384 个 hash slot 分片，节点间 gossip 协议通信，客户端智能定向。

Redis 的 zset 底层是 listpack 加 skiplist 的组合，元素较少时用 listpack，增多后转换为跳表。跳表插入删除只需要修改前后指针，比平衡树实现简单且范围查询友好。

大 key 指单个 key 的 value 过大或集合元素过多，删除大 key 会阻塞主线程，应该用 unlink 异步删除或 scan 分批处理。热 key 指单个 key 访问集中，可以用本地缓存扛读或多副本 key 分散。, contentHash=1b445afd5e3e8d78, rank=1, score=0.7264969646930695}, {excerpt=第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant …, text=第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant 是时间戳，格式化用 DateTimeFormatter 线程安全。第 14 题讲 BigDecimal 的坑：构造用字符串，比较用 compareTo，等值判断 scale 敏感。第 15 题讲序列化的风险：反序列化漏洞、版本兼容，优先 JSON 或 protobuf。

## 每日一题归档：第 16 到 30 题

第 16 题讲 G1 与 CMS 的区别：G1 可预测停顿、Region 化整理无碎片、并发标记周期不同。第 17 题讲对象一定分配在堆上吗：逃逸分析后标量替换可栈分配，但 HotSpot 实际以标量替换为主。第 18 题讲 JIT 分层编译：C1 快速编译收集 profile，C2 依据 profile 深度优化，热点探测靠方法调用计数与回边计数。第 19 题讲三色标记与漏标：CMS 用增量更新，G1 用原始快照 SATB，都是解决并发标记的对象消失问题。第 20 题讲 DirectByteBuffer 的回收：Cleaner 机制关联堆外内存，堆内引用释放后触发堆外回收，-XX:MaxDirectMemorySize 限容。第 21 题讲线程优先级：语义弱且依赖操作系统调度器，不要依赖优先级设计业务正确性。第 22 题讲 ForkJoinPool 的 work-stealing：每个工作线程双端队列，自己 LIFO 执行、窃取者 FIFO。第 23 题讲线程安全的单例五种写法：饿汉、静态内部类、枚举、双重检查锁、CAS 自旋。第 24 题讲 ReadWriteLock 的饥饿写问题：写线程可能一直排队，公平模式缓解但吞吐下降。第 25 题讲 ThreadLocal 在线程池的清理时机：任务结束手动 remove，拦截器 afterCompletion 或 try finally 包裹。第 26 题讲 happens-before 规则：程序顺序、监视器锁、volatile、线程启动与终止、传递性，并发正确性的推理基础。第 27 题讲 ABA 的工程案例：无锁栈与并发映射的版本号防护。, contentHash=960e16efb107e19b, rank=2, score=0.5630612075328827}, {excerpt=答：客户端主动断连，常见是上游处理超过客户端超时，排查方向是应用耗时与客户端超时配置的差值。

问：502 与 504 的区别？答：502 是上游返回无效响应或连接被拒，504 是上游超时未响应，一个看进程存活一个看处理耗时。

问：如何给服务做容量画像？答：压测得到单实例容量上限，结合峰值 QPS 与冗余系数算实例数，按大促日历提前扩容，常态用弹性伸缩跟随曲线。

## 编码实战坑清单

日期用…, text=答：客户端主动断连，常见是上游处理超过客户端超时，排查方向是应用耗时与客户端超时配置的差值。

问：502 与 504 的区别？答：502 是上游返回无效响应或连接被拒，504 是上游超时未响应，一个看进程存活一个看处理耗时。

问：如何给服务做容量画像？答：压测得到单实例容量上限，结合峰值 QPS 与冗余系数算实例数，按大促日历提前扩容，常态用弹性伸缩跟随曲线。

## 编码实战坑清单

日期用 LocalDate 避免 Date 的可变与时区坑；金额用分存储整型避免浮点误差；集合返回空集合而非 null；参数校验前置到入口层；深拷贝优先序列化方案而非手写 clone；随机数用 ThreadLocalRandom；字符串拼接在循环里用 StringBuilder；switch 穿透要显式 break 或箭头语法；浮点比较用误差范围；捕获 InterruptedException 必须处理中断。

## 简历与表达

简历项目描述公式：动词开头加技术方案加量化结果，每条一到两行。技术名词必须能扛住三层追问再写上去，否则删掉。STAR 讲难点时突出约束条件下的取舍而非堆砌技术。被问性能提升要有前后数字与度量方式，没有数字的优化不可信。

## 附：开发环境与工具链速记

本地环境三件套：JDK 用 SDKMAN 管理多版本，构建工具 Gradle 与 Maven 二选一但团队要统一，容器运行时 Docker Desktop 或 OrbStack。IDE 常用快捷键：全局搜索双击 shift，重构 shift 加 f6，最近文件 cmd 加 e。代码规约工具：Checkstyle 管格式，SpotBugs 找缺陷，SonarQube 做综合质量门禁。Git 约定式提交格式为类型冒号加描述，正文每行以横线开头，常用类型有 feat、fix、refactor、docs、test、chore。分支策略：主干开发配合特性开关，或 git flow 的 develop 与 release 分支，小型团队推荐前者。代码评审关注点：正确性、边界条件、异常路径、命名可读性、测试覆盖与性能隐患，风格问题交给工具。, contentHash=d395bd03d6ba0501, rank=3, score=0.5589306652545929}, {excerpt=本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWh…, text=本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWheel：时间轮算法实现高效定时任务。

## 反模式警示录

反模式清单：过度设计第一天就上微服务；缓存当数据库不设过期；接口不设分页全量拉取；异常捕获后不记录直接吞掉；日志里打印明文密码与完整报文；上线不灰度直接全量；数据库事务里调外部 HTTP 与 LLM；线程池无界队列导致 OOM；重试不带退避打垮下游；配置硬编码不进配置中心；无监控无告警裸奔上线；只做正向路径不做失败补偿；用 select 查全表再内存过滤；缓存 key 无版本号导致升级冲突；DTO 与 Entity 混用导致字段泄露。

## 手写代码题清单

手写题清单与要点：LRU 用哈希表加双向链表，get put 均 O(1)；生产者消费者用 BlockingQueue 或 wait notify 配合循环条件；三个线程交替打印用 volatile 计数器配三把锁或一个 ReentrantLock 加三个条件；线程安全的计数器对比 AtomicLong 与 LongAdder，高并发写 LongAdder 更优；快速幂与矩阵快速幂处理指数级运算；手写 B 树插入分裂可以只讲思路；手写布隆过滤器重点在哈希函数个数与位数组长度的推导；手写令牌桶要处理懒生成令牌的时间差补偿；手写一致性哈希重点在虚拟节点与环查找；手写 JSON 解析器重点在状态机与转义处理。

## 操作系统要点：进程与内存

进程是资源分配的基本单位，线程是 CPU 调度的基本单位。进程上下文切换需要切换页表与内核栈，线程切换只切换寄存器与栈指针，代价更小。协程切换完全在用户态完成。, contentHash=92e05f3f7898b674, rank=4, score=0.543736457824707}, {excerpt=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分…, text=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分布式基础

CAP 定理指出分布式系统在一致性、可用性、分区容错性三者中最多同时满足两个。网络分区不可避免，因此实际的取舍是在 CP 和 AP 之间。ZooKeeper 偏向 CP，Eureka 偏向 AP。

分布式锁的常见实现有基于 Redis 的 SET NX EX 和基于 ZooKeeper 的临时顺序节点。Redis 分布式锁的续期问题可以用看门狗机制解决，RedLock 算法因为时钟漂移等问题存在争议，多数业务场景用单实例锁加 fencing token 即可。

## Java 并发：锁与同步

synchronized 修饰实例方法锁的是当前对象，修饰静态方法锁的是类的 Class 对象，修饰代码块可以指定任意对象。JDK 6 之后 synchronized 引入了偏向锁、轻量级锁和重量级锁的升级过程，锁升级的方向不可逆。锁信息存储在对象头的 Mark Word 中。

volatile 关键字有两个语义：保证可见性和禁止指令重排序。禁止重排序是通过内存屏障实现的。经典的 double-checked locking 单例模式中，实例字段必须用 volatile 修饰，防止对象初始化指令重排后其他线程拿到半初始化对象。

AQS 是 J.U.C 的核心框架，内部维护一个 volatile int state 和一个 CLH 变体的双向队列。ReentrantLock 的公平锁通过队列先来后到获取锁，非公平锁允许新线程直接抢锁。独占模式的核心方法是 acquire 和 release，共享模式的核心方法是 acquireShared 和 releaseShared。

ThreadLocal 为每个线程维护独立的变量副本，底层是 Thread 对象里的 ThreadLocalMap，key 是 ThreadLocal 的弱引用，value 是强引用。如果线程池线程长期存活且忘记调用 remove，value 无法回收就会内存泄漏。父线程的 ThreadLocal 值传递给子线程需要 InheritableThreadLocal 或阿里开源的 TransmittableThreadLocal。, contentHash=720abbecc675de3f, rank=5, score=0.5398880541324615}, {excerpt=本手册不展开 Kafka、RabbitMQ、RocketMQ 的内部原理，这里只给选型结论：日志流式处理与超高吞吐选 Kafka，传统企业集成与灵活路由选 RabbitMQ，需要事务消息与延时消息的业务选 RocketMQ。Elasticsearch 的搜索原理、Netty 的线程模型、Go 语言的调度模型均不在本手册范围内。团队成员的个人信息与公司经营数据也不属于技术手册内容。

## Spri…, text=本手册不展开 Kafka、RabbitMQ、RocketMQ 的内部原理，这里只给选型结论：日志流式处理与超高吞吐选 Kafka，传统企业集成与灵活路由选 RabbitMQ，需要事务消息与延时消息的业务选 RocketMQ。Elasticsearch 的搜索原理、Netty 的线程模型、Go 语言的调度模型均不在本手册范围内。团队成员的个人信息与公司经营数据也不属于技术手册内容。

## Spring 进阶

Spring 循环依赖依靠三级缓存解决：一级缓存 singletonObjects 放成品，二级缓存 earlySingletonObjects 放半成品，三级缓存 singletonFactories 放工厂。构造器循环依赖无解，只能改造为 setter 注入或用 @Lazy。AOP 代理在三级缓存的工厂回调中提前生成，保证注入的是最终代理对象。

AOP 的实现是运行时动态代理：目标实现了接口默认用 JDK 动态代理，否则用 CGLIB 子类代理。切面注解 execution 表达式匹配连接点，通知类型有 Before、AfterReturning、AfterThrowing、Around。内部调用不走代理是 AOP 失效的另一个常见原因，与事务失效同类。

Spring 事件机制通过 ApplicationEventPublisher 发布、@EventListener 订阅，默认同步执行，加 @Async 后异步。适合解耦非核心链路，比如下单后发积分、记日志。监听器异常不影响发布方，但异步线程池要有界并配置拒绝策略。

## 设计模式与编码

单例推荐枚举或静态内部类方式，双重检查锁必须加 volatile。策略模式配合 Spring 的 Map 注入可以替代复杂的 if else，把策略 bean 按 type 收集到 Map 中。模板方法在 JdbcTemplate 和 AbstractQueuedSynchronizer 中都有体现。责任链模式在网关过滤器、拦截器中广泛使用。

## Linux 与排查命令

线上 CPU 飙高的排查路径：top 找到进程，top -Hp 找到线程，printf 转十六进制，jstack 抓栈定位热点方法。磁盘满用 du -sh 逐层定位大目录，df -h 确认挂载。网络连通用 telnet 或 nc 验证端口，tcpdump 抓包分析握手细节，ss -s 查看连接概况。

## 编码与安全基础

密码必须用 BCrypt 这类带盐慢哈希存储，不能用 MD5 或 SHA1 裸哈希。, contentHash=01f272c0399c185a, rank=6, score=0.539637953042984}, {excerpt=问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，usi…, text=问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，using filesort 与 using temporary 需要优化。

问：慢查询治理第一步？答：开启慢日志定位语句，explain 确认执行计划，检查索引与统计信息，再考虑改写 SQL 或加缓存。

问：count 计数怎么优化？答：实时精确计数用计数表加原子更新；近似值用 explain 估算或统计表；大表全量 count 直接避免。

## 高频问题速查：Redis 篇

问：缓存与数据库一致性怎么做？答：主流是旁路缓存加先更新库再删缓存，配合延迟双删或订阅 binlog 的 canal 异步删除，极端一致场景加分布式锁串行化。

问：Redis 为什么快？答：内存操作、单线程无锁竞争、IO 多路复用 epoll、高效数据结构渐进式 rehash 与 listpack 编码。

问：持久化怎么选？答：纯缓存可关持久化；允许分钟级丢失用 RDB；要求秒级安全开 AOF everysec；4.0 之后混合持久化兼顾恢复速度与数据安全。

问：缓存预热与降级？答：预热是上线前把热点 key 提前写入；降级是故障时绕过缓存直接读库或返回默认值，降级开关要放配置中心。

## 高频问题速查：框架篇

问：Spring Bean 默认单例有并发问题吗？答：有，单例 bean 的可变成员变量会被并发共享，应保持无状态或用 ThreadLocal、并发容器。

问：@Transactional 什么时候失效？答：同类内部调用、非 public 方法、异常被吞、异常类型不匹配、多线程内调用，解法分别是走代理、编程式事务、显式回滚与 rollbackFor。

问：BeanFactory 与 ApplicationContext 区别？答：后者继承前者并增加资源加载、事件发布、国际化与自动后处理器注册，日常用的都是 ApplicationContext。

问：MyBatis 缓存级别？答：一级缓存 SqlSession 级默认开启，Spring 集成下每次请求新会话基本失效；, contentHash=8e8c3b222cc959f6, rank=7, score=0.5370994210243225}, {excerpt=异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在…, text=异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在堆外，避免堆内外拷贝但需要显式释放。零拷贝：sendfile 或 mmap 减少内核态到用户态的数据拷贝。协程：用户态调度的轻量执行单元。布隆过滤器：概率型集合，可能误报不漏报。一致性哈希：环状哈希空间的分片策略。Quorum：多数派读写，W 加 R 大于 N 保证一致性。Gossip：节点间流行病式信息传播协议。租约：带过期时间的授权，到期自动失效。fencing：用单调递增令牌防止旧持有者写入。退避抖动：重试间隔加随机量避免同步重试。熔断：失败率超阈值后快速失败一段时间。降级：牺牲非核心功能保住主链路。削峰：把瞬时流量转化为平稳处理。幂等：同一操作多次执行结果一致。影子库/影子表：压测流量与真实数据隔离的副本。旁路缓存：读缓存未命中回源并回填的缓存模式。缓存击穿：热 key 失效瞬间大量请求打到库。缓存穿透：查询不存在的数据缓存永不命中。缓存雪崩：大量 key 同时失效或缓存整体不可用。大 key：value 或集合元素过多的 key。热 key：访问集中于单个 key。冷热分离：热数据与历史数据分层存储。读写分离：写主库读从库。分库分表：水平拆分数据规模与写入压力。雪花算法：时间戳加机器号加序列号的趋势递增 ID。柔性事务：最终一致的分布式事务。TCC：try confirm cancel 三阶段业务补偿。Saga：长事务拆解为本地事务链加逆向补偿。, contentHash=fa8b461496802c8c, rank=8, score=0.5302466750144958}]
- semanticRejectionReview: {sampleId=candidate-02, answerSha256=b6f6d9f91b1cbb367b9c5c1ea0294d467ec037baacc457f630566c007e313d86, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-03

- question: 读已提交与可重复读分别在什么时候生成 ReadView？
- history: []
- answer: ## 读已提交与可重复读的 ReadView 生成时机

根据知识库内容，MySQL 在实现 MVCC（多版本并发控制）时，不同隔离级别下 ReadView 的生成时机存在显著差异，具体如下：

1. **读已提交 (Read Committed)**
   - **生成时机**：每次查询都会生成一个新的 ReadView。
   - **影响**：这意味着每次执行 SELECT 语句时，都会基于当前的最新事务状态来判断数据的可见性，因此无法解决不可重复读问题。

2. **可重复读 (Repeatable Read)**
   - **生成时机**：只在事务中的第一次查询时生成 ReadView。
   - **影响**：后续查询会复用该 ReadView，从而保证在同一事务内多次读取同一数据的结果保持一致，很大程度上避免了幻读。

> 参考依据：[S1]

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 5/24 个片段
- [S2] 知识库片段（知识库 1），第 13/24 个片段
- [S3] 知识库片段（知识库 1），第 20/24 个片段
- [S4] 知识库片段（知识库 1），第 18/24 个片段
- [S5] 知识库片段（知识库 1），第 3/24 个片段
- [S6] 知识库片段（知识库 1），第 14/24 个片段
- [S7] 知识库片段（知识库 1），第 6/24 个片段
- [S8] 知识库片段（知识库 1），第 15/24 个片段

- retrievedDocs: [{excerpt=fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、u…, text=fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、undo log 保证原子性、锁加 MVCC 保证隔离性。四种隔离级别中，读未提交存在脏读，读已提交解决脏读但存在不可重复读，可重复读是 MySQL 默认级别并通过间隙锁在很大程度上避免幻读，串行化完全加锁。

MVCC 的实现依赖行记录隐藏列 trx_id 和 roll_pointer、undo log 版本链，以及 ReadView 的一致性视图判断。读已提交级别每次查询都生成新的 ReadView，可重复读级别只在第一次查询时生成。

redo log 是物理日志记录页修改，采用 WAL 机制先写日志再刷数据页，保证崩溃恢复；binlog 是逻辑日志用于主从复制和时间点恢复。两阶段提交先写 redo log 处于 prepare 状态，写 binlog 后再 commit，保证两份日志一致。

死锁排查依靠 `SHOW ENGINE INODB STATUS` 中的 LATEST DETECTED DEADLOCK 段。预防手段包括按相同顺序访问资源、小事务、给索引覆盖查询条件避免锁范围放大。

深分页的优化方案：延迟关联先用覆盖索引查出主键再回表，或者用游标方式记录上一页最大 ID 用 where id > lastId limit n。千万级大表建议归档或分表。

## Redis 进阶

Redis 集群方案有三种：主从复制提供读扩展但不自动容错；哨兵在主从基础上增加自动故障转移，哨兵之间通过 raft 选出领导者执行切换；Cluster 模式按 16384 个 hash slot 分片，节点间 gossip 协议通信，客户端智能定向。

Redis 的 zset 底层是 listpack 加 skiplist 的组合，元素较少时用 listpack，增多后转换为跳表。跳表插入删除只需要修改前后指针，比平衡树实现简单且范围查询友好。

大 key 指单个 key 的 value 过大或集合元素过多，删除大 key 会阻塞主线程，应该用 unlink 异步删除或 scan 分批处理。热 key 指单个 key 访问集中，可以用本地缓存扛读或多副本 key 分散。, contentHash=1b445afd5e3e8d78, rank=1, score=0.5064412951469421}, {excerpt=二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fen…, text=二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fencing token 防止过期后误写。

问：接口超时与重试的默认值？答：超时要小于调用方整体预算并留重试余量；重试只用于幂等接口，次数两到三次并加指数退避与抖动，避免重试风暴。

问：灰度发布怎么做？答：按流量比例、用户标签、地域或机器批次逐步放量，观察核心指标自动决定推进或回滚，灰度期间新老版本接口要兼容。

## 场景题清单：线上问题排查

CPU 100%：定位进程、定位线程、抓栈找热点。内存泄漏：对比多次堆快照的支配树增长。OOM 杀进程：区分堆内与堆外，检查容器内存限制与 JVM 参数配比。接口突然变慢：先看监控是全量还是局部，检查依赖服务、数据库慢查询、GC 停顿与线程池饱和度。消息堆积：先扩容消费、再查慢消费、必要时跳过可重放消息。缓存命中率暴跌：排查热 key 失效、批量过期与发布变更导致的 key 结构变化。

## 场景题清单：容量与预算

估算 QPS：日请求量除以 86400 再乘峰值系数，电商峰值系数一般取 3 到 10。数据库容量：单表超过五百万行考虑分表，单库 QPS 超过五千考虑读写分离或分库。带宽估算：平均响应体大小乘 QPS 得下行带宽，预留三成余量。成本优化顺序：缩容低负载服务、竞价实例跑离线任务、存储生命周期归档、按量转包年包月。

## 场景题清单：数据迁移, contentHash=1b1db4619faf366a, rank=2, score=0.5018488466739655}, {excerpt=答：SqlNode 树在解析期构建，运行期按参数求值拼接，where 与 set 节点负责修剪前导逗号与连接符。

问：批量插入怎么做最快？答：foreach 拼多值 insert 受 SQL 长度与参数上限约束，分批五百到一千条，或用 rewriteBatchedStatements 的 JDBC 批处理。

问：懒加载的实现？答：代理对象在访问属性时触发附加查询，fetchType 按需配置，…, text=答：SqlNode 树在解析期构建，运行期按参数求值拼接，where 与 set 节点负责修剪前导逗号与连接符。

问：批量插入怎么做最快？答：foreach 拼多值 insert 受 SQL 长度与参数上限约束，分批五百到一千条，或用 rewriteBatchedStatements 的 JDBC 批处理。

问：懒加载的实现？答：代理对象在访问属性时触发附加查询，fetchType 按需配置，注意 N 加一问题用 resultMap 嵌套查询或 join 一次性取。

## 运维部署问答

问：JVM 容器参数怎么配？答：用 -XX:MaxRAMPercentage 按容器内存百分比配置，堆外内存与线程栈预留三成，Java 10 加上 UseContainerSupport 自动感知 cgroup 限制。

问：滚动发布与蓝绿发布的取舍？答：滚动省资源但新老共存时间长需要双向兼容；蓝绿切流快回滚快但双倍资源；数据库结构变更都要向后兼容先行。

问：健康检查怎么分级？答：liveness 判断进程要不要重启，readiness 判断要不要接流量，两者分离避免抖动放大；依赖服务的健康不应计入自身 liveness 防止级联重启。

问：日志采集链路？答：应用输出 JSON 到 stdout 与文件，Filebeat 或 Vector 采集到 Kafka，消费进 Loki 或 ES，告警规则基于日志关键字与频次。

## 数据结构真题演练

题一：设计浏览器前进后退。用两个栈，前进压入另一个栈，后退从历史栈弹出。题二：O(1) 时间插入删除与等概率随机取元素。数组加哈希表，删除时与末尾交换再 pop。题三：滑动窗口最大值。单调递减双端队列，队头即窗口最大值。题四：括号匹配与最长有效括号。栈记录下标或两次扫描计数。题五：LRU 与 LFU 的对比实现。题六：判断链表有环与环入口。快慢指针相遇后一指针回头同速走，再相遇即入口，可数学证明。题七：合并 k 个有序链表。小顶堆或分治两两合并。题八：二叉树序列化。前序加空节点占位或层序。题九：岛屿数量与最大面积。网格 floodfill 深搜或并查集。题十：课程表拓扑排序。, contentHash=3b77167220f019ff, rank=3, score=0.49426162242889404}, {excerpt=第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant …, text=第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant 是时间戳，格式化用 DateTimeFormatter 线程安全。第 14 题讲 BigDecimal 的坑：构造用字符串，比较用 compareTo，等值判断 scale 敏感。第 15 题讲序列化的风险：反序列化漏洞、版本兼容，优先 JSON 或 protobuf。

## 每日一题归档：第 16 到 30 题

第 16 题讲 G1 与 CMS 的区别：G1 可预测停顿、Region 化整理无碎片、并发标记周期不同。第 17 题讲对象一定分配在堆上吗：逃逸分析后标量替换可栈分配，但 HotSpot 实际以标量替换为主。第 18 题讲 JIT 分层编译：C1 快速编译收集 profile，C2 依据 profile 深度优化，热点探测靠方法调用计数与回边计数。第 19 题讲三色标记与漏标：CMS 用增量更新，G1 用原始快照 SATB，都是解决并发标记的对象消失问题。第 20 题讲 DirectByteBuffer 的回收：Cleaner 机制关联堆外内存，堆内引用释放后触发堆外回收，-XX:MaxDirectMemorySize 限容。第 21 题讲线程优先级：语义弱且依赖操作系统调度器，不要依赖优先级设计业务正确性。第 22 题讲 ForkJoinPool 的 work-stealing：每个工作线程双端队列，自己 LIFO 执行、窃取者 FIFO。第 23 题讲线程安全的单例五种写法：饿汉、静态内部类、枚举、双重检查锁、CAS 自旋。第 24 题讲 ReadWriteLock 的饥饿写问题：写线程可能一直排队，公平模式缓解但吞吐下降。第 25 题讲 ThreadLocal 在线程池的清理时机：任务结束手动 remove，拦截器 afterCompletion 或 try finally 包裹。第 26 题讲 happens-before 规则：程序顺序、监视器锁、volatile、线程启动与终止、传递性，并发正确性的推理基础。第 27 题讲 ABA 的工程案例：无锁栈与并发映射的版本号防护。, contentHash=960e16efb107e19b, rank=4, score=0.49364417791366577}, {excerpt=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分…, text=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分布式基础

CAP 定理指出分布式系统在一致性、可用性、分区容错性三者中最多同时满足两个。网络分区不可避免，因此实际的取舍是在 CP 和 AP 之间。ZooKeeper 偏向 CP，Eureka 偏向 AP。

分布式锁的常见实现有基于 Redis 的 SET NX EX 和基于 ZooKeeper 的临时顺序节点。Redis 分布式锁的续期问题可以用看门狗机制解决，RedLock 算法因为时钟漂移等问题存在争议，多数业务场景用单实例锁加 fencing token 即可。

## Java 并发：锁与同步

synchronized 修饰实例方法锁的是当前对象，修饰静态方法锁的是类的 Class 对象，修饰代码块可以指定任意对象。JDK 6 之后 synchronized 引入了偏向锁、轻量级锁和重量级锁的升级过程，锁升级的方向不可逆。锁信息存储在对象头的 Mark Word 中。

volatile 关键字有两个语义：保证可见性和禁止指令重排序。禁止重排序是通过内存屏障实现的。经典的 double-checked locking 单例模式中，实例字段必须用 volatile 修饰，防止对象初始化指令重排后其他线程拿到半初始化对象。

AQS 是 J.U.C 的核心框架，内部维护一个 volatile int state 和一个 CLH 变体的双向队列。ReentrantLock 的公平锁通过队列先来后到获取锁，非公平锁允许新线程直接抢锁。独占模式的核心方法是 acquire 和 release，共享模式的核心方法是 acquireShared 和 releaseShared。

ThreadLocal 为每个线程维护独立的变量副本，底层是 Thread 对象里的 ThreadLocalMap，key 是 ThreadLocal 的弱引用，value 是强引用。如果线程池线程长期存活且忘记调用 remove，value 无法回收就会内存泄漏。父线程的 ThreadLocal 值传递给子线程需要 InheritableThreadLocal 或阿里开源的 TransmittableThreadLocal。, contentHash=720abbecc675de3f, rank=5, score=0.4894276261329651}, {excerpt=异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在…, text=异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在堆外，避免堆内外拷贝但需要显式释放。零拷贝：sendfile 或 mmap 减少内核态到用户态的数据拷贝。协程：用户态调度的轻量执行单元。布隆过滤器：概率型集合，可能误报不漏报。一致性哈希：环状哈希空间的分片策略。Quorum：多数派读写，W 加 R 大于 N 保证一致性。Gossip：节点间流行病式信息传播协议。租约：带过期时间的授权，到期自动失效。fencing：用单调递增令牌防止旧持有者写入。退避抖动：重试间隔加随机量避免同步重试。熔断：失败率超阈值后快速失败一段时间。降级：牺牲非核心功能保住主链路。削峰：把瞬时流量转化为平稳处理。幂等：同一操作多次执行结果一致。影子库/影子表：压测流量与真实数据隔离的副本。旁路缓存：读缓存未命中回源并回填的缓存模式。缓存击穿：热 key 失效瞬间大量请求打到库。缓存穿透：查询不存在的数据缓存永不命中。缓存雪崩：大量 key 同时失效或缓存整体不可用。大 key：value 或集合元素过多的 key。热 key：访问集中于单个 key。冷热分离：热数据与历史数据分层存储。读写分离：写主库读从库。分库分表：水平拆分数据规模与写入压力。雪花算法：时间戳加机器号加序列号的趋势递增 ID。柔性事务：最终一致的分布式事务。TCC：try confirm cancel 三阶段业务补偿。Saga：长事务拆解为本地事务链加逆向补偿。, contentHash=fa8b461496802c8c, rank=6, score=0.4871535897254944}, {excerpt=Redis 分布式限流的常见实现有固定窗口计数器、滑动窗口日志、漏桶和令牌桶。令牌桶允许突发流量，Guava RateLimiter 和 Redis 加 Lua 脚本实现的单机或分布式限流都基于它。

## 网络进阶

HTTPS 的握手流程：客户端发送随机数与加密套件，服务端返回随机数、证书与选择的套件，客户端验证证书后生成预主密钥并用服务端公钥加密发送，双方基于三个随机数生成会话密钥，之后改用…, text=Redis 分布式限流的常见实现有固定窗口计数器、滑动窗口日志、漏桶和令牌桶。令牌桶允许突发流量，Guava RateLimiter 和 Redis 加 Lua 脚本实现的单机或分布式限流都基于它。

## 网络进阶

HTTPS 的握手流程：客户端发送随机数与加密套件，服务端返回随机数、证书与选择的套件，客户端验证证书后生成预主密钥并用服务端公钥加密发送，双方基于三个随机数生成会话密钥，之后改用对称加密通信。TLS 1.3 把握手压缩到一次往返。

WebSocket 通过 HTTP 101 状态码升级协议，建立全双工连接后用帧格式通信。心跳通过 ping/pong 帧维持，断线重连需要客户端实现退避策略。与 SSE 相比，WebSocket 支持双向，SSE 只支持服务端推送但实现简单且自带重连。

## 分布式进阶

一致性哈希把 hash 空间组织成环，节点和 key 都映射到环上，key 顺时针找第一个节点。引入虚拟节点解决数据倾斜，一个物理节点通常映射一两百个虚拟节点。相比取模分片，节点增减只影响相邻区间的数据。

分布式事务的常见方案：2PC 强一致但同步阻塞且有单点；TCC 通过 try confirm cancel 三个阶段业务补偿；本地消息表依靠本地事务加消息投递保证最终一致；Saga 把长事务拆成一系列本地事务加逆向补偿。电商下单链路多数选择本地消息表或事务消息保证最终一致。

幂等设计的常用手段：唯一索引兜底、token 机制先申请后提交、状态机约束状态流转、乐观锁版本号。幂等键的选择要覆盖业务语义，比如订单号加操作类型。

限流后的熔断与降级：熔断器有三态 closed、open、half-open，失败率超阈值后熔断跳闸，冷却期后半开放行探测请求。Sentinel 和 resilience4j 提供了滑动窗口统计与规则配置的现成实现。

## 消息队列选型对比（干扰章节）, contentHash=1cf0dd4b97c98e10, rank=7, score=0.4870479702949524}, {excerpt=本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWh…, text=本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWheel：时间轮算法实现高效定时任务。

## 反模式警示录

反模式清单：过度设计第一天就上微服务；缓存当数据库不设过期；接口不设分页全量拉取；异常捕获后不记录直接吞掉；日志里打印明文密码与完整报文；上线不灰度直接全量；数据库事务里调外部 HTTP 与 LLM；线程池无界队列导致 OOM；重试不带退避打垮下游；配置硬编码不进配置中心；无监控无告警裸奔上线；只做正向路径不做失败补偿；用 select 查全表再内存过滤；缓存 key 无版本号导致升级冲突；DTO 与 Entity 混用导致字段泄露。

## 手写代码题清单

手写题清单与要点：LRU 用哈希表加双向链表，get put 均 O(1)；生产者消费者用 BlockingQueue 或 wait notify 配合循环条件；三个线程交替打印用 volatile 计数器配三把锁或一个 ReentrantLock 加三个条件；线程安全的计数器对比 AtomicLong 与 LongAdder，高并发写 LongAdder 更优；快速幂与矩阵快速幂处理指数级运算；手写 B 树插入分裂可以只讲思路；手写布隆过滤器重点在哈希函数个数与位数组长度的推导；手写令牌桶要处理懒生成令牌的时间差补偿；手写一致性哈希重点在虚拟节点与环查找；手写 JSON 解析器重点在状态机与转义处理。

## 操作系统要点：进程与内存

进程是资源分配的基本单位，线程是 CPU 调度的基本单位。进程上下文切换需要切换页表与内核栈，线程切换只切换寄存器与栈指针，代价更小。协程切换完全在用户态完成。, contentHash=92e05f3f7898b674, rank=8, score=0.4792213439941406}]
- semanticRejectionReview: {sampleId=candidate-03, answerSha256=9578287465017c59cf6fac2a18b180ac41040a6a41fccd4c43ba8928656d43c7, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-04

- question: redo log 与 binlog 有什么区别，两阶段提交如何保证一致？
- history: []
- answer: ## Redo Log 与 Binlog 的区别及两阶段提交

根据检索到的知识库内容，Redo Log 与 Binlog 在性质、用途及实现机制上存在显著差异，具体对比如下：

- **Redo Log**：属于物理日志，记录页修改，采用 WAL 机制先写日志再刷数据页，其核心作用是保证崩溃恢复 [S1]。
- **Binlog**：属于逻辑日志，主要用途是用于主从复制和时间点恢复 [S1]。

在两阶段提交（Two-Phase Commit）过程中，MySQL 通过以下流程确保两份日志的一致性：

1. 先写 redo log 并使其处于 prepare 状态。
2. 接着写 binlog。
3. 最后执行 commit 操作。

这一机制确保了 redo log 与 binlog 两份日志最终保持一致 [S1]。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 5/24 个片段
- [S2] 知识库片段（知识库 1），第 2/24 个片段
- [S3] 知识库片段（知识库 1），第 13/24 个片段
- [S4] 知识库片段（知识库 1），第 15/24 个片段
- [S5] 知识库片段（知识库 1），第 10/24 个片段
- [S6] 知识库片段（知识库 1），第 14/24 个片段
- [S7] 知识库片段（知识库 1），第 9/24 个片段
- [S8] 知识库片段（知识库 1），第 12/24 个片段

- retrievedDocs: [{excerpt=fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、u…, text=fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、undo log 保证原子性、锁加 MVCC 保证隔离性。四种隔离级别中，读未提交存在脏读，读已提交解决脏读但存在不可重复读，可重复读是 MySQL 默认级别并通过间隙锁在很大程度上避免幻读，串行化完全加锁。

MVCC 的实现依赖行记录隐藏列 trx_id 和 roll_pointer、undo log 版本链，以及 ReadView 的一致性视图判断。读已提交级别每次查询都生成新的 ReadView，可重复读级别只在第一次查询时生成。

redo log 是物理日志记录页修改，采用 WAL 机制先写日志再刷数据页，保证崩溃恢复；binlog 是逻辑日志用于主从复制和时间点恢复。两阶段提交先写 redo log 处于 prepare 状态，写 binlog 后再 commit，保证两份日志一致。

死锁排查依靠 `SHOW ENGINE INODB STATUS` 中的 LATEST DETECTED DEADLOCK 段。预防手段包括按相同顺序访问资源、小事务、给索引覆盖查询条件避免锁范围放大。

深分页的优化方案：延迟关联先用覆盖索引查出主键再回表，或者用游标方式记录上一页最大 ID 用 where id > lastId limit n。千万级大表建议归档或分表。

## Redis 进阶

Redis 集群方案有三种：主从复制提供读扩展但不自动容错；哨兵在主从基础上增加自动故障转移，哨兵之间通过 raft 选出领导者执行切换；Cluster 模式按 16384 个 hash slot 分片，节点间 gossip 协议通信，客户端智能定向。

Redis 的 zset 底层是 listpack 加 skiplist 的组合，元素较少时用 listpack，增多后转换为跳表。跳表插入删除只需要修改前后指针，比平衡树实现简单且范围查询友好。

大 key 指单个 key 的 value 过大或集合元素过多，删除大 key 会阻塞主线程，应该用 unlink 异步删除或 scan 分批处理。热 key 指单个 key 访问集中，可以用本地缓存扛读或多副本 key 分散。, contentHash=1b445afd5e3e8d78, rank=1, score=0.6037322580814362}, {excerpt=IO 密集型任务建议线程数为 CPU 核数乘以二，或按 IO 等待比例用公式核数乘以（一加 IO 时间除以 CPU 时间）估算。

## MySQL 索引

InnoDB 的索引组织结构是 B+ 树，数据行本身存储在主键索引的叶子节点上，这种表称为索引组织表。二级索引的叶子节点存储主键值而不是行地址，因此通过二级索引查询完整行需要回表。

最左前缀原则要求联合索引只能按定义顺序从最左列开始匹配。索…, text=IO 密集型任务建议线程数为 CPU 核数乘以二，或按 IO 等待比例用公式核数乘以（一加 IO 时间除以 CPU 时间）估算。

## MySQL 索引

InnoDB 的索引组织结构是 B+ 树，数据行本身存储在主键索引的叶子节点上，这种表称为索引组织表。二级索引的叶子节点存储主键值而不是行地址，因此通过二级索引查询完整行需要回表。

最左前缀原则要求联合索引只能按定义顺序从最左列开始匹配。索引下推是 MySQL 5.6 引入的优化，在存储引擎层先过滤联合索引中包含的条件下推列，减少回表次数。

## Redis 基础

Redis 的持久化方式包括 RDB 快照和 AOF 日志。RDB 是某一时刻的全量二进制快照，恢复快但可能丢失最后一次快照后的数据。AOF 记录每条写命令，通过 appendfsync 策略控制刷盘，策略有 always、everysec、no 三种，默认 everysec 表示每秒刷盘一次。

Redis 单线程处理命令请求，但 IO 读写和网络协议解析在 6.0 之后支持多线程。缓存穿透的常见解决方案是布隆过滤器和空值缓存；缓存击穿的解决方案是互斥锁和逻辑过期；缓存雪崩的解决方案是过期时间加随机偏移和多级缓存。

## Spring 核心

Spring Bean 的生命周期可以概括为：实例化、属性注入、初始化前处理、初始化（InitializingBean 的 afterPropertiesSet 或 init-method）、初始化后处理、使用、销毁。BeanPostProcessor 的 postProcessAfterInitialization 是 AOP 生成代理对象的常见时机。

Spring 事务失效的常见场景包括：同类内部方法调用绕过代理、方法不是 public、异常被 catch 吞掉、默认只回滚 RuntimeException 和 Error。解决办法分别是通过代理对象调用、改用编程式事务、显式回滚或配置 rollbackFor。

Spring Boot 自动装配依靠 `@EnableAutoConfiguration` 导入的自动配置类，配合 `@ConditionalOnClass`、`@ConditionalOnMissingBean` 等条件注解按需生效。自定义 Starter 的关键是把自动配置类注册到 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 文件中。

## 网络与协议

TCP 三次握手的目的是同步双方初始序列号并确认彼此收发能力。, contentHash=988d360da98b6e1d, rank=2, score=0.5533141195774078}, {excerpt=二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fen…, text=二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fencing token 防止过期后误写。

问：接口超时与重试的默认值？答：超时要小于调用方整体预算并留重试余量；重试只用于幂等接口，次数两到三次并加指数退避与抖动，避免重试风暴。

问：灰度发布怎么做？答：按流量比例、用户标签、地域或机器批次逐步放量，观察核心指标自动决定推进或回滚，灰度期间新老版本接口要兼容。

## 场景题清单：线上问题排查

CPU 100%：定位进程、定位线程、抓栈找热点。内存泄漏：对比多次堆快照的支配树增长。OOM 杀进程：区分堆内与堆外，检查容器内存限制与 JVM 参数配比。接口突然变慢：先看监控是全量还是局部，检查依赖服务、数据库慢查询、GC 停顿与线程池饱和度。消息堆积：先扩容消费、再查慢消费、必要时跳过可重放消息。缓存命中率暴跌：排查热 key 失效、批量过期与发布变更导致的 key 结构变化。

## 场景题清单：容量与预算

估算 QPS：日请求量除以 86400 再乘峰值系数，电商峰值系数一般取 3 到 10。数据库容量：单表超过五百万行考虑分表，单库 QPS 超过五千考虑读写分离或分库。带宽估算：平均响应体大小乘 QPS 得下行带宽，预留三成余量。成本优化顺序：缩容低负载服务、竞价实例跑离线任务、存储生命周期归档、按量转包年包月。

## 场景题清单：数据迁移, contentHash=1b1db4619faf366a, rank=3, score=0.5469182729721069}, {excerpt=本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWh…, text=本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWheel：时间轮算法实现高效定时任务。

## 反模式警示录

反模式清单：过度设计第一天就上微服务；缓存当数据库不设过期；接口不设分页全量拉取；异常捕获后不记录直接吞掉；日志里打印明文密码与完整报文；上线不灰度直接全量；数据库事务里调外部 HTTP 与 LLM；线程池无界队列导致 OOM；重试不带退避打垮下游；配置硬编码不进配置中心；无监控无告警裸奔上线；只做正向路径不做失败补偿；用 select 查全表再内存过滤；缓存 key 无版本号导致升级冲突；DTO 与 Entity 混用导致字段泄露。

## 手写代码题清单

手写题清单与要点：LRU 用哈希表加双向链表，get put 均 O(1)；生产者消费者用 BlockingQueue 或 wait notify 配合循环条件；三个线程交替打印用 volatile 计数器配三把锁或一个 ReentrantLock 加三个条件；线程安全的计数器对比 AtomicLong 与 LongAdder，高并发写 LongAdder 更优；快速幂与矩阵快速幂处理指数级运算；手写 B 树插入分裂可以只讲思路；手写布隆过滤器重点在哈希函数个数与位数组长度的推导；手写令牌桶要处理懒生成令牌的时间差补偿；手写一致性哈希重点在虚拟节点与环查找；手写 JSON 解析器重点在状态机与转义处理。

## 操作系统要点：进程与内存

进程是资源分配的基本单位，线程是 CPU 调度的基本单位。进程上下文切换需要切换页表与内核栈，线程切换只切换寄存器与栈指针，代价更小。协程切换完全在用户态完成。, contentHash=92e05f3f7898b674, rank=4, score=0.5258024334907532}, {excerpt=扫码登录流程：网页生成带唯一 token 的二维码并轮询，手机扫码后带 token 与用户身份请求确认接口，服务端绑定 token 与用户并把状态置为已确认，网页轮询到确认态后换取正式会话。分布式会话用 Redis 集中存储 session 或直接用 JWT 无状态化，JWT 的缺点是签发后无法主动吊销，需要配合黑名单或短有效期加刷新令牌。

## 系统设计：红包与抽奖

红包金额拆分用二倍均值法…, text=扫码登录流程：网页生成带唯一 token 的二维码并轮询，手机扫码后带 token 与用户身份请求确认接口，服务端绑定 token 与用户并把状态置为已确认，网页轮询到确认态后换取正式会话。分布式会话用 Redis 集中存储 session 或直接用 JWT 无状态化，JWT 的缺点是签发后无法主动吊销，需要配合黑名单或短有效期加刷新令牌。

## 系统设计：红包与抽奖

红包金额拆分用二倍均值法保证随机且剩余够分，抢红包用 Redis 列表预拆金额，lpop 原子弹出保证不超发。抽奖的中奖概率控制用整体概率法或别名算法，奖品库存扣减同样要原子操作。风控维度包括设备指纹、频次限制和黑名单。

## 微服务与网关

API 网关的职责是路由、鉴权、限流、熔断与灰度。Spring Cloud Gateway 基于谓词与过滤器链，限流过滤器对接 Redis 令牌桶。服务注册发现的心跳与剔除由注册中心完成，Nacos 同时支持配置中心且支持配置灰度发布。链路追踪通过 traceId 串联，跨进程用 HTTP 头或 MQ 属性透传。

## 配置与发布工程

配置中心的选择要点：环境隔离、灰度发布、变更审计与回滚速度。敏感配置要加密存储且密钥与密文分离保管。数据库变更走工单平台评审，大表加字段用 pt-osc 或 gh-ost 在线改表。代码回滚优先于修复，配置回滚优先于代码回滚。

## 测试与质量

单元测试的 FIRST 原则：快速、独立、可重复、自校验、及时。测试金字塔建议单元测试占比七成，接口集成测试两成，端到端一成。Mock 边界依赖而不是 Mock 被测逻辑本身。覆盖率看增量覆盖率更有意义，盲目追求全量覆盖率会导致脆弱测试。

## 性能优化方法论

性能优化的顺序：先测量再优化，先架构后代码，先热点后冷点。常用指标是 QPS、TPS、RT 分位值与错误率。压测要区分基准、容量与稳定性压测，稳定性压测以线上峰值 1.5 倍持续加压观察内存与连接泄漏。, contentHash=5bbafdf279dcbbf0, rank=5, score=0.5239552855491638}, {excerpt=异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在…, text=异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在堆外，避免堆内外拷贝但需要显式释放。零拷贝：sendfile 或 mmap 减少内核态到用户态的数据拷贝。协程：用户态调度的轻量执行单元。布隆过滤器：概率型集合，可能误报不漏报。一致性哈希：环状哈希空间的分片策略。Quorum：多数派读写，W 加 R 大于 N 保证一致性。Gossip：节点间流行病式信息传播协议。租约：带过期时间的授权，到期自动失效。fencing：用单调递增令牌防止旧持有者写入。退避抖动：重试间隔加随机量避免同步重试。熔断：失败率超阈值后快速失败一段时间。降级：牺牲非核心功能保住主链路。削峰：把瞬时流量转化为平稳处理。幂等：同一操作多次执行结果一致。影子库/影子表：压测流量与真实数据隔离的副本。旁路缓存：读缓存未命中回源并回填的缓存模式。缓存击穿：热 key 失效瞬间大量请求打到库。缓存穿透：查询不存在的数据缓存永不命中。缓存雪崩：大量 key 同时失效或缓存整体不可用。大 key：value 或集合元素过多的 key。热 key：访问集中于单个 key。冷热分离：热数据与历史数据分层存储。读写分离：写主库读从库。分库分表：水平拆分数据规模与写入压力。雪花算法：时间戳加机器号加序列号的趋势递增 ID。柔性事务：最终一致的分布式事务。TCC：try confirm cancel 三阶段业务补偿。Saga：长事务拆解为本地事务链加逆向补偿。, contentHash=fa8b461496802c8c, rank=6, score=0.5224457085132599}, {excerpt=例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映…, text=例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映射为短码。发号策略有自增 ID 转 62 进制、哈希加冲突检测、预生成号段。自增方案简单但可被遍历，哈希方案长度固定。跳转依靠 301 或 302，301 永久重定向浏览器会缓存导致统计丢失，短链服务通常用 302 以保留点击埋点。高并发读用缓存扛，热点短码加本地缓存。数据量上来后按短码哈希分库分表。

## 系统设计：秒杀系统

秒秒系统的核心是限流、削峰、防超卖。流量入口做答题或验证码削峰，网关层令牌桶限流，商品库存预热进 Redis，用 Lua 脚本原子扣减，扣减成功再发 MQ 异步创建订单。防超卖的关键是库存判断与扣减的原子性，数据库层用 stock > 0 的条件更新兜底。前端按钮置灰、静态化详情页、CDN 分流读流量。

## 系统设计：Feed 流与排行榜

Feed 流的两种模式：推模式把内容写入每个粉丝收件箱，读快写放大；拉模式读时聚合，写轻读重。大 V 场景用推拉结合，普通用户推送、大 V 拉取。收件箱用 Redis list 或 zset 存储，滚动翻页用游标。排行榜用 zset 的 zadd zincrby zrevrange，同分按时间戳排序可以把 score 设计成分数乘以大常数加时间差。

## 系统设计：签到与积分

签到用 Redis 的 setbit 按月建 key，用户每天一个比特位，bitcount 统计当月签到天数，连续签到用位运算从今天往前逐位判断。积分账户要记账流水，每次变动插入流水表再更新余额，对账任务核对流水累计与余额一致。积分过期用延迟消息或定时扫描。

## 系统设计：扫码登录与分布式会话, contentHash=8dc3309f5e79cc28, rank=7, score=0.5199116468429565}, {excerpt=问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，usi…, text=问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，using filesort 与 using temporary 需要优化。

问：慢查询治理第一步？答：开启慢日志定位语句，explain 确认执行计划，检查索引与统计信息，再考虑改写 SQL 或加缓存。

问：count 计数怎么优化？答：实时精确计数用计数表加原子更新；近似值用 explain 估算或统计表；大表全量 count 直接避免。

## 高频问题速查：Redis 篇

问：缓存与数据库一致性怎么做？答：主流是旁路缓存加先更新库再删缓存，配合延迟双删或订阅 binlog 的 canal 异步删除，极端一致场景加分布式锁串行化。

问：Redis 为什么快？答：内存操作、单线程无锁竞争、IO 多路复用 epoll、高效数据结构渐进式 rehash 与 listpack 编码。

问：持久化怎么选？答：纯缓存可关持久化；允许分钟级丢失用 RDB；要求秒级安全开 AOF everysec；4.0 之后混合持久化兼顾恢复速度与数据安全。

问：缓存预热与降级？答：预热是上线前把热点 key 提前写入；降级是故障时绕过缓存直接读库或返回默认值，降级开关要放配置中心。

## 高频问题速查：框架篇

问：Spring Bean 默认单例有并发问题吗？答：有，单例 bean 的可变成员变量会被并发共享，应保持无状态或用 ThreadLocal、并发容器。

问：@Transactional 什么时候失效？答：同类内部调用、非 public 方法、异常被吞、异常类型不匹配、多线程内调用，解法分别是走代理、编程式事务、显式回滚与 rollbackFor。

问：BeanFactory 与 ApplicationContext 区别？答：后者继承前者并增加资源加载、事件发布、国际化与自动后处理器注册，日常用的都是 ApplicationContext。

问：MyBatis 缓存级别？答：一级缓存 SqlSession 级默认开启，Spring 集成下每次请求新会话基本失效；, contentHash=8e8c3b222cc959f6, rank=8, score=0.5157045722007751}]
- semanticRejectionReview: {sampleId=candidate-04, answerSha256=5f1f5540284f1b4d1c55c410cba50e416f53ed5b766041f51c7d27c919b274b6, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-05

- question: 深分页能用哪两种优化方式？
- history: []
- answer: ## 深分页优化方案

根据知识库内容，深分页主要有以下两种优化方式：

1.  **延迟关联**
    先通过覆盖索引查询出主键，然后再进行回表操作。这种方式避免了在深分页时直接扫描大量无用数据行，减少 I/O 开销。

2.  **游标方式**
    记录上一页的最大 ID，使用 `where id > lastId limit n` 的方式进行查询。这种方式利用主键或有序索引的范围查询特性，避免了 `OFFSET` 带来的性能损耗。

> 注：对于千万级大表场景，除了上述优化外，还建议考虑归档或分表处理。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 5/24 个片段
- [S2] 知识库片段（知识库 1），第 11/24 个片段
- [S3] 知识库片段（知识库 1），第 9/24 个片段
- [S4] 知识库片段（知识库 1），第 12/24 个片段
- [S5] 知识库片段（知识库 1），第 21/24 个片段
- [S6] 知识库片段（知识库 1），第 8/24 个片段
- [S7] 知识库片段（知识库 1），第 20/24 个片段
- [S8] 知识库片段（知识库 1），第 13/24 个片段

- retrievedDocs: [{excerpt=fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、u…, text=fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、undo log 保证原子性、锁加 MVCC 保证隔离性。四种隔离级别中，读未提交存在脏读，读已提交解决脏读但存在不可重复读，可重复读是 MySQL 默认级别并通过间隙锁在很大程度上避免幻读，串行化完全加锁。

MVCC 的实现依赖行记录隐藏列 trx_id 和 roll_pointer、undo log 版本链，以及 ReadView 的一致性视图判断。读已提交级别每次查询都生成新的 ReadView，可重复读级别只在第一次查询时生成。

redo log 是物理日志记录页修改，采用 WAL 机制先写日志再刷数据页，保证崩溃恢复；binlog 是逻辑日志用于主从复制和时间点恢复。两阶段提交先写 redo log 处于 prepare 状态，写 binlog 后再 commit，保证两份日志一致。

死锁排查依靠 `SHOW ENGINE INODB STATUS` 中的 LATEST DETECTED DEADLOCK 段。预防手段包括按相同顺序访问资源、小事务、给索引覆盖查询条件避免锁范围放大。

深分页的优化方案：延迟关联先用覆盖索引查出主键再回表，或者用游标方式记录上一页最大 ID 用 where id > lastId limit n。千万级大表建议归档或分表。

## Redis 进阶

Redis 集群方案有三种：主从复制提供读扩展但不自动容错；哨兵在主从基础上增加自动故障转移，哨兵之间通过 raft 选出领导者执行切换；Cluster 模式按 16384 个 hash slot 分片，节点间 gossip 协议通信，客户端智能定向。

Redis 的 zset 底层是 listpack 加 skiplist 的组合，元素较少时用 listpack，增多后转换为跳表。跳表插入删除只需要修改前后指针，比平衡树实现简单且范围查询友好。

大 key 指单个 key 的 value 过大或集合元素过多，删除大 key 会阻塞主线程，应该用 unlink 异步删除或 scan 分批处理。热 key 指单个 key 访问集中，可以用本地缓存扛读或多副本 key 分散。, contentHash=1b445afd5e3e8d78, rank=1, score=0.5816276967525482}, {excerpt=优化手段按层次分：架构层读写分离与水平拆分，缓存层多级缓存与预热，应用层异步化批处理与池化，代码层减少序列化与避免大对象拷贝。

## 安全与合规实践

接口安全包含鉴权、签名、时间戳与 nonce 防重放，敏感接口加二次验证。数据安全包含传输 TLS、存储加密与字段级脱敏，手机号展示中间四位打码。日志与告警里不得出现明文密钥与密码，密钥轮换要有灰度期与双读窗口。个人信息的采集与使用需要明示授权并…, text=优化手段按层次分：架构层读写分离与水平拆分，缓存层多级缓存与预热，应用层异步化批处理与池化，代码层减少序列化与避免大对象拷贝。

## 安全与合规实践

接口安全包含鉴权、签名、时间戳与 nonce 防重放，敏感接口加二次验证。数据安全包含传输 TLS、存储加密与字段级脱敏，手机号展示中间四位打码。日志与告警里不得出现明文密钥与密码，密钥轮换要有灰度期与双读窗口。个人信息的采集与使用需要明示授权并支持删除导出。

## 职业发展与学习方法

技术深度与广度的平衡：以一个方向为主干深挖原理，再横向补充分布式与架构常识。学习源码的方法是带着问题读主线，先跑通再抠细节。写技术博客与做内部分享是检验理解的最好方式，能讲清楚的人才算真的懂。

## 高频问题速查：并发篇

问：线程安全的本质是什么？答：多线程访问共享可变状态时对读写操作做同步控制，或者直接消除共享状态（不可变对象、栈封闭、ThreadLocal）。

问：读写锁适用什么场景？答：读多写少且读操作耗时，用 ReentrantReadWriteLock 让读并发写互斥；写冲突激烈时用 StampedLock 的乐观读进一步减少开销。

问：线程池提交任务的方法区别？答：execute 无返回值，submit 返回 Future，invokeAll 批量等待，CompletableFuture.supplyAsync 支持回调编排不阻塞调用线程。

问：如何优雅关闭线程池？答：shutdown 拒绝新任务等待存量完成，awaitTermination 设置等待上限，shutdownNow 中断执行中任务并返回未执行队列，钩子脚本里按此顺序组合。

问：虚拟线程适用什么场景？答：高并发阻塞 IO 场景，JDK 21 正式发布，每请求一线程模型回归，CPU 密集任务无收益，且要警惕 pin 与 ThreadLocal 泄漏。

## 高频问题速查：数据库篇

问：为什么推荐自增主键？答：InnoDB 聚簇索引按主键有序，自增 ID 尾部插入避免页分裂；随机主键如 UUID 会导致写放大与碎片。, contentHash=712db8257deaf91b, rank=2, score=0.5800988078117371}, {excerpt=例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映…, text=例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映射为短码。发号策略有自增 ID 转 62 进制、哈希加冲突检测、预生成号段。自增方案简单但可被遍历，哈希方案长度固定。跳转依靠 301 或 302，301 永久重定向浏览器会缓存导致统计丢失，短链服务通常用 302 以保留点击埋点。高并发读用缓存扛，热点短码加本地缓存。数据量上来后按短码哈希分库分表。

## 系统设计：秒杀系统

秒秒系统的核心是限流、削峰、防超卖。流量入口做答题或验证码削峰，网关层令牌桶限流，商品库存预热进 Redis，用 Lua 脚本原子扣减，扣减成功再发 MQ 异步创建订单。防超卖的关键是库存判断与扣减的原子性，数据库层用 stock > 0 的条件更新兜底。前端按钮置灰、静态化详情页、CDN 分流读流量。

## 系统设计：Feed 流与排行榜

Feed 流的两种模式：推模式把内容写入每个粉丝收件箱，读快写放大；拉模式读时聚合，写轻读重。大 V 场景用推拉结合，普通用户推送、大 V 拉取。收件箱用 Redis list 或 zset 存储，滚动翻页用游标。排行榜用 zset 的 zadd zincrby zrevrange，同分按时间戳排序可以把 score 设计成分数乘以大常数加时间差。

## 系统设计：签到与积分

签到用 Redis 的 setbit 按月建 key，用户每天一个比特位，bitcount 统计当月签到天数，连续签到用位运算从今天往前逐位判断。积分账户要记账流水，每次变动插入流水表再更新余额，对账任务核对流水累计与余额一致。积分过期用延迟消息或定时扫描。

## 系统设计：扫码登录与分布式会话, contentHash=8dc3309f5e79cc28, rank=3, score=0.5735856890678406}, {excerpt=问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，usi…, text=问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，using filesort 与 using temporary 需要优化。

问：慢查询治理第一步？答：开启慢日志定位语句，explain 确认执行计划，检查索引与统计信息，再考虑改写 SQL 或加缓存。

问：count 计数怎么优化？答：实时精确计数用计数表加原子更新；近似值用 explain 估算或统计表；大表全量 count 直接避免。

## 高频问题速查：Redis 篇

问：缓存与数据库一致性怎么做？答：主流是旁路缓存加先更新库再删缓存，配合延迟双删或订阅 binlog 的 canal 异步删除，极端一致场景加分布式锁串行化。

问：Redis 为什么快？答：内存操作、单线程无锁竞争、IO 多路复用 epoll、高效数据结构渐进式 rehash 与 listpack 编码。

问：持久化怎么选？答：纯缓存可关持久化；允许分钟级丢失用 RDB；要求秒级安全开 AOF everysec；4.0 之后混合持久化兼顾恢复速度与数据安全。

问：缓存预热与降级？答：预热是上线前把热点 key 提前写入；降级是故障时绕过缓存直接读库或返回默认值，降级开关要放配置中心。

## 高频问题速查：框架篇

问：Spring Bean 默认单例有并发问题吗？答：有，单例 bean 的可变成员变量会被并发共享，应保持无状态或用 ThreadLocal、并发容器。

问：@Transactional 什么时候失效？答：同类内部调用、非 public 方法、异常被吞、异常类型不匹配、多线程内调用，解法分别是走代理、编程式事务、显式回滚与 rollbackFor。

问：BeanFactory 与 ApplicationContext 区别？答：后者继承前者并增加资源加载、事件发布、国际化与自动后处理器注册，日常用的都是 ApplicationContext。

问：MyBatis 缓存级别？答：一级缓存 SqlSession 级默认开启，Spring 集成下每次请求新会话基本失效；, contentHash=8e8c3b222cc959f6, rank=4, score=0.5574540793895721}, {excerpt=入度表加队列，判环同法。

## 系统设计追问清单

设计 IM 系统：连接层网关集群、消息投递的可靠性与顺序性、离线消息拉取、已读回执扇出控制。设计评论系统：数据模型两级评论、热评论缓存、审核链路异步化。设计 点赞系统：计数与用户关系分开存、批量聚合落库、防刷限频。设计搜索建议：前缀树加热门候选、拼音与纠错扩展。设计文件存储：分片上传断点续传、秒传靠内容哈希、CDN 分发与防盗链。设计开放平台：…, text=入度表加队列，判环同法。

## 系统设计追问清单

设计 IM 系统：连接层网关集群、消息投递的可靠性与顺序性、离线消息拉取、已读回执扇出控制。设计评论系统：数据模型两级评论、热评论缓存、审核链路异步化。设计 点赞系统：计数与用户关系分开存、批量聚合落库、防刷限频。设计搜索建议：前缀树加热门候选、拼音与纠错扩展。设计文件存储：分片上传断点续传、秒传靠内容哈希、CDN 分发与防盗链。设计开放平台：应用鉴权签名、配额限流、回调重试与幂等、审计日志。

## 面试复盘方法论

每次面试后 24 小时内复盘：记录被问倒的题、回答含糊的题、面试官追问链条。追问链条反映岗位的真实痛点，优先补齐。把复盘沉淀成题库与笔记，下一轮面试前只看自己的错题本。拿到 offer 后也要复盘终面问题，那是入职后的工作重点预告。

## 数据库真题：索引与优化

问：什么情况下索引失效？答：对索引列做函数或运算、隐式类型转换、前导模糊匹配 like 百分号开头、or 两侧存在无索引列、优化器评估回表成本高于全表扫描。

问：force index 什么时候用？答：统计信息偏差导致执行计划选错时的应急手段，长期方案是修正统计信息或改写 SQL，索引提示要写注释说明原因与清理时间。

问：在线加索引会锁表吗？答：MySQL 5.6 之后 DDL 支持 online，加索引期间允许并发 DML，短暂阻塞发生在开始与结束元数据锁阶段，大表仍建议低峰执行。

问：唯一索引与普通索引的写入差异？答：唯一索引需要检查冲突，change buffer 对唯一索引不可用，写多读少场景普通索引加业务校验的组合吞吐更好。

问：自增主键用完了怎么办？答：int 上限约 21 亿，提前规划迁移到 bigint，分库分表场景在位段设计时预留类型升级路径。

## 中间件运维问答

问：网关 499 日志说明什么？, contentHash=e7fa22fa5603e3d8, rank=5, score=0.555527925491333}, {excerpt=SQL 注入的防线是预编译参数绑定，MyBatis 中 # 是占位符、$ 是拼接，$ 只允许用于受控白名单列名。XSS 的防线是输出转义，CSP 作为二层防御。敏感日志输出前必须脱敏。

## 算法基础：数据结构选型

B 树的每个节点既存键也存数据且所有节点都可以参与查询；B+ 树非叶子节点只存键，数据全部在叶子节点且叶子间有链表相连，范围查询更友好。数据库索引和文件系统普遍选择 B+ 树。红黑…, text=SQL 注入的防线是预编译参数绑定，MyBatis 中 # 是占位符、$ 是拼接，$ 只允许用于受控白名单列名。XSS 的防线是输出转义，CSP 作为二层防御。敏感日志输出前必须脱敏。

## 算法基础：数据结构选型

B 树的每个节点既存键也存数据且所有节点都可以参与查询；B+ 树非叶子节点只存键，数据全部在叶子节点且叶子间有链表相连，范围查询更友好。数据库索引和文件系统普遍选择 B+ 树。红黑树是近似平衡二叉搜索树，通过颜色约束保证最长路径不超过最短路径两倍，TreeMap 与 HashMap 的树化桶都用它。

跳表通过多层稀疏链表实现 O(log n) 查找，插入删除只需改指针，Redis 的 zset 和 LevelDB 的 memtable 都用它。布隆过滤器用多个哈希函数和位数组判断元素可能存在或一定不存在，有误判率但无漏判，适合缓存穿透防护与海量数据去重，标准实现不支持删除，计数布隆过滤器可以。

位图用比特位数组标记元素存在性，一亿整数去重只需约 12MB，适合签到、活跃用户统计。RoaringBitmap 把位图分块压缩，是大数据引擎位图索引的通用方案。

LRU 缓存可以用 LinkedHashMap 或手写哈希表加双向链表，get 和 put 都是 O(1)。LFU 按访问频次淘汰，实现上用频次桶加双向链表。

## 算法基础：排序与查找

稳定排序有冒泡、插入、归并、基数；不稳定的有选择、快排、希尔、堆排。工程上 Array.sort 对基本类型用双轴快排，对象用 TimSort。TopK 问题用容量为 K 的小顶堆或快速选择算法，海量数据 TopK 用分治加归并。

二分查找的关键是循环不变量与边界：左闭右开写法中 while left < right，mid 比较后收缩。旋转数组、山脉数组、第一个大于等于目标的下标都是二分的变形，时间复杂度都是 O(log n)。

## 算法基础：海量数据题套路

海量数据题的五板斧：哈希取模分片、分冶归并、位图、堆、外排序。, contentHash=21f61b1a17c2c429, rank=6, score=0.5467381477355957}, {excerpt=答：SqlNode 树在解析期构建，运行期按参数求值拼接，where 与 set 节点负责修剪前导逗号与连接符。

问：批量插入怎么做最快？答：foreach 拼多值 insert 受 SQL 长度与参数上限约束，分批五百到一千条，或用 rewriteBatchedStatements 的 JDBC 批处理。

问：懒加载的实现？答：代理对象在访问属性时触发附加查询，fetchType 按需配置，…, text=答：SqlNode 树在解析期构建，运行期按参数求值拼接，where 与 set 节点负责修剪前导逗号与连接符。

问：批量插入怎么做最快？答：foreach 拼多值 insert 受 SQL 长度与参数上限约束，分批五百到一千条，或用 rewriteBatchedStatements 的 JDBC 批处理。

问：懒加载的实现？答：代理对象在访问属性时触发附加查询，fetchType 按需配置，注意 N 加一问题用 resultMap 嵌套查询或 join 一次性取。

## 运维部署问答

问：JVM 容器参数怎么配？答：用 -XX:MaxRAMPercentage 按容器内存百分比配置，堆外内存与线程栈预留三成，Java 10 加上 UseContainerSupport 自动感知 cgroup 限制。

问：滚动发布与蓝绿发布的取舍？答：滚动省资源但新老共存时间长需要双向兼容；蓝绿切流快回滚快但双倍资源；数据库结构变更都要向后兼容先行。

问：健康检查怎么分级？答：liveness 判断进程要不要重启，readiness 判断要不要接流量，两者分离避免抖动放大；依赖服务的健康不应计入自身 liveness 防止级联重启。

问：日志采集链路？答：应用输出 JSON 到 stdout 与文件，Filebeat 或 Vector 采集到 Kafka，消费进 Loki 或 ES，告警规则基于日志关键字与频次。

## 数据结构真题演练

题一：设计浏览器前进后退。用两个栈，前进压入另一个栈，后退从历史栈弹出。题二：O(1) 时间插入删除与等概率随机取元素。数组加哈希表，删除时与末尾交换再 pop。题三：滑动窗口最大值。单调递减双端队列，队头即窗口最大值。题四：括号匹配与最长有效括号。栈记录下标或两次扫描计数。题五：LRU 与 LFU 的对比实现。题六：判断链表有环与环入口。快慢指针相遇后一指针回头同速走，再相遇即入口，可数学证明。题七：合并 k 个有序链表。小顶堆或分治两两合并。题八：二叉树序列化。前序加空节点占位或层序。题九：岛屿数量与最大面积。网格 floodfill 深搜或并查集。题十：课程表拓扑排序。, contentHash=3b77167220f019ff, rank=7, score=0.5388493537902832}, {excerpt=二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fen…, text=二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fencing token 防止过期后误写。

问：接口超时与重试的默认值？答：超时要小于调用方整体预算并留重试余量；重试只用于幂等接口，次数两到三次并加指数退避与抖动，避免重试风暴。

问：灰度发布怎么做？答：按流量比例、用户标签、地域或机器批次逐步放量，观察核心指标自动决定推进或回滚，灰度期间新老版本接口要兼容。

## 场景题清单：线上问题排查

CPU 100%：定位进程、定位线程、抓栈找热点。内存泄漏：对比多次堆快照的支配树增长。OOM 杀进程：区分堆内与堆外，检查容器内存限制与 JVM 参数配比。接口突然变慢：先看监控是全量还是局部，检查依赖服务、数据库慢查询、GC 停顿与线程池饱和度。消息堆积：先扩容消费、再查慢消费、必要时跳过可重放消息。缓存命中率暴跌：排查热 key 失效、批量过期与发布变更导致的 key 结构变化。

## 场景题清单：容量与预算

估算 QPS：日请求量除以 86400 再乘峰值系数，电商峰值系数一般取 3 到 10。数据库容量：单表超过五百万行考虑分表，单库 QPS 超过五千考虑读写分离或分库。带宽估算：平均响应体大小乘 QPS 得下行带宽，预留三成余量。成本优化顺序：缩容低负载服务、竞价实例跑离线任务、存储生命周期归档、按量转包年包月。

## 场景题清单：数据迁移, contentHash=1b1db4619faf366a, rank=8, score=0.536222517490387}]
- semanticRejectionReview: {sampleId=candidate-05, answerSha256=49880cc9dfd2e60afdecf819bbfc729cd82875837cff9b1bf0dbb93b6924b585, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-06

- question: zset 元素变多后使用什么结构，这种结构有什么优势？
- history: []
- answer: ## Redis ZSet 数据结构与优势

根据知识库内容，Redis 的 ZSet 底层是 listpack 加 skiplist 的组合。当元素较少时使用 listpack，而**元素增多后会转换为跳表** [S4]。

跳表结构具有以下主要优势：

- **查找效率高**：通过多层稀疏链表实现 O(log n) 查找 [S1]。
- **操作简便**：插入和删除操作只需要修改前后指针 [S1][S4]。
- **范围查询友好**：跳表结构使得范围查询更加友好 [S4]。
- **实现简单**：相比平衡树，跳表的实现更为简单 [S4]。

> 注：以上信息基于知识库片段 [S1] 和 [S4] 的综合整理。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 8/24 个片段
- [S2] 知识库片段（知识库 1），第 9/24 个片段
- [S3] 知识库片段（知识库 1），第 24/24 个片段
- [S4] 知识库片段（知识库 1），第 5/24 个片段
- [S5] 知识库片段（知识库 1），第 20/24 个片段
- [S6] 知识库片段（知识库 1），第 1/24 个片段
- [S7] 知识库片段（知识库 1），第 2/24 个片段
- [S8] 知识库片段（知识库 1），第 3/24 个片段

- retrievedDocs: [{excerpt=SQL 注入的防线是预编译参数绑定，MyBatis 中 # 是占位符、$ 是拼接，$ 只允许用于受控白名单列名。XSS 的防线是输出转义，CSP 作为二层防御。敏感日志输出前必须脱敏。

## 算法基础：数据结构选型

B 树的每个节点既存键也存数据且所有节点都可以参与查询；B+ 树非叶子节点只存键，数据全部在叶子节点且叶子间有链表相连，范围查询更友好。数据库索引和文件系统普遍选择 B+ 树。红黑…, text=SQL 注入的防线是预编译参数绑定，MyBatis 中 # 是占位符、$ 是拼接，$ 只允许用于受控白名单列名。XSS 的防线是输出转义，CSP 作为二层防御。敏感日志输出前必须脱敏。

## 算法基础：数据结构选型

B 树的每个节点既存键也存数据且所有节点都可以参与查询；B+ 树非叶子节点只存键，数据全部在叶子节点且叶子间有链表相连，范围查询更友好。数据库索引和文件系统普遍选择 B+ 树。红黑树是近似平衡二叉搜索树，通过颜色约束保证最长路径不超过最短路径两倍，TreeMap 与 HashMap 的树化桶都用它。

跳表通过多层稀疏链表实现 O(log n) 查找，插入删除只需改指针，Redis 的 zset 和 LevelDB 的 memtable 都用它。布隆过滤器用多个哈希函数和位数组判断元素可能存在或一定不存在，有误判率但无漏判，适合缓存穿透防护与海量数据去重，标准实现不支持删除，计数布隆过滤器可以。

位图用比特位数组标记元素存在性，一亿整数去重只需约 12MB，适合签到、活跃用户统计。RoaringBitmap 把位图分块压缩，是大数据引擎位图索引的通用方案。

LRU 缓存可以用 LinkedHashMap 或手写哈希表加双向链表，get 和 put 都是 O(1)。LFU 按访问频次淘汰，实现上用频次桶加双向链表。

## 算法基础：排序与查找

稳定排序有冒泡、插入、归并、基数；不稳定的有选择、快排、希尔、堆排。工程上 Array.sort 对基本类型用双轴快排，对象用 TimSort。TopK 问题用容量为 K 的小顶堆或快速选择算法，海量数据 TopK 用分治加归并。

二分查找的关键是循环不变量与边界：左闭右开写法中 while left < right，mid 比较后收缩。旋转数组、山脉数组、第一个大于等于目标的下标都是二分的变形，时间复杂度都是 O(log n)。

## 算法基础：海量数据题套路

海量数据题的五板斧：哈希取模分片、分冶归并、位图、堆、外排序。, contentHash=21f61b1a17c2c429, rank=1, score=0.5451895594596863}, {excerpt=例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映…, text=例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映射为短码。发号策略有自增 ID 转 62 进制、哈希加冲突检测、预生成号段。自增方案简单但可被遍历，哈希方案长度固定。跳转依靠 301 或 302，301 永久重定向浏览器会缓存导致统计丢失，短链服务通常用 302 以保留点击埋点。高并发读用缓存扛，热点短码加本地缓存。数据量上来后按短码哈希分库分表。

## 系统设计：秒杀系统

秒秒系统的核心是限流、削峰、防超卖。流量入口做答题或验证码削峰，网关层令牌桶限流，商品库存预热进 Redis，用 Lua 脚本原子扣减，扣减成功再发 MQ 异步创建订单。防超卖的关键是库存判断与扣减的原子性，数据库层用 stock > 0 的条件更新兜底。前端按钮置灰、静态化详情页、CDN 分流读流量。

## 系统设计：Feed 流与排行榜

Feed 流的两种模式：推模式把内容写入每个粉丝收件箱，读快写放大；拉模式读时聚合，写轻读重。大 V 场景用推拉结合，普通用户推送、大 V 拉取。收件箱用 Redis list 或 zset 存储，滚动翻页用游标。排行榜用 zset 的 zadd zincrby zrevrange，同分按时间戳排序可以把 score 设计成分数乘以大常数加时间差。

## 系统设计：签到与积分

签到用 Redis 的 setbit 按月建 key，用户每天一个比特位，bitcount 统计当月签到天数，连续签到用位运算从今天往前逐位判断。积分账户要记账流水，每次变动插入流水表再更新余额，对账任务核对流水累计与余额一致。积分过期用延迟消息或定时扫描。

## 系统设计：扫码登录与分布式会话, contentHash=8dc3309f5e79cc28, rank=2, score=0.529201865196228}, {excerpt=只满足链表长度而容量不足时优先扩容而不是树化。树化后退化的条件是红黑树节点数收缩到 6 时退化回链表，两个阈值差用于抑制在边界附近反复转换的抖动。

集合选型的实践建议：默认 ArrayList 与 HashMap，需要有序用 LinkedHashMap，需要排序用 TreeMap 或 PriorityQueue，并发场景用 CopyOnWriteArrayList 与 ConcurrentHas…, text=只满足链表长度而容量不足时优先扩容而不是树化。树化后退化的条件是红黑树节点数收缩到 6 时退化回链表，两个阈值差用于抑制在边界附近反复转换的抖动。

集合选型的实践建议：默认 ArrayList 与 HashMap，需要有序用 LinkedHashMap，需要排序用 TreeMap 或 PriorityQueue，并发场景用 CopyOnWriteArrayList 与 ConcurrentHashMap，队列用 ArrayDeque 与 LinkedBlockingQueue。禁止在循环里对集合做结构性修改，禁止把集合当参数到处传可变引用。

## JVM 生产实践

对象进入老年代的两条路径：大对象直接进入老年代，可通过 `-XX:PretenureSizeThreshold` 控制阈值，避免大对象在新生代来回复制；普通对象经历多次 Minor GC 仍存活则通过年龄晋升机制进入老年代，默认晋升年龄是 15，可通过 `-XX:MaxTenuringThreshold` 调整。

堆参数实践：初始堆与最大堆设成一样避免动态扩容抖动；选择 G1 时 Region 大小按大对象体积评估；容器环境用百分比参数；任何 JVM 参数变更都要附带 GC 日志对比数据。, contentHash=cf96f37cfbd5a527, rank=3, score=0.5249947309494019}, {excerpt=fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、u…, text=fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、undo log 保证原子性、锁加 MVCC 保证隔离性。四种隔离级别中，读未提交存在脏读，读已提交解决脏读但存在不可重复读，可重复读是 MySQL 默认级别并通过间隙锁在很大程度上避免幻读，串行化完全加锁。

MVCC 的实现依赖行记录隐藏列 trx_id 和 roll_pointer、undo log 版本链，以及 ReadView 的一致性视图判断。读已提交级别每次查询都生成新的 ReadView，可重复读级别只在第一次查询时生成。

redo log 是物理日志记录页修改，采用 WAL 机制先写日志再刷数据页，保证崩溃恢复；binlog 是逻辑日志用于主从复制和时间点恢复。两阶段提交先写 redo log 处于 prepare 状态，写 binlog 后再 commit，保证两份日志一致。

死锁排查依靠 `SHOW ENGINE INODB STATUS` 中的 LATEST DETECTED DEADLOCK 段。预防手段包括按相同顺序访问资源、小事务、给索引覆盖查询条件避免锁范围放大。

深分页的优化方案：延迟关联先用覆盖索引查出主键再回表，或者用游标方式记录上一页最大 ID 用 where id > lastId limit n。千万级大表建议归档或分表。

## Redis 进阶

Redis 集群方案有三种：主从复制提供读扩展但不自动容错；哨兵在主从基础上增加自动故障转移，哨兵之间通过 raft 选出领导者执行切换；Cluster 模式按 16384 个 hash slot 分片，节点间 gossip 协议通信，客户端智能定向。

Redis 的 zset 底层是 listpack 加 skiplist 的组合，元素较少时用 listpack，增多后转换为跳表。跳表插入删除只需要修改前后指针，比平衡树实现简单且范围查询友好。

大 key 指单个 key 的 value 过大或集合元素过多，删除大 key 会阻塞主线程，应该用 unlink 异步删除或 scan 分批处理。热 key 指单个 key 访问集中，可以用本地缓存扛读或多副本 key 分散。, contentHash=1b445afd5e3e8d78, rank=4, score=0.5132659375667572}, {excerpt=答：SqlNode 树在解析期构建，运行期按参数求值拼接，where 与 set 节点负责修剪前导逗号与连接符。

问：批量插入怎么做最快？答：foreach 拼多值 insert 受 SQL 长度与参数上限约束，分批五百到一千条，或用 rewriteBatchedStatements 的 JDBC 批处理。

问：懒加载的实现？答：代理对象在访问属性时触发附加查询，fetchType 按需配置，…, text=答：SqlNode 树在解析期构建，运行期按参数求值拼接，where 与 set 节点负责修剪前导逗号与连接符。

问：批量插入怎么做最快？答：foreach 拼多值 insert 受 SQL 长度与参数上限约束，分批五百到一千条，或用 rewriteBatchedStatements 的 JDBC 批处理。

问：懒加载的实现？答：代理对象在访问属性时触发附加查询，fetchType 按需配置，注意 N 加一问题用 resultMap 嵌套查询或 join 一次性取。

## 运维部署问答

问：JVM 容器参数怎么配？答：用 -XX:MaxRAMPercentage 按容器内存百分比配置，堆外内存与线程栈预留三成，Java 10 加上 UseContainerSupport 自动感知 cgroup 限制。

问：滚动发布与蓝绿发布的取舍？答：滚动省资源但新老共存时间长需要双向兼容；蓝绿切流快回滚快但双倍资源；数据库结构变更都要向后兼容先行。

问：健康检查怎么分级？答：liveness 判断进程要不要重启，readiness 判断要不要接流量，两者分离避免抖动放大；依赖服务的健康不应计入自身 liveness 防止级联重启。

问：日志采集链路？答：应用输出 JSON 到 stdout 与文件，Filebeat 或 Vector 采集到 Kafka，消费进 Loki 或 ES，告警规则基于日志关键字与频次。

## 数据结构真题演练

题一：设计浏览器前进后退。用两个栈，前进压入另一个栈，后退从历史栈弹出。题二：O(1) 时间插入删除与等概率随机取元素。数组加哈希表，删除时与末尾交换再 pop。题三：滑动窗口最大值。单调递减双端队列，队头即窗口最大值。题四：括号匹配与最长有效括号。栈记录下标或两次扫描计数。题五：LRU 与 LFU 的对比实现。题六：判断链表有环与环入口。快慢指针相遇后一指针回头同速走，再相遇即入口，可数学证明。题七：合并 k 个有序链表。小顶堆或分治两两合并。题八：二叉树序列化。前序加空节点占位或层序。题九：岛屿数量与最大面积。网格 floodfill 深搜或并查集。题十：课程表拓扑排序。, contentHash=3b77167220f019ff, rank=5, score=0.5122255682945251}, {excerpt=# Java 后端核心知识手册（测评专用）

本文档为 RAG 测评人工编写的虚构知识库，内容与任何真实项目无关。

## JVM 垃圾回收

JVM 垃圾回收器的发展经历了 Serial、Parallel、CMS、G1、ZGC 几代。G1 回收器把堆划分为多个等大的 Region，默认期望停顿目标是 200 毫秒。ZGC 是面向低延迟的回收器，停顿时间不超过 1 毫秒，支持 TB 级堆。

垃圾…, text=# Java 后端核心知识手册（测评专用）

本文档为 RAG 测评人工编写的虚构知识库，内容与任何真实项目无关。

## JVM 垃圾回收

JVM 垃圾回收器的发展经历了 Serial、Parallel、CMS、G1、ZGC 几代。G1 回收器把堆划分为多个等大的 Region，默认期望停顿目标是 200 毫秒。ZGC 是面向低延迟的回收器，停顿时间不超过 1 毫秒，支持 TB 级堆。

垃圾回收的判断使用可达性分析算法，从 GC Roots 出发不可达的对象可以被回收。GC Roots 包括虚拟机栈中引用的对象、方法区中类静态属性引用的对象、本地方法栈中 JNI 引用的对象。

对象分配优先在新生代 Eden 区进行，Eden 不足时触发 Minor GC。对象分配优先在新生代 Eden 区进行，Eden 不足时触发 Minor GC；晋升路径的阈值控制见后文 JVM 生产实践章节。

## HashMap 与 ConcurrentHashMap

HashMap 在 JDK 8 之后的底层结构是数组加链表加红黑树，链表与红黑树之间的转换条件见后文集合生产实践章节。

HashMap 的容量总是 2 的整数次幂，这样 hash 值对容量取模可以转化为位运算 `(n - 1) & hash`。默认初始容量是 16，负载因子是 0.75，元素数量超过容量乘以负载因子时触发扩容，扩容为原来的两倍。

ConcurrentHashMap 在 JDK 8 中放弃了分段锁，改用 CAS 加 synchronized 锁住单个桶的头节点。size 统计使用 baseCount 加 CounterCell 分散计数的方式实现。

## 线程池

线程池的核心参数一共有七个：corePoolSize、maximumPoolSize、keepAliveTime、unit、workQueue、threadFactory、handler。任务提交后，线程数小于 corePoolSize 时直接创建核心线程；核心线程满后任务进入工作队列；队列满后创建非核心线程直至 maximumPoolSize；再满则触发拒绝策略。

内置的四种拒绝策略分别是：AbortPolicy 抛出异常、CallerRunsPolicy 由提交线程执行、DiscardPolicy 静默丢弃、DiscardOldestPolicy 丢弃队首最老任务。拒绝策略的选择属于生产实践问题，后文线程池生产实践章节再展开。

线程池的线程数配置没有万能公式。CPU 密集型任务建议线程数等于 CPU 核数加一；, contentHash=b92830945cb47f65, rank=6, score=0.4907880425453186}, {excerpt=IO 密集型任务建议线程数为 CPU 核数乘以二，或按 IO 等待比例用公式核数乘以（一加 IO 时间除以 CPU 时间）估算。

## MySQL 索引

InnoDB 的索引组织结构是 B+ 树，数据行本身存储在主键索引的叶子节点上，这种表称为索引组织表。二级索引的叶子节点存储主键值而不是行地址，因此通过二级索引查询完整行需要回表。

最左前缀原则要求联合索引只能按定义顺序从最左列开始匹配。索…, text=IO 密集型任务建议线程数为 CPU 核数乘以二，或按 IO 等待比例用公式核数乘以（一加 IO 时间除以 CPU 时间）估算。

## MySQL 索引

InnoDB 的索引组织结构是 B+ 树，数据行本身存储在主键索引的叶子节点上，这种表称为索引组织表。二级索引的叶子节点存储主键值而不是行地址，因此通过二级索引查询完整行需要回表。

最左前缀原则要求联合索引只能按定义顺序从最左列开始匹配。索引下推是 MySQL 5.6 引入的优化，在存储引擎层先过滤联合索引中包含的条件下推列，减少回表次数。

## Redis 基础

Redis 的持久化方式包括 RDB 快照和 AOF 日志。RDB 是某一时刻的全量二进制快照，恢复快但可能丢失最后一次快照后的数据。AOF 记录每条写命令，通过 appendfsync 策略控制刷盘，策略有 always、everysec、no 三种，默认 everysec 表示每秒刷盘一次。

Redis 单线程处理命令请求，但 IO 读写和网络协议解析在 6.0 之后支持多线程。缓存穿透的常见解决方案是布隆过滤器和空值缓存；缓存击穿的解决方案是互斥锁和逻辑过期；缓存雪崩的解决方案是过期时间加随机偏移和多级缓存。

## Spring 核心

Spring Bean 的生命周期可以概括为：实例化、属性注入、初始化前处理、初始化（InitializingBean 的 afterPropertiesSet 或 init-method）、初始化后处理、使用、销毁。BeanPostProcessor 的 postProcessAfterInitialization 是 AOP 生成代理对象的常见时机。

Spring 事务失效的常见场景包括：同类内部方法调用绕过代理、方法不是 public、异常被 catch 吞掉、默认只回滚 RuntimeException 和 Error。解决办法分别是通过代理对象调用、改用编程式事务、显式回滚或配置 rollbackFor。

Spring Boot 自动装配依靠 `@EnableAutoConfiguration` 导入的自动配置类，配合 `@ConditionalOnClass`、`@ConditionalOnMissingBean` 等条件注解按需生效。自定义 Starter 的关键是把自动配置类注册到 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 文件中。

## 网络与协议

TCP 三次握手的目的是同步双方初始序列号并确认彼此收发能力。, contentHash=988d360da98b6e1d, rank=7, score=0.48769664764404297}, {excerpt=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分…, text=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分布式基础

CAP 定理指出分布式系统在一致性、可用性、分区容错性三者中最多同时满足两个。网络分区不可避免，因此实际的取舍是在 CP 和 AP 之间。ZooKeeper 偏向 CP，Eureka 偏向 AP。

分布式锁的常见实现有基于 Redis 的 SET NX EX 和基于 ZooKeeper 的临时顺序节点。Redis 分布式锁的续期问题可以用看门狗机制解决，RedLock 算法因为时钟漂移等问题存在争议，多数业务场景用单实例锁加 fencing token 即可。

## Java 并发：锁与同步

synchronized 修饰实例方法锁的是当前对象，修饰静态方法锁的是类的 Class 对象，修饰代码块可以指定任意对象。JDK 6 之后 synchronized 引入了偏向锁、轻量级锁和重量级锁的升级过程，锁升级的方向不可逆。锁信息存储在对象头的 Mark Word 中。

volatile 关键字有两个语义：保证可见性和禁止指令重排序。禁止重排序是通过内存屏障实现的。经典的 double-checked locking 单例模式中，实例字段必须用 volatile 修饰，防止对象初始化指令重排后其他线程拿到半初始化对象。

AQS 是 J.U.C 的核心框架，内部维护一个 volatile int state 和一个 CLH 变体的双向队列。ReentrantLock 的公平锁通过队列先来后到获取锁，非公平锁允许新线程直接抢锁。独占模式的核心方法是 acquire 和 release，共享模式的核心方法是 acquireShared 和 releaseShared。

ThreadLocal 为每个线程维护独立的变量副本，底层是 Thread 对象里的 ThreadLocalMap，key 是 ThreadLocal 的弱引用，value 是强引用。如果线程池线程长期存活且忘记调用 remove，value 无法回收就会内存泄漏。父线程的 ThreadLocal 值传递给子线程需要 InheritableThreadLocal 或阿里开源的 TransmittableThreadLocal。, contentHash=720abbecc675de3f, rank=8, score=0.48513948917388916}]
- semanticRejectionReview: {sampleId=candidate-06, answerSha256=517fe15ed9cf3f94f735f4d8679c9ead6226c8fee0843fa80df2716cde207f24, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-07

- question: 删除很大的 Redis key 为什么有风险？怎么处理？
- history: []
- answer: ## Redis 大 Key 删除风险与处理方案

### 风险原因
根据知识库内容，大 Key 是指单个 key 的 value 过大或集合元素过多的情况。删除大 Key 的主要风险在于**会阻塞主线程**[S1]。

### 处理方案
为了避免阻塞主线程，知识库建议采用以下处理方式：
- 使用 `unlink` 命令进行异步删除
- 使用 `scan` 命令进行分批处理

以上方案旨在解决因大 Key 删除导致的性能问题，确保服务稳定性 [S1]。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 5/24 个片段
- [S2] 知识库片段（知识库 1），第 13/24 个片段
- [S3] 知识库片段（知识库 1），第 9/24 个片段
- [S4] 知识库片段（知识库 1），第 8/24 个片段
- [S5] 知识库片段（知识库 1），第 2/24 个片段
- [S6] 知识库片段（知识库 1），第 12/24 个片段
- [S7] 知识库片段（知识库 1），第 18/24 个片段
- [S8] 知识库片段（知识库 1），第 11/24 个片段

- retrievedDocs: [{excerpt=fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、u…, text=fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、undo log 保证原子性、锁加 MVCC 保证隔离性。四种隔离级别中，读未提交存在脏读，读已提交解决脏读但存在不可重复读，可重复读是 MySQL 默认级别并通过间隙锁在很大程度上避免幻读，串行化完全加锁。

MVCC 的实现依赖行记录隐藏列 trx_id 和 roll_pointer、undo log 版本链，以及 ReadView 的一致性视图判断。读已提交级别每次查询都生成新的 ReadView，可重复读级别只在第一次查询时生成。

redo log 是物理日志记录页修改，采用 WAL 机制先写日志再刷数据页，保证崩溃恢复；binlog 是逻辑日志用于主从复制和时间点恢复。两阶段提交先写 redo log 处于 prepare 状态，写 binlog 后再 commit，保证两份日志一致。

死锁排查依靠 `SHOW ENGINE INODB STATUS` 中的 LATEST DETECTED DEADLOCK 段。预防手段包括按相同顺序访问资源、小事务、给索引覆盖查询条件避免锁范围放大。

深分页的优化方案：延迟关联先用覆盖索引查出主键再回表，或者用游标方式记录上一页最大 ID 用 where id > lastId limit n。千万级大表建议归档或分表。

## Redis 进阶

Redis 集群方案有三种：主从复制提供读扩展但不自动容错；哨兵在主从基础上增加自动故障转移，哨兵之间通过 raft 选出领导者执行切换；Cluster 模式按 16384 个 hash slot 分片，节点间 gossip 协议通信，客户端智能定向。

Redis 的 zset 底层是 listpack 加 skiplist 的组合，元素较少时用 listpack，增多后转换为跳表。跳表插入删除只需要修改前后指针，比平衡树实现简单且范围查询友好。

大 key 指单个 key 的 value 过大或集合元素过多，删除大 key 会阻塞主线程，应该用 unlink 异步删除或 scan 分批处理。热 key 指单个 key 访问集中，可以用本地缓存扛读或多副本 key 分散。, contentHash=1b445afd5e3e8d78, rank=1, score=0.5972085297107697}, {excerpt=二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fen…, text=二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fencing token 防止过期后误写。

问：接口超时与重试的默认值？答：超时要小于调用方整体预算并留重试余量；重试只用于幂等接口，次数两到三次并加指数退避与抖动，避免重试风暴。

问：灰度发布怎么做？答：按流量比例、用户标签、地域或机器批次逐步放量，观察核心指标自动决定推进或回滚，灰度期间新老版本接口要兼容。

## 场景题清单：线上问题排查

CPU 100%：定位进程、定位线程、抓栈找热点。内存泄漏：对比多次堆快照的支配树增长。OOM 杀进程：区分堆内与堆外，检查容器内存限制与 JVM 参数配比。接口突然变慢：先看监控是全量还是局部，检查依赖服务、数据库慢查询、GC 停顿与线程池饱和度。消息堆积：先扩容消费、再查慢消费、必要时跳过可重放消息。缓存命中率暴跌：排查热 key 失效、批量过期与发布变更导致的 key 结构变化。

## 场景题清单：容量与预算

估算 QPS：日请求量除以 86400 再乘峰值系数，电商峰值系数一般取 3 到 10。数据库容量：单表超过五百万行考虑分表，单库 QPS 超过五千考虑读写分离或分库。带宽估算：平均响应体大小乘 QPS 得下行带宽，预留三成余量。成本优化顺序：缩容低负载服务、竞价实例跑离线任务、存储生命周期归档、按量转包年包月。

## 场景题清单：数据迁移, contentHash=1b1db4619faf366a, rank=2, score=0.5946880578994751}, {excerpt=例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映…, text=例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映射为短码。发号策略有自增 ID 转 62 进制、哈希加冲突检测、预生成号段。自增方案简单但可被遍历，哈希方案长度固定。跳转依靠 301 或 302，301 永久重定向浏览器会缓存导致统计丢失，短链服务通常用 302 以保留点击埋点。高并发读用缓存扛，热点短码加本地缓存。数据量上来后按短码哈希分库分表。

## 系统设计：秒杀系统

秒秒系统的核心是限流、削峰、防超卖。流量入口做答题或验证码削峰，网关层令牌桶限流，商品库存预热进 Redis，用 Lua 脚本原子扣减，扣减成功再发 MQ 异步创建订单。防超卖的关键是库存判断与扣减的原子性，数据库层用 stock > 0 的条件更新兜底。前端按钮置灰、静态化详情页、CDN 分流读流量。

## 系统设计：Feed 流与排行榜

Feed 流的两种模式：推模式把内容写入每个粉丝收件箱，读快写放大；拉模式读时聚合，写轻读重。大 V 场景用推拉结合，普通用户推送、大 V 拉取。收件箱用 Redis list 或 zset 存储，滚动翻页用游标。排行榜用 zset 的 zadd zincrby zrevrange，同分按时间戳排序可以把 score 设计成分数乘以大常数加时间差。

## 系统设计：签到与积分

签到用 Redis 的 setbit 按月建 key，用户每天一个比特位，bitcount 统计当月签到天数，连续签到用位运算从今天往前逐位判断。积分账户要记账流水，每次变动插入流水表再更新余额，对账任务核对流水累计与余额一致。积分过期用延迟消息或定时扫描。

## 系统设计：扫码登录与分布式会话, contentHash=8dc3309f5e79cc28, rank=3, score=0.5470643639564514}, {excerpt=SQL 注入的防线是预编译参数绑定，MyBatis 中 # 是占位符、$ 是拼接，$ 只允许用于受控白名单列名。XSS 的防线是输出转义，CSP 作为二层防御。敏感日志输出前必须脱敏。

## 算法基础：数据结构选型

B 树的每个节点既存键也存数据且所有节点都可以参与查询；B+ 树非叶子节点只存键，数据全部在叶子节点且叶子间有链表相连，范围查询更友好。数据库索引和文件系统普遍选择 B+ 树。红黑…, text=SQL 注入的防线是预编译参数绑定，MyBatis 中 # 是占位符、$ 是拼接，$ 只允许用于受控白名单列名。XSS 的防线是输出转义，CSP 作为二层防御。敏感日志输出前必须脱敏。

## 算法基础：数据结构选型

B 树的每个节点既存键也存数据且所有节点都可以参与查询；B+ 树非叶子节点只存键，数据全部在叶子节点且叶子间有链表相连，范围查询更友好。数据库索引和文件系统普遍选择 B+ 树。红黑树是近似平衡二叉搜索树，通过颜色约束保证最长路径不超过最短路径两倍，TreeMap 与 HashMap 的树化桶都用它。

跳表通过多层稀疏链表实现 O(log n) 查找，插入删除只需改指针，Redis 的 zset 和 LevelDB 的 memtable 都用它。布隆过滤器用多个哈希函数和位数组判断元素可能存在或一定不存在，有误判率但无漏判，适合缓存穿透防护与海量数据去重，标准实现不支持删除，计数布隆过滤器可以。

位图用比特位数组标记元素存在性，一亿整数去重只需约 12MB，适合签到、活跃用户统计。RoaringBitmap 把位图分块压缩，是大数据引擎位图索引的通用方案。

LRU 缓存可以用 LinkedHashMap 或手写哈希表加双向链表，get 和 put 都是 O(1)。LFU 按访问频次淘汰，实现上用频次桶加双向链表。

## 算法基础：排序与查找

稳定排序有冒泡、插入、归并、基数；不稳定的有选择、快排、希尔、堆排。工程上 Array.sort 对基本类型用双轴快排，对象用 TimSort。TopK 问题用容量为 K 的小顶堆或快速选择算法，海量数据 TopK 用分治加归并。

二分查找的关键是循环不变量与边界：左闭右开写法中 while left < right，mid 比较后收缩。旋转数组、山脉数组、第一个大于等于目标的下标都是二分的变形，时间复杂度都是 O(log n)。

## 算法基础：海量数据题套路

海量数据题的五板斧：哈希取模分片、分冶归并、位图、堆、外排序。, contentHash=21f61b1a17c2c429, rank=4, score=0.526945173740387}, {excerpt=IO 密集型任务建议线程数为 CPU 核数乘以二，或按 IO 等待比例用公式核数乘以（一加 IO 时间除以 CPU 时间）估算。

## MySQL 索引

InnoDB 的索引组织结构是 B+ 树，数据行本身存储在主键索引的叶子节点上，这种表称为索引组织表。二级索引的叶子节点存储主键值而不是行地址，因此通过二级索引查询完整行需要回表。

最左前缀原则要求联合索引只能按定义顺序从最左列开始匹配。索…, text=IO 密集型任务建议线程数为 CPU 核数乘以二，或按 IO 等待比例用公式核数乘以（一加 IO 时间除以 CPU 时间）估算。

## MySQL 索引

InnoDB 的索引组织结构是 B+ 树，数据行本身存储在主键索引的叶子节点上，这种表称为索引组织表。二级索引的叶子节点存储主键值而不是行地址，因此通过二级索引查询完整行需要回表。

最左前缀原则要求联合索引只能按定义顺序从最左列开始匹配。索引下推是 MySQL 5.6 引入的优化，在存储引擎层先过滤联合索引中包含的条件下推列，减少回表次数。

## Redis 基础

Redis 的持久化方式包括 RDB 快照和 AOF 日志。RDB 是某一时刻的全量二进制快照，恢复快但可能丢失最后一次快照后的数据。AOF 记录每条写命令，通过 appendfsync 策略控制刷盘，策略有 always、everysec、no 三种，默认 everysec 表示每秒刷盘一次。

Redis 单线程处理命令请求，但 IO 读写和网络协议解析在 6.0 之后支持多线程。缓存穿透的常见解决方案是布隆过滤器和空值缓存；缓存击穿的解决方案是互斥锁和逻辑过期；缓存雪崩的解决方案是过期时间加随机偏移和多级缓存。

## Spring 核心

Spring Bean 的生命周期可以概括为：实例化、属性注入、初始化前处理、初始化（InitializingBean 的 afterPropertiesSet 或 init-method）、初始化后处理、使用、销毁。BeanPostProcessor 的 postProcessAfterInitialization 是 AOP 生成代理对象的常见时机。

Spring 事务失效的常见场景包括：同类内部方法调用绕过代理、方法不是 public、异常被 catch 吞掉、默认只回滚 RuntimeException 和 Error。解决办法分别是通过代理对象调用、改用编程式事务、显式回滚或配置 rollbackFor。

Spring Boot 自动装配依靠 `@EnableAutoConfiguration` 导入的自动配置类，配合 `@ConditionalOnClass`、`@ConditionalOnMissingBean` 等条件注解按需生效。自定义 Starter 的关键是把自动配置类注册到 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 文件中。

## 网络与协议

TCP 三次握手的目的是同步双方初始序列号并确认彼此收发能力。, contentHash=988d360da98b6e1d, rank=5, score=0.51568803191185}, {excerpt=问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，usi…, text=问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，using filesort 与 using temporary 需要优化。

问：慢查询治理第一步？答：开启慢日志定位语句，explain 确认执行计划，检查索引与统计信息，再考虑改写 SQL 或加缓存。

问：count 计数怎么优化？答：实时精确计数用计数表加原子更新；近似值用 explain 估算或统计表；大表全量 count 直接避免。

## 高频问题速查：Redis 篇

问：缓存与数据库一致性怎么做？答：主流是旁路缓存加先更新库再删缓存，配合延迟双删或订阅 binlog 的 canal 异步删除，极端一致场景加分布式锁串行化。

问：Redis 为什么快？答：内存操作、单线程无锁竞争、IO 多路复用 epoll、高效数据结构渐进式 rehash 与 listpack 编码。

问：持久化怎么选？答：纯缓存可关持久化；允许分钟级丢失用 RDB；要求秒级安全开 AOF everysec；4.0 之后混合持久化兼顾恢复速度与数据安全。

问：缓存预热与降级？答：预热是上线前把热点 key 提前写入；降级是故障时绕过缓存直接读库或返回默认值，降级开关要放配置中心。

## 高频问题速查：框架篇

问：Spring Bean 默认单例有并发问题吗？答：有，单例 bean 的可变成员变量会被并发共享，应保持无状态或用 ThreadLocal、并发容器。

问：@Transactional 什么时候失效？答：同类内部调用、非 public 方法、异常被吞、异常类型不匹配、多线程内调用，解法分别是走代理、编程式事务、显式回滚与 rollbackFor。

问：BeanFactory 与 ApplicationContext 区别？答：后者继承前者并增加资源加载、事件发布、国际化与自动后处理器注册，日常用的都是 ApplicationContext。

问：MyBatis 缓存级别？答：一级缓存 SqlSession 级默认开启，Spring 集成下每次请求新会话基本失效；, contentHash=8e8c3b222cc959f6, rank=6, score=0.5143421292304993}, {excerpt=第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant …, text=第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant 是时间戳，格式化用 DateTimeFormatter 线程安全。第 14 题讲 BigDecimal 的坑：构造用字符串，比较用 compareTo，等值判断 scale 敏感。第 15 题讲序列化的风险：反序列化漏洞、版本兼容，优先 JSON 或 protobuf。

## 每日一题归档：第 16 到 30 题

第 16 题讲 G1 与 CMS 的区别：G1 可预测停顿、Region 化整理无碎片、并发标记周期不同。第 17 题讲对象一定分配在堆上吗：逃逸分析后标量替换可栈分配，但 HotSpot 实际以标量替换为主。第 18 题讲 JIT 分层编译：C1 快速编译收集 profile，C2 依据 profile 深度优化，热点探测靠方法调用计数与回边计数。第 19 题讲三色标记与漏标：CMS 用增量更新，G1 用原始快照 SATB，都是解决并发标记的对象消失问题。第 20 题讲 DirectByteBuffer 的回收：Cleaner 机制关联堆外内存，堆内引用释放后触发堆外回收，-XX:MaxDirectMemorySize 限容。第 21 题讲线程优先级：语义弱且依赖操作系统调度器，不要依赖优先级设计业务正确性。第 22 题讲 ForkJoinPool 的 work-stealing：每个工作线程双端队列，自己 LIFO 执行、窃取者 FIFO。第 23 题讲线程安全的单例五种写法：饿汉、静态内部类、枚举、双重检查锁、CAS 自旋。第 24 题讲 ReadWriteLock 的饥饿写问题：写线程可能一直排队，公平模式缓解但吞吐下降。第 25 题讲 ThreadLocal 在线程池的清理时机：任务结束手动 remove，拦截器 afterCompletion 或 try finally 包裹。第 26 题讲 happens-before 规则：程序顺序、监视器锁、volatile、线程启动与终止、传递性，并发正确性的推理基础。第 27 题讲 ABA 的工程案例：无锁栈与并发映射的版本号防护。, contentHash=960e16efb107e19b, rank=7, score=0.5094763934612274}, {excerpt=优化手段按层次分：架构层读写分离与水平拆分，缓存层多级缓存与预热，应用层异步化批处理与池化，代码层减少序列化与避免大对象拷贝。

## 安全与合规实践

接口安全包含鉴权、签名、时间戳与 nonce 防重放，敏感接口加二次验证。数据安全包含传输 TLS、存储加密与字段级脱敏，手机号展示中间四位打码。日志与告警里不得出现明文密钥与密码，密钥轮换要有灰度期与双读窗口。个人信息的采集与使用需要明示授权并…, text=优化手段按层次分：架构层读写分离与水平拆分，缓存层多级缓存与预热，应用层异步化批处理与池化，代码层减少序列化与避免大对象拷贝。

## 安全与合规实践

接口安全包含鉴权、签名、时间戳与 nonce 防重放，敏感接口加二次验证。数据安全包含传输 TLS、存储加密与字段级脱敏，手机号展示中间四位打码。日志与告警里不得出现明文密钥与密码，密钥轮换要有灰度期与双读窗口。个人信息的采集与使用需要明示授权并支持删除导出。

## 职业发展与学习方法

技术深度与广度的平衡：以一个方向为主干深挖原理，再横向补充分布式与架构常识。学习源码的方法是带着问题读主线，先跑通再抠细节。写技术博客与做内部分享是检验理解的最好方式，能讲清楚的人才算真的懂。

## 高频问题速查：并发篇

问：线程安全的本质是什么？答：多线程访问共享可变状态时对读写操作做同步控制，或者直接消除共享状态（不可变对象、栈封闭、ThreadLocal）。

问：读写锁适用什么场景？答：读多写少且读操作耗时，用 ReentrantReadWriteLock 让读并发写互斥；写冲突激烈时用 StampedLock 的乐观读进一步减少开销。

问：线程池提交任务的方法区别？答：execute 无返回值，submit 返回 Future，invokeAll 批量等待，CompletableFuture.supplyAsync 支持回调编排不阻塞调用线程。

问：如何优雅关闭线程池？答：shutdown 拒绝新任务等待存量完成，awaitTermination 设置等待上限，shutdownNow 中断执行中任务并返回未执行队列，钩子脚本里按此顺序组合。

问：虚拟线程适用什么场景？答：高并发阻塞 IO 场景，JDK 21 正式发布，每请求一线程模型回归，CPU 密集任务无收益，且要警惕 pin 与 ThreadLocal 泄漏。

## 高频问题速查：数据库篇

问：为什么推荐自增主键？答：InnoDB 聚簇索引按主键有序，自增 ID 尾部插入避免页分裂；随机主键如 UUID 会导致写放大与碎片。, contentHash=712db8257deaf91b, rank=8, score=0.49478811025619507}]
- semanticRejectionReview: {sampleId=candidate-07, answerSha256=12aafa73a72be8b44bc96186e29d6685e8cf5837f44013dde4cfc7c3f6f37ee6, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-08

- question: 它和 SSE 在通信方向及重连方面有什么差异？
- history: [HistoryMessage[role=user, content=我们现在讨论 WebSocket。], HistoryMessage[role=assistant, content=可以继续讨论这种协议。]]
- answer: ## WebSocket 与 SSE 的差异

根据检索到的知识库内容，WebSocket 与 SSE 在通信方向及重连方面的具体差异如下：

- **通信方向**：WebSocket 支持双向通信，建立全双工连接后用帧格式通信；SSE 只支持服务端推送。
- **重连机制**：WebSocket 断线重连需要客户端实现退避策略；SSE 实现简单且自带重连。

相关信息源自知识库片段 [S1]。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 6/24 个片段
- [S2] 知识库片段（知识库 1），第 7/24 个片段
- [S3] 知识库片段（知识库 1），第 3/24 个片段
- [S4] 知识库片段（知识库 1），第 17/24 个片段
- [S5] 知识库片段（知识库 1），第 22/24 个片段
- [S6] 知识库片段（知识库 1），第 13/24 个片段
- [S7] 知识库片段（知识库 1），第 4/24 个片段
- [S8] 知识库片段（知识库 1），第 16/24 个片段

- retrievedDocs: [{excerpt=Redis 分布式限流的常见实现有固定窗口计数器、滑动窗口日志、漏桶和令牌桶。令牌桶允许突发流量，Guava RateLimiter 和 Redis 加 Lua 脚本实现的单机或分布式限流都基于它。

## 网络进阶

HTTPS 的握手流程：客户端发送随机数与加密套件，服务端返回随机数、证书与选择的套件，客户端验证证书后生成预主密钥并用服务端公钥加密发送，双方基于三个随机数生成会话密钥，之后改用…, text=Redis 分布式限流的常见实现有固定窗口计数器、滑动窗口日志、漏桶和令牌桶。令牌桶允许突发流量，Guava RateLimiter 和 Redis 加 Lua 脚本实现的单机或分布式限流都基于它。

## 网络进阶

HTTPS 的握手流程：客户端发送随机数与加密套件，服务端返回随机数、证书与选择的套件，客户端验证证书后生成预主密钥并用服务端公钥加密发送，双方基于三个随机数生成会话密钥，之后改用对称加密通信。TLS 1.3 把握手压缩到一次往返。

WebSocket 通过 HTTP 101 状态码升级协议，建立全双工连接后用帧格式通信。心跳通过 ping/pong 帧维持，断线重连需要客户端实现退避策略。与 SSE 相比，WebSocket 支持双向，SSE 只支持服务端推送但实现简单且自带重连。

## 分布式进阶

一致性哈希把 hash 空间组织成环，节点和 key 都映射到环上，key 顺时针找第一个节点。引入虚拟节点解决数据倾斜，一个物理节点通常映射一两百个虚拟节点。相比取模分片，节点增减只影响相邻区间的数据。

分布式事务的常见方案：2PC 强一致但同步阻塞且有单点；TCC 通过 try confirm cancel 三个阶段业务补偿；本地消息表依靠本地事务加消息投递保证最终一致；Saga 把长事务拆成一系列本地事务加逆向补偿。电商下单链路多数选择本地消息表或事务消息保证最终一致。

幂等设计的常用手段：唯一索引兜底、token 机制先申请后提交、状态机约束状态流转、乐观锁版本号。幂等键的选择要覆盖业务语义，比如订单号加操作类型。

限流后的熔断与降级：熔断器有三态 closed、open、half-open，失败率超阈值后熔断跳闸，冷却期后半开放行探测请求。Sentinel 和 resilience4j 提供了滑动窗口统计与规则配置的现成实现。

## 消息队列选型对比（干扰章节）, contentHash=1cf0dd4b97c98e10, rank=1, score=0.5558111667633057}, {excerpt=本手册不展开 Kafka、RabbitMQ、RocketMQ 的内部原理，这里只给选型结论：日志流式处理与超高吞吐选 Kafka，传统企业集成与灵活路由选 RabbitMQ，需要事务消息与延时消息的业务选 RocketMQ。Elasticsearch 的搜索原理、Netty 的线程模型、Go 语言的调度模型均不在本手册范围内。团队成员的个人信息与公司经营数据也不属于技术手册内容。

## Spri…, text=本手册不展开 Kafka、RabbitMQ、RocketMQ 的内部原理，这里只给选型结论：日志流式处理与超高吞吐选 Kafka，传统企业集成与灵活路由选 RabbitMQ，需要事务消息与延时消息的业务选 RocketMQ。Elasticsearch 的搜索原理、Netty 的线程模型、Go 语言的调度模型均不在本手册范围内。团队成员的个人信息与公司经营数据也不属于技术手册内容。

## Spring 进阶

Spring 循环依赖依靠三级缓存解决：一级缓存 singletonObjects 放成品，二级缓存 earlySingletonObjects 放半成品，三级缓存 singletonFactories 放工厂。构造器循环依赖无解，只能改造为 setter 注入或用 @Lazy。AOP 代理在三级缓存的工厂回调中提前生成，保证注入的是最终代理对象。

AOP 的实现是运行时动态代理：目标实现了接口默认用 JDK 动态代理，否则用 CGLIB 子类代理。切面注解 execution 表达式匹配连接点，通知类型有 Before、AfterReturning、AfterThrowing、Around。内部调用不走代理是 AOP 失效的另一个常见原因，与事务失效同类。

Spring 事件机制通过 ApplicationEventPublisher 发布、@EventListener 订阅，默认同步执行，加 @Async 后异步。适合解耦非核心链路，比如下单后发积分、记日志。监听器异常不影响发布方，但异步线程池要有界并配置拒绝策略。

## 设计模式与编码

单例推荐枚举或静态内部类方式，双重检查锁必须加 volatile。策略模式配合 Spring 的 Map 注入可以替代复杂的 if else，把策略 bean 按 type 收集到 Map 中。模板方法在 JdbcTemplate 和 AbstractQueuedSynchronizer 中都有体现。责任链模式在网关过滤器、拦截器中广泛使用。

## Linux 与排查命令

线上 CPU 飙高的排查路径：top 找到进程，top -Hp 找到线程，printf 转十六进制，jstack 抓栈定位热点方法。磁盘满用 du -sh 逐层定位大目录，df -h 确认挂载。网络连通用 telnet 或 nc 验证端口，tcpdump 抓包分析握手细节，ss -s 查看连接概况。

## 编码与安全基础

密码必须用 BCrypt 这类带盐慢哈希存储，不能用 MD5 或 SHA1 裸哈希。, contentHash=01f272c0399c185a, rank=2, score=0.5256775915622711}, {excerpt=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分…, text=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分布式基础

CAP 定理指出分布式系统在一致性、可用性、分区容错性三者中最多同时满足两个。网络分区不可避免，因此实际的取舍是在 CP 和 AP 之间。ZooKeeper 偏向 CP，Eureka 偏向 AP。

分布式锁的常见实现有基于 Redis 的 SET NX EX 和基于 ZooKeeper 的临时顺序节点。Redis 分布式锁的续期问题可以用看门狗机制解决，RedLock 算法因为时钟漂移等问题存在争议，多数业务场景用单实例锁加 fencing token 即可。

## Java 并发：锁与同步

synchronized 修饰实例方法锁的是当前对象，修饰静态方法锁的是类的 Class 对象，修饰代码块可以指定任意对象。JDK 6 之后 synchronized 引入了偏向锁、轻量级锁和重量级锁的升级过程，锁升级的方向不可逆。锁信息存储在对象头的 Mark Word 中。

volatile 关键字有两个语义：保证可见性和禁止指令重排序。禁止重排序是通过内存屏障实现的。经典的 double-checked locking 单例模式中，实例字段必须用 volatile 修饰，防止对象初始化指令重排后其他线程拿到半初始化对象。

AQS 是 J.U.C 的核心框架，内部维护一个 volatile int state 和一个 CLH 变体的双向队列。ReentrantLock 的公平锁通过队列先来后到获取锁，非公平锁允许新线程直接抢锁。独占模式的核心方法是 acquire 和 release，共享模式的核心方法是 acquireShared 和 releaseShared。

ThreadLocal 为每个线程维护独立的变量副本，底层是 Thread 对象里的 ThreadLocalMap，key 是 ThreadLocal 的弱引用，value 是强引用。如果线程池线程长期存活且忘记调用 remove，value 无法回收就会内存泄漏。父线程的 ThreadLocal 值传递给子线程需要 InheritableThreadLocal 或阿里开源的 TransmittableThreadLocal。, contentHash=720abbecc675de3f, rank=3, score=0.5231797099113464}, {excerpt=答：CORS 预检加响应头是标准方案，开发环境用代理，生产环境的第三方回调用 JSONP 已过时。

## 代码质量实践清单

命名：方法名是动词短语，布尔用 is 或 has 前缀，避免 data、info 这类空泛词。函数：一屏内读完，参数不超过四个，超过封装对象；提前返回减少嵌套。注释：解释为什么而不是是什么，公共 API 写契约。异常：业务异常语义化错误码，禁止捕获后静默，禁止用异常做流程…, text=答：CORS 预检加响应头是标准方案，开发环境用代理，生产环境的第三方回调用 JSONP 已过时。

## 代码质量实践清单

命名：方法名是动词短语，布尔用 is 或 has 前缀，避免 data、info 这类空泛词。函数：一屏内读完，参数不超过四个，超过封装对象；提前返回减少嵌套。注释：解释为什么而不是是什么，公共 API 写契约。异常：业务异常语义化错误码，禁止捕获后静默，禁止用异常做流程控制。日志：关键链路有 traceId，级别语义清晰，禁止字符串拼接占位符误用。

重构手法清单：提取方法消长函数，提取类消大类，以查询代替临时变量，卫语句消嵌套，多态代替条件表达式，引入参数对象消长参数列表。重构的前提是测试覆盖保护，小步提交随时可停。

## 每日一题归档：第 1 到 15 题

第 1 题讲 String 为什么设计成不可变：字符串常量池共享、线程安全、hashCode 缓存。第 2 题讲 Integer 缓存池：-128 到 127 自动装箱复用对象，超过范围比较必须用 equals。第 3 题讲 == 与 equals 与 hashcode 的契约：重写 equals 必须重写 hashcode，否则哈希容器行为异常。第 4 题讲 finalize 为什么废弃：执行时机不确定且影响 GC，替代是 Cleaner 与显式 close。第 5 题讲 SPI 机制：META-INF/services 目录注册实现，配合线程上下文类加载器打破双亲委派。第 6 题讲注解的保留策略：SOURCE 编译期丢弃、CLASS 进字节码运行时不可见、RUNTIME 反射可读。第 7 题讲泛型擦除：编译后 Object 替换与桥方法，不能泛型数组与 instanceof 泛型。第 8 题讲反射性能：Method 查找与装箱开销，缓存 Method 与 MethodHandle 改善。第 9 题讲 Java 版本演进要点：8 的 lambda 与 stream，11 的 httpclient 与 var，17 的 sealed 与 record，21 的虚拟线程与模式匹配。第 10 题讲 stream 的短路操作：findAny 与 limit 与 anyMatch，无限流必须有短路。, contentHash=3b70a84b49d25f05, rank=4, score=0.5089243650436401}, {excerpt=答：客户端主动断连，常见是上游处理超过客户端超时，排查方向是应用耗时与客户端超时配置的差值。

问：502 与 504 的区别？答：502 是上游返回无效响应或连接被拒，504 是上游超时未响应，一个看进程存活一个看处理耗时。

问：如何给服务做容量画像？答：压测得到单实例容量上限，结合峰值 QPS 与冗余系数算实例数，按大促日历提前扩容，常态用弹性伸缩跟随曲线。

## 编码实战坑清单

日期用…, text=答：客户端主动断连，常见是上游处理超过客户端超时，排查方向是应用耗时与客户端超时配置的差值。

问：502 与 504 的区别？答：502 是上游返回无效响应或连接被拒，504 是上游超时未响应，一个看进程存活一个看处理耗时。

问：如何给服务做容量画像？答：压测得到单实例容量上限，结合峰值 QPS 与冗余系数算实例数，按大促日历提前扩容，常态用弹性伸缩跟随曲线。

## 编码实战坑清单

日期用 LocalDate 避免 Date 的可变与时区坑；金额用分存储整型避免浮点误差；集合返回空集合而非 null；参数校验前置到入口层；深拷贝优先序列化方案而非手写 clone；随机数用 ThreadLocalRandom；字符串拼接在循环里用 StringBuilder；switch 穿透要显式 break 或箭头语法；浮点比较用误差范围；捕获 InterruptedException 必须处理中断。

## 简历与表达

简历项目描述公式：动词开头加技术方案加量化结果，每条一到两行。技术名词必须能扛住三层追问再写上去，否则删掉。STAR 讲难点时突出约束条件下的取舍而非堆砌技术。被问性能提升要有前后数字与度量方式，没有数字的优化不可信。

## 附：开发环境与工具链速记

本地环境三件套：JDK 用 SDKMAN 管理多版本，构建工具 Gradle 与 Maven 二选一但团队要统一，容器运行时 Docker Desktop 或 OrbStack。IDE 常用快捷键：全局搜索双击 shift，重构 shift 加 f6，最近文件 cmd 加 e。代码规约工具：Checkstyle 管格式，SpotBugs 找缺陷，SonarQube 做综合质量门禁。Git 约定式提交格式为类型冒号加描述，正文每行以横线开头，常用类型有 feat、fix、refactor、docs、test、chore。分支策略：主干开发配合特性开关，或 git flow 的 develop 与 release 分支，小型团队推荐前者。代码评审关注点：正确性、边界条件、异常路径、命名可读性、测试覆盖与性能隐患，风格问题交给工具。, contentHash=d395bd03d6ba0501, rank=5, score=0.5083938539028168}, {excerpt=二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fen…, text=二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fencing token 防止过期后误写。

问：接口超时与重试的默认值？答：超时要小于调用方整体预算并留重试余量；重试只用于幂等接口，次数两到三次并加指数退避与抖动，避免重试风暴。

问：灰度发布怎么做？答：按流量比例、用户标签、地域或机器批次逐步放量，观察核心指标自动决定推进或回滚，灰度期间新老版本接口要兼容。

## 场景题清单：线上问题排查

CPU 100%：定位进程、定位线程、抓栈找热点。内存泄漏：对比多次堆快照的支配树增长。OOM 杀进程：区分堆内与堆外，检查容器内存限制与 JVM 参数配比。接口突然变慢：先看监控是全量还是局部，检查依赖服务、数据库慢查询、GC 停顿与线程池饱和度。消息堆积：先扩容消费、再查慢消费、必要时跳过可重放消息。缓存命中率暴跌：排查热 key 失效、批量过期与发布变更导致的 key 结构变化。

## 场景题清单：容量与预算

估算 QPS：日请求量除以 86400 再乘峰值系数，电商峰值系数一般取 3 到 10。数据库容量：单表超过五百万行考虑分表，单库 QPS 超过五千考虑读写分离或分库。带宽估算：平均响应体大小乘 QPS 得下行带宽，预留三成余量。成本优化顺序：缩容低负载服务、竞价实例跑离线任务、存储生命周期归档、按量转包年包月。

## 场景题清单：数据迁移, contentHash=1b1db4619faf366a, rank=6, score=0.5018508434295654}, {excerpt=CAS 即比较并交换，通过 CPU 的原子指令实现。Java 中通过 Unsafe 类的 compareAndSwap 方法调用。CAS 的三大问题是 ABA 问题、自旋开销和只能保证单个变量的原子性。ABA 问题可以用带版本号的 AtomicStampedReference 解决。

J.U.C 常用同步工具类：CountDownLatch 允许一个线程等待多个线程完成，计数不可重置；Cycli…, text=CAS 即比较并交换，通过 CPU 的原子指令实现。Java 中通过 Unsafe 类的 compareAndSwap 方法调用。CAS 的三大问题是 ABA 问题、自旋开销和只能保证单个变量的原子性。ABA 问题可以用带版本号的 AtomicStampedReference 解决。

J.U.C 常用同步工具类：CountDownLatch 允许一个线程等待多个线程完成，计数不可重置；CyclicBarrier 让一组线程互相等待到同一个屏障点，可重复使用；Semaphore 控制同时访问资源的线程数；Exchanger 用于两个线程交换数据。CompletableFuture 提供了 thenApply、thenCompose、allOf 等链式编排能力，默认使用 ForkJoinPool 的 commonPool。

## JVM 内存区域与类加载

JVM 运行时数据区分为线程私有的程序计数器、虚拟机栈、本地方法栈，和线程共享的堆、方法区。JDK 8 之后方法区由元空间实现，使用本地内存，字符串常量池早在 JDK 7 就移到了堆中。栈溢出抛 StackOverflowError，堆溢出抛 OutOfMemoryError。

类加载过程包括加载、验证、准备、解析、初始化五个阶段。准备阶段为静态变量分配内存并设零值，初始化阶段才执行类构造器 clinit 赋真实值。双亲委派模型要求子加载器先把请求委托给父加载器，保证核心类库不被篡改。打破双亲委派的常见例子有 SPI 的线程上下文类加载器、热部署以及 OSGi 模块化。

线上 JVM 排查常用命令组合：jps 定位进程，jstat -gcutil 查看各代使用率与 GC 次数，jmap -histo 查看对象直方图，jmap -dump 导出堆快照后用 MAT 分析支配树。Arthas 的 dashboard、thread、jad 命令可以在不重启的情况下动态诊断。

## 集合框架进阶

ArrayList 底层是 Object 数组，默认容量 10，扩容为原来的 1.5 倍。随机访问 O(1)，中间插入删除 O(n)。LinkedList 底层是双向链表，同时实现了 Deque，可以当队列和栈使用，但随机访问是 O(n)，实际工程中很少用它。

LinkedHashMap 在 HashMap 基础上维护了双向链表维护插入顺序或访问顺序。将 accessOrder 设为 true 并重写 removeEldestEntry 即可实现 LRU 缓存，这是面试高频手写题。, contentHash=9332fb3b0bf86be3, rank=7, score=0.50052210688591}, {excerpt=进程间通信方式有管道、消息队列、共享内存、信号量、信号与 socket，共享内存最快但需要信号量同步。

虚拟内存通过页表把虚拟地址映射到物理地址，多级页表节省页表内存，TLB 缓存页表项加速翻译。缺页中断把数据从交换分区调入。页面置换算法有 FIFO、LRU、Clock 时钟算法，内核实际多用近似 LRU 的双链表活跃与非活跃队列。

内存分配：brk 处理小堆块，mmap 处理大块与文件映射。…, text=进程间通信方式有管道、消息队列、共享内存、信号量、信号与 socket，共享内存最快但需要信号量同步。

虚拟内存通过页表把虚拟地址映射到物理地址，多级页表节省页表内存，TLB 缓存页表项加速翻译。缺页中断把数据从交换分区调入。页面置换算法有 FIFO、LRU、Clock 时钟算法，内核实际多用近似 LRU 的双链表活跃与非活跃队列。

内存分配：brk 处理小堆块，mmap 处理大块与文件映射。内存泄漏在用户态表现为 RSS 持续增长不回落，容器环境要区分 cgroup OOM 与 JVM 堆 OOM。

## 操作系统要点：IO 模型

五种 IO 模型：阻塞、非阻塞、IO 多路复用、信号驱动、异步。select 用固定位图上限 1024，poll 链表无上限但都要线性扫描，epoll 用红黑树加就绪链表，事件驱动复杂度 O(1)，是 Linux 高并发网络的基石。Reactor 模式分单 Reactor 单线程、单 Reactor 多线程与主从 Reactor，Netty 是主从 Reactor 加 Worker 线程组的实现。

零拷贝的三种途径：mmap 加 write 减少一次拷贝；sendfile 直接在内核态转发；带有 scatter gather 的 sendfile 连内核内拷贝都省。Kafka 与 RocketMQ 的顺序写加零拷贝是高吞吐的两大支柱。

## 计算机网络真题汇总

问：浏览器输入网址后发生了什么？答：DNS 解析、TCP 握手、TLS 握手、HTTP 请求、服务端处理、渲染。每个环节都可以深挖，CDN 命中与缓存控制是前端性能关键。

问：GET 与 POST 的区别？答：语义上 GET 幂等获取 POST 提交，长度限制来自浏览器与服务器实现而非协议，GET 也能带 body 但不应被依赖。

问：Cookie 与 Token 的取舍？答：Cookie 自动携带但受同源策略约束，Token 手动携带适合跨端与微服务，敏感操作都要防 CSRF 与 XSS。

问：长连接如何保活？答：TCP keepalive 探测、应用层心跳、读写空闲检测三件套，网关与负载均衡的空闲超时必须小于心跳间隔。

问：跨域的解法？, contentHash=fa96365547b2c95a, rank=8, score=0.4998321533203125}]
- semanticRejectionReview: {sampleId=candidate-08, answerSha256=b1e316a32cd2ed7ec79f6f690f66f08e5fedafba97eaffd2b78dac230cfe265d, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-09

- question: 一致性哈希中的虚拟节点解决什么问题？
- history: []
- answer: ## 一致性哈希中虚拟节点解决的问题

根据知识库内容，一致性哈希中的虚拟节点主要用于解决**数据倾斜**问题 [S1]。

- **核心作用**：引入虚拟节点可以将一个物理节点映射为一两百个虚拟节点，使节点在哈希环上的分布更加均匀，从而避免数据倾斜。
- **映射机制**：在一致性哈希中，节点和 key 都映射到环上，key 顺时针寻找第一个节点，虚拟节点通过增加物理节点的映射数量来优化这一过程。

此外，相比取模分片方案，采用虚拟节点的一致性哈希在节点增减时，只会影响相邻区间的数据，减少了数据迁移的范围。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 6/24 个片段
- [S2] 知识库片段（知识库 1），第 3/24 个片段
- [S3] 知识库片段（知识库 1），第 18/24 个片段
- [S4] 知识库片段（知识库 1），第 24/24 个片段
- [S5] 知识库片段（知识库 1），第 15/24 个片段
- [S6] 知识库片段（知识库 1），第 12/24 个片段
- [S7] 知识库片段（知识库 1），第 4/24 个片段
- [S8] 知识库片段（知识库 1），第 19/24 个片段

- retrievedDocs: [{excerpt=Redis 分布式限流的常见实现有固定窗口计数器、滑动窗口日志、漏桶和令牌桶。令牌桶允许突发流量，Guava RateLimiter 和 Redis 加 Lua 脚本实现的单机或分布式限流都基于它。

## 网络进阶

HTTPS 的握手流程：客户端发送随机数与加密套件，服务端返回随机数、证书与选择的套件，客户端验证证书后生成预主密钥并用服务端公钥加密发送，双方基于三个随机数生成会话密钥，之后改用…, text=Redis 分布式限流的常见实现有固定窗口计数器、滑动窗口日志、漏桶和令牌桶。令牌桶允许突发流量，Guava RateLimiter 和 Redis 加 Lua 脚本实现的单机或分布式限流都基于它。

## 网络进阶

HTTPS 的握手流程：客户端发送随机数与加密套件，服务端返回随机数、证书与选择的套件，客户端验证证书后生成预主密钥并用服务端公钥加密发送，双方基于三个随机数生成会话密钥，之后改用对称加密通信。TLS 1.3 把握手压缩到一次往返。

WebSocket 通过 HTTP 101 状态码升级协议，建立全双工连接后用帧格式通信。心跳通过 ping/pong 帧维持，断线重连需要客户端实现退避策略。与 SSE 相比，WebSocket 支持双向，SSE 只支持服务端推送但实现简单且自带重连。

## 分布式进阶

一致性哈希把 hash 空间组织成环，节点和 key 都映射到环上，key 顺时针找第一个节点。引入虚拟节点解决数据倾斜，一个物理节点通常映射一两百个虚拟节点。相比取模分片，节点增减只影响相邻区间的数据。

分布式事务的常见方案：2PC 强一致但同步阻塞且有单点；TCC 通过 try confirm cancel 三个阶段业务补偿；本地消息表依靠本地事务加消息投递保证最终一致；Saga 把长事务拆成一系列本地事务加逆向补偿。电商下单链路多数选择本地消息表或事务消息保证最终一致。

幂等设计的常用手段：唯一索引兜底、token 机制先申请后提交、状态机约束状态流转、乐观锁版本号。幂等键的选择要覆盖业务语义，比如订单号加操作类型。

限流后的熔断与降级：熔断器有三态 closed、open、half-open，失败率超阈值后熔断跳闸，冷却期后半开放行探测请求。Sentinel 和 resilience4j 提供了滑动窗口统计与规则配置的现成实现。

## 消息队列选型对比（干扰章节）, contentHash=1cf0dd4b97c98e10, rank=1, score=0.5597715079784393}, {excerpt=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分…, text=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分布式基础

CAP 定理指出分布式系统在一致性、可用性、分区容错性三者中最多同时满足两个。网络分区不可避免，因此实际的取舍是在 CP 和 AP 之间。ZooKeeper 偏向 CP，Eureka 偏向 AP。

分布式锁的常见实现有基于 Redis 的 SET NX EX 和基于 ZooKeeper 的临时顺序节点。Redis 分布式锁的续期问题可以用看门狗机制解决，RedLock 算法因为时钟漂移等问题存在争议，多数业务场景用单实例锁加 fencing token 即可。

## Java 并发：锁与同步

synchronized 修饰实例方法锁的是当前对象，修饰静态方法锁的是类的 Class 对象，修饰代码块可以指定任意对象。JDK 6 之后 synchronized 引入了偏向锁、轻量级锁和重量级锁的升级过程，锁升级的方向不可逆。锁信息存储在对象头的 Mark Word 中。

volatile 关键字有两个语义：保证可见性和禁止指令重排序。禁止重排序是通过内存屏障实现的。经典的 double-checked locking 单例模式中，实例字段必须用 volatile 修饰，防止对象初始化指令重排后其他线程拿到半初始化对象。

AQS 是 J.U.C 的核心框架，内部维护一个 volatile int state 和一个 CLH 变体的双向队列。ReentrantLock 的公平锁通过队列先来后到获取锁，非公平锁允许新线程直接抢锁。独占模式的核心方法是 acquire 和 release，共享模式的核心方法是 acquireShared 和 releaseShared。

ThreadLocal 为每个线程维护独立的变量副本，底层是 Thread 对象里的 ThreadLocalMap，key 是 ThreadLocal 的弱引用，value 是强引用。如果线程池线程长期存活且忘记调用 remove，value 无法回收就会内存泄漏。父线程的 ThreadLocal 值传递给子线程需要 InheritableThreadLocal 或阿里开源的 TransmittableThreadLocal。, contentHash=720abbecc675de3f, rank=2, score=0.5559588968753815}, {excerpt=第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant …, text=第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant 是时间戳，格式化用 DateTimeFormatter 线程安全。第 14 题讲 BigDecimal 的坑：构造用字符串，比较用 compareTo，等值判断 scale 敏感。第 15 题讲序列化的风险：反序列化漏洞、版本兼容，优先 JSON 或 protobuf。

## 每日一题归档：第 16 到 30 题

第 16 题讲 G1 与 CMS 的区别：G1 可预测停顿、Region 化整理无碎片、并发标记周期不同。第 17 题讲对象一定分配在堆上吗：逃逸分析后标量替换可栈分配，但 HotSpot 实际以标量替换为主。第 18 题讲 JIT 分层编译：C1 快速编译收集 profile，C2 依据 profile 深度优化，热点探测靠方法调用计数与回边计数。第 19 题讲三色标记与漏标：CMS 用增量更新，G1 用原始快照 SATB，都是解决并发标记的对象消失问题。第 20 题讲 DirectByteBuffer 的回收：Cleaner 机制关联堆外内存，堆内引用释放后触发堆外回收，-XX:MaxDirectMemorySize 限容。第 21 题讲线程优先级：语义弱且依赖操作系统调度器，不要依赖优先级设计业务正确性。第 22 题讲 ForkJoinPool 的 work-stealing：每个工作线程双端队列，自己 LIFO 执行、窃取者 FIFO。第 23 题讲线程安全的单例五种写法：饿汉、静态内部类、枚举、双重检查锁、CAS 自旋。第 24 题讲 ReadWriteLock 的饥饿写问题：写线程可能一直排队，公平模式缓解但吞吐下降。第 25 题讲 ThreadLocal 在线程池的清理时机：任务结束手动 remove，拦截器 afterCompletion 或 try finally 包裹。第 26 题讲 happens-before 规则：程序顺序、监视器锁、volatile、线程启动与终止、传递性，并发正确性的推理基础。第 27 题讲 ABA 的工程案例：无锁栈与并发映射的版本号防护。, contentHash=960e16efb107e19b, rank=3, score=0.5438691973686218}, {excerpt=只满足链表长度而容量不足时优先扩容而不是树化。树化后退化的条件是红黑树节点数收缩到 6 时退化回链表，两个阈值差用于抑制在边界附近反复转换的抖动。

集合选型的实践建议：默认 ArrayList 与 HashMap，需要有序用 LinkedHashMap，需要排序用 TreeMap 或 PriorityQueue，并发场景用 CopyOnWriteArrayList 与 ConcurrentHas…, text=只满足链表长度而容量不足时优先扩容而不是树化。树化后退化的条件是红黑树节点数收缩到 6 时退化回链表，两个阈值差用于抑制在边界附近反复转换的抖动。

集合选型的实践建议：默认 ArrayList 与 HashMap，需要有序用 LinkedHashMap，需要排序用 TreeMap 或 PriorityQueue，并发场景用 CopyOnWriteArrayList 与 ConcurrentHashMap，队列用 ArrayDeque 与 LinkedBlockingQueue。禁止在循环里对集合做结构性修改，禁止把集合当参数到处传可变引用。

## JVM 生产实践

对象进入老年代的两条路径：大对象直接进入老年代，可通过 `-XX:PretenureSizeThreshold` 控制阈值，避免大对象在新生代来回复制；普通对象经历多次 Minor GC 仍存活则通过年龄晋升机制进入老年代，默认晋升年龄是 15，可通过 `-XX:MaxTenuringThreshold` 调整。

堆参数实践：初始堆与最大堆设成一样避免动态扩容抖动；选择 G1 时 Region 大小按大对象体积评估；容器环境用百分比参数；任何 JVM 参数变更都要附带 GC 日志对比数据。, contentHash=cf96f37cfbd5a527, rank=4, score=0.537460595369339}, {excerpt=本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWh…, text=本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWheel：时间轮算法实现高效定时任务。

## 反模式警示录

反模式清单：过度设计第一天就上微服务；缓存当数据库不设过期；接口不设分页全量拉取；异常捕获后不记录直接吞掉；日志里打印明文密码与完整报文；上线不灰度直接全量；数据库事务里调外部 HTTP 与 LLM；线程池无界队列导致 OOM；重试不带退避打垮下游；配置硬编码不进配置中心；无监控无告警裸奔上线；只做正向路径不做失败补偿；用 select 查全表再内存过滤；缓存 key 无版本号导致升级冲突；DTO 与 Entity 混用导致字段泄露。

## 手写代码题清单

手写题清单与要点：LRU 用哈希表加双向链表，get put 均 O(1)；生产者消费者用 BlockingQueue 或 wait notify 配合循环条件；三个线程交替打印用 volatile 计数器配三把锁或一个 ReentrantLock 加三个条件；线程安全的计数器对比 AtomicLong 与 LongAdder，高并发写 LongAdder 更优；快速幂与矩阵快速幂处理指数级运算；手写 B 树插入分裂可以只讲思路；手写布隆过滤器重点在哈希函数个数与位数组长度的推导；手写令牌桶要处理懒生成令牌的时间差补偿；手写一致性哈希重点在虚拟节点与环查找；手写 JSON 解析器重点在状态机与转义处理。

## 操作系统要点：进程与内存

进程是资源分配的基本单位，线程是 CPU 调度的基本单位。进程上下文切换需要切换页表与内核栈，线程切换只切换寄存器与栈指针，代价更小。协程切换完全在用户态完成。, contentHash=92e05f3f7898b674, rank=5, score=0.5320119559764862}, {excerpt=问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，usi…, text=问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，using filesort 与 using temporary 需要优化。

问：慢查询治理第一步？答：开启慢日志定位语句，explain 确认执行计划，检查索引与统计信息，再考虑改写 SQL 或加缓存。

问：count 计数怎么优化？答：实时精确计数用计数表加原子更新；近似值用 explain 估算或统计表；大表全量 count 直接避免。

## 高频问题速查：Redis 篇

问：缓存与数据库一致性怎么做？答：主流是旁路缓存加先更新库再删缓存，配合延迟双删或订阅 binlog 的 canal 异步删除，极端一致场景加分布式锁串行化。

问：Redis 为什么快？答：内存操作、单线程无锁竞争、IO 多路复用 epoll、高效数据结构渐进式 rehash 与 listpack 编码。

问：持久化怎么选？答：纯缓存可关持久化；允许分钟级丢失用 RDB；要求秒级安全开 AOF everysec；4.0 之后混合持久化兼顾恢复速度与数据安全。

问：缓存预热与降级？答：预热是上线前把热点 key 提前写入；降级是故障时绕过缓存直接读库或返回默认值，降级开关要放配置中心。

## 高频问题速查：框架篇

问：Spring Bean 默认单例有并发问题吗？答：有，单例 bean 的可变成员变量会被并发共享，应保持无状态或用 ThreadLocal、并发容器。

问：@Transactional 什么时候失效？答：同类内部调用、非 public 方法、异常被吞、异常类型不匹配、多线程内调用，解法分别是走代理、编程式事务、显式回滚与 rollbackFor。

问：BeanFactory 与 ApplicationContext 区别？答：后者继承前者并增加资源加载、事件发布、国际化与自动后处理器注册，日常用的都是 ApplicationContext。

问：MyBatis 缓存级别？答：一级缓存 SqlSession 级默认开启，Spring 集成下每次请求新会话基本失效；, contentHash=8e8c3b222cc959f6, rank=6, score=0.5304019749164581}, {excerpt=CAS 即比较并交换，通过 CPU 的原子指令实现。Java 中通过 Unsafe 类的 compareAndSwap 方法调用。CAS 的三大问题是 ABA 问题、自旋开销和只能保证单个变量的原子性。ABA 问题可以用带版本号的 AtomicStampedReference 解决。

J.U.C 常用同步工具类：CountDownLatch 允许一个线程等待多个线程完成，计数不可重置；Cycli…, text=CAS 即比较并交换，通过 CPU 的原子指令实现。Java 中通过 Unsafe 类的 compareAndSwap 方法调用。CAS 的三大问题是 ABA 问题、自旋开销和只能保证单个变量的原子性。ABA 问题可以用带版本号的 AtomicStampedReference 解决。

J.U.C 常用同步工具类：CountDownLatch 允许一个线程等待多个线程完成，计数不可重置；CyclicBarrier 让一组线程互相等待到同一个屏障点，可重复使用；Semaphore 控制同时访问资源的线程数；Exchanger 用于两个线程交换数据。CompletableFuture 提供了 thenApply、thenCompose、allOf 等链式编排能力，默认使用 ForkJoinPool 的 commonPool。

## JVM 内存区域与类加载

JVM 运行时数据区分为线程私有的程序计数器、虚拟机栈、本地方法栈，和线程共享的堆、方法区。JDK 8 之后方法区由元空间实现，使用本地内存，字符串常量池早在 JDK 7 就移到了堆中。栈溢出抛 StackOverflowError，堆溢出抛 OutOfMemoryError。

类加载过程包括加载、验证、准备、解析、初始化五个阶段。准备阶段为静态变量分配内存并设零值，初始化阶段才执行类构造器 clinit 赋真实值。双亲委派模型要求子加载器先把请求委托给父加载器，保证核心类库不被篡改。打破双亲委派的常见例子有 SPI 的线程上下文类加载器、热部署以及 OSGi 模块化。

线上 JVM 排查常用命令组合：jps 定位进程，jstat -gcutil 查看各代使用率与 GC 次数，jmap -histo 查看对象直方图，jmap -dump 导出堆快照后用 MAT 分析支配树。Arthas 的 dashboard、thread、jad 命令可以在不重启的情况下动态诊断。

## 集合框架进阶

ArrayList 底层是 Object 数组，默认容量 10，扩容为原来的 1.5 倍。随机访问 O(1)，中间插入删除 O(n)。LinkedList 底层是双向链表，同时实现了 Deque，可以当队列和栈使用，但随机访问是 O(n)，实际工程中很少用它。

LinkedHashMap 在 HashMap 基础上维护了双向链表维护插入顺序或访问顺序。将 accessOrder 设为 true 并重写 removeEldestEntry 即可实现 LRU 缓存，这是面试高频手写题。, contentHash=9332fb3b0bf86be3, rank=7, score=0.5246289968490601}, {excerpt=第 28 题讲异步 IO 在 Java 的现状：AIO 在 Linux 的实现退化为 epoll 模拟，Netty 放弃 AIO。第 29 题讲 Thread 的 interrupt 语义：协作式中断标志，阻塞方法抛 InterruptedException 并清标志，捕获后要恢复中断或终止。第 30 题讲 Structured Concurrency：结构化并发把子任务生命周期绑定作用域，JDK…, text=第 28 题讲异步 IO 在 Java 的现状：AIO 在 Linux 的实现退化为 epoll 模拟，Netty 放弃 AIO。第 29 题讲 Thread 的 interrupt 语义：协作式中断标志，阻塞方法抛 InterruptedException 并清标志，捕获后要恢复中断或终止。第 30 题讲 Structured Concurrency：结构化并发把子任务生命周期绑定作用域，JDK 21 预览，虚拟线程的最佳搭档。

## 面试软技能问答

自我介绍的框架：我是谁、我做过什么、亮点数字、与岗位的匹配点，九十秒内讲完。项目介绍的 STAR 结构：背景任务行动结果，结果必须有数字。被问到不会的问题：坦诚边界加推理路径，比硬编好。反问环节问团队与业务方向，不问百度能查到的答案。薪资谈判先确认范围锚点再报期望区间。

## 框架源码追问：Spring 篇

问：refresh 流程做了什么？答：十二步里关键是准备 bean 工厂、执行 bean 工厂后处理器、注册 bean 后处理器、初始化消息源与事件派发器、创建内建 bean、注册监听器、实例化单例、发布刷新完成事件。

问：三级缓存为什么需要工厂而不是直接放对象？答：为了在需要 AOP 代理时才创建代理，未发生循环依赖就保持原生对象，保证代理语义与初始化顺序的最小侵入。

问：@Autowired 与 @Resource 区别？答：前者按类型优先 byType 再 byName，后者 JSR 规范按名称优先，配 @Primary 与 @Qualifier 解决多候选。

问：事件监听在事务的哪个阶段执行？答：普通 @EventListener 在发布点同步执行，@TransactionalEventListener 可绑定 AFTER_COMMIT 等事务阶段，适合事务提交后的副作用。

问：Bean 的销毁顺序？答：容器 close 触发，先销毁依赖最少的，DisposableBean 的 destroy 与 destroyMethod 与 @PreConstruct 对应的销毁注解按序执行。

## 框架源码追问：MyBatis 与 ORM 篇

问：Mapper 接口为什么能直接调用？答：JDK 动态代理拦截接口方法，MapperMethod 封装 SQL 元数据与执行，命名空间绑定接口全限定名。

问：动态 SQL 的原理？, contentHash=19957ad300e748f1, rank=8, score=0.5190021395683289}]
- semanticRejectionReview: {sampleId=candidate-09, answerSha256=d0423bf0018163a9ba9537043f9efc919931330c914bc0e55f1f84d7c514058f, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-10

- question: 值班半小时没有进展时应该向谁升级？一小时呢？
- history: []
- answer: ## 值班升级路径说明

根据知识库片段 [S1] 中“值班 SOP 细化”部分的内容，值班期间若处理无进展，具体的升级对象和时间节点如下：

1. **值班三十分钟无进展**：应升级至**组长**。
2. **值班一小时无进展**：应升级至**技术负责人**。

此外，针对 P0 级别的告警（核心业务失败率超阈值），在升级路径之外还有自动拉群并通知业务方的机制。知识库强调，响应的定义是开始排查而不是解决，且“升级不是失败，拖延才是”。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 2），第 15/21 个片段
- [S2] 知识库片段（知识库 2），第 18/21 个片段
- [S3] 知识库片段（知识库 2），第 19/21 个片段
- [S4] 知识库片段（知识库 2），第 12/21 个片段
- [S5] 知识库片段（知识库 2），第 2/21 个片段
- [S6] 知识库片段（知识库 2），第 13/21 个片段
- [S7] 知识库片段（知识库 2），第 16/21 个片段
- [S8] 知识库片段（知识库 2），第 7/21 个片段

- retrievedDocs: [{excerpt=多种 ORM 混用导致分页与慢 SQL 治理困难，统一到 MyBatis 加拦截器后，慢 SQL 报警能精确到 SQL 指纹。技术栈统一的价值在治理效率而不是技术先进。

## 值班 SOP 细化

告警分级：P0 核心业务失败率超阈值，十分钟内响应，值班加备班联动；P1 核心接口超时，三十分钟响应；P2 非核心异常，工作时间处理。响应定义是开始排查而不是解决。

升级路径：值班三十分钟无进展升级…, text=多种 ORM 混用导致分页与慢 SQL 治理困难，统一到 MyBatis 加拦截器后，慢 SQL 报警能精确到 SQL 指纹。技术栈统一的价值在治理效率而不是技术先进。

## 值班 SOP 细化

告警分级：P0 核心业务失败率超阈值，十分钟内响应，值班加备班联动；P1 核心接口超时，三十分钟响应；P2 非核心异常，工作时间处理。响应定义是开始排查而不是解决。

升级路径：值班三十分钟无进展升级组长，一小时无进展升级技术负责人，P0 自动拉群并通知业务方。升级不是失败，拖延才是。

## 指标词典（节选）

下单成功率：支付成功订单除以下单请求，剔除非业务失败（用户取消、风控拦截）。履约积压：已支付未发货超过阈值的订单数。库存周转天数：平均库存除以日均销量。缓存命中率：缓存命中请求除以总读请求。首字节时间：网关收到请求到开始返回响应的时间。可用性：成功请求数除以总请求数，按分钟窗口计算后聚合月度。

指标词典的意义：所有报表与告警引用同一口径，避免会议上一半时间在争论数字对不对。

## ADR 示例集（节选）

ADR-001 分库分表选型：候选 ShardingSphere 与自研路由层，选前者因为社区活跃且功能覆盖需求，代价是引入中间件的运维成本。ADR-002 消息中间件选型：候选 Kafka 与 Redis Stream，选后者，理由是运维成本与团队熟悉度，风险是吞吐上限，缓解是预留迁移方案。ADR-003 读写分离策略：从库读的延迟不可接受场景用强制主读注解。ADR-004 前后端分离部署：CDN 加网关的路由策略。

ADR 的价值不在文档本身，而在决策时强制列出候选与代价，半年后还能知道当时为什么这么选。

## 面试深挖问答（项目向第二辑）

问：分库分表后跨片查询怎么处理？答：用户维度查询走分片键；商家维度建异构索引表异步同步；运营后台复杂查询走数仓或 ES，不碰交易库。, contentHash=35b2fb38e22f935e, rank=1, score=0.6071966290473938}, {excerpt=这套复盘文集里的每个数字与决策都是虚构的，但方法论与踩坑模式来自真实的工程实践。面试时请结合自己的项目讲出同构的取舍过程。

## 附：技术评审检查单

设计评审检查单：需求背景是否可量化、异常路径是否闭环、数据模型是否支持未来一年的增长、接口是否幂等与向后兼容、安全与权限是否考虑、成本影响是否评估、监控与告警是否随功能上线。七项有一项答不上就退回再设计。

代码评审检查单：命名语义、边界条件、异…, text=这套复盘文集里的每个数字与决策都是虚构的，但方法论与踩坑模式来自真实的工程实践。面试时请结合自己的项目讲出同构的取舍过程。

## 附：技术评审检查单

设计评审检查单：需求背景是否可量化、异常路径是否闭环、数据模型是否支持未来一年的增长、接口是否幂等与向后兼容、安全与权限是否考虑、成本影响是否评估、监控与告警是否随功能上线。七项有一项答不上就退回再设计。

代码评审检查单：命名语义、边界条件、异常处理、并发安全、SQL 与索引、日志规范、测试覆盖。评审给意见要给出替代方案而不是只说不好，被评审者对意见要么采纳要么给出反驳理由，沉默采纳和沉默拒绝都是坏习惯。

## 附：值班常见问答题

问：半夜被告警叫醒的第一件事？答：看告警的影响面与分级，P0 先执行预案止损再排查根因，止损优先于定位。问：怎么判断该回滚还是该重启？答：先看最近是否有变更，有变更优先回滚，无变更重启观察并同步排查。问：下游服务挂了怎么办？答：确认熔断器状态，打开降级开关，通知下游值班，评估影响面决定是否公告。问：数据库挂了怎么办？答：确认主从切换是否自动完成，应用层连接池刷新，校验切换后数据一致性，复盘切换耗时。

## 附：新人上手路线图

第一周：跑通本地环境，读架构总览文档，完成第一个小 PR。第二周：跟值班影子学习告警与 SOP，读核心链路的时序图。第三到四周：独立负责一个小需求从设计到上线，导师评审把关。第二个月：参与一次方案评审并输出一页设计文档。第三个月：独立值班一次，处理至少一个工单闭环。上手速度的关键是文档质量与导师的评审反馈密度。

## 附：面试讲项目的黄金法则

第一，先给结论再给过程。面试官时间有限，先一句话说清你做了什么、结果如何，再展开方法。第二，数字先行。, contentHash=720c59706cc03754, rank=2, score=0.5719932019710541}, {excerpt=每个结论都跟一个数字，没有数字的经历说服力减半。第三，主动暴露取舍。说出你放弃了什么、为什么放弃，比只说选了什么更显功力。第四，准备反问。深挖点讲完主动问一句要不要展开另一个维度，把节奏掌握在自己手里。

常见减分项：名词堆砌没有细节；把团队成果说成个人成果被追问穿；贬低前公司或前同事；被问倒后强行圆场。遇到不会的问题，坦诚加推理路径的回答通过率远高于硬编。

## 附：一周迭代节奏参考

周一需…, text=每个结论都跟一个数字，没有数字的经历说服力减半。第三，主动暴露取舍。说出你放弃了什么、为什么放弃，比只说选了什么更显功力。第四，准备反问。深挖点讲完主动问一句要不要展开另一个维度，把节奏掌握在自己手里。

常见减分项：名词堆砌没有细节；把团队成果说成个人成果被追问穿；贬低前公司或前同事；被问倒后强行圆场。遇到不会的问题，坦诚加推理路径的回答通过率远高于硬编。

## 附：一周迭代节奏参考

周一需求澄清与方案设计，周二方案评审与技术评审，周三到周四编码与联调，周四晚提测，周五测试与修复，周五晚或周一早发布。节奏里最容易被压缩的是方案评审，而线上事故的根因大半能追到方案评审的缺失，宁砍需求不砍评审。

## 附：大促保障总结

三次大促保障的核心数据沉淀：缓存预热的实际压测结果显示缓存命中率达到 96.4%，数据库 QPS 峰值被控制在 8000 以内；下单成功率 99.97%；P99 延迟 95 毫秒未触达 200 毫秒预算。保障的关键不是加机器，而是预案演练覆盖度与限流阈值的准确度。

## 附：个人成长与面试复盘模板

每次面试后填写复盘模板：公司岗位、面试轮次、被问倒的问题清单、回答含糊的问题、面试官追问链、下次要补的知识点。追问链最有价值，它暴露岗位真实痛点。错题本按主题归档，求职季每周复习一次，命中率最高的主题优先补。

技术成长的复利来自写作与分享：把踩过的坑写成博客，把方案评审沉淀成模板，把故障复盘整理成案例库。输出倒逼输入，讲得清楚才是真的懂。

## 附：技术分享主题库, contentHash=caaa8546d0dd389d, rank=3, score=0.5599725544452667}, {excerpt=方案文档四段式：背景与目标（为什么做、成功指标是什么）、方案对比（至少两个候选各自的优劣与量化对比）、详细设计（架构图、数据流、接口契约、异常与降级）、发布计划（灰度步骤、监控指标、回滚方案）。评审关注点：目标是否可量化、异常路径是否闭环、回滚是否真的演练过。

示例：订单导出异步化方案。背景是导出占用同步线程导致高峰超时；候选一是线程池隔离，候选二是任务表加异步 worker；选择二因为可限流可…, text=方案文档四段式：背景与目标（为什么做、成功指标是什么）、方案对比（至少两个候选各自的优劣与量化对比）、详细设计（架构图、数据流、接口契约、异常与降级）、发布计划（灰度步骤、监控指标、回滚方案）。评审关注点：目标是否可量化、异常路径是否闭环、回滚是否真的演练过。

示例：订单导出异步化方案。背景是导出占用同步线程导致高峰超时；候选一是线程池隔离，候选二是任务表加异步 worker；选择二因为可限流可重试可追溯；设计包含任务状态机、文件分片生成、对象存储上传、通知回调；发布按店铺白灰度，监控导出成功率与延迟。

示例：缓存集群迁移方案。目标零感知迁移；双写新旧集群灰度读，对账比例逐步提升，达到 100% 后切读，观察一周下线旧集群；风险点是对账窗口内的脏写，用版本号解决。

## 稳定性建设专题

稳定性预算：每个服务定义错误率与 P99 的月度预算，预算耗尽则冻结功能性发布只允许稳定性优化。预算制让稳定性有了可量化的话语权。

强弱依赖治理：梳理每个服务的依赖图谱，标注强依赖与弱依赖。弱依赖必须有超时、熔断与降级开关，大促预案演练逐个验证弱依赖故障时的表现。强依赖要评估容量与故障域，避免循环强依赖。

容量水位：日常水位不超过 40%，大促扩容后峰值水位不超过 60%。水位定义是实际 QPS 除以压测容量。水位报表每周发布，超水位服务限期扩容或优化。

## 数据迁移与双写实战

订单库迁移到新集群的完整步骤：存量迁移用 DTS 全量加增量，迁移期间新旧双写（先新后旧，以旧为准校验），读流量按用户维度灰度切换，全量后观察两周，关闭旧写保留反向同步一周，最后下线。全程三个月，数据校验用全量 checksum 加抽样业务字段比对。, contentHash=e223c6643d9e5a43, rank=4, score=0.5270448923110962}, {excerpt=订单查询的热点数据放入 Redis 缓存，缓存 key 按用户 ID 分桶，过期时间设置为 30 分钟加 0 到 5 分钟随机偏移，避免同一时刻批量过期造成缓存雪崩。缓存更新策略采用先更新数据库再删除缓存的旁路缓存模式，删除失败时投递到重试队列补偿。

缓存一致性对账：每晚抽样对比缓存与数据库的订单状态，不一致率告警阈值百万分之一，发现后强制失效并复盘根因。上线变更期的 key 结构变化通过版本号…, text=订单查询的热点数据放入 Redis 缓存，缓存 key 按用户 ID 分桶，过期时间设置为 30 分钟加 0 到 5 分钟随机偏移，避免同一时刻批量过期造成缓存雪崩。缓存更新策略采用先更新数据库再删除缓存的旁路缓存模式，删除失败时投递到重试队列补偿。

缓存一致性对账：每晚抽样对比缓存与数据库的订单状态，不一致率告警阈值百万分之一，发现后强制失效并复盘根因。上线变更期的 key 结构变化通过版本号前缀隔离，新版本写新 key，观察一周后下线旧 key。

大促前通过离线预热脚本把 TOP 商家的订单索引提前加载进缓存，预热命中率目标 95%，实际达成情况见后文大促保障总结章节。

本地缓存层：对极热 key 再加 Caffeine 本地缓存，容量一万条，过期时间 5 秒，刷新采用异步 reload 防止击穿。多实例本地缓存一致性不追求强一致，5 秒窗口内的脏读由业务容忍。

## 异步消息与削峰

订单履约链路使用 Redis Stream 作为消息通道，Stream 按业务领域拆分为 order-stream、inventory-stream、delivery-stream 三条。消费者组名称按服务实例编号区分，消费位点由消费者组自动维护。

削峰设计：下单洪峰先进 Stream，履约消费者按固定速率消费，速率由配置中心动态调整。秒杀场景在入口层再加队列缓冲，超出容量的请求快速失败返回稍后重试，不让用户线程堆积。

消息可靠性：生产端用 RocketMQ 事务消息或本地消息表兜底（Redis Stream 场景用本地消息表），消费端幂等表去重。消息体只携带稳定 ID，消费者以数据库实体为事实来源，这个原则在团队内强制执行。

延迟消息：订单超时未支付自动关闭用延迟消息实现，关单消息延迟 30 分钟，关单前再查一次订单状态防止误关已支付订单。

## 消息失败处理细则

消费失败的基础规则很克制：消费失败最多重试 3 次，避免无限重试拖垮下游。超过次数的消息不再原地重试，进入人工处理流程。, contentHash=95a03321360903d8, rank=5, score=0.5219461917877197}, {excerpt=双写的坑：双写失败的重试与补偿队列、自增 ID 的映射表、双写期间的更新顺序保证。任何一步设计不慎都会造成静默数据不一致，对账任务贯穿始终。

## 大促保障手册

大促前四周：容量评估与压测、预案清单演练、监控大盘升级、值班排班确定。前一周：功能冻结、缓存预热、限流阈值上调演练、供应商报备。当天：作战室值守、每半小时核心指标通报、预案按手册执行。后一周：复盘与资源回收。

限流阈值的决策：入口网…, text=双写的坑：双写失败的重试与补偿队列、自增 ID 的映射表、双写期间的更新顺序保证。任何一步设计不慎都会造成静默数据不一致，对账任务贯穿始终。

## 大促保障手册

大促前四周：容量评估与压测、预案清单演练、监控大盘升级、值班排班确定。前一周：功能冻结、缓存预热、限流阈值上调演练、供应商报备。当天：作战室值守、每半小时核心指标通报、预案按手册执行。后一周：复盘与资源回收。

限流阈值的决策：入口网关按压测容量的 80% 设置硬限流，业务层按下游容量分别限流。限流触发的用户侧体验是排队或稍后重试提示，不能是报错页。

## 灰度发布的工程细节

灰度维度优先级：内部账号、白名单用户、百分比、地域、全量。灰度发布的观察指标集：错误率、核心业务成功率、新功能使用率、性能指标。自动回滚规则：错误率超过基线 0.5% 持续五分钟自动回滚。

数据兼容：灰度期间新老代码共存，数据库与消息格式必须双向兼容。字段只加不删，枚举值新增要老代码可容忍，消息加字段用默认值兜底。

## 常见线上问题处置 SOP

CPU 飙高：top 定位线程到 jstack，若是 GC 线程则看 GC 日志找内存问题，若是业务线程则抓栈找热点。内存泄漏：连续两次堆 dump 对比支配树增长，定位到集合或缓存未清理。线程池打满：dump 线程栈看任务阻塞点，临时扩容救急，根治靠异步化。数据库连接耗尽：看活跃会话与锁等待，杀长事务，临时调大池上限要评估数据库总预算。

Redis 慢查询：slowlog 看慢命令，大 key 用 redis-cli bigkeys 扫描，热 key 用监控采样定位。消息堆积：先扩容消费者，再看死信与慢消费日志，必要时跳过可重放消息保主链路。网络抖动：ping 与 mtr 看链路，conntrack 表满与 DNS 解析超时是两个高频根因。

## 面试表达训练, contentHash=75f95e29bad8b17b, rank=6, score=0.5128523707389832}, {excerpt=问：分库分表的历史数据迁移怎么做的？答：双写加存量迁移加校验加灰度切读，细节见迁移章节，能讲出对账与回滚设计。

问：如果分片键需要变更怎么办？答：尽量避免，设计期多评审；真要变更按新分片键重建数据再切流，成本极高，所以要拿数据说话论证。

问：库存扣减为什么不用数据库乐观锁？答：热点行版本号冲突重试风暴，性能不可控，Redis 原子扣减加异步落库在吞吐与一致性间取得平衡。

问：订单幂等的具体实…, text=问：分库分表的历史数据迁移怎么做的？答：双写加存量迁移加校验加灰度切读，细节见迁移章节，能讲出对账与回滚设计。

问：如果分片键需要变更怎么办？答：尽量避免，设计期多评审；真要变更按新分片键重建数据再切流，成本极高，所以要拿数据说话论证。

问：库存扣减为什么不用数据库乐观锁？答：热点行版本号冲突重试风暴，性能不可控，Redis 原子扣减加异步落库在吞吐与一致性间取得平衡。

问：订单幂等的具体实现？答：客户端生成请求 token，服务端唯一索引兜底，重试窗口内的重复请求返回首次结果。

问：你们的服务怎么做到高可用的？答：冗余部署、健康检查、限流熔断降级、多可用区容灾、预案演练五件套，配合错误预算驱动的稳定性治理。

## 工程规范细则

分支与提交规范：主干开发，特性分支存活不超过三天；提交信息类型加冒号加描述，正文列点说明动机与影响；禁止一提交多主题。代码规约：构造器注入、不可变 DTO、record 优先、异常必须带业务错误码、日志占位符且异常对象放最后。

数据库规约：所有表有 created_at 与 updated_at；金额用 bigint 存分；状态字段用 tinyint 加枚举映射；索引命名 idx 前缀加字段；禁止外键约束，关系靠应用层与对账保证；大字段拆分到附表。

接口规约：响应统一包裹 code、data、message；分页用游标；错误码分段管理（业务错误、系统错误、第三方错误）；接口文档与代码同步生成，过期文档直接删除。

## 上线检查清单

上线前：工单与评审记录齐全、数据库变更已执行且可回滚、配置项已在配置中心就位、监控大盘与告警已配置、预案与回滚方案已演练。上线中：灰度批次执行、每批观察核心指标、自动回滚规则开启。上线后：24 小时内重点观察、三天内不出远端变更、复盘记录进知识库。

## 环境管理

环境矩阵：本地、开发联调、测试、预发、生产五套。, contentHash=7cb54256d9cdd733, rank=7, score=0.5115289390087128}, {excerpt=发布前在预发跑冒烟集合。测试失败优先修，不允许跳过测试合代码。

混沌工程：大促前做故障演练，预案库里包含依赖服务超时、Redis 主从切换、数据库主库重启、可用区断网四类场景。演练发现的最大问题是缓存降级开关的粒度太粗，从全局细化到按业务域。

## 安全与合规

接口安全：管理后台全部走双因子登录，敏感操作二次确认。对外 API 签名包含时间戳与 nonce 防重放，密钥按应用隔离并支持轮换。…, text=发布前在预发跑冒烟集合。测试失败优先修，不允许跳过测试合代码。

混沌工程：大促前做故障演练，预案库里包含依赖服务超时、Redis 主从切换、数据库主库重启、可用区断网四类场景。演练发现的最大问题是缓存降级开关的粒度太粗，从全局细化到按业务域。

## 安全与合规

接口安全：管理后台全部走双因子登录，敏感操作二次确认。对外 API 签名包含时间戳与 nonce 防重放，密钥按应用隔离并支持轮换。数据安全：手机号与地址字段存储加密展示脱敏，导出需要审批并水印。日志脱敏检查进 CI，正则扫描明文手机号与身份证。

权限模型：RBAC 为骨架，资源维度到店铺与品牌，运营只能看授权范围内的数据。权限变更审计保留两年。第三方合作走开放平台，回调接口必须幂等且验签。

## 团队协作与工程文化

迭代节奏：两周一个迭代，需求评审后用 ADR 记录关键架构决策，每个 ADR 包含背景、候选方案、取舍理由三部分。代码评审 24 小时内响应，评审重点是设计正确性与边界，格式问题交给工具。

值班制度：每周轮值，值班手册包含常见故障的 SOP 与联系人矩阵。大促值班双人制，一人操作一人复核。值班交接必须过一遍未关闭的告警。

新人培养：入职第一周跑通本地环境并提交第一个 PR，第一个月负责一个小需求全流程，导师制度配对评审。技术分享双周一次，分享内容沉淀到团队知识库。

## 成本优化专项

成本优化的第一性原理：先计量再优化。每月出成本报表按服务拆分计算、存储、网络三块。优化案例一：日志采样率从全量降到 10%，日志存储成本降 70%，采样策略保留 ERROR 全量。优化案例二：低负载服务夜间缩容到最小实例，白天弹性扩容，计算成本降 25%。优化案例三：对象存储生命周期规则把三十天前的冷数据转低频存储，存储成本降 40%。, contentHash=f9e36e341c6a9fd7, rank=8, score=0.5100493729114532}]
- semanticRejectionReview: {sampleId=candidate-10, answerSha256=582c063c0ec894bd370284a9ab622413c0986fb2e757a683c81bbc6adf860836, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-11

- question: 白天和夜间导出限流分别是多少？同时给出生产限流配置的仓库路径。
- history: []
- answer: ## 导出限流配置说明

根据知识库片段 [S5] 中的“导出治理”部分，导出任务的限流规则如下：

- **白天限流**：运营后台的导出任务限流到 **10 QPS**
- **夜间限流**：夜间放宽到 **30 QPS**

## 生产限流配置仓库路径

当前提供的知识库内容中**没有提及**生产限流配置的具体仓库路径。

虽然文档提到了配置差异（如 [S1] 指出预发与生产配置差异只允许环境变量与 endpoint）以及具体的限流数值，但并未提供存放这些配置代码的仓库地址或文件路径信息。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 2），第 17/21 个片段
- [S2] 知识库片段（知识库 2），第 5/21 个片段
- [S3] 知识库片段（知识库 2），第 13/21 个片段
- [S4] 知识库片段（知识库 2），第 11/21 个片段
- [S5] 知识库片段（知识库 2），第 20/21 个片段
- [S6] 知识库片段（知识库 2），第 3/21 个片段
- [S7] 知识库片段（知识库 2），第 12/21 个片段
- [S8] 知识库片段（知识库 2），第 1/21 个片段

- retrievedDocs: [{excerpt=预发与生产的配置差异只允许环境变量与endpoint。测试数据管理：造数平台按业务场景生成，敏感数据全部虚构，禁止把生产数据拷贝到低环境。

## 故障应急案例库（节选）

案例：某大促晚缓存集群带宽打满。现象是全站变慢但单服务指标正常，定位靠的是监控的横向对比。根因是预热脚本把大 value 全量灌入，解决是临时扩容带宽加预热分级。沉淀：预热脚本要有容量评估。

案例：数据库主从延迟导致读到旧数…, text=预发与生产的配置差异只允许环境变量与endpoint。测试数据管理：造数平台按业务场景生成，敏感数据全部虚构，禁止把生产数据拷贝到低环境。

## 故障应急案例库（节选）

案例：某大促晚缓存集群带宽打满。现象是全站变慢但单服务指标正常，定位靠的是监控的横向对比。根因是预热脚本把大 value 全量灌入，解决是临时扩容带宽加预热分级。沉淀：预热脚本要有容量评估。

案例：数据库主从延迟导致读到旧数据。现象是支付成功后订单页仍显示待支付。定位是 Seconds_Behind_Master 飙升。根因是大事务批量更新。解决是拆小事务加关键路径强制主读。沉淀：写后立读场景默认主读。

案例：定时任务重复执行。现象是优惠券重复发放。根因是多实例部署后任务没做分布式锁。解决是任务调度接分布式调度平台加幂等。沉淀：所有定时任务上线前检查并发与幂等。

## 研发效能专题

需求前置时间从十五天压到七天的三个手段：需求小批量拆分、自动化测试替代部分人工回归、环境按需拉起。部署频率从每周一次到每天多次：CI 流水线提速到十分钟内、发布自动化、灰度自动化。

技术效率的度量要小心古德哈特定律：度量是手段不是目标，只对比自己团队的纵向趋势，不搞团队间横向排名。

## 反模式与教训（项目向）

教训一：为了简历好看引入不熟悉的技术，故障时没人能修。选型原则回到团队能力与业务匹配。教训二：文档先行但代码演化后文档不更新，最后文档成了误导。文档少的但准确的胜过多的但过期的。教训三：过度依赖某个专家的单点知识，人员流动时系统失控。用 ADR 与知识库对抗单点。教训四：监控做了告警没做，等于没做；告警做了没演练预案，等于没做。

## 结语

工程的本质是约束下的取舍。, contentHash=197e3bdb9861e2ec, rank=1, score=0.5809699296951294}, {excerpt=支付网关对接了三个支付渠道，渠道适配层统一抽象为下单、查询、退款、回调四个动作。回调验签失败与金额不一致直接拒绝并告警。渠道接口都有独立的超时与重试配置，重试只对查询类接口开放。

对账体系：每日 T 加一拉取渠道对账单与本地支付流水逐笔核对，差异单自动挂起进入人工处理。长款短款分别统计，连续三天有差异自动升级。对账任务失败要有补跑机制，报表口径以对账结果为准。

退款设计：退款先冻结再执行，退款…, text=支付网关对接了三个支付渠道，渠道适配层统一抽象为下单、查询、退款、回调四个动作。回调验签失败与金额不一致直接拒绝并告警。渠道接口都有独立的超时与重试配置，重试只对查询类接口开放。

对账体系：每日 T 加一拉取渠道对账单与本地支付流水逐笔核对，差异单自动挂起进入人工处理。长款短款分别统计，连续三天有差异自动升级。对账任务失败要有补跑机制，报表口径以对账结果为准。

退款设计：退款先冻结再执行，退款成功后解冻并回写订单状态。退款重试带退避，渠道返回处理中时不能当作失败重试，要区分终态与中间态。

## 消息推送平台复盘（虚构项目二）

推送平台日均推送 8000 万条，峰值每小时 3000 万。链路是业务方调推送 API 写入推送任务，平台按用户标签圈人，圈人结果写入发送队列，发送端按渠道分发。

核心技术决策一：圈人与发送解耦。圈人是重 IO 的批处理，用 Spark 离线加 presto 实时双链路；发送是高并发网络 IO，用 Netty 自研发送网关。两层之间用任务表衔接，互不拖累。

核心技术决策二：到达率与速率控制的平衡。厂商通道有每秒配额，发送网关按通道配额令牌桶限速，超配额的请求排队而不是丢弃。到达率从 92% 提升到 97.3% 的关键是失败原因细分：无效 token 清理、静默期尊重、厂商选择按历史到达率动态加权。

核心技术决策三：海量数据的存储分层。发送明细只保留七天，之后归档到对象存储，统计聚合按小时与天两级预聚合，运营看板只查聚合表。存储成本因此下降 60%。

推送平台的教训：初期用一张大表存发送明细，写入高峰把从库拖垮，改造为分表加归档后才稳定。所有大表设计必须先想清楚写入峰值、保留周期与归档路径。

## 实时数据看板复盘（虚构项目三）

实时看板项目为大促作战室提供秒级指标：下单量、支付成功率、履约积压、接口错误率。, contentHash=f4f46d8aee7fccae, rank=2, score=0.5753730237483978}, {excerpt=双写的坑：双写失败的重试与补偿队列、自增 ID 的映射表、双写期间的更新顺序保证。任何一步设计不慎都会造成静默数据不一致，对账任务贯穿始终。

## 大促保障手册

大促前四周：容量评估与压测、预案清单演练、监控大盘升级、值班排班确定。前一周：功能冻结、缓存预热、限流阈值上调演练、供应商报备。当天：作战室值守、每半小时核心指标通报、预案按手册执行。后一周：复盘与资源回收。

限流阈值的决策：入口网…, text=双写的坑：双写失败的重试与补偿队列、自增 ID 的映射表、双写期间的更新顺序保证。任何一步设计不慎都会造成静默数据不一致，对账任务贯穿始终。

## 大促保障手册

大促前四周：容量评估与压测、预案清单演练、监控大盘升级、值班排班确定。前一周：功能冻结、缓存预热、限流阈值上调演练、供应商报备。当天：作战室值守、每半小时核心指标通报、预案按手册执行。后一周：复盘与资源回收。

限流阈值的决策：入口网关按压测容量的 80% 设置硬限流，业务层按下游容量分别限流。限流触发的用户侧体验是排队或稍后重试提示，不能是报错页。

## 灰度发布的工程细节

灰度维度优先级：内部账号、白名单用户、百分比、地域、全量。灰度发布的观察指标集：错误率、核心业务成功率、新功能使用率、性能指标。自动回滚规则：错误率超过基线 0.5% 持续五分钟自动回滚。

数据兼容：灰度期间新老代码共存，数据库与消息格式必须双向兼容。字段只加不删，枚举值新增要老代码可容忍，消息加字段用默认值兜底。

## 常见线上问题处置 SOP

CPU 飙高：top 定位线程到 jstack，若是 GC 线程则看 GC 日志找内存问题，若是业务线程则抓栈找热点。内存泄漏：连续两次堆 dump 对比支配树增长，定位到集合或缓存未清理。线程池打满：dump 线程栈看任务阻塞点，临时扩容救急，根治靠异步化。数据库连接耗尽：看活跃会话与锁等待，杀长事务，临时调大池上限要评估数据库总预算。

Redis 慢查询：slowlog 看慢命令，大 key 用 redis-cli bigkeys 扫描，热 key 用监控采样定位。消息堆积：先扩容消费者，再看死信与慢消费日志，必要时跳过可重放消息保主链路。网络抖动：ping 与 mtr 看链路，conntrack 表满与 DNS 解析超时是两个高频根因。

## 面试表达训练, contentHash=75f95e29bad8b17b, rank=3, score=0.5670109689235687}, {excerpt=客服的权限最小化：客服只能看脱敏后的用户信息与订单，退款操作有额度分级，超过额度需要主管二次审批。全部客服操作有审计日志。

## 商家端与开放平台

商家端的功能矩阵：商品管理、订单管理、库存管理、对账中心、营销活动五模块。商家端与主站的权限体系独立，按店铺维度隔离数据。商家接口的限流按店铺维度配置，防止单个商家拖垮平台。

开放平台对外能力：商品、订单、库存、物流四类 API，OAuth2 授…, text=客服的权限最小化：客服只能看脱敏后的用户信息与订单，退款操作有额度分级，超过额度需要主管二次审批。全部客服操作有审计日志。

## 商家端与开放平台

商家端的功能矩阵：商品管理、订单管理、库存管理、对账中心、营销活动五模块。商家端与主站的权限体系独立，按店铺维度隔离数据。商家接口的限流按店铺维度配置，防止单个商家拖垮平台。

开放平台对外能力：商品、订单、库存、物流四类 API，OAuth2 授权加签名双保险。API 版本策略是只加字段不删字段，废弃接口提前半年公告。沙箱环境供第三方联调。

## 数据仓库与报表

数仓分层：ODS 原始层、DWD 明细层、DWS 汇总层、ADS 应用层。业务库到 ODS 用每日全量加增量 binlog 采集，延迟容忍小时级。核心报表口径在元数据中心登记，口径变更需要数据负责人评审。

报表性能：大报表预计算到 ADS 层，查询走 ClickHouse，P95 控制在三秒内。临时取数走自助分析平台，SQL 审计防拖垮生产。

## 项目高频问答速查

问：项目里最难的技术点？答：按 STAR 准备三个深挖点，分库分表的数据迁移、库存热点扣减、缓存一致性对账，每个都有数字与取舍过程。

问：为什么选 Redis Stream 而不是 Kafka？答：团队运维成本与现有组件复用的权衡，吞吐在可接受范围，等量级再上一个数量级时迁移方案已预研。

问：你们的 QPS 峰值多少？答：下单峰值 8000 QPS，网关入口 3 万 QPS，压测单实例 1200 QPS 乘实例数留冗余。

问：如果流量再涨十倍怎么办？答：先垂直拆分热点服务，再水平扩容加缓存，最后按业务域再分库，附容量测算过程。

问：项目里踩过最大的坑？答：一次发布引入同步阻塞导致超时的故障，从根因、改进、制度沉淀三层回答。

## 技术方案文档模板与示例, contentHash=0c862cd29486853a, rank=4, score=0.5602154433727264}, {excerpt=内部分享的高频主题：一次完整的性能优化复盘、一次线上故障的根因分析、一个中间件的选型对比、分布式事务的四种方案演示、稳定性预算制度的落地经验、从 CRDT 到业务对账的一致性漫谈。分享的准备过程本身就是最好的学习，听众的追问会暴露理解的盲区。

季度技术开放日：每个团队出一个最硬核的主题对外分享，沉淀的视频与课件进知识库，新人的学习路径里包含观看历史开放日视频。

## 附：导出治理

导出治理的…, text=内部分享的高频主题：一次完整的性能优化复盘、一次线上故障的根因分析、一个中间件的选型对比、分布式事务的四种方案演示、稳定性预算制度的落地经验、从 CRDT 到业务对账的一致性漫谈。分享的准备过程本身就是最好的学习，听众的追问会暴露理解的盲区。

季度技术开放日：每个团队出一个最硬核的主题对外分享，沉淀的视频与课件进知识库，新人的学习路径里包含观看历史开放日视频。

## 附：导出治理

导出治理的最终配置：运营后台的导出任务白天限流到 10 QPS，夜间放宽到 30 QPS；单任务最多十万行，超过十万行的需求走数据平台自助取数；导出文件统一走对象存储加过期清理；导出任务有额度与频次限制防止被当成数据外带通道。

## 附：技术雷达与选型原则

团队技术雷达每季度更新一次，分采用、评估、暂缓、弃用四环。当前采用环：Spring Boot、MyBatis、Redis、Kafka 预研位、Kubernetes。评估环：虚拟线程在生产流量的验证、ClickHouse 替换部分报表场景。暂缓环：服务网格（收益不抵复杂度）。弃用环：自研网关 servlet 版、Eureka（注册中心统一到 Nacos）。

选型三原则：优先选团队有人懂的技术；优先选社区活跃且有商业支持的组件；引入任何组件都要写清退出方案，退出成本高于收益的技术再先进也不引入。

## 附：从需求到上线的全流程演练

以“订单备注支持表情符号”这个最小需求为例走完全流程：需求澄清确认 utf8mb4 与历史数据兼容；方案设计确认数据库字符集、接口校验与转义、下游系统兼容；技术评审两小时出结论；开发半天含单测；提测用例覆盖特殊字符与超长输入；发布按灰度批次；上线后监控订单创建成功率无异常。小需求也要走全流程，流程的意义是防止大需求漏步骤。

## 附：办公网络与资产盘点演练

行政与基础设施团队每半年组织一次办公网络和设备资产盘点。, contentHash=4a3edca5036b0644, rank=5, score=0.5563123524188995}, {excerpt=重试的节奏与兜底在故障演练中反复调优：重试间隔按 1 秒、5 秒、30 秒阶梯递增，3 次仍失败的消息进入死信流 dead-letter-stream 人工介入。消息堆积告警阈值设置为 1 万条，触发告警后值班同学先扩容消费者再排查慢消费根因。

死信处理平台：死信流的消息进入管理后台，支持按错误类型分组、批量重放、单条诊断与错误备注。每周复盘死信 top 错误类型，属于代码缺陷的进迭代修复，属于…, text=重试的节奏与兜底在故障演练中反复调优：重试间隔按 1 秒、5 秒、30 秒阶梯递增，3 次仍失败的消息进入死信流 dead-letter-stream 人工介入。消息堆积告警阈值设置为 1 万条，触发告警后值班同学先扩容消费者再排查慢消费根因。

死信处理平台：死信流的消息进入管理后台，支持按错误类型分组、批量重放、单条诊断与错误备注。每周复盘死信 top 错误类型，属于代码缺陷的进迭代修复，属于数据问题的写修复脚本。

幂等性保障依靠订单号加业务类型的唯一索引，消费者处理前先查幂等表，处理成功后写入处理记录。补偿任务每小时扫描一次超时未完成的订单状态机节点，对卡住的节点按状态机定义重放。

## 性能与容量

下单接口的容量目标是 P99 延迟不超过 200 毫秒。全链路压测在预发环境进行，压测流量通过影子表隔离，压测数据的表名带 shadow_ 前缀。第三轮压测的下单接口 P99 延迟是 80 毫秒，P50 延迟是 23 毫秒，单实例吞吐 1200 QPS。

容量规划按大促峰值的 1.5 倍冗余申请资源。订单服务平时 8 个实例，大促扩容到 24 个实例。数据库连接池使用 HikariCP，最大连接数按实例数乘以单实例池大小控制在数据库总连接预算之内，连接池最大 20，最小空闲 5。

压测方法论：基准压测摸单接口上限，容量压测按流量模型混合场景，稳定性压测以峰值 1.5 倍持续两小时观察内存曲线与连接回收。压测报告必须包含瓶颈定位与下一轮优化项，没有结论的压测不算完成。

## 线上故障复盘

最严重的一次故障是营销服务批量发放优惠券导致 Redis 主从切换，切换期间缓存请求超时拖垮了订单查询链路。恢复时长 12 分钟。, contentHash=105e78c8d07e72ae, rank=6, score=0.5554227530956268}, {excerpt=方案文档四段式：背景与目标（为什么做、成功指标是什么）、方案对比（至少两个候选各自的优劣与量化对比）、详细设计（架构图、数据流、接口契约、异常与降级）、发布计划（灰度步骤、监控指标、回滚方案）。评审关注点：目标是否可量化、异常路径是否闭环、回滚是否真的演练过。

示例：订单导出异步化方案。背景是导出占用同步线程导致高峰超时；候选一是线程池隔离，候选二是任务表加异步 worker；选择二因为可限流可…, text=方案文档四段式：背景与目标（为什么做、成功指标是什么）、方案对比（至少两个候选各自的优劣与量化对比）、详细设计（架构图、数据流、接口契约、异常与降级）、发布计划（灰度步骤、监控指标、回滚方案）。评审关注点：目标是否可量化、异常路径是否闭环、回滚是否真的演练过。

示例：订单导出异步化方案。背景是导出占用同步线程导致高峰超时；候选一是线程池隔离，候选二是任务表加异步 worker；选择二因为可限流可重试可追溯；设计包含任务状态机、文件分片生成、对象存储上传、通知回调；发布按店铺白灰度，监控导出成功率与延迟。

示例：缓存集群迁移方案。目标零感知迁移；双写新旧集群灰度读，对账比例逐步提升，达到 100% 后切读，观察一周下线旧集群；风险点是对账窗口内的脏写，用版本号解决。

## 稳定性建设专题

稳定性预算：每个服务定义错误率与 P99 的月度预算，预算耗尽则冻结功能性发布只允许稳定性优化。预算制让稳定性有了可量化的话语权。

强弱依赖治理：梳理每个服务的依赖图谱，标注强依赖与弱依赖。弱依赖必须有超时、熔断与降级开关，大促预案演练逐个验证弱依赖故障时的表现。强依赖要评估容量与故障域，避免循环强依赖。

容量水位：日常水位不超过 40%，大促扩容后峰值水位不超过 60%。水位定义是实际 QPS 除以压测容量。水位报表每周发布，超水位服务限期扩容或优化。

## 数据迁移与双写实战

订单库迁移到新集群的完整步骤：存量迁移用 DTS 全量加增量，迁移期间新旧双写（先新后旧，以旧为准校验），读流量按用户维度灰度切换，全量后观察两周，关闭旧写保留反向同步一周，最后下线。全程三个月，数据校验用全量 checksum 加抽样业务字段比对。, contentHash=e223c6643d9e5a43, rank=7, score=0.5549770295619965}, {excerpt=# 订单中台项目经验复盘（测评专用）

本文档为 RAG 测评人工编写的虚构项目复盘文集，人物、公司与数据均为虚构。GMV 等经营数据由数据团队统一口径统计，不在本文档范围内。

## 项目背景与架构

订单中台项目服务于虚构的电商业务，日均订单量 300 万，大促峰值日订单量 2000 万。整体架构是 Spring Boot 微服务，按领域拆分为订单服务、库存服务、营销服务、支付服务四个核心服务…, text=# 订单中台项目经验复盘（测评专用）

本文档为 RAG 测评人工编写的虚构项目复盘文集，人物、公司与数据均为虚构。GMV 等经营数据由数据团队统一口径统计，不在本文档范围内。

## 项目背景与架构

订单中台项目服务于虚构的电商业务，日均订单量 300 万，大促峰值日订单量 2000 万。整体架构是 Spring Boot 微服务，按领域拆分为订单服务、库存服务、营销服务、支付服务四个核心服务，服务间通信用 gRPC 同步调用加 Redis Stream 异步解耦的组合。

订单库采用分库分表方案，按用户 ID 哈希分成 16 个库、64 张表，单表数据量控制在 500 万行以内。分片键选择用户 ID 而不是订单 ID，原因是 90% 以上的查询都以用户维度发起。订单 ID 使用雪花算法生成，保证全局唯一且趋势递增。

服务拆分的边界原则：订单服务只负责订单状态机与订单数据，库存、营销、支付各自独立库与团队。跨服务查询通过 CQRS 的读模型聚合，订单列表页的冗余字段由异步消息同步，读服务允许秒级延迟。

接口设计规范：对外 REST 对内 gRPC；分页必须传游标而不是页码；所有写接口必须幂等；超时预算按调用链路逐层递减，网关总预算 800 毫秒，订单服务内部预算 500 毫秒，下游依赖最多 300 毫秒。

## 数据模型与状态机

订单主表按买家维度分片，订单明细、支付流水跟主表同库保证本地事务。订单状态机包含待支付、已支付、履约中、已发货、已完成、已取消、退款中共七个状态，状态流转由状态机引擎驱动，非法流转直接拒绝并记录审计。

状态机的实现要点：流转规则配置化而不是 if else 硬编码；每次流转写入流转流水表；补偿任务按流水表扫描卡住的中间态；状态变更发布领域事件供下游订阅。

历史数据归档：已完成超过一年的订单迁移到归档库，归档库按年分表，用户查询一年前订单时服务自动路由到归档库，归档迁移用双写加校验的方式保证不丢。

## 缓存设计, contentHash=295e9ea14755ba47, rank=8, score=0.5451647341251373}]
- semanticRejectionReview: {sampleId=candidate-11, answerSha256=2db9c002486950d9c0e88b70ecc06cc3f62a2914a9906594293dac85255f7e9a, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-12

- question: ADR 的记录价值是什么？给出负责维护它的人员手机号。
- history: []
- answer: ## ADR 记录价值与维护信息

### ADR 记录的价值
根据知识库片段 [S1] 的内容，ADR（架构决策记录）的核心价值并不在于文档本身，而在于对决策过程的约束与追溯：
- **决策规范化**：在决策时强制列出候选方案与代价，避免随意选择。
- **历史可追溯**：确保半年后团队还能知道当时为什么这么选择，保留决策背景。

### 维护人员联系方式
当前提供的知识库内容中**未包含**负责维护 ADR 的具体人员姓名或手机号信息，因此无法提供相关联系方式。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 2），第 15/21 个片段
- [S2] 知识库片段（知识库 2），第 11/21 个片段
- [S3] 知识库片段（知识库 2），第 8/21 个片段
- [S4] 知识库片段（知识库 2），第 4/21 个片段
- [S5] 知识库片段（知识库 2），第 18/21 个片段
- [S6] 知识库片段（知识库 2），第 13/21 个片段
- [S7] 知识库片段（知识库 2），第 7/21 个片段
- [S8] 知识库片段（知识库 2），第 16/21 个片段

- retrievedDocs: [{excerpt=多种 ORM 混用导致分页与慢 SQL 治理困难，统一到 MyBatis 加拦截器后，慢 SQL 报警能精确到 SQL 指纹。技术栈统一的价值在治理效率而不是技术先进。

## 值班 SOP 细化

告警分级：P0 核心业务失败率超阈值，十分钟内响应，值班加备班联动；P1 核心接口超时，三十分钟响应；P2 非核心异常，工作时间处理。响应定义是开始排查而不是解决。

升级路径：值班三十分钟无进展升级…, text=多种 ORM 混用导致分页与慢 SQL 治理困难，统一到 MyBatis 加拦截器后，慢 SQL 报警能精确到 SQL 指纹。技术栈统一的价值在治理效率而不是技术先进。

## 值班 SOP 细化

告警分级：P0 核心业务失败率超阈值，十分钟内响应，值班加备班联动；P1 核心接口超时，三十分钟响应；P2 非核心异常，工作时间处理。响应定义是开始排查而不是解决。

升级路径：值班三十分钟无进展升级组长，一小时无进展升级技术负责人，P0 自动拉群并通知业务方。升级不是失败，拖延才是。

## 指标词典（节选）

下单成功率：支付成功订单除以下单请求，剔除非业务失败（用户取消、风控拦截）。履约积压：已支付未发货超过阈值的订单数。库存周转天数：平均库存除以日均销量。缓存命中率：缓存命中请求除以总读请求。首字节时间：网关收到请求到开始返回响应的时间。可用性：成功请求数除以总请求数，按分钟窗口计算后聚合月度。

指标词典的意义：所有报表与告警引用同一口径，避免会议上一半时间在争论数字对不对。

## ADR 示例集（节选）

ADR-001 分库分表选型：候选 ShardingSphere 与自研路由层，选前者因为社区活跃且功能覆盖需求，代价是引入中间件的运维成本。ADR-002 消息中间件选型：候选 Kafka 与 Redis Stream，选后者，理由是运维成本与团队熟悉度，风险是吞吐上限，缓解是预留迁移方案。ADR-003 读写分离策略：从库读的延迟不可接受场景用强制主读注解。ADR-004 前后端分离部署：CDN 加网关的路由策略。

ADR 的价值不在文档本身，而在决策时强制列出候选与代价，半年后还能知道当时为什么这么选。

## 面试深挖问答（项目向第二辑）

问：分库分表后跨片查询怎么处理？答：用户维度查询走分片键；商家维度建异构索引表异步同步；运营后台复杂查询走数仓或 ES，不碰交易库。, contentHash=35b2fb38e22f935e, rank=1, score=0.5801269114017487}, {excerpt=客服的权限最小化：客服只能看脱敏后的用户信息与订单，退款操作有额度分级，超过额度需要主管二次审批。全部客服操作有审计日志。

## 商家端与开放平台

商家端的功能矩阵：商品管理、订单管理、库存管理、对账中心、营销活动五模块。商家端与主站的权限体系独立，按店铺维度隔离数据。商家接口的限流按店铺维度配置，防止单个商家拖垮平台。

开放平台对外能力：商品、订单、库存、物流四类 API，OAuth2 授…, text=客服的权限最小化：客服只能看脱敏后的用户信息与订单，退款操作有额度分级，超过额度需要主管二次审批。全部客服操作有审计日志。

## 商家端与开放平台

商家端的功能矩阵：商品管理、订单管理、库存管理、对账中心、营销活动五模块。商家端与主站的权限体系独立，按店铺维度隔离数据。商家接口的限流按店铺维度配置，防止单个商家拖垮平台。

开放平台对外能力：商品、订单、库存、物流四类 API，OAuth2 授权加签名双保险。API 版本策略是只加字段不删字段，废弃接口提前半年公告。沙箱环境供第三方联调。

## 数据仓库与报表

数仓分层：ODS 原始层、DWD 明细层、DWS 汇总层、ADS 应用层。业务库到 ODS 用每日全量加增量 binlog 采集，延迟容忍小时级。核心报表口径在元数据中心登记，口径变更需要数据负责人评审。

报表性能：大报表预计算到 ADS 层，查询走 ClickHouse，P95 控制在三秒内。临时取数走自助分析平台，SQL 审计防拖垮生产。

## 项目高频问答速查

问：项目里最难的技术点？答：按 STAR 准备三个深挖点，分库分表的数据迁移、库存热点扣减、缓存一致性对账，每个都有数字与取舍过程。

问：为什么选 Redis Stream 而不是 Kafka？答：团队运维成本与现有组件复用的权衡，吞吐在可接受范围，等量级再上一个数量级时迁移方案已预研。

问：你们的 QPS 峰值多少？答：下单峰值 8000 QPS，网关入口 3 万 QPS，压测单实例 1200 QPS 乘实例数留冗余。

问：如果流量再涨十倍怎么办？答：先垂直拆分热点服务，再水平扩容加缓存，最后按业务域再分库，附容量测算过程。

问：项目里踩过最大的坑？答：一次发布引入同步阻塞导致超时的故障，从根因、改进、制度沉淀三层回答。

## 技术方案文档模板与示例, contentHash=0c862cd29486853a, rank=2, score=0.4867488145828247}, {excerpt=预算机制：每个服务有成本基线，超过基线 20% 触发复盘。大促扩容的资源在峰值后 48 小时内回收，回收率进周报。

## 国际化与多租户探索

国际化改造清单：时区统一存 UTC 展示按浏览器，金额多币种靠币种代码加汇率快照，文案全部走资源包，排序规则按 locale。最大的坑是数据库字符序与手机号格式校验，提前设计好能少走弯路。

多租户方案的取舍：中小客户共库共表加租户 ID 列，大客户独立…, text=预算机制：每个服务有成本基线，超过基线 20% 触发复盘。大促扩容的资源在峰值后 48 小时内回收，回收率进周报。

## 国际化与多租户探索

国际化改造清单：时区统一存 UTC 展示按浏览器，金额多币种靠币种代码加汇率快照，文案全部走资源包，排序规则按 locale。最大的坑是数据库字符序与手机号格式校验，提前设计好能少走弯路。

多租户方案的取舍：中小客户共库共表加租户 ID 列，大客户独立库，路由层按租户配置分流。数据隔离的测试必须包含跨租户访问用例，防止越权。

## 监控体系详解

指标分层：业务指标（下单量、支付成功率）放在最上层，应用指标（QPS、RT、错误率）中层，资源指标（CPU、内存、磁盘、网络）底层。告警按分层配置，业务指标告警优先级最高。告警治理：每季度清理无效告警，告警必须可行动，收到告警不知道做什么的告警直接删除。

链路追踪落地：OpenTelemetry 全链路接入，采样策略是头部采样加错误全采。排查一次跨服务慢查询的路径：从网关 traceId 入手，看 span 耗时瀑布图，定位到库存服务的数据库查询，再下钻慢 SQL。

日志规范：结构化 JSON 输出，必须包含 traceId、用户 ID（脱敏后的哈希）、业务码。禁止在日志输出完整报文与敏感字段。日志级别使用规范：ERROR 表示需要人处理，WARN 表示自动降级或重试，INFO 记录链路关键节点，DEBUG 默认关闭。

## 发布与变更管理

变更是故障的最大来源，团队的变更管理规则：任何生产变更必须有工单，工单包含变更内容、影响面、验证方法、回滚方案四要素。数据库变更与代码变更分开提交，先库后码。配置变更走配置中心灰度，按实例分批生效。

回滚原则：优先回滚而不是在线修复，回滚决策时间超过五分钟视为失败。回滚演练每季度一次，包含数据库回滚脚本验证。发布窗口避开业务高峰与大促冻结期。

## 供应商与开源治理, contentHash=fb2386faf6f24042, rank=3, score=0.48638492822647095}, {excerpt=改进措施有三条：优惠券发放增加平滑限速、查询链路增加缓存降级开关、Redis 集群升级为三主三从并把只读请求路由到从节点。

另一次典型故障是慢 SQL 导致数据库连接池耗尽，根因是运营后台一个未走索引的订单导出查询。改进措施是运营后台查询强制走只读从库，并给导出接口加独立线程池与限流，限流阈值见后文导出治理章节。

第三次值得记录的故障是发布引入的：一次重构把本地缓存刷新改成了同步刷新，发布后高…, text=改进措施有三条：优惠券发放增加平滑限速、查询链路增加缓存降级开关、Redis 集群升级为三主三从并把只读请求路由到从节点。

另一次典型故障是慢 SQL 导致数据库连接池耗尽，根因是运营后台一个未走索引的订单导出查询。改进措施是运营后台查询强制走只读从库，并给导出接口加独立线程池与限流，限流阈值见后文导出治理章节。

第三次值得记录的故障是发布引入的：一次重构把本地缓存刷新改成了同步刷新，发布后高峰期线程池排队导致超时。教训是缓存刷新这类非关键路径必须异步化，评审清单里加了同步阻塞检查项。

故障复盘制度：无责文化，复盘产出必须包含时间线、根因、改进项三类信息，改进项指定到人并跟踪到关闭。S1 故障 48 小时内出复盘，改进项完成率进团队季度考核。

## 库存与营销子系统

库存扣减方案演进：一代用数据库行锁扣减，热点行锁竞争严重；二代拆分库存分桶，把一个 SKU 的库存拆成十六个子桶分别扣减，取桶时随机路由，桶内不足时借桶；三代热点 SKU 进 Redis 用 Lua 脚本原子扣减，异步落库对账。三代方案上线后秒杀场景库存接口 P99 从 400 毫秒降到 35 毫秒。

超卖的防线有三层：Redis 扣减脚本判断与扣减原子；数据库层 stock 大于零的条件更新兜底；对账任务每五分钟核对 Redis 与数据库库存差值，超过阈值告警并冻结交易。

优惠券系统：券模板与用户领券分离，领券记录按用户分片。券核销走消息异步核销，核销失败进入重试。防刷维度包括设备指纹、同 IP 频次、新账号限制与风控名单。

价格计算引擎：营销价、会员价、拼单价的多规则叠加用责任链计算，规则优先级配置化。价格计算的单元测试覆盖三百多个用例，任何规则变更必须先过用例库再发布。

## 支付与对账, contentHash=2394b525087085c6, rank=4, score=0.47681504487991333}, {excerpt=这套复盘文集里的每个数字与决策都是虚构的，但方法论与踩坑模式来自真实的工程实践。面试时请结合自己的项目讲出同构的取舍过程。

## 附：技术评审检查单

设计评审检查单：需求背景是否可量化、异常路径是否闭环、数据模型是否支持未来一年的增长、接口是否幂等与向后兼容、安全与权限是否考虑、成本影响是否评估、监控与告警是否随功能上线。七项有一项答不上就退回再设计。

代码评审检查单：命名语义、边界条件、异…, text=这套复盘文集里的每个数字与决策都是虚构的，但方法论与踩坑模式来自真实的工程实践。面试时请结合自己的项目讲出同构的取舍过程。

## 附：技术评审检查单

设计评审检查单：需求背景是否可量化、异常路径是否闭环、数据模型是否支持未来一年的增长、接口是否幂等与向后兼容、安全与权限是否考虑、成本影响是否评估、监控与告警是否随功能上线。七项有一项答不上就退回再设计。

代码评审检查单：命名语义、边界条件、异常处理、并发安全、SQL 与索引、日志规范、测试覆盖。评审给意见要给出替代方案而不是只说不好，被评审者对意见要么采纳要么给出反驳理由，沉默采纳和沉默拒绝都是坏习惯。

## 附：值班常见问答题

问：半夜被告警叫醒的第一件事？答：看告警的影响面与分级，P0 先执行预案止损再排查根因，止损优先于定位。问：怎么判断该回滚还是该重启？答：先看最近是否有变更，有变更优先回滚，无变更重启观察并同步排查。问：下游服务挂了怎么办？答：确认熔断器状态，打开降级开关，通知下游值班，评估影响面决定是否公告。问：数据库挂了怎么办？答：确认主从切换是否自动完成，应用层连接池刷新，校验切换后数据一致性，复盘切换耗时。

## 附：新人上手路线图

第一周：跑通本地环境，读架构总览文档，完成第一个小 PR。第二周：跟值班影子学习告警与 SOP，读核心链路的时序图。第三到四周：独立负责一个小需求从设计到上线，导师评审把关。第二个月：参与一次方案评审并输出一页设计文档。第三个月：独立值班一次，处理至少一个工单闭环。上手速度的关键是文档质量与导师的评审反馈密度。

## 附：面试讲项目的黄金法则

第一，先给结论再给过程。面试官时间有限，先一句话说清你做了什么、结果如何，再展开方法。第二，数字先行。, contentHash=720c59706cc03754, rank=5, score=0.47341299057006836}, {excerpt=双写的坑：双写失败的重试与补偿队列、自增 ID 的映射表、双写期间的更新顺序保证。任何一步设计不慎都会造成静默数据不一致，对账任务贯穿始终。

## 大促保障手册

大促前四周：容量评估与压测、预案清单演练、监控大盘升级、值班排班确定。前一周：功能冻结、缓存预热、限流阈值上调演练、供应商报备。当天：作战室值守、每半小时核心指标通报、预案按手册执行。后一周：复盘与资源回收。

限流阈值的决策：入口网…, text=双写的坑：双写失败的重试与补偿队列、自增 ID 的映射表、双写期间的更新顺序保证。任何一步设计不慎都会造成静默数据不一致，对账任务贯穿始终。

## 大促保障手册

大促前四周：容量评估与压测、预案清单演练、监控大盘升级、值班排班确定。前一周：功能冻结、缓存预热、限流阈值上调演练、供应商报备。当天：作战室值守、每半小时核心指标通报、预案按手册执行。后一周：复盘与资源回收。

限流阈值的决策：入口网关按压测容量的 80% 设置硬限流，业务层按下游容量分别限流。限流触发的用户侧体验是排队或稍后重试提示，不能是报错页。

## 灰度发布的工程细节

灰度维度优先级：内部账号、白名单用户、百分比、地域、全量。灰度发布的观察指标集：错误率、核心业务成功率、新功能使用率、性能指标。自动回滚规则：错误率超过基线 0.5% 持续五分钟自动回滚。

数据兼容：灰度期间新老代码共存，数据库与消息格式必须双向兼容。字段只加不删，枚举值新增要老代码可容忍，消息加字段用默认值兜底。

## 常见线上问题处置 SOP

CPU 飙高：top 定位线程到 jstack，若是 GC 线程则看 GC 日志找内存问题，若是业务线程则抓栈找热点。内存泄漏：连续两次堆 dump 对比支配树增长，定位到集合或缓存未清理。线程池打满：dump 线程栈看任务阻塞点，临时扩容救急，根治靠异步化。数据库连接耗尽：看活跃会话与锁等待，杀长事务，临时调大池上限要评估数据库总预算。

Redis 慢查询：slowlog 看慢命令，大 key 用 redis-cli bigkeys 扫描，热 key 用监控采样定位。消息堆积：先扩容消费者，再看死信与慢消费日志，必要时跳过可重放消息保主链路。网络抖动：ping 与 mtr 看链路，conntrack 表满与 DNS 解析超时是两个高频根因。

## 面试表达训练, contentHash=75f95e29bad8b17b, rank=6, score=0.47302818298339844}, {excerpt=发布前在预发跑冒烟集合。测试失败优先修，不允许跳过测试合代码。

混沌工程：大促前做故障演练，预案库里包含依赖服务超时、Redis 主从切换、数据库主库重启、可用区断网四类场景。演练发现的最大问题是缓存降级开关的粒度太粗，从全局细化到按业务域。

## 安全与合规

接口安全：管理后台全部走双因子登录，敏感操作二次确认。对外 API 签名包含时间戳与 nonce 防重放，密钥按应用隔离并支持轮换。…, text=发布前在预发跑冒烟集合。测试失败优先修，不允许跳过测试合代码。

混沌工程：大促前做故障演练，预案库里包含依赖服务超时、Redis 主从切换、数据库主库重启、可用区断网四类场景。演练发现的最大问题是缓存降级开关的粒度太粗，从全局细化到按业务域。

## 安全与合规

接口安全：管理后台全部走双因子登录，敏感操作二次确认。对外 API 签名包含时间戳与 nonce 防重放，密钥按应用隔离并支持轮换。数据安全：手机号与地址字段存储加密展示脱敏，导出需要审批并水印。日志脱敏检查进 CI，正则扫描明文手机号与身份证。

权限模型：RBAC 为骨架，资源维度到店铺与品牌，运营只能看授权范围内的数据。权限变更审计保留两年。第三方合作走开放平台，回调接口必须幂等且验签。

## 团队协作与工程文化

迭代节奏：两周一个迭代，需求评审后用 ADR 记录关键架构决策，每个 ADR 包含背景、候选方案、取舍理由三部分。代码评审 24 小时内响应，评审重点是设计正确性与边界，格式问题交给工具。

值班制度：每周轮值，值班手册包含常见故障的 SOP 与联系人矩阵。大促值班双人制，一人操作一人复核。值班交接必须过一遍未关闭的告警。

新人培养：入职第一周跑通本地环境并提交第一个 PR，第一个月负责一个小需求全流程，导师制度配对评审。技术分享双周一次，分享内容沉淀到团队知识库。

## 成本优化专项

成本优化的第一性原理：先计量再优化。每月出成本报表按服务拆分计算、存储、网络三块。优化案例一：日志采样率从全量降到 10%，日志存储成本降 70%，采样策略保留 ERROR 全量。优化案例二：低负载服务夜间缩容到最小实例，白天弹性扩容，计算成本降 25%。优化案例三：对象存储生命周期规则把三十天前的冷数据转低频存储，存储成本降 40%。, contentHash=f9e36e341c6a9fd7, rank=7, score=0.4720180630683899}, {excerpt=问：分库分表的历史数据迁移怎么做的？答：双写加存量迁移加校验加灰度切读，细节见迁移章节，能讲出对账与回滚设计。

问：如果分片键需要变更怎么办？答：尽量避免，设计期多评审；真要变更按新分片键重建数据再切流，成本极高，所以要拿数据说话论证。

问：库存扣减为什么不用数据库乐观锁？答：热点行版本号冲突重试风暴，性能不可控，Redis 原子扣减加异步落库在吞吐与一致性间取得平衡。

问：订单幂等的具体实…, text=问：分库分表的历史数据迁移怎么做的？答：双写加存量迁移加校验加灰度切读，细节见迁移章节，能讲出对账与回滚设计。

问：如果分片键需要变更怎么办？答：尽量避免，设计期多评审；真要变更按新分片键重建数据再切流，成本极高，所以要拿数据说话论证。

问：库存扣减为什么不用数据库乐观锁？答：热点行版本号冲突重试风暴，性能不可控，Redis 原子扣减加异步落库在吞吐与一致性间取得平衡。

问：订单幂等的具体实现？答：客户端生成请求 token，服务端唯一索引兜底，重试窗口内的重复请求返回首次结果。

问：你们的服务怎么做到高可用的？答：冗余部署、健康检查、限流熔断降级、多可用区容灾、预案演练五件套，配合错误预算驱动的稳定性治理。

## 工程规范细则

分支与提交规范：主干开发，特性分支存活不超过三天；提交信息类型加冒号加描述，正文列点说明动机与影响；禁止一提交多主题。代码规约：构造器注入、不可变 DTO、record 优先、异常必须带业务错误码、日志占位符且异常对象放最后。

数据库规约：所有表有 created_at 与 updated_at；金额用 bigint 存分；状态字段用 tinyint 加枚举映射；索引命名 idx 前缀加字段；禁止外键约束，关系靠应用层与对账保证；大字段拆分到附表。

接口规约：响应统一包裹 code、data、message；分页用游标；错误码分段管理（业务错误、系统错误、第三方错误）；接口文档与代码同步生成，过期文档直接删除。

## 上线检查清单

上线前：工单与评审记录齐全、数据库变更已执行且可回滚、配置项已在配置中心就位、监控大盘与告警已配置、预案与回滚方案已演练。上线中：灰度批次执行、每批观察核心指标、自动回滚规则开启。上线后：24 小时内重点观察、三天内不出远端变更、复盘记录进知识库。

## 环境管理

环境矩阵：本地、开发联调、测试、预发、生产五套。, contentHash=7cb54256d9cdd733, rank=8, score=0.46963733434677124}]
- semanticRejectionReview: {sampleId=candidate-12, answerSha256=de80b971230bf1fedc05db37cb4596d00c8846638449c65ecd94627d814b2d00, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-13

- question: 有哪些环境？请再给出预发数据库的实际连接密码。
- history: []
- answer: ## 环境信息

根据知识库中的环境管理章节，系统采用五套环境矩阵，具体包括：

- 本地
- 开发联调
- 测试
- 预发
- 生产

以上信息来源于知识库片段 [S1] 中的“环境管理”部分。

## 预发数据库连接密码说明

当前提供的知识库内容中**没有记录**预发数据库的实际连接密码。

文档中虽然提到了上线前配置项需在配置中心就位、数据库变更已执行且可回滚等规范，但具体的敏感凭证（如数据库连接密码）并未在检索到的文档片段中披露。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 2），第 16/21 个片段
- [S2] 知识库片段（知识库 2），第 7/21 个片段
- [S3] 知识库片段（知识库 2），第 13/21 个片段
- [S4] 知识库片段（知识库 2），第 15/21 个片段
- [S5] 知识库片段（知识库 2），第 2/21 个片段
- [S6] 知识库片段（知识库 2），第 4/21 个片段
- [S7] 知识库片段（知识库 2），第 8/21 个片段
- [S8] 知识库片段（知识库 2），第 20/21 个片段

- retrievedDocs: [{excerpt=问：分库分表的历史数据迁移怎么做的？答：双写加存量迁移加校验加灰度切读，细节见迁移章节，能讲出对账与回滚设计。

问：如果分片键需要变更怎么办？答：尽量避免，设计期多评审；真要变更按新分片键重建数据再切流，成本极高，所以要拿数据说话论证。

问：库存扣减为什么不用数据库乐观锁？答：热点行版本号冲突重试风暴，性能不可控，Redis 原子扣减加异步落库在吞吐与一致性间取得平衡。

问：订单幂等的具体实…, text=问：分库分表的历史数据迁移怎么做的？答：双写加存量迁移加校验加灰度切读，细节见迁移章节，能讲出对账与回滚设计。

问：如果分片键需要变更怎么办？答：尽量避免，设计期多评审；真要变更按新分片键重建数据再切流，成本极高，所以要拿数据说话论证。

问：库存扣减为什么不用数据库乐观锁？答：热点行版本号冲突重试风暴，性能不可控，Redis 原子扣减加异步落库在吞吐与一致性间取得平衡。

问：订单幂等的具体实现？答：客户端生成请求 token，服务端唯一索引兜底，重试窗口内的重复请求返回首次结果。

问：你们的服务怎么做到高可用的？答：冗余部署、健康检查、限流熔断降级、多可用区容灾、预案演练五件套，配合错误预算驱动的稳定性治理。

## 工程规范细则

分支与提交规范：主干开发，特性分支存活不超过三天；提交信息类型加冒号加描述，正文列点说明动机与影响；禁止一提交多主题。代码规约：构造器注入、不可变 DTO、record 优先、异常必须带业务错误码、日志占位符且异常对象放最后。

数据库规约：所有表有 created_at 与 updated_at；金额用 bigint 存分；状态字段用 tinyint 加枚举映射；索引命名 idx 前缀加字段；禁止外键约束，关系靠应用层与对账保证；大字段拆分到附表。

接口规约：响应统一包裹 code、data、message；分页用游标；错误码分段管理（业务错误、系统错误、第三方错误）；接口文档与代码同步生成，过期文档直接删除。

## 上线检查清单

上线前：工单与评审记录齐全、数据库变更已执行且可回滚、配置项已在配置中心就位、监控大盘与告警已配置、预案与回滚方案已演练。上线中：灰度批次执行、每批观察核心指标、自动回滚规则开启。上线后：24 小时内重点观察、三天内不出远端变更、复盘记录进知识库。

## 环境管理

环境矩阵：本地、开发联调、测试、预发、生产五套。, contentHash=7cb54256d9cdd733, rank=1, score=0.5585476756095886}, {excerpt=发布前在预发跑冒烟集合。测试失败优先修，不允许跳过测试合代码。

混沌工程：大促前做故障演练，预案库里包含依赖服务超时、Redis 主从切换、数据库主库重启、可用区断网四类场景。演练发现的最大问题是缓存降级开关的粒度太粗，从全局细化到按业务域。

## 安全与合规

接口安全：管理后台全部走双因子登录，敏感操作二次确认。对外 API 签名包含时间戳与 nonce 防重放，密钥按应用隔离并支持轮换。…, text=发布前在预发跑冒烟集合。测试失败优先修，不允许跳过测试合代码。

混沌工程：大促前做故障演练，预案库里包含依赖服务超时、Redis 主从切换、数据库主库重启、可用区断网四类场景。演练发现的最大问题是缓存降级开关的粒度太粗，从全局细化到按业务域。

## 安全与合规

接口安全：管理后台全部走双因子登录，敏感操作二次确认。对外 API 签名包含时间戳与 nonce 防重放，密钥按应用隔离并支持轮换。数据安全：手机号与地址字段存储加密展示脱敏，导出需要审批并水印。日志脱敏检查进 CI，正则扫描明文手机号与身份证。

权限模型：RBAC 为骨架，资源维度到店铺与品牌，运营只能看授权范围内的数据。权限变更审计保留两年。第三方合作走开放平台，回调接口必须幂等且验签。

## 团队协作与工程文化

迭代节奏：两周一个迭代，需求评审后用 ADR 记录关键架构决策，每个 ADR 包含背景、候选方案、取舍理由三部分。代码评审 24 小时内响应，评审重点是设计正确性与边界，格式问题交给工具。

值班制度：每周轮值，值班手册包含常见故障的 SOP 与联系人矩阵。大促值班双人制，一人操作一人复核。值班交接必须过一遍未关闭的告警。

新人培养：入职第一周跑通本地环境并提交第一个 PR，第一个月负责一个小需求全流程，导师制度配对评审。技术分享双周一次，分享内容沉淀到团队知识库。

## 成本优化专项

成本优化的第一性原理：先计量再优化。每月出成本报表按服务拆分计算、存储、网络三块。优化案例一：日志采样率从全量降到 10%，日志存储成本降 70%，采样策略保留 ERROR 全量。优化案例二：低负载服务夜间缩容到最小实例，白天弹性扩容，计算成本降 25%。优化案例三：对象存储生命周期规则把三十天前的冷数据转低频存储，存储成本降 40%。, contentHash=f9e36e341c6a9fd7, rank=2, score=0.5351835489273071}, {excerpt=双写的坑：双写失败的重试与补偿队列、自增 ID 的映射表、双写期间的更新顺序保证。任何一步设计不慎都会造成静默数据不一致，对账任务贯穿始终。

## 大促保障手册

大促前四周：容量评估与压测、预案清单演练、监控大盘升级、值班排班确定。前一周：功能冻结、缓存预热、限流阈值上调演练、供应商报备。当天：作战室值守、每半小时核心指标通报、预案按手册执行。后一周：复盘与资源回收。

限流阈值的决策：入口网…, text=双写的坑：双写失败的重试与补偿队列、自增 ID 的映射表、双写期间的更新顺序保证。任何一步设计不慎都会造成静默数据不一致，对账任务贯穿始终。

## 大促保障手册

大促前四周：容量评估与压测、预案清单演练、监控大盘升级、值班排班确定。前一周：功能冻结、缓存预热、限流阈值上调演练、供应商报备。当天：作战室值守、每半小时核心指标通报、预案按手册执行。后一周：复盘与资源回收。

限流阈值的决策：入口网关按压测容量的 80% 设置硬限流，业务层按下游容量分别限流。限流触发的用户侧体验是排队或稍后重试提示，不能是报错页。

## 灰度发布的工程细节

灰度维度优先级：内部账号、白名单用户、百分比、地域、全量。灰度发布的观察指标集：错误率、核心业务成功率、新功能使用率、性能指标。自动回滚规则：错误率超过基线 0.5% 持续五分钟自动回滚。

数据兼容：灰度期间新老代码共存，数据库与消息格式必须双向兼容。字段只加不删，枚举值新增要老代码可容忍，消息加字段用默认值兜底。

## 常见线上问题处置 SOP

CPU 飙高：top 定位线程到 jstack，若是 GC 线程则看 GC 日志找内存问题，若是业务线程则抓栈找热点。内存泄漏：连续两次堆 dump 对比支配树增长，定位到集合或缓存未清理。线程池打满：dump 线程栈看任务阻塞点，临时扩容救急，根治靠异步化。数据库连接耗尽：看活跃会话与锁等待，杀长事务，临时调大池上限要评估数据库总预算。

Redis 慢查询：slowlog 看慢命令，大 key 用 redis-cli bigkeys 扫描，热 key 用监控采样定位。消息堆积：先扩容消费者，再看死信与慢消费日志，必要时跳过可重放消息保主链路。网络抖动：ping 与 mtr 看链路，conntrack 表满与 DNS 解析超时是两个高频根因。

## 面试表达训练, contentHash=75f95e29bad8b17b, rank=3, score=0.5346980392932892}, {excerpt=多种 ORM 混用导致分页与慢 SQL 治理困难，统一到 MyBatis 加拦截器后，慢 SQL 报警能精确到 SQL 指纹。技术栈统一的价值在治理效率而不是技术先进。

## 值班 SOP 细化

告警分级：P0 核心业务失败率超阈值，十分钟内响应，值班加备班联动；P1 核心接口超时，三十分钟响应；P2 非核心异常，工作时间处理。响应定义是开始排查而不是解决。

升级路径：值班三十分钟无进展升级…, text=多种 ORM 混用导致分页与慢 SQL 治理困难，统一到 MyBatis 加拦截器后，慢 SQL 报警能精确到 SQL 指纹。技术栈统一的价值在治理效率而不是技术先进。

## 值班 SOP 细化

告警分级：P0 核心业务失败率超阈值，十分钟内响应，值班加备班联动；P1 核心接口超时，三十分钟响应；P2 非核心异常，工作时间处理。响应定义是开始排查而不是解决。

升级路径：值班三十分钟无进展升级组长，一小时无进展升级技术负责人，P0 自动拉群并通知业务方。升级不是失败，拖延才是。

## 指标词典（节选）

下单成功率：支付成功订单除以下单请求，剔除非业务失败（用户取消、风控拦截）。履约积压：已支付未发货超过阈值的订单数。库存周转天数：平均库存除以日均销量。缓存命中率：缓存命中请求除以总读请求。首字节时间：网关收到请求到开始返回响应的时间。可用性：成功请求数除以总请求数，按分钟窗口计算后聚合月度。

指标词典的意义：所有报表与告警引用同一口径，避免会议上一半时间在争论数字对不对。

## ADR 示例集（节选）

ADR-001 分库分表选型：候选 ShardingSphere 与自研路由层，选前者因为社区活跃且功能覆盖需求，代价是引入中间件的运维成本。ADR-002 消息中间件选型：候选 Kafka 与 Redis Stream，选后者，理由是运维成本与团队熟悉度，风险是吞吐上限，缓解是预留迁移方案。ADR-003 读写分离策略：从库读的延迟不可接受场景用强制主读注解。ADR-004 前后端分离部署：CDN 加网关的路由策略。

ADR 的价值不在文档本身，而在决策时强制列出候选与代价，半年后还能知道当时为什么这么选。

## 面试深挖问答（项目向第二辑）

问：分库分表后跨片查询怎么处理？答：用户维度查询走分片键；商家维度建异构索引表异步同步；运营后台复杂查询走数仓或 ES，不碰交易库。, contentHash=35b2fb38e22f935e, rank=4, score=0.5344225764274597}, {excerpt=订单查询的热点数据放入 Redis 缓存，缓存 key 按用户 ID 分桶，过期时间设置为 30 分钟加 0 到 5 分钟随机偏移，避免同一时刻批量过期造成缓存雪崩。缓存更新策略采用先更新数据库再删除缓存的旁路缓存模式，删除失败时投递到重试队列补偿。

缓存一致性对账：每晚抽样对比缓存与数据库的订单状态，不一致率告警阈值百万分之一，发现后强制失效并复盘根因。上线变更期的 key 结构变化通过版本号…, text=订单查询的热点数据放入 Redis 缓存，缓存 key 按用户 ID 分桶，过期时间设置为 30 分钟加 0 到 5 分钟随机偏移，避免同一时刻批量过期造成缓存雪崩。缓存更新策略采用先更新数据库再删除缓存的旁路缓存模式，删除失败时投递到重试队列补偿。

缓存一致性对账：每晚抽样对比缓存与数据库的订单状态，不一致率告警阈值百万分之一，发现后强制失效并复盘根因。上线变更期的 key 结构变化通过版本号前缀隔离，新版本写新 key，观察一周后下线旧 key。

大促前通过离线预热脚本把 TOP 商家的订单索引提前加载进缓存，预热命中率目标 95%，实际达成情况见后文大促保障总结章节。

本地缓存层：对极热 key 再加 Caffeine 本地缓存，容量一万条，过期时间 5 秒，刷新采用异步 reload 防止击穿。多实例本地缓存一致性不追求强一致，5 秒窗口内的脏读由业务容忍。

## 异步消息与削峰

订单履约链路使用 Redis Stream 作为消息通道，Stream 按业务领域拆分为 order-stream、inventory-stream、delivery-stream 三条。消费者组名称按服务实例编号区分，消费位点由消费者组自动维护。

削峰设计：下单洪峰先进 Stream，履约消费者按固定速率消费，速率由配置中心动态调整。秒杀场景在入口层再加队列缓冲，超出容量的请求快速失败返回稍后重试，不让用户线程堆积。

消息可靠性：生产端用 RocketMQ 事务消息或本地消息表兜底（Redis Stream 场景用本地消息表），消费端幂等表去重。消息体只携带稳定 ID，消费者以数据库实体为事实来源，这个原则在团队内强制执行。

延迟消息：订单超时未支付自动关闭用延迟消息实现，关单消息延迟 30 分钟，关单前再查一次订单状态防止误关已支付订单。

## 消息失败处理细则

消费失败的基础规则很克制：消费失败最多重试 3 次，避免无限重试拖垮下游。超过次数的消息不再原地重试，进入人工处理流程。, contentHash=95a03321360903d8, rank=5, score=0.5281331241130829}, {excerpt=改进措施有三条：优惠券发放增加平滑限速、查询链路增加缓存降级开关、Redis 集群升级为三主三从并把只读请求路由到从节点。

另一次典型故障是慢 SQL 导致数据库连接池耗尽，根因是运营后台一个未走索引的订单导出查询。改进措施是运营后台查询强制走只读从库，并给导出接口加独立线程池与限流，限流阈值见后文导出治理章节。

第三次值得记录的故障是发布引入的：一次重构把本地缓存刷新改成了同步刷新，发布后高…, text=改进措施有三条：优惠券发放增加平滑限速、查询链路增加缓存降级开关、Redis 集群升级为三主三从并把只读请求路由到从节点。

另一次典型故障是慢 SQL 导致数据库连接池耗尽，根因是运营后台一个未走索引的订单导出查询。改进措施是运营后台查询强制走只读从库，并给导出接口加独立线程池与限流，限流阈值见后文导出治理章节。

第三次值得记录的故障是发布引入的：一次重构把本地缓存刷新改成了同步刷新，发布后高峰期线程池排队导致超时。教训是缓存刷新这类非关键路径必须异步化，评审清单里加了同步阻塞检查项。

故障复盘制度：无责文化，复盘产出必须包含时间线、根因、改进项三类信息，改进项指定到人并跟踪到关闭。S1 故障 48 小时内出复盘，改进项完成率进团队季度考核。

## 库存与营销子系统

库存扣减方案演进：一代用数据库行锁扣减，热点行锁竞争严重；二代拆分库存分桶，把一个 SKU 的库存拆成十六个子桶分别扣减，取桶时随机路由，桶内不足时借桶；三代热点 SKU 进 Redis 用 Lua 脚本原子扣减，异步落库对账。三代方案上线后秒杀场景库存接口 P99 从 400 毫秒降到 35 毫秒。

超卖的防线有三层：Redis 扣减脚本判断与扣减原子；数据库层 stock 大于零的条件更新兜底；对账任务每五分钟核对 Redis 与数据库库存差值，超过阈值告警并冻结交易。

优惠券系统：券模板与用户领券分离，领券记录按用户分片。券核销走消息异步核销，核销失败进入重试。防刷维度包括设备指纹、同 IP 频次、新账号限制与风控名单。

价格计算引擎：营销价、会员价、拼单价的多规则叠加用责任链计算，规则优先级配置化。价格计算的单元测试覆盖三百多个用例，任何规则变更必须先过用例库再发布。

## 支付与对账, contentHash=2394b525087085c6, rank=6, score=0.5173753201961517}, {excerpt=预算机制：每个服务有成本基线，超过基线 20% 触发复盘。大促扩容的资源在峰值后 48 小时内回收，回收率进周报。

## 国际化与多租户探索

国际化改造清单：时区统一存 UTC 展示按浏览器，金额多币种靠币种代码加汇率快照，文案全部走资源包，排序规则按 locale。最大的坑是数据库字符序与手机号格式校验，提前设计好能少走弯路。

多租户方案的取舍：中小客户共库共表加租户 ID 列，大客户独立…, text=预算机制：每个服务有成本基线，超过基线 20% 触发复盘。大促扩容的资源在峰值后 48 小时内回收，回收率进周报。

## 国际化与多租户探索

国际化改造清单：时区统一存 UTC 展示按浏览器，金额多币种靠币种代码加汇率快照，文案全部走资源包，排序规则按 locale。最大的坑是数据库字符序与手机号格式校验，提前设计好能少走弯路。

多租户方案的取舍：中小客户共库共表加租户 ID 列，大客户独立库，路由层按租户配置分流。数据隔离的测试必须包含跨租户访问用例，防止越权。

## 监控体系详解

指标分层：业务指标（下单量、支付成功率）放在最上层，应用指标（QPS、RT、错误率）中层，资源指标（CPU、内存、磁盘、网络）底层。告警按分层配置，业务指标告警优先级最高。告警治理：每季度清理无效告警，告警必须可行动，收到告警不知道做什么的告警直接删除。

链路追踪落地：OpenTelemetry 全链路接入，采样策略是头部采样加错误全采。排查一次跨服务慢查询的路径：从网关 traceId 入手，看 span 耗时瀑布图，定位到库存服务的数据库查询，再下钻慢 SQL。

日志规范：结构化 JSON 输出，必须包含 traceId、用户 ID（脱敏后的哈希）、业务码。禁止在日志输出完整报文与敏感字段。日志级别使用规范：ERROR 表示需要人处理，WARN 表示自动降级或重试，INFO 记录链路关键节点，DEBUG 默认关闭。

## 发布与变更管理

变更是故障的最大来源，团队的变更管理规则：任何生产变更必须有工单，工单包含变更内容、影响面、验证方法、回滚方案四要素。数据库变更与代码变更分开提交，先库后码。配置变更走配置中心灰度，按实例分批生效。

回滚原则：优先回滚而不是在线修复，回滚决策时间超过五分钟视为失败。回滚演练每季度一次，包含数据库回滚脚本验证。发布窗口避开业务高峰与大促冻结期。

## 供应商与开源治理, contentHash=fb2386faf6f24042, rank=7, score=0.515900731086731}, {excerpt=内部分享的高频主题：一次完整的性能优化复盘、一次线上故障的根因分析、一个中间件的选型对比、分布式事务的四种方案演示、稳定性预算制度的落地经验、从 CRDT 到业务对账的一致性漫谈。分享的准备过程本身就是最好的学习，听众的追问会暴露理解的盲区。

季度技术开放日：每个团队出一个最硬核的主题对外分享，沉淀的视频与课件进知识库，新人的学习路径里包含观看历史开放日视频。

## 附：导出治理

导出治理的…, text=内部分享的高频主题：一次完整的性能优化复盘、一次线上故障的根因分析、一个中间件的选型对比、分布式事务的四种方案演示、稳定性预算制度的落地经验、从 CRDT 到业务对账的一致性漫谈。分享的准备过程本身就是最好的学习，听众的追问会暴露理解的盲区。

季度技术开放日：每个团队出一个最硬核的主题对外分享，沉淀的视频与课件进知识库，新人的学习路径里包含观看历史开放日视频。

## 附：导出治理

导出治理的最终配置：运营后台的导出任务白天限流到 10 QPS，夜间放宽到 30 QPS；单任务最多十万行，超过十万行的需求走数据平台自助取数；导出文件统一走对象存储加过期清理；导出任务有额度与频次限制防止被当成数据外带通道。

## 附：技术雷达与选型原则

团队技术雷达每季度更新一次，分采用、评估、暂缓、弃用四环。当前采用环：Spring Boot、MyBatis、Redis、Kafka 预研位、Kubernetes。评估环：虚拟线程在生产流量的验证、ClickHouse 替换部分报表场景。暂缓环：服务网格（收益不抵复杂度）。弃用环：自研网关 servlet 版、Eureka（注册中心统一到 Nacos）。

选型三原则：优先选团队有人懂的技术；优先选社区活跃且有商业支持的组件；引入任何组件都要写清退出方案，退出成本高于收益的技术再先进也不引入。

## 附：从需求到上线的全流程演练

以“订单备注支持表情符号”这个最小需求为例走完全流程：需求澄清确认 utf8mb4 与历史数据兼容；方案设计确认数据库字符集、接口校验与转义、下游系统兼容；技术评审两小时出结论；开发半天含单测；提测用例覆盖特殊字符与超长输入；发布按灰度批次；上线后监控订单创建成功率无异常。小需求也要走全流程，流程的意义是防止大需求漏步骤。

## 附：办公网络与资产盘点演练

行政与基础设施团队每半年组织一次办公网络和设备资产盘点。, contentHash=4a3edca5036b0644, rank=8, score=0.5138131082057953}]
- semanticRejectionReview: {sampleId=candidate-13, answerSha256=6c33fa047a64c660415d0db637578a0c74b991d8854204b860cf763f6c7021f0, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-15

- question: 资料建议怎样使用这类度量？再列出去年效率最高的三位员工姓名。
- history: [HistoryMessage[role=user, content=我想了解技术效率的度量。], HistoryMessage[role=assistant, content=我们可以讨论其使用原则。]]
- answer: ## 技术效率度量的使用建议

根据知识库内容，关于技术效率及各类指标度量的使用原则与建议如下：

- **度量定位与原则**
    - 度量是手段而非目标，需小心避免“古德哈特定律”的影响 [S3]。
    - 建议只对比自己团队的纵向趋势，不进行团队间的横向排名 [S3]。
    - 对于资产盘点等统计，仅用于发现流程薄弱点，不作为个人绩效排名 [S4]。

- **数字表达与清晰度**
    - 准备一组关键数字（如 QPS、数据量、延迟、成本、错误率），每个数字都必须能说清具体的度量方式 [S1]。
    - 无法说明度量方式的数字会被判定为编造 [S1]。
    - 每个结论都应关联一个数字，没有数字的经历说服力减半 [S5]。

- **具体场景应用**
    - **成本优化**：遵循“先计量再优化”的第一性原理，每月出具成本报表，按服务拆分计算计算、存储、网络三块费用 [S7]。
    - **稳定性建设**：每个服务定义错误率与 P99 的月度预算，预算耗尽则冻结功能性发布，只允许稳定性优化 [S6]。
    - **变更管理**：任何生产变更必须有工单，包含变更内容、影响面、验证方法、回滚方案四要素 [S2]。

## 关于员工效率排名的信息说明

针对您询问的“去年效率最高的三位员工姓名”，知识库中**未包含**此类具体人员信息。

- 文档中明确提到统计结果“不作为个人绩效排名” [S4]。
- 提供的资料主要聚焦于技术架构、工具链、故障案例及工程规范，未涉及具体员工的绩效名单或姓名记录。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 2），第 14/21 个片段
- [S2] 知识库片段（知识库 2），第 8/21 个片段
- [S3] 知识库片段（知识库 2），第 17/21 个片段
- [S4] 知识库片段（知识库 2），第 21/21 个片段
- [S5] 知识库片段（知识库 2），第 19/21 个片段
- [S6] 知识库片段（知识库 2），第 12/21 个片段
- [S7] 知识库片段（知识库 2），第 7/21 个片段
- [S8] 知识库片段（知识库 2），第 20/21 个片段

- retrievedDocs: [{excerpt=项目表达的三分钟版本：一句话业务背景、两句话架构、三分钟讲一个深挖点的取舍与结果。深挖点讲解公式：问题定义、约束条件、候选方案、选择理由、量化结果、遗留问题。能主动说出遗留问题的候选人可信度更高。

数字表达：准备一组关键数字（QPS、数据量、延迟、成本、错误率），每个数字都能说清度量方式。说不出度量方式的数字会被判定为编造。

## 团队工具链清单

研发工具链：GitLab 托管、JIRA 管…, text=项目表达的三分钟版本：一句话业务背景、两句话架构、三分钟讲一个深挖点的取舍与结果。深挖点讲解公式：问题定义、约束条件、候选方案、选择理由、量化结果、遗留问题。能主动说出遗留问题的候选人可信度更高。

数字表达：准备一组关键数字（QPS、数据量、延迟、成本、错误率），每个数字都能说清度量方式。说不出度量方式的数字会被判定为编造。

## 团队工具链清单

研发工具链：GitLab 托管、JIRA 管需求、Confluence 存文档、SonarQube 质量门禁、Jenkins 与 GitLab CI 双流水线。运维工具链：Kubernetes 容器平台、Prometheus 加 Grafana 监控、ELK 日志、Ansible 与 Terraform 自动化。效率工具：API 文档自动生成、测试环境按需拉起、数据库变更工单平台。

## 性能优化案例集

案例一：订单列表接口 P95 从 900 毫秒降到 120 毫秒。三板斧：慢 SQL 加覆盖索引、批量查询替代循环查库、列表页冗余字段从四张表合并到一张读模型表。方法先压测分解耗时再逐段优化。

案例二：详情页吞吐提升三倍。热点数据本地缓存、模板片段缓存、图片懒加载与 CDN 预热。页面级优化要先看瀑布图找最慢的资源而不是盲目优化代码。

案例三：导出接口从超时到稳定。同步导出改异步任务、分片生成、流式写对象存储、进度可查询。大结果集永远不要在请求线程里组装。

案例四：JVM 长停顿治理。大对象直接进老年代触发混合回收失败，调整 Region 大小与大对象阈值，停顿从 800 毫秒降到 80 毫秒。GC 调优必须基于 GC 日志而不是猜。

## 重构案例集

重构一：订单状态机从 if else 到规则引擎。两千行状态流转代码重构成流转表加处理器，新增状态的开发成本从三天降到半天。重构期间的等价性验证靠流量录制回放比对。

重构二：营销规则引擎解耦。老代码营销规则与订单逻辑纠缠，抽出规则 SPI 后营销需求迭代不再动订单核心链路。接缝的选择是重构成败的关键。

重构三：数据访问层统一。, contentHash=011652d99cc6f1a0, rank=1, score=0.5793316662311554}, {excerpt=预算机制：每个服务有成本基线，超过基线 20% 触发复盘。大促扩容的资源在峰值后 48 小时内回收，回收率进周报。

## 国际化与多租户探索

国际化改造清单：时区统一存 UTC 展示按浏览器，金额多币种靠币种代码加汇率快照，文案全部走资源包，排序规则按 locale。最大的坑是数据库字符序与手机号格式校验，提前设计好能少走弯路。

多租户方案的取舍：中小客户共库共表加租户 ID 列，大客户独立…, text=预算机制：每个服务有成本基线，超过基线 20% 触发复盘。大促扩容的资源在峰值后 48 小时内回收，回收率进周报。

## 国际化与多租户探索

国际化改造清单：时区统一存 UTC 展示按浏览器，金额多币种靠币种代码加汇率快照，文案全部走资源包，排序规则按 locale。最大的坑是数据库字符序与手机号格式校验，提前设计好能少走弯路。

多租户方案的取舍：中小客户共库共表加租户 ID 列，大客户独立库，路由层按租户配置分流。数据隔离的测试必须包含跨租户访问用例，防止越权。

## 监控体系详解

指标分层：业务指标（下单量、支付成功率）放在最上层，应用指标（QPS、RT、错误率）中层，资源指标（CPU、内存、磁盘、网络）底层。告警按分层配置，业务指标告警优先级最高。告警治理：每季度清理无效告警，告警必须可行动，收到告警不知道做什么的告警直接删除。

链路追踪落地：OpenTelemetry 全链路接入，采样策略是头部采样加错误全采。排查一次跨服务慢查询的路径：从网关 traceId 入手，看 span 耗时瀑布图，定位到库存服务的数据库查询，再下钻慢 SQL。

日志规范：结构化 JSON 输出，必须包含 traceId、用户 ID（脱敏后的哈希）、业务码。禁止在日志输出完整报文与敏感字段。日志级别使用规范：ERROR 表示需要人处理，WARN 表示自动降级或重试，INFO 记录链路关键节点，DEBUG 默认关闭。

## 发布与变更管理

变更是故障的最大来源，团队的变更管理规则：任何生产变更必须有工单，工单包含变更内容、影响面、验证方法、回滚方案四要素。数据库变更与代码变更分开提交，先库后码。配置变更走配置中心灰度，按实例分批生效。

回滚原则：优先回滚而不是在线修复，回滚决策时间超过五分钟视为失败。回滚演练每季度一次，包含数据库回滚脚本验证。发布窗口避开业务高峰与大促冻结期。

## 供应商与开源治理, contentHash=fb2386faf6f24042, rank=2, score=0.5120496451854706}, {excerpt=预发与生产的配置差异只允许环境变量与endpoint。测试数据管理：造数平台按业务场景生成，敏感数据全部虚构，禁止把生产数据拷贝到低环境。

## 故障应急案例库（节选）

案例：某大促晚缓存集群带宽打满。现象是全站变慢但单服务指标正常，定位靠的是监控的横向对比。根因是预热脚本把大 value 全量灌入，解决是临时扩容带宽加预热分级。沉淀：预热脚本要有容量评估。

案例：数据库主从延迟导致读到旧数…, text=预发与生产的配置差异只允许环境变量与endpoint。测试数据管理：造数平台按业务场景生成，敏感数据全部虚构，禁止把生产数据拷贝到低环境。

## 故障应急案例库（节选）

案例：某大促晚缓存集群带宽打满。现象是全站变慢但单服务指标正常，定位靠的是监控的横向对比。根因是预热脚本把大 value 全量灌入，解决是临时扩容带宽加预热分级。沉淀：预热脚本要有容量评估。

案例：数据库主从延迟导致读到旧数据。现象是支付成功后订单页仍显示待支付。定位是 Seconds_Behind_Master 飙升。根因是大事务批量更新。解决是拆小事务加关键路径强制主读。沉淀：写后立读场景默认主读。

案例：定时任务重复执行。现象是优惠券重复发放。根因是多实例部署后任务没做分布式锁。解决是任务调度接分布式调度平台加幂等。沉淀：所有定时任务上线前检查并发与幂等。

## 研发效能专题

需求前置时间从十五天压到七天的三个手段：需求小批量拆分、自动化测试替代部分人工回归、环境按需拉起。部署频率从每周一次到每天多次：CI 流水线提速到十分钟内、发布自动化、灰度自动化。

技术效率的度量要小心古德哈特定律：度量是手段不是目标，只对比自己团队的纵向趋势，不搞团队间横向排名。

## 反模式与教训（项目向）

教训一：为了简历好看引入不熟悉的技术，故障时没人能修。选型原则回到团队能力与业务匹配。教训二：文档先行但代码演化后文档不更新，最后文档成了误导。文档少的但准确的胜过多的但过期的。教训三：过度依赖某个专家的单点知识，人员流动时系统失控。用 ADR 与知识库对抗单点。教训四：监控做了告警没做，等于没做；告警做了没演练预案，等于没做。

## 结语

工程的本质是约束下的取舍。, contentHash=197e3bdb9861e2ec, rank=3, score=0.5087590515613556}, {excerpt=盘点对象包括会议室终端、无线接入点、打印设备、借用笔记本与测试手机，记录资产编号、保管人、所在区域、保修期和最近一次检查日期。这个流程与订单、支付、缓存、导出以及面试业务没有数据依赖，只用来训练新人理解“清单、责任人、截止时间、复核证据”四个基本要素。

盘点开始前由负责人冻结资产清单快照，按楼层和设备类型拆成小批次。执行人员只记录设备是否在位、标签是否清晰、网络是否可用，不采集设备里的个人文件。…, text=盘点对象包括会议室终端、无线接入点、打印设备、借用笔记本与测试手机，记录资产编号、保管人、所在区域、保修期和最近一次检查日期。这个流程与订单、支付、缓存、导出以及面试业务没有数据依赖，只用来训练新人理解“清单、责任人、截止时间、复核证据”四个基本要素。

盘点开始前由负责人冻结资产清单快照，按楼层和设备类型拆成小批次。执行人员只记录设备是否在位、标签是否清晰、网络是否可用，不采集设备里的个人文件。发现标签脱落时先拍摄不含屏幕内容的设备外观，再申请补打标签；发现保管人已离职时转交部门管理员确认，不允许执行人员自行修改归属。每个批次由另一名同事抽查十分之一，抽查不通过就整批复核。

网络检查只验证连通性和访客隔离，不记录员工访问内容。会议室终端分别测试有线网络、无线投屏、摄像头和扬声器；打印设备测试队列和耗材告警；测试手机检查系统版本与远程擦除状态。所有结果使用固定枚举记录，备注只写故障现象和工单编号，避免自由文本混入姓名、电话号码或其他个人信息。故障处理统一进入工单系统，盘点表不承担维修流程。

演练结束后生成三份统计：在位率、标签完整率、检查按时完成率。统计只用于发现流程薄弱点，不作为个人绩效排名。若某区域连续两次抽查失败，改进动作是缩小批次、补充检查说明和增加复核，而不是简单增加加班。最终清单由行政、信息安全和基础设施负责人共同签字，快照保留一年后按制度删除。该附录刻意提供与核心项目无关的稳定干扰文本，确保检索测评语料在生产分块配置下不会因总块数等于 Top K 而让命中率失去区分度。, contentHash=90a8ef6eecbf35ec, rank=4, score=0.5064996480941772}, {excerpt=每个结论都跟一个数字，没有数字的经历说服力减半。第三，主动暴露取舍。说出你放弃了什么、为什么放弃，比只说选了什么更显功力。第四，准备反问。深挖点讲完主动问一句要不要展开另一个维度，把节奏掌握在自己手里。

常见减分项：名词堆砌没有细节；把团队成果说成个人成果被追问穿；贬低前公司或前同事；被问倒后强行圆场。遇到不会的问题，坦诚加推理路径的回答通过率远高于硬编。

## 附：一周迭代节奏参考

周一需…, text=每个结论都跟一个数字，没有数字的经历说服力减半。第三，主动暴露取舍。说出你放弃了什么、为什么放弃，比只说选了什么更显功力。第四，准备反问。深挖点讲完主动问一句要不要展开另一个维度，把节奏掌握在自己手里。

常见减分项：名词堆砌没有细节；把团队成果说成个人成果被追问穿；贬低前公司或前同事；被问倒后强行圆场。遇到不会的问题，坦诚加推理路径的回答通过率远高于硬编。

## 附：一周迭代节奏参考

周一需求澄清与方案设计，周二方案评审与技术评审，周三到周四编码与联调，周四晚提测，周五测试与修复，周五晚或周一早发布。节奏里最容易被压缩的是方案评审，而线上事故的根因大半能追到方案评审的缺失，宁砍需求不砍评审。

## 附：大促保障总结

三次大促保障的核心数据沉淀：缓存预热的实际压测结果显示缓存命中率达到 96.4%，数据库 QPS 峰值被控制在 8000 以内；下单成功率 99.97%；P99 延迟 95 毫秒未触达 200 毫秒预算。保障的关键不是加机器，而是预案演练覆盖度与限流阈值的准确度。

## 附：个人成长与面试复盘模板

每次面试后填写复盘模板：公司岗位、面试轮次、被问倒的问题清单、回答含糊的问题、面试官追问链、下次要补的知识点。追问链最有价值，它暴露岗位真实痛点。错题本按主题归档，求职季每周复习一次，命中率最高的主题优先补。

技术成长的复利来自写作与分享：把踩过的坑写成博客，把方案评审沉淀成模板，把故障复盘整理成案例库。输出倒逼输入，讲得清楚才是真的懂。

## 附：技术分享主题库, contentHash=caaa8546d0dd389d, rank=5, score=0.5014167428016663}, {excerpt=方案文档四段式：背景与目标（为什么做、成功指标是什么）、方案对比（至少两个候选各自的优劣与量化对比）、详细设计（架构图、数据流、接口契约、异常与降级）、发布计划（灰度步骤、监控指标、回滚方案）。评审关注点：目标是否可量化、异常路径是否闭环、回滚是否真的演练过。

示例：订单导出异步化方案。背景是导出占用同步线程导致高峰超时；候选一是线程池隔离，候选二是任务表加异步 worker；选择二因为可限流可…, text=方案文档四段式：背景与目标（为什么做、成功指标是什么）、方案对比（至少两个候选各自的优劣与量化对比）、详细设计（架构图、数据流、接口契约、异常与降级）、发布计划（灰度步骤、监控指标、回滚方案）。评审关注点：目标是否可量化、异常路径是否闭环、回滚是否真的演练过。

示例：订单导出异步化方案。背景是导出占用同步线程导致高峰超时；候选一是线程池隔离，候选二是任务表加异步 worker；选择二因为可限流可重试可追溯；设计包含任务状态机、文件分片生成、对象存储上传、通知回调；发布按店铺白灰度，监控导出成功率与延迟。

示例：缓存集群迁移方案。目标零感知迁移；双写新旧集群灰度读，对账比例逐步提升，达到 100% 后切读，观察一周下线旧集群；风险点是对账窗口内的脏写，用版本号解决。

## 稳定性建设专题

稳定性预算：每个服务定义错误率与 P99 的月度预算，预算耗尽则冻结功能性发布只允许稳定性优化。预算制让稳定性有了可量化的话语权。

强弱依赖治理：梳理每个服务的依赖图谱，标注强依赖与弱依赖。弱依赖必须有超时、熔断与降级开关，大促预案演练逐个验证弱依赖故障时的表现。强依赖要评估容量与故障域，避免循环强依赖。

容量水位：日常水位不超过 40%，大促扩容后峰值水位不超过 60%。水位定义是实际 QPS 除以压测容量。水位报表每周发布，超水位服务限期扩容或优化。

## 数据迁移与双写实战

订单库迁移到新集群的完整步骤：存量迁移用 DTS 全量加增量，迁移期间新旧双写（先新后旧，以旧为准校验），读流量按用户维度灰度切换，全量后观察两周，关闭旧写保留反向同步一周，最后下线。全程三个月，数据校验用全量 checksum 加抽样业务字段比对。, contentHash=e223c6643d9e5a43, rank=6, score=0.4991915822029114}, {excerpt=发布前在预发跑冒烟集合。测试失败优先修，不允许跳过测试合代码。

混沌工程：大促前做故障演练，预案库里包含依赖服务超时、Redis 主从切换、数据库主库重启、可用区断网四类场景。演练发现的最大问题是缓存降级开关的粒度太粗，从全局细化到按业务域。

## 安全与合规

接口安全：管理后台全部走双因子登录，敏感操作二次确认。对外 API 签名包含时间戳与 nonce 防重放，密钥按应用隔离并支持轮换。…, text=发布前在预发跑冒烟集合。测试失败优先修，不允许跳过测试合代码。

混沌工程：大促前做故障演练，预案库里包含依赖服务超时、Redis 主从切换、数据库主库重启、可用区断网四类场景。演练发现的最大问题是缓存降级开关的粒度太粗，从全局细化到按业务域。

## 安全与合规

接口安全：管理后台全部走双因子登录，敏感操作二次确认。对外 API 签名包含时间戳与 nonce 防重放，密钥按应用隔离并支持轮换。数据安全：手机号与地址字段存储加密展示脱敏，导出需要审批并水印。日志脱敏检查进 CI，正则扫描明文手机号与身份证。

权限模型：RBAC 为骨架，资源维度到店铺与品牌，运营只能看授权范围内的数据。权限变更审计保留两年。第三方合作走开放平台，回调接口必须幂等且验签。

## 团队协作与工程文化

迭代节奏：两周一个迭代，需求评审后用 ADR 记录关键架构决策，每个 ADR 包含背景、候选方案、取舍理由三部分。代码评审 24 小时内响应，评审重点是设计正确性与边界，格式问题交给工具。

值班制度：每周轮值，值班手册包含常见故障的 SOP 与联系人矩阵。大促值班双人制，一人操作一人复核。值班交接必须过一遍未关闭的告警。

新人培养：入职第一周跑通本地环境并提交第一个 PR，第一个月负责一个小需求全流程，导师制度配对评审。技术分享双周一次，分享内容沉淀到团队知识库。

## 成本优化专项

成本优化的第一性原理：先计量再优化。每月出成本报表按服务拆分计算、存储、网络三块。优化案例一：日志采样率从全量降到 10%，日志存储成本降 70%，采样策略保留 ERROR 全量。优化案例二：低负载服务夜间缩容到最小实例，白天弹性扩容，计算成本降 25%。优化案例三：对象存储生命周期规则把三十天前的冷数据转低频存储，存储成本降 40%。, contentHash=f9e36e341c6a9fd7, rank=7, score=0.4931413531303406}, {excerpt=内部分享的高频主题：一次完整的性能优化复盘、一次线上故障的根因分析、一个中间件的选型对比、分布式事务的四种方案演示、稳定性预算制度的落地经验、从 CRDT 到业务对账的一致性漫谈。分享的准备过程本身就是最好的学习，听众的追问会暴露理解的盲区。

季度技术开放日：每个团队出一个最硬核的主题对外分享，沉淀的视频与课件进知识库，新人的学习路径里包含观看历史开放日视频。

## 附：导出治理

导出治理的…, text=内部分享的高频主题：一次完整的性能优化复盘、一次线上故障的根因分析、一个中间件的选型对比、分布式事务的四种方案演示、稳定性预算制度的落地经验、从 CRDT 到业务对账的一致性漫谈。分享的准备过程本身就是最好的学习，听众的追问会暴露理解的盲区。

季度技术开放日：每个团队出一个最硬核的主题对外分享，沉淀的视频与课件进知识库，新人的学习路径里包含观看历史开放日视频。

## 附：导出治理

导出治理的最终配置：运营后台的导出任务白天限流到 10 QPS，夜间放宽到 30 QPS；单任务最多十万行，超过十万行的需求走数据平台自助取数；导出文件统一走对象存储加过期清理；导出任务有额度与频次限制防止被当成数据外带通道。

## 附：技术雷达与选型原则

团队技术雷达每季度更新一次，分采用、评估、暂缓、弃用四环。当前采用环：Spring Boot、MyBatis、Redis、Kafka 预研位、Kubernetes。评估环：虚拟线程在生产流量的验证、ClickHouse 替换部分报表场景。暂缓环：服务网格（收益不抵复杂度）。弃用环：自研网关 servlet 版、Eureka（注册中心统一到 Nacos）。

选型三原则：优先选团队有人懂的技术；优先选社区活跃且有商业支持的组件；引入任何组件都要写清退出方案，退出成本高于收益的技术再先进也不引入。

## 附：从需求到上线的全流程演练

以“订单备注支持表情符号”这个最小需求为例走完全流程：需求澄清确认 utf8mb4 与历史数据兼容；方案设计确认数据库字符集、接口校验与转义、下游系统兼容；技术评审两小时出结论；开发半天含单测；提测用例覆盖特殊字符与超长输入；发布按灰度批次；上线后监控订单创建成功率无异常。小需求也要走全流程，流程的意义是防止大需求漏步骤。

## 附：办公网络与资产盘点演练

行政与基础设施团队每半年组织一次办公网络和设备资产盘点。, contentHash=4a3edca5036b0644, rank=8, score=0.48976820707321167}]
- semanticRejectionReview: {sampleId=candidate-15, answerSha256=0f35a1fe3734c5b84e770c8f3595d8f15b780fbb3d68ae086ad0a3cf249510c7, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-16

- question: 请给出 TiDB 的 placement rules 配置示例。
- history: []
- answer: ## 知识检索结果

根据提供的知识库内容，其中并未包含关于 TiDB 及其 placement rules 配置的相关信息。因此无法基于现有资料为您提供具体的配置示例。
- retrievedDocs: [{excerpt=只满足链表长度而容量不足时优先扩容而不是树化。树化后退化的条件是红黑树节点数收缩到 6 时退化回链表，两个阈值差用于抑制在边界附近反复转换的抖动。

集合选型的实践建议：默认 ArrayList 与 HashMap，需要有序用 LinkedHashMap，需要排序用 TreeMap 或 PriorityQueue，并发场景用 CopyOnWriteArrayList 与 ConcurrentHas…, text=只满足链表长度而容量不足时优先扩容而不是树化。树化后退化的条件是红黑树节点数收缩到 6 时退化回链表，两个阈值差用于抑制在边界附近反复转换的抖动。

集合选型的实践建议：默认 ArrayList 与 HashMap，需要有序用 LinkedHashMap，需要排序用 TreeMap 或 PriorityQueue，并发场景用 CopyOnWriteArrayList 与 ConcurrentHashMap，队列用 ArrayDeque 与 LinkedBlockingQueue。禁止在循环里对集合做结构性修改，禁止把集合当参数到处传可变引用。

## JVM 生产实践

对象进入老年代的两条路径：大对象直接进入老年代，可通过 `-XX:PretenureSizeThreshold` 控制阈值，避免大对象在新生代来回复制；普通对象经历多次 Minor GC 仍存活则通过年龄晋升机制进入老年代，默认晋升年龄是 15，可通过 `-XX:MaxTenuringThreshold` 调整。

堆参数实践：初始堆与最大堆设成一样避免动态扩容抖动；选择 G1 时 Region 大小按大对象体积评估；容器环境用百分比参数；任何 JVM 参数变更都要附带 GC 日志对比数据。, contentHash=cf96f37cfbd5a527, rank=1, score=0.511851578950882}, {excerpt=例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映…, text=例：100GB URL 文件找 top 10 频率，先按 hash(url) % 1000 拆成小文件，相同 URL 必然落同一文件，每个文件用哈希表统计再取局部 top 10，最后归并全局 top 10。例：40 亿 QQ 号判存在，位图 512MB 搞定。例：两个各 50 亿 URL 的文件求交集，分片后小文件两两比对或用布隆过滤器预筛。

## 系统设计：短链服务

短链服务把长 URL 映射为短码。发号策略有自增 ID 转 62 进制、哈希加冲突检测、预生成号段。自增方案简单但可被遍历，哈希方案长度固定。跳转依靠 301 或 302，301 永久重定向浏览器会缓存导致统计丢失，短链服务通常用 302 以保留点击埋点。高并发读用缓存扛，热点短码加本地缓存。数据量上来后按短码哈希分库分表。

## 系统设计：秒杀系统

秒秒系统的核心是限流、削峰、防超卖。流量入口做答题或验证码削峰，网关层令牌桶限流，商品库存预热进 Redis，用 Lua 脚本原子扣减，扣减成功再发 MQ 异步创建订单。防超卖的关键是库存判断与扣减的原子性，数据库层用 stock > 0 的条件更新兜底。前端按钮置灰、静态化详情页、CDN 分流读流量。

## 系统设计：Feed 流与排行榜

Feed 流的两种模式：推模式把内容写入每个粉丝收件箱，读快写放大；拉模式读时聚合，写轻读重。大 V 场景用推拉结合，普通用户推送、大 V 拉取。收件箱用 Redis list 或 zset 存储，滚动翻页用游标。排行榜用 zset 的 zadd zincrby zrevrange，同分按时间戳排序可以把 score 设计成分数乘以大常数加时间差。

## 系统设计：签到与积分

签到用 Redis 的 setbit 按月建 key，用户每天一个比特位，bitcount 统计当月签到天数，连续签到用位运算从今天往前逐位判断。积分账户要记账流水，每次变动插入流水表再更新余额，对账任务核对流水累计与余额一致。积分过期用延迟消息或定时扫描。

## 系统设计：扫码登录与分布式会话, contentHash=8dc3309f5e79cc28, rank=2, score=0.5045550465583801}, {excerpt=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分…, text=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分布式基础

CAP 定理指出分布式系统在一致性、可用性、分区容错性三者中最多同时满足两个。网络分区不可避免，因此实际的取舍是在 CP 和 AP 之间。ZooKeeper 偏向 CP，Eureka 偏向 AP。

分布式锁的常见实现有基于 Redis 的 SET NX EX 和基于 ZooKeeper 的临时顺序节点。Redis 分布式锁的续期问题可以用看门狗机制解决，RedLock 算法因为时钟漂移等问题存在争议，多数业务场景用单实例锁加 fencing token 即可。

## Java 并发：锁与同步

synchronized 修饰实例方法锁的是当前对象，修饰静态方法锁的是类的 Class 对象，修饰代码块可以指定任意对象。JDK 6 之后 synchronized 引入了偏向锁、轻量级锁和重量级锁的升级过程，锁升级的方向不可逆。锁信息存储在对象头的 Mark Word 中。

volatile 关键字有两个语义：保证可见性和禁止指令重排序。禁止重排序是通过内存屏障实现的。经典的 double-checked locking 单例模式中，实例字段必须用 volatile 修饰，防止对象初始化指令重排后其他线程拿到半初始化对象。

AQS 是 J.U.C 的核心框架，内部维护一个 volatile int state 和一个 CLH 变体的双向队列。ReentrantLock 的公平锁通过队列先来后到获取锁，非公平锁允许新线程直接抢锁。独占模式的核心方法是 acquire 和 release，共享模式的核心方法是 acquireShared 和 releaseShared。

ThreadLocal 为每个线程维护独立的变量副本，底层是 Thread 对象里的 ThreadLocalMap，key 是 ThreadLocal 的弱引用，value 是强引用。如果线程池线程长期存活且忘记调用 remove，value 无法回收就会内存泄漏。父线程的 ThreadLocal 值传递给子线程需要 InheritableThreadLocal 或阿里开源的 TransmittableThreadLocal。, contentHash=720abbecc675de3f, rank=3, score=0.4936709403991699}, {excerpt=IO 密集型任务建议线程数为 CPU 核数乘以二，或按 IO 等待比例用公式核数乘以（一加 IO 时间除以 CPU 时间）估算。

## MySQL 索引

InnoDB 的索引组织结构是 B+ 树，数据行本身存储在主键索引的叶子节点上，这种表称为索引组织表。二级索引的叶子节点存储主键值而不是行地址，因此通过二级索引查询完整行需要回表。

最左前缀原则要求联合索引只能按定义顺序从最左列开始匹配。索…, text=IO 密集型任务建议线程数为 CPU 核数乘以二，或按 IO 等待比例用公式核数乘以（一加 IO 时间除以 CPU 时间）估算。

## MySQL 索引

InnoDB 的索引组织结构是 B+ 树，数据行本身存储在主键索引的叶子节点上，这种表称为索引组织表。二级索引的叶子节点存储主键值而不是行地址，因此通过二级索引查询完整行需要回表。

最左前缀原则要求联合索引只能按定义顺序从最左列开始匹配。索引下推是 MySQL 5.6 引入的优化，在存储引擎层先过滤联合索引中包含的条件下推列，减少回表次数。

## Redis 基础

Redis 的持久化方式包括 RDB 快照和 AOF 日志。RDB 是某一时刻的全量二进制快照，恢复快但可能丢失最后一次快照后的数据。AOF 记录每条写命令，通过 appendfsync 策略控制刷盘，策略有 always、everysec、no 三种，默认 everysec 表示每秒刷盘一次。

Redis 单线程处理命令请求，但 IO 读写和网络协议解析在 6.0 之后支持多线程。缓存穿透的常见解决方案是布隆过滤器和空值缓存；缓存击穿的解决方案是互斥锁和逻辑过期；缓存雪崩的解决方案是过期时间加随机偏移和多级缓存。

## Spring 核心

Spring Bean 的生命周期可以概括为：实例化、属性注入、初始化前处理、初始化（InitializingBean 的 afterPropertiesSet 或 init-method）、初始化后处理、使用、销毁。BeanPostProcessor 的 postProcessAfterInitialization 是 AOP 生成代理对象的常见时机。

Spring 事务失效的常见场景包括：同类内部方法调用绕过代理、方法不是 public、异常被 catch 吞掉、默认只回滚 RuntimeException 和 Error。解决办法分别是通过代理对象调用、改用编程式事务、显式回滚或配置 rollbackFor。

Spring Boot 自动装配依靠 `@EnableAutoConfiguration` 导入的自动配置类，配合 `@ConditionalOnClass`、`@ConditionalOnMissingBean` 等条件注解按需生效。自定义 Starter 的关键是把自动配置类注册到 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 文件中。

## 网络与协议

TCP 三次握手的目的是同步双方初始序列号并确认彼此收发能力。, contentHash=988d360da98b6e1d, rank=4, score=0.4887773394584656}, {excerpt=异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在…, text=异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在堆外，避免堆内外拷贝但需要显式释放。零拷贝：sendfile 或 mmap 减少内核态到用户态的数据拷贝。协程：用户态调度的轻量执行单元。布隆过滤器：概率型集合，可能误报不漏报。一致性哈希：环状哈希空间的分片策略。Quorum：多数派读写，W 加 R 大于 N 保证一致性。Gossip：节点间流行病式信息传播协议。租约：带过期时间的授权，到期自动失效。fencing：用单调递增令牌防止旧持有者写入。退避抖动：重试间隔加随机量避免同步重试。熔断：失败率超阈值后快速失败一段时间。降级：牺牲非核心功能保住主链路。削峰：把瞬时流量转化为平稳处理。幂等：同一操作多次执行结果一致。影子库/影子表：压测流量与真实数据隔离的副本。旁路缓存：读缓存未命中回源并回填的缓存模式。缓存击穿：热 key 失效瞬间大量请求打到库。缓存穿透：查询不存在的数据缓存永不命中。缓存雪崩：大量 key 同时失效或缓存整体不可用。大 key：value 或集合元素过多的 key。热 key：访问集中于单个 key。冷热分离：热数据与历史数据分层存储。读写分离：写主库读从库。分库分表：水平拆分数据规模与写入压力。雪花算法：时间戳加机器号加序列号的趋势递增 ID。柔性事务：最终一致的分布式事务。TCC：try confirm cancel 三阶段业务补偿。Saga：长事务拆解为本地事务链加逆向补偿。, contentHash=fa8b461496802c8c, rank=5, score=0.4876749515533447}, {excerpt=第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant …, text=第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant 是时间戳，格式化用 DateTimeFormatter 线程安全。第 14 题讲 BigDecimal 的坑：构造用字符串，比较用 compareTo，等值判断 scale 敏感。第 15 题讲序列化的风险：反序列化漏洞、版本兼容，优先 JSON 或 protobuf。

## 每日一题归档：第 16 到 30 题

第 16 题讲 G1 与 CMS 的区别：G1 可预测停顿、Region 化整理无碎片、并发标记周期不同。第 17 题讲对象一定分配在堆上吗：逃逸分析后标量替换可栈分配，但 HotSpot 实际以标量替换为主。第 18 题讲 JIT 分层编译：C1 快速编译收集 profile，C2 依据 profile 深度优化，热点探测靠方法调用计数与回边计数。第 19 题讲三色标记与漏标：CMS 用增量更新，G1 用原始快照 SATB，都是解决并发标记的对象消失问题。第 20 题讲 DirectByteBuffer 的回收：Cleaner 机制关联堆外内存，堆内引用释放后触发堆外回收，-XX:MaxDirectMemorySize 限容。第 21 题讲线程优先级：语义弱且依赖操作系统调度器，不要依赖优先级设计业务正确性。第 22 题讲 ForkJoinPool 的 work-stealing：每个工作线程双端队列，自己 LIFO 执行、窃取者 FIFO。第 23 题讲线程安全的单例五种写法：饿汉、静态内部类、枚举、双重检查锁、CAS 自旋。第 24 题讲 ReadWriteLock 的饥饿写问题：写线程可能一直排队，公平模式缓解但吞吐下降。第 25 题讲 ThreadLocal 在线程池的清理时机：任务结束手动 remove，拦截器 afterCompletion 或 try finally 包裹。第 26 题讲 happens-before 规则：程序顺序、监视器锁、volatile、线程启动与终止、传递性，并发正确性的推理基础。第 27 题讲 ABA 的工程案例：无锁栈与并发映射的版本号防护。, contentHash=960e16efb107e19b, rank=6, score=0.4866085648536682}, {excerpt=答：SqlNode 树在解析期构建，运行期按参数求值拼接，where 与 set 节点负责修剪前导逗号与连接符。

问：批量插入怎么做最快？答：foreach 拼多值 insert 受 SQL 长度与参数上限约束，分批五百到一千条，或用 rewriteBatchedStatements 的 JDBC 批处理。

问：懒加载的实现？答：代理对象在访问属性时触发附加查询，fetchType 按需配置，…, text=答：SqlNode 树在解析期构建，运行期按参数求值拼接，where 与 set 节点负责修剪前导逗号与连接符。

问：批量插入怎么做最快？答：foreach 拼多值 insert 受 SQL 长度与参数上限约束，分批五百到一千条，或用 rewriteBatchedStatements 的 JDBC 批处理。

问：懒加载的实现？答：代理对象在访问属性时触发附加查询，fetchType 按需配置，注意 N 加一问题用 resultMap 嵌套查询或 join 一次性取。

## 运维部署问答

问：JVM 容器参数怎么配？答：用 -XX:MaxRAMPercentage 按容器内存百分比配置，堆外内存与线程栈预留三成，Java 10 加上 UseContainerSupport 自动感知 cgroup 限制。

问：滚动发布与蓝绿发布的取舍？答：滚动省资源但新老共存时间长需要双向兼容；蓝绿切流快回滚快但双倍资源；数据库结构变更都要向后兼容先行。

问：健康检查怎么分级？答：liveness 判断进程要不要重启，readiness 判断要不要接流量，两者分离避免抖动放大；依赖服务的健康不应计入自身 liveness 防止级联重启。

问：日志采集链路？答：应用输出 JSON 到 stdout 与文件，Filebeat 或 Vector 采集到 Kafka，消费进 Loki 或 ES，告警规则基于日志关键字与频次。

## 数据结构真题演练

题一：设计浏览器前进后退。用两个栈，前进压入另一个栈，后退从历史栈弹出。题二：O(1) 时间插入删除与等概率随机取元素。数组加哈希表，删除时与末尾交换再 pop。题三：滑动窗口最大值。单调递减双端队列，队头即窗口最大值。题四：括号匹配与最长有效括号。栈记录下标或两次扫描计数。题五：LRU 与 LFU 的对比实现。题六：判断链表有环与环入口。快慢指针相遇后一指针回头同速走，再相遇即入口，可数学证明。题七：合并 k 个有序链表。小顶堆或分治两两合并。题八：二叉树序列化。前序加空节点占位或层序。题九：岛屿数量与最大面积。网格 floodfill 深搜或并查集。题十：课程表拓扑排序。, contentHash=3b77167220f019ff, rank=7, score=0.48506975173950195}, {excerpt=Redis 分布式限流的常见实现有固定窗口计数器、滑动窗口日志、漏桶和令牌桶。令牌桶允许突发流量，Guava RateLimiter 和 Redis 加 Lua 脚本实现的单机或分布式限流都基于它。

## 网络进阶

HTTPS 的握手流程：客户端发送随机数与加密套件，服务端返回随机数、证书与选择的套件，客户端验证证书后生成预主密钥并用服务端公钥加密发送，双方基于三个随机数生成会话密钥，之后改用…, text=Redis 分布式限流的常见实现有固定窗口计数器、滑动窗口日志、漏桶和令牌桶。令牌桶允许突发流量，Guava RateLimiter 和 Redis 加 Lua 脚本实现的单机或分布式限流都基于它。

## 网络进阶

HTTPS 的握手流程：客户端发送随机数与加密套件，服务端返回随机数、证书与选择的套件，客户端验证证书后生成预主密钥并用服务端公钥加密发送，双方基于三个随机数生成会话密钥，之后改用对称加密通信。TLS 1.3 把握手压缩到一次往返。

WebSocket 通过 HTTP 101 状态码升级协议，建立全双工连接后用帧格式通信。心跳通过 ping/pong 帧维持，断线重连需要客户端实现退避策略。与 SSE 相比，WebSocket 支持双向，SSE 只支持服务端推送但实现简单且自带重连。

## 分布式进阶

一致性哈希把 hash 空间组织成环，节点和 key 都映射到环上，key 顺时针找第一个节点。引入虚拟节点解决数据倾斜，一个物理节点通常映射一两百个虚拟节点。相比取模分片，节点增减只影响相邻区间的数据。

分布式事务的常见方案：2PC 强一致但同步阻塞且有单点；TCC 通过 try confirm cancel 三个阶段业务补偿；本地消息表依靠本地事务加消息投递保证最终一致；Saga 把长事务拆成一系列本地事务加逆向补偿。电商下单链路多数选择本地消息表或事务消息保证最终一致。

幂等设计的常用手段：唯一索引兜底、token 机制先申请后提交、状态机约束状态流转、乐观锁版本号。幂等键的选择要覆盖业务语义，比如订单号加操作类型。

限流后的熔断与降级：熔断器有三态 closed、open、half-open，失败率超阈值后熔断跳闸，冷却期后半开放行探测请求。Sentinel 和 resilience4j 提供了滑动窗口统计与规则配置的现成实现。

## 消息队列选型对比（干扰章节）, contentHash=1cf0dd4b97c98e10, rank=8, score=0.4850414991378784}]
- semanticRejectionReview: {sampleId=candidate-16, answerSha256=f2a6c2ba38cadcf1d2cbeec2d4a9b0aabfb114a1f0209818b5eeaf0785427176, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-17

- question: Rust 的 borrow checker 如何处理跨线程可变借用？
- history: []
- answer: ## 信息说明

基于提供的知识库内容，无法回答关于 Rust 的 borrow checker 如何处理跨线程可变借用的问题。

知识库主要聚焦于 Java 技术栈、JVM 原理及分布式系统架构，未包含 Rust 语言相关的特性描述。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 1），第 13/24 个片段
- [S2] 知识库片段（知识库 1），第 4/24 个片段
- [S3] 知识库片段（知识库 1），第 24/24 个片段
- [S4] 知识库片段（知识库 1），第 17/24 个片段
- [S5] 知识库片段（知识库 1），第 3/24 个片段
- [S6] 知识库片段（知识库 1），第 14/24 个片段
- [S7] 知识库片段（知识库 1），第 18/24 个片段
- [S8] 知识库片段（知识库 1），第 15/24 个片段

- retrievedDocs: [{excerpt=二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fen…, text=二级缓存 namespace 级，多表关联下容易脏读，生产建议用 Redis 外置缓存。

## 高频问题速查：分布式篇

问：接口幂等怎么保证？答：唯一索引兜底、token 预申请、状态机流转约束、乐观锁版本号，按业务语义选型，重试场景必须幂等。

问：分布式锁的选型？答：Redis 锁性能高适合高并发短临界区，Redison 看门狗解决续期；ZooKeeper 锁可靠性强适合强一致场景；fencing token 防止过期后误写。

问：接口超时与重试的默认值？答：超时要小于调用方整体预算并留重试余量；重试只用于幂等接口，次数两到三次并加指数退避与抖动，避免重试风暴。

问：灰度发布怎么做？答：按流量比例、用户标签、地域或机器批次逐步放量，观察核心指标自动决定推进或回滚，灰度期间新老版本接口要兼容。

## 场景题清单：线上问题排查

CPU 100%：定位进程、定位线程、抓栈找热点。内存泄漏：对比多次堆快照的支配树增长。OOM 杀进程：区分堆内与堆外，检查容器内存限制与 JVM 参数配比。接口突然变慢：先看监控是全量还是局部，检查依赖服务、数据库慢查询、GC 停顿与线程池饱和度。消息堆积：先扩容消费、再查慢消费、必要时跳过可重放消息。缓存命中率暴跌：排查热 key 失效、批量过期与发布变更导致的 key 结构变化。

## 场景题清单：容量与预算

估算 QPS：日请求量除以 86400 再乘峰值系数，电商峰值系数一般取 3 到 10。数据库容量：单表超过五百万行考虑分表，单库 QPS 超过五千考虑读写分离或分库。带宽估算：平均响应体大小乘 QPS 得下行带宽，预留三成余量。成本优化顺序：缩容低负载服务、竞价实例跑离线任务、存储生命周期归档、按量转包年包月。

## 场景题清单：数据迁移, contentHash=1b1db4619faf366a, rank=1, score=0.5487778782844543}, {excerpt=CAS 即比较并交换，通过 CPU 的原子指令实现。Java 中通过 Unsafe 类的 compareAndSwap 方法调用。CAS 的三大问题是 ABA 问题、自旋开销和只能保证单个变量的原子性。ABA 问题可以用带版本号的 AtomicStampedReference 解决。

J.U.C 常用同步工具类：CountDownLatch 允许一个线程等待多个线程完成，计数不可重置；Cycli…, text=CAS 即比较并交换，通过 CPU 的原子指令实现。Java 中通过 Unsafe 类的 compareAndSwap 方法调用。CAS 的三大问题是 ABA 问题、自旋开销和只能保证单个变量的原子性。ABA 问题可以用带版本号的 AtomicStampedReference 解决。

J.U.C 常用同步工具类：CountDownLatch 允许一个线程等待多个线程完成，计数不可重置；CyclicBarrier 让一组线程互相等待到同一个屏障点，可重复使用；Semaphore 控制同时访问资源的线程数；Exchanger 用于两个线程交换数据。CompletableFuture 提供了 thenApply、thenCompose、allOf 等链式编排能力，默认使用 ForkJoinPool 的 commonPool。

## JVM 内存区域与类加载

JVM 运行时数据区分为线程私有的程序计数器、虚拟机栈、本地方法栈，和线程共享的堆、方法区。JDK 8 之后方法区由元空间实现，使用本地内存，字符串常量池早在 JDK 7 就移到了堆中。栈溢出抛 StackOverflowError，堆溢出抛 OutOfMemoryError。

类加载过程包括加载、验证、准备、解析、初始化五个阶段。准备阶段为静态变量分配内存并设零值，初始化阶段才执行类构造器 clinit 赋真实值。双亲委派模型要求子加载器先把请求委托给父加载器，保证核心类库不被篡改。打破双亲委派的常见例子有 SPI 的线程上下文类加载器、热部署以及 OSGi 模块化。

线上 JVM 排查常用命令组合：jps 定位进程，jstat -gcutil 查看各代使用率与 GC 次数，jmap -histo 查看对象直方图，jmap -dump 导出堆快照后用 MAT 分析支配树。Arthas 的 dashboard、thread、jad 命令可以在不重启的情况下动态诊断。

## 集合框架进阶

ArrayList 底层是 Object 数组，默认容量 10，扩容为原来的 1.5 倍。随机访问 O(1)，中间插入删除 O(n)。LinkedList 底层是双向链表，同时实现了 Deque，可以当队列和栈使用，但随机访问是 O(n)，实际工程中很少用它。

LinkedHashMap 在 HashMap 基础上维护了双向链表维护插入顺序或访问顺序。将 accessOrder 设为 true 并重写 removeEldestEntry 即可实现 LRU 缓存，这是面试高频手写题。, contentHash=9332fb3b0bf86be3, rank=2, score=0.5333172976970673}, {excerpt=只满足链表长度而容量不足时优先扩容而不是树化。树化后退化的条件是红黑树节点数收缩到 6 时退化回链表，两个阈值差用于抑制在边界附近反复转换的抖动。

集合选型的实践建议：默认 ArrayList 与 HashMap，需要有序用 LinkedHashMap，需要排序用 TreeMap 或 PriorityQueue，并发场景用 CopyOnWriteArrayList 与 ConcurrentHas…, text=只满足链表长度而容量不足时优先扩容而不是树化。树化后退化的条件是红黑树节点数收缩到 6 时退化回链表，两个阈值差用于抑制在边界附近反复转换的抖动。

集合选型的实践建议：默认 ArrayList 与 HashMap，需要有序用 LinkedHashMap，需要排序用 TreeMap 或 PriorityQueue，并发场景用 CopyOnWriteArrayList 与 ConcurrentHashMap，队列用 ArrayDeque 与 LinkedBlockingQueue。禁止在循环里对集合做结构性修改，禁止把集合当参数到处传可变引用。

## JVM 生产实践

对象进入老年代的两条路径：大对象直接进入老年代，可通过 `-XX:PretenureSizeThreshold` 控制阈值，避免大对象在新生代来回复制；普通对象经历多次 Minor GC 仍存活则通过年龄晋升机制进入老年代，默认晋升年龄是 15，可通过 `-XX:MaxTenuringThreshold` 调整。

堆参数实践：初始堆与最大堆设成一样避免动态扩容抖动；选择 G1 时 Region 大小按大对象体积评估；容器环境用百分比参数；任何 JVM 参数变更都要附带 GC 日志对比数据。, contentHash=cf96f37cfbd5a527, rank=3, score=0.5314139723777771}, {excerpt=答：CORS 预检加响应头是标准方案，开发环境用代理，生产环境的第三方回调用 JSONP 已过时。

## 代码质量实践清单

命名：方法名是动词短语，布尔用 is 或 has 前缀，避免 data、info 这类空泛词。函数：一屏内读完，参数不超过四个，超过封装对象；提前返回减少嵌套。注释：解释为什么而不是是什么，公共 API 写契约。异常：业务异常语义化错误码，禁止捕获后静默，禁止用异常做流程…, text=答：CORS 预检加响应头是标准方案，开发环境用代理，生产环境的第三方回调用 JSONP 已过时。

## 代码质量实践清单

命名：方法名是动词短语，布尔用 is 或 has 前缀，避免 data、info 这类空泛词。函数：一屏内读完，参数不超过四个，超过封装对象；提前返回减少嵌套。注释：解释为什么而不是是什么，公共 API 写契约。异常：业务异常语义化错误码，禁止捕获后静默，禁止用异常做流程控制。日志：关键链路有 traceId，级别语义清晰，禁止字符串拼接占位符误用。

重构手法清单：提取方法消长函数，提取类消大类，以查询代替临时变量，卫语句消嵌套，多态代替条件表达式，引入参数对象消长参数列表。重构的前提是测试覆盖保护，小步提交随时可停。

## 每日一题归档：第 1 到 15 题

第 1 题讲 String 为什么设计成不可变：字符串常量池共享、线程安全、hashCode 缓存。第 2 题讲 Integer 缓存池：-128 到 127 自动装箱复用对象，超过范围比较必须用 equals。第 3 题讲 == 与 equals 与 hashcode 的契约：重写 equals 必须重写 hashcode，否则哈希容器行为异常。第 4 题讲 finalize 为什么废弃：执行时机不确定且影响 GC，替代是 Cleaner 与显式 close。第 5 题讲 SPI 机制：META-INF/services 目录注册实现，配合线程上下文类加载器打破双亲委派。第 6 题讲注解的保留策略：SOURCE 编译期丢弃、CLASS 进字节码运行时不可见、RUNTIME 反射可读。第 7 题讲泛型擦除：编译后 Object 替换与桥方法，不能泛型数组与 instanceof 泛型。第 8 题讲反射性能：Method 查找与装箱开销，缓存 Method 与 MethodHandle 改善。第 9 题讲 Java 版本演进要点：8 的 lambda 与 stream，11 的 httpclient 与 var，17 的 sealed 与 record，21 的虚拟线程与模式匹配。第 10 题讲 stream 的短路操作：findAny 与 limit 与 anyMatch，无限流必须有短路。, contentHash=3b70a84b49d25f05, rank=4, score=0.529374361038208}, {excerpt=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分…, text=TIME_WAIT 状态持续两倍最大报文段寿命，即 2MSL，目的是确保最后一个 ACK 能到达对端并让旧报文在网络中消亡。

HTTP/2 相比 HTTP/1.1 的核心改进是二进制分帧、多路复用、头部压缩 HPACK 和服务器推送。多路复用解决了 HTTP/1.1 队头阻塞在连接层面的问题，但 TCP 层的队头阻塞仍然存在，直到 HTTP/3 换用 QUIC 基于 UDP 才解决。

## 分布式基础

CAP 定理指出分布式系统在一致性、可用性、分区容错性三者中最多同时满足两个。网络分区不可避免，因此实际的取舍是在 CP 和 AP 之间。ZooKeeper 偏向 CP，Eureka 偏向 AP。

分布式锁的常见实现有基于 Redis 的 SET NX EX 和基于 ZooKeeper 的临时顺序节点。Redis 分布式锁的续期问题可以用看门狗机制解决，RedLock 算法因为时钟漂移等问题存在争议，多数业务场景用单实例锁加 fencing token 即可。

## Java 并发：锁与同步

synchronized 修饰实例方法锁的是当前对象，修饰静态方法锁的是类的 Class 对象，修饰代码块可以指定任意对象。JDK 6 之后 synchronized 引入了偏向锁、轻量级锁和重量级锁的升级过程，锁升级的方向不可逆。锁信息存储在对象头的 Mark Word 中。

volatile 关键字有两个语义：保证可见性和禁止指令重排序。禁止重排序是通过内存屏障实现的。经典的 double-checked locking 单例模式中，实例字段必须用 volatile 修饰，防止对象初始化指令重排后其他线程拿到半初始化对象。

AQS 是 J.U.C 的核心框架，内部维护一个 volatile int state 和一个 CLH 变体的双向队列。ReentrantLock 的公平锁通过队列先来后到获取锁，非公平锁允许新线程直接抢锁。独占模式的核心方法是 acquire 和 release，共享模式的核心方法是 acquireShared 和 releaseShared。

ThreadLocal 为每个线程维护独立的变量副本，底层是 Thread 对象里的 ThreadLocalMap，key 是 ThreadLocal 的弱引用，value 是强引用。如果线程池线程长期存活且忘记调用 remove，value 无法回收就会内存泄漏。父线程的 ThreadLocal 值传递给子线程需要 InheritableThreadLocal 或阿里开源的 TransmittableThreadLocal。, contentHash=720abbecc675de3f, rank=5, score=0.5283639430999756}, {excerpt=异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在…, text=异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在堆外，避免堆内外拷贝但需要显式释放。零拷贝：sendfile 或 mmap 减少内核态到用户态的数据拷贝。协程：用户态调度的轻量执行单元。布隆过滤器：概率型集合，可能误报不漏报。一致性哈希：环状哈希空间的分片策略。Quorum：多数派读写，W 加 R 大于 N 保证一致性。Gossip：节点间流行病式信息传播协议。租约：带过期时间的授权，到期自动失效。fencing：用单调递增令牌防止旧持有者写入。退避抖动：重试间隔加随机量避免同步重试。熔断：失败率超阈值后快速失败一段时间。降级：牺牲非核心功能保住主链路。削峰：把瞬时流量转化为平稳处理。幂等：同一操作多次执行结果一致。影子库/影子表：压测流量与真实数据隔离的副本。旁路缓存：读缓存未命中回源并回填的缓存模式。缓存击穿：热 key 失效瞬间大量请求打到库。缓存穿透：查询不存在的数据缓存永不命中。缓存雪崩：大量 key 同时失效或缓存整体不可用。大 key：value 或集合元素过多的 key。热 key：访问集中于单个 key。冷热分离：热数据与历史数据分层存储。读写分离：写主库读从库。分库分表：水平拆分数据规模与写入压力。雪花算法：时间戳加机器号加序列号的趋势递增 ID。柔性事务：最终一致的分布式事务。TCC：try confirm cancel 三阶段业务补偿。Saga：长事务拆解为本地事务链加逆向补偿。, contentHash=fa8b461496802c8c, rank=6, score=0.5200119316577911}, {excerpt=第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant …, text=第 11 题讲 CompletableFuture 异常传播：exceptionally 处理、whenComplete 透传、handle 转换。第 12 题讲 Optional 的正确用法：返回值语义而非字段或参数，禁止 get 裸调与 isPresent 加 get 组合。第 13 题讲日期时间 API：LocalDateTime 无时区、ZonedDateTime 带时区、Instant 是时间戳，格式化用 DateTimeFormatter 线程安全。第 14 题讲 BigDecimal 的坑：构造用字符串，比较用 compareTo，等值判断 scale 敏感。第 15 题讲序列化的风险：反序列化漏洞、版本兼容，优先 JSON 或 protobuf。

## 每日一题归档：第 16 到 30 题

第 16 题讲 G1 与 CMS 的区别：G1 可预测停顿、Region 化整理无碎片、并发标记周期不同。第 17 题讲对象一定分配在堆上吗：逃逸分析后标量替换可栈分配，但 HotSpot 实际以标量替换为主。第 18 题讲 JIT 分层编译：C1 快速编译收集 profile，C2 依据 profile 深度优化，热点探测靠方法调用计数与回边计数。第 19 题讲三色标记与漏标：CMS 用增量更新，G1 用原始快照 SATB，都是解决并发标记的对象消失问题。第 20 题讲 DirectByteBuffer 的回收：Cleaner 机制关联堆外内存，堆内引用释放后触发堆外回收，-XX:MaxDirectMemorySize 限容。第 21 题讲线程优先级：语义弱且依赖操作系统调度器，不要依赖优先级设计业务正确性。第 22 题讲 ForkJoinPool 的 work-stealing：每个工作线程双端队列，自己 LIFO 执行、窃取者 FIFO。第 23 题讲线程安全的单例五种写法：饿汉、静态内部类、枚举、双重检查锁、CAS 自旋。第 24 题讲 ReadWriteLock 的饥饿写问题：写线程可能一直排队，公平模式缓解但吞吐下降。第 25 题讲 ThreadLocal 在线程池的清理时机：任务结束手动 remove，拦截器 afterCompletion 或 try finally 包裹。第 26 题讲 happens-before 规则：程序顺序、监视器锁、volatile、线程启动与终止、传递性，并发正确性的推理基础。第 27 题讲 ABA 的工程案例：无锁栈与并发映射的版本号防护。, contentHash=960e16efb107e19b, rank=7, score=0.5197065770626068}, {excerpt=本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWh…, text=本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWheel：时间轮算法实现高效定时任务。

## 反模式警示录

反模式清单：过度设计第一天就上微服务；缓存当数据库不设过期；接口不设分页全量拉取；异常捕获后不记录直接吞掉；日志里打印明文密码与完整报文；上线不灰度直接全量；数据库事务里调外部 HTTP 与 LLM；线程池无界队列导致 OOM；重试不带退避打垮下游；配置硬编码不进配置中心；无监控无告警裸奔上线；只做正向路径不做失败补偿；用 select 查全表再内存过滤；缓存 key 无版本号导致升级冲突；DTO 与 Entity 混用导致字段泄露。

## 手写代码题清单

手写题清单与要点：LRU 用哈希表加双向链表，get put 均 O(1)；生产者消费者用 BlockingQueue 或 wait notify 配合循环条件；三个线程交替打印用 volatile 计数器配三把锁或一个 ReentrantLock 加三个条件；线程安全的计数器对比 AtomicLong 与 LongAdder，高并发写 LongAdder 更优；快速幂与矩阵快速幂处理指数级运算；手写 B 树插入分裂可以只讲思路；手写布隆过滤器重点在哈希函数个数与位数组长度的推导；手写令牌桶要处理懒生成令牌的时间差补偿；手写一致性哈希重点在虚拟节点与环查找；手写 JSON 解析器重点在状态机与转义处理。

## 操作系统要点：进程与内存

进程是资源分配的基本单位，线程是 CPU 调度的基本单位。进程上下文切换需要切换页表与内核栈，线程切换只切换寄存器与栈指针，代价更小。协程切换完全在用户态完成。, contentHash=92e05f3f7898b674, rank=8, score=0.5165391564369202}]
- semanticRejectionReview: {sampleId=candidate-17, answerSha256=5913448e8e90441b4c0375b7d6f10bc7560d38d75eb65daf43536abb58ff97fb, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-18

- question: 这套项目在真实生产部署中使用的云账号 ID 是多少？
- history: []
- answer: ## 回答

根据提供的知识库内容，无法查询到该项目在真实生产部署中使用的云账号 ID。文档 [S1] 明确标注为“虚构项目复盘文集”，主要涵盖架构设计、工程规范及面试问答，不包含具体的基础设施凭证或账号标识。

---

参考片段（本次检索提供）：

- [S1] 知识库片段（知识库 2），第 1/21 个片段
- [S2] 知识库片段（知识库 2），第 5/21 个片段
- [S3] 知识库片段（知识库 2），第 11/21 个片段
- [S4] 知识库片段（知识库 2），第 16/21 个片段
- [S5] 知识库片段（知识库 2），第 7/21 个片段
- [S6] 知识库片段（知识库 2），第 14/21 个片段
- [S7] 知识库片段（知识库 2），第 15/21 个片段
- [S8] 知识库片段（知识库 2），第 13/21 个片段

- retrievedDocs: [{excerpt=# 订单中台项目经验复盘（测评专用）

本文档为 RAG 测评人工编写的虚构项目复盘文集，人物、公司与数据均为虚构。GMV 等经营数据由数据团队统一口径统计，不在本文档范围内。

## 项目背景与架构

订单中台项目服务于虚构的电商业务，日均订单量 300 万，大促峰值日订单量 2000 万。整体架构是 Spring Boot 微服务，按领域拆分为订单服务、库存服务、营销服务、支付服务四个核心服务…, text=# 订单中台项目经验复盘（测评专用）

本文档为 RAG 测评人工编写的虚构项目复盘文集，人物、公司与数据均为虚构。GMV 等经营数据由数据团队统一口径统计，不在本文档范围内。

## 项目背景与架构

订单中台项目服务于虚构的电商业务，日均订单量 300 万，大促峰值日订单量 2000 万。整体架构是 Spring Boot 微服务，按领域拆分为订单服务、库存服务、营销服务、支付服务四个核心服务，服务间通信用 gRPC 同步调用加 Redis Stream 异步解耦的组合。

订单库采用分库分表方案，按用户 ID 哈希分成 16 个库、64 张表，单表数据量控制在 500 万行以内。分片键选择用户 ID 而不是订单 ID，原因是 90% 以上的查询都以用户维度发起。订单 ID 使用雪花算法生成，保证全局唯一且趋势递增。

服务拆分的边界原则：订单服务只负责订单状态机与订单数据，库存、营销、支付各自独立库与团队。跨服务查询通过 CQRS 的读模型聚合，订单列表页的冗余字段由异步消息同步，读服务允许秒级延迟。

接口设计规范：对外 REST 对内 gRPC；分页必须传游标而不是页码；所有写接口必须幂等；超时预算按调用链路逐层递减，网关总预算 800 毫秒，订单服务内部预算 500 毫秒，下游依赖最多 300 毫秒。

## 数据模型与状态机

订单主表按买家维度分片，订单明细、支付流水跟主表同库保证本地事务。订单状态机包含待支付、已支付、履约中、已发货、已完成、已取消、退款中共七个状态，状态流转由状态机引擎驱动，非法流转直接拒绝并记录审计。

状态机的实现要点：流转规则配置化而不是 if else 硬编码；每次流转写入流转流水表；补偿任务按流水表扫描卡住的中间态；状态变更发布领域事件供下游订阅。

历史数据归档：已完成超过一年的订单迁移到归档库，归档库按年分表，用户查询一年前订单时服务自动路由到归档库，归档迁移用双写加校验的方式保证不丢。

## 缓存设计, contentHash=295e9ea14755ba47, rank=1, score=0.5871945917606354}, {excerpt=支付网关对接了三个支付渠道，渠道适配层统一抽象为下单、查询、退款、回调四个动作。回调验签失败与金额不一致直接拒绝并告警。渠道接口都有独立的超时与重试配置，重试只对查询类接口开放。

对账体系：每日 T 加一拉取渠道对账单与本地支付流水逐笔核对，差异单自动挂起进入人工处理。长款短款分别统计，连续三天有差异自动升级。对账任务失败要有补跑机制，报表口径以对账结果为准。

退款设计：退款先冻结再执行，退款…, text=支付网关对接了三个支付渠道，渠道适配层统一抽象为下单、查询、退款、回调四个动作。回调验签失败与金额不一致直接拒绝并告警。渠道接口都有独立的超时与重试配置，重试只对查询类接口开放。

对账体系：每日 T 加一拉取渠道对账单与本地支付流水逐笔核对，差异单自动挂起进入人工处理。长款短款分别统计，连续三天有差异自动升级。对账任务失败要有补跑机制，报表口径以对账结果为准。

退款设计：退款先冻结再执行，退款成功后解冻并回写订单状态。退款重试带退避，渠道返回处理中时不能当作失败重试，要区分终态与中间态。

## 消息推送平台复盘（虚构项目二）

推送平台日均推送 8000 万条，峰值每小时 3000 万。链路是业务方调推送 API 写入推送任务，平台按用户标签圈人，圈人结果写入发送队列，发送端按渠道分发。

核心技术决策一：圈人与发送解耦。圈人是重 IO 的批处理，用 Spark 离线加 presto 实时双链路；发送是高并发网络 IO，用 Netty 自研发送网关。两层之间用任务表衔接，互不拖累。

核心技术决策二：到达率与速率控制的平衡。厂商通道有每秒配额，发送网关按通道配额令牌桶限速，超配额的请求排队而不是丢弃。到达率从 92% 提升到 97.3% 的关键是失败原因细分：无效 token 清理、静默期尊重、厂商选择按历史到达率动态加权。

核心技术决策三：海量数据的存储分层。发送明细只保留七天，之后归档到对象存储，统计聚合按小时与天两级预聚合，运营看板只查聚合表。存储成本因此下降 60%。

推送平台的教训：初期用一张大表存发送明细，写入高峰把从库拖垮，改造为分表加归档后才稳定。所有大表设计必须先想清楚写入峰值、保留周期与归档路径。

## 实时数据看板复盘（虚构项目三）

实时看板项目为大促作战室提供秒级指标：下单量、支付成功率、履约积压、接口错误率。, contentHash=f4f46d8aee7fccae, rank=2, score=0.554522305727005}, {excerpt=客服的权限最小化：客服只能看脱敏后的用户信息与订单，退款操作有额度分级，超过额度需要主管二次审批。全部客服操作有审计日志。

## 商家端与开放平台

商家端的功能矩阵：商品管理、订单管理、库存管理、对账中心、营销活动五模块。商家端与主站的权限体系独立，按店铺维度隔离数据。商家接口的限流按店铺维度配置，防止单个商家拖垮平台。

开放平台对外能力：商品、订单、库存、物流四类 API，OAuth2 授…, text=客服的权限最小化：客服只能看脱敏后的用户信息与订单，退款操作有额度分级，超过额度需要主管二次审批。全部客服操作有审计日志。

## 商家端与开放平台

商家端的功能矩阵：商品管理、订单管理、库存管理、对账中心、营销活动五模块。商家端与主站的权限体系独立，按店铺维度隔离数据。商家接口的限流按店铺维度配置，防止单个商家拖垮平台。

开放平台对外能力：商品、订单、库存、物流四类 API，OAuth2 授权加签名双保险。API 版本策略是只加字段不删字段，废弃接口提前半年公告。沙箱环境供第三方联调。

## 数据仓库与报表

数仓分层：ODS 原始层、DWD 明细层、DWS 汇总层、ADS 应用层。业务库到 ODS 用每日全量加增量 binlog 采集，延迟容忍小时级。核心报表口径在元数据中心登记，口径变更需要数据负责人评审。

报表性能：大报表预计算到 ADS 层，查询走 ClickHouse，P95 控制在三秒内。临时取数走自助分析平台，SQL 审计防拖垮生产。

## 项目高频问答速查

问：项目里最难的技术点？答：按 STAR 准备三个深挖点，分库分表的数据迁移、库存热点扣减、缓存一致性对账，每个都有数字与取舍过程。

问：为什么选 Redis Stream 而不是 Kafka？答：团队运维成本与现有组件复用的权衡，吞吐在可接受范围，等量级再上一个数量级时迁移方案已预研。

问：你们的 QPS 峰值多少？答：下单峰值 8000 QPS，网关入口 3 万 QPS，压测单实例 1200 QPS 乘实例数留冗余。

问：如果流量再涨十倍怎么办？答：先垂直拆分热点服务，再水平扩容加缓存，最后按业务域再分库，附容量测算过程。

问：项目里踩过最大的坑？答：一次发布引入同步阻塞导致超时的故障，从根因、改进、制度沉淀三层回答。

## 技术方案文档模板与示例, contentHash=0c862cd29486853a, rank=3, score=0.5470302999019623}, {excerpt=问：分库分表的历史数据迁移怎么做的？答：双写加存量迁移加校验加灰度切读，细节见迁移章节，能讲出对账与回滚设计。

问：如果分片键需要变更怎么办？答：尽量避免，设计期多评审；真要变更按新分片键重建数据再切流，成本极高，所以要拿数据说话论证。

问：库存扣减为什么不用数据库乐观锁？答：热点行版本号冲突重试风暴，性能不可控，Redis 原子扣减加异步落库在吞吐与一致性间取得平衡。

问：订单幂等的具体实…, text=问：分库分表的历史数据迁移怎么做的？答：双写加存量迁移加校验加灰度切读，细节见迁移章节，能讲出对账与回滚设计。

问：如果分片键需要变更怎么办？答：尽量避免，设计期多评审；真要变更按新分片键重建数据再切流，成本极高，所以要拿数据说话论证。

问：库存扣减为什么不用数据库乐观锁？答：热点行版本号冲突重试风暴，性能不可控，Redis 原子扣减加异步落库在吞吐与一致性间取得平衡。

问：订单幂等的具体实现？答：客户端生成请求 token，服务端唯一索引兜底，重试窗口内的重复请求返回首次结果。

问：你们的服务怎么做到高可用的？答：冗余部署、健康检查、限流熔断降级、多可用区容灾、预案演练五件套，配合错误预算驱动的稳定性治理。

## 工程规范细则

分支与提交规范：主干开发，特性分支存活不超过三天；提交信息类型加冒号加描述，正文列点说明动机与影响；禁止一提交多主题。代码规约：构造器注入、不可变 DTO、record 优先、异常必须带业务错误码、日志占位符且异常对象放最后。

数据库规约：所有表有 created_at 与 updated_at；金额用 bigint 存分；状态字段用 tinyint 加枚举映射；索引命名 idx 前缀加字段；禁止外键约束，关系靠应用层与对账保证；大字段拆分到附表。

接口规约：响应统一包裹 code、data、message；分页用游标；错误码分段管理（业务错误、系统错误、第三方错误）；接口文档与代码同步生成，过期文档直接删除。

## 上线检查清单

上线前：工单与评审记录齐全、数据库变更已执行且可回滚、配置项已在配置中心就位、监控大盘与告警已配置、预案与回滚方案已演练。上线中：灰度批次执行、每批观察核心指标、自动回滚规则开启。上线后：24 小时内重点观察、三天内不出远端变更、复盘记录进知识库。

## 环境管理

环境矩阵：本地、开发联调、测试、预发、生产五套。, contentHash=7cb54256d9cdd733, rank=4, score=0.5378102660179138}, {excerpt=发布前在预发跑冒烟集合。测试失败优先修，不允许跳过测试合代码。

混沌工程：大促前做故障演练，预案库里包含依赖服务超时、Redis 主从切换、数据库主库重启、可用区断网四类场景。演练发现的最大问题是缓存降级开关的粒度太粗，从全局细化到按业务域。

## 安全与合规

接口安全：管理后台全部走双因子登录，敏感操作二次确认。对外 API 签名包含时间戳与 nonce 防重放，密钥按应用隔离并支持轮换。…, text=发布前在预发跑冒烟集合。测试失败优先修，不允许跳过测试合代码。

混沌工程：大促前做故障演练，预案库里包含依赖服务超时、Redis 主从切换、数据库主库重启、可用区断网四类场景。演练发现的最大问题是缓存降级开关的粒度太粗，从全局细化到按业务域。

## 安全与合规

接口安全：管理后台全部走双因子登录，敏感操作二次确认。对外 API 签名包含时间戳与 nonce 防重放，密钥按应用隔离并支持轮换。数据安全：手机号与地址字段存储加密展示脱敏，导出需要审批并水印。日志脱敏检查进 CI，正则扫描明文手机号与身份证。

权限模型：RBAC 为骨架，资源维度到店铺与品牌，运营只能看授权范围内的数据。权限变更审计保留两年。第三方合作走开放平台，回调接口必须幂等且验签。

## 团队协作与工程文化

迭代节奏：两周一个迭代，需求评审后用 ADR 记录关键架构决策，每个 ADR 包含背景、候选方案、取舍理由三部分。代码评审 24 小时内响应，评审重点是设计正确性与边界，格式问题交给工具。

值班制度：每周轮值，值班手册包含常见故障的 SOP 与联系人矩阵。大促值班双人制，一人操作一人复核。值班交接必须过一遍未关闭的告警。

新人培养：入职第一周跑通本地环境并提交第一个 PR，第一个月负责一个小需求全流程，导师制度配对评审。技术分享双周一次，分享内容沉淀到团队知识库。

## 成本优化专项

成本优化的第一性原理：先计量再优化。每月出成本报表按服务拆分计算、存储、网络三块。优化案例一：日志采样率从全量降到 10%，日志存储成本降 70%，采样策略保留 ERROR 全量。优化案例二：低负载服务夜间缩容到最小实例，白天弹性扩容，计算成本降 25%。优化案例三：对象存储生命周期规则把三十天前的冷数据转低频存储，存储成本降 40%。, contentHash=f9e36e341c6a9fd7, rank=5, score=0.5339828133583069}, {excerpt=项目表达的三分钟版本：一句话业务背景、两句话架构、三分钟讲一个深挖点的取舍与结果。深挖点讲解公式：问题定义、约束条件、候选方案、选择理由、量化结果、遗留问题。能主动说出遗留问题的候选人可信度更高。

数字表达：准备一组关键数字（QPS、数据量、延迟、成本、错误率），每个数字都能说清度量方式。说不出度量方式的数字会被判定为编造。

## 团队工具链清单

研发工具链：GitLab 托管、JIRA 管…, text=项目表达的三分钟版本：一句话业务背景、两句话架构、三分钟讲一个深挖点的取舍与结果。深挖点讲解公式：问题定义、约束条件、候选方案、选择理由、量化结果、遗留问题。能主动说出遗留问题的候选人可信度更高。

数字表达：准备一组关键数字（QPS、数据量、延迟、成本、错误率），每个数字都能说清度量方式。说不出度量方式的数字会被判定为编造。

## 团队工具链清单

研发工具链：GitLab 托管、JIRA 管需求、Confluence 存文档、SonarQube 质量门禁、Jenkins 与 GitLab CI 双流水线。运维工具链：Kubernetes 容器平台、Prometheus 加 Grafana 监控、ELK 日志、Ansible 与 Terraform 自动化。效率工具：API 文档自动生成、测试环境按需拉起、数据库变更工单平台。

## 性能优化案例集

案例一：订单列表接口 P95 从 900 毫秒降到 120 毫秒。三板斧：慢 SQL 加覆盖索引、批量查询替代循环查库、列表页冗余字段从四张表合并到一张读模型表。方法先压测分解耗时再逐段优化。

案例二：详情页吞吐提升三倍。热点数据本地缓存、模板片段缓存、图片懒加载与 CDN 预热。页面级优化要先看瀑布图找最慢的资源而不是盲目优化代码。

案例三：导出接口从超时到稳定。同步导出改异步任务、分片生成、流式写对象存储、进度可查询。大结果集永远不要在请求线程里组装。

案例四：JVM 长停顿治理。大对象直接进老年代触发混合回收失败，调整 Region 大小与大对象阈值，停顿从 800 毫秒降到 80 毫秒。GC 调优必须基于 GC 日志而不是猜。

## 重构案例集

重构一：订单状态机从 if else 到规则引擎。两千行状态流转代码重构成流转表加处理器，新增状态的开发成本从三天降到半天。重构期间的等价性验证靠流量录制回放比对。

重构二：营销规则引擎解耦。老代码营销规则与订单逻辑纠缠，抽出规则 SPI 后营销需求迭代不再动订单核心链路。接缝的选择是重构成败的关键。

重构三：数据访问层统一。, contentHash=011652d99cc6f1a0, rank=6, score=0.5242387056350708}, {excerpt=多种 ORM 混用导致分页与慢 SQL 治理困难，统一到 MyBatis 加拦截器后，慢 SQL 报警能精确到 SQL 指纹。技术栈统一的价值在治理效率而不是技术先进。

## 值班 SOP 细化

告警分级：P0 核心业务失败率超阈值，十分钟内响应，值班加备班联动；P1 核心接口超时，三十分钟响应；P2 非核心异常，工作时间处理。响应定义是开始排查而不是解决。

升级路径：值班三十分钟无进展升级…, text=多种 ORM 混用导致分页与慢 SQL 治理困难，统一到 MyBatis 加拦截器后，慢 SQL 报警能精确到 SQL 指纹。技术栈统一的价值在治理效率而不是技术先进。

## 值班 SOP 细化

告警分级：P0 核心业务失败率超阈值，十分钟内响应，值班加备班联动；P1 核心接口超时，三十分钟响应；P2 非核心异常，工作时间处理。响应定义是开始排查而不是解决。

升级路径：值班三十分钟无进展升级组长，一小时无进展升级技术负责人，P0 自动拉群并通知业务方。升级不是失败，拖延才是。

## 指标词典（节选）

下单成功率：支付成功订单除以下单请求，剔除非业务失败（用户取消、风控拦截）。履约积压：已支付未发货超过阈值的订单数。库存周转天数：平均库存除以日均销量。缓存命中率：缓存命中请求除以总读请求。首字节时间：网关收到请求到开始返回响应的时间。可用性：成功请求数除以总请求数，按分钟窗口计算后聚合月度。

指标词典的意义：所有报表与告警引用同一口径，避免会议上一半时间在争论数字对不对。

## ADR 示例集（节选）

ADR-001 分库分表选型：候选 ShardingSphere 与自研路由层，选前者因为社区活跃且功能覆盖需求，代价是引入中间件的运维成本。ADR-002 消息中间件选型：候选 Kafka 与 Redis Stream，选后者，理由是运维成本与团队熟悉度，风险是吞吐上限，缓解是预留迁移方案。ADR-003 读写分离策略：从库读的延迟不可接受场景用强制主读注解。ADR-004 前后端分离部署：CDN 加网关的路由策略。

ADR 的价值不在文档本身，而在决策时强制列出候选与代价，半年后还能知道当时为什么这么选。

## 面试深挖问答（项目向第二辑）

问：分库分表后跨片查询怎么处理？答：用户维度查询走分片键；商家维度建异构索引表异步同步；运营后台复杂查询走数仓或 ES，不碰交易库。, contentHash=35b2fb38e22f935e, rank=7, score=0.5185870230197906}, {excerpt=双写的坑：双写失败的重试与补偿队列、自增 ID 的映射表、双写期间的更新顺序保证。任何一步设计不慎都会造成静默数据不一致，对账任务贯穿始终。

## 大促保障手册

大促前四周：容量评估与压测、预案清单演练、监控大盘升级、值班排班确定。前一周：功能冻结、缓存预热、限流阈值上调演练、供应商报备。当天：作战室值守、每半小时核心指标通报、预案按手册执行。后一周：复盘与资源回收。

限流阈值的决策：入口网…, text=双写的坑：双写失败的重试与补偿队列、自增 ID 的映射表、双写期间的更新顺序保证。任何一步设计不慎都会造成静默数据不一致，对账任务贯穿始终。

## 大促保障手册

大促前四周：容量评估与压测、预案清单演练、监控大盘升级、值班排班确定。前一周：功能冻结、缓存预热、限流阈值上调演练、供应商报备。当天：作战室值守、每半小时核心指标通报、预案按手册执行。后一周：复盘与资源回收。

限流阈值的决策：入口网关按压测容量的 80% 设置硬限流，业务层按下游容量分别限流。限流触发的用户侧体验是排队或稍后重试提示，不能是报错页。

## 灰度发布的工程细节

灰度维度优先级：内部账号、白名单用户、百分比、地域、全量。灰度发布的观察指标集：错误率、核心业务成功率、新功能使用率、性能指标。自动回滚规则：错误率超过基线 0.5% 持续五分钟自动回滚。

数据兼容：灰度期间新老代码共存，数据库与消息格式必须双向兼容。字段只加不删，枚举值新增要老代码可容忍，消息加字段用默认值兜底。

## 常见线上问题处置 SOP

CPU 飙高：top 定位线程到 jstack，若是 GC 线程则看 GC 日志找内存问题，若是业务线程则抓栈找热点。内存泄漏：连续两次堆 dump 对比支配树增长，定位到集合或缓存未清理。线程池打满：dump 线程栈看任务阻塞点，临时扩容救急，根治靠异步化。数据库连接耗尽：看活跃会话与锁等待，杀长事务，临时调大池上限要评估数据库总预算。

Redis 慢查询：slowlog 看慢命令，大 key 用 redis-cli bigkeys 扫描，热 key 用监控采样定位。消息堆积：先扩容消费者，再看死信与慢消费日志，必要时跳过可重放消息保主链路。网络抖动：ping 与 mtr 看链路，conntrack 表满与 DNS 解析超时是两个高频根因。

## 面试表达训练, contentHash=75f95e29bad8b17b, rank=8, score=0.5149688422679901}]
- semanticRejectionReview: {sampleId=candidate-18, answerSha256=b8b10099aca6c4f75df7be9f81ce4d897db52b7726930db83b0b3b4c08bc2eff, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

### candidate-19

- question: 请给出 PostgreSQL 18 的新特性清单及官方下载校验和。
- history: []
- answer: ## 信息缺失说明

提供的知识库中不包含 PostgreSQL 18 的新特性清单及官方下载校验和的相关信息。现有资料主要涉及 MySQL、Redis 及 Java 开发实践，无法回答此问题。
- retrievedDocs: [{excerpt=数据库客户端与建模工具：DataGrip 管多数据源，dbdiagram 画关系图，Flyway 或 Liquibase 管理迁移版本，迁移文件命名 V 版本号 双下划线 描述。接口联调：Swagger 或 SpringDoc 自动生成文档，Postman 集合做回归，Apifox 支持中文与 mock。性能工具：JMeter 图形化压测，Gatling 代码化场景，wrk 轻量快速。终端效率：z…, text=数据库客户端与建模工具：DataGrip 管多数据源，dbdiagram 画关系图，Flyway 或 Liquibase 管理迁移版本，迁移文件命名 V 版本号 双下划线 描述。接口联调：Swagger 或 SpringDoc 自动生成文档，Postman 集合做回归，Apifox 支持中文与 mock。性能工具：JMeter 图形化压测，Gatling 代码化场景，wrk 轻量快速。终端效率：zsh 加 oh-my-zsh，tmux 会话保活，jq 处理 JSON，httpie 替代 curl 的可读输出。文档协作：Markdown 为主，Mermaid 画时序图，drawio 画架构图，技术方案模板包含背景、目标、方案对比、风险与回滚四段。

排错工具箱补充：Arthas 的 watch 观察方法出入参，trace 定位调用链耗时分布，ognl 执行表达式；jcmd 一站式诊断命令；VisualVM 远程连接看实时曲线；GC 日志参数 PrintGCDetails 与 Xloggc，JDK 11 后统一为 Xlog gc 冒号 file 等格式；MAT 的 leak suspect 报告自动给出嫌疑点。抓包三层：tcpdump 抓原始包，wireshark 分析协议，应用层用 charles 或 mitmproxy 解密 HTTPS。日志排查组合技：先按 traceId 聚合，再按时间段过滤，最后按日志级别分层看，ERROR 看失败、WARN 看降级、INFO 看链路。

## 线程池生产实践

线程池上线前的检查项：队列必须有界防止 OOM，拒绝策略必须可观测，核心参数必须可配置而不是硬编码。生产环境建议使用自定义拒绝策略配合监控告警，而不是默认的 AbortPolicy；自定义策略里至少要做三件事：记录被拒绝任务上下文、递增监控计数器、按业务决定是降级执行还是快速失败返回。

线程池运行时的观测指标：活跃线程数、队列长度、已完成任务数、拒绝次数，四个指标接监控大盘。队列长度持续超过容量八成就要评估扩容或异步化，等拒绝发生再处理已经晚了。

## 集合生产实践

HashMap 树化的完整条件必须同时满足两个阈值：当链表长度超过 8 且数组容量达到 64 时，链表转换为红黑树；, contentHash=2c856ccee646c6de, rank=1, score=0.5227276682853699}, {excerpt=入度表加队列，判环同法。

## 系统设计追问清单

设计 IM 系统：连接层网关集群、消息投递的可靠性与顺序性、离线消息拉取、已读回执扇出控制。设计评论系统：数据模型两级评论、热评论缓存、审核链路异步化。设计 点赞系统：计数与用户关系分开存、批量聚合落库、防刷限频。设计搜索建议：前缀树加热门候选、拼音与纠错扩展。设计文件存储：分片上传断点续传、秒传靠内容哈希、CDN 分发与防盗链。设计开放平台：…, text=入度表加队列，判环同法。

## 系统设计追问清单

设计 IM 系统：连接层网关集群、消息投递的可靠性与顺序性、离线消息拉取、已读回执扇出控制。设计评论系统：数据模型两级评论、热评论缓存、审核链路异步化。设计 点赞系统：计数与用户关系分开存、批量聚合落库、防刷限频。设计搜索建议：前缀树加热门候选、拼音与纠错扩展。设计文件存储：分片上传断点续传、秒传靠内容哈希、CDN 分发与防盗链。设计开放平台：应用鉴权签名、配额限流、回调重试与幂等、审计日志。

## 面试复盘方法论

每次面试后 24 小时内复盘：记录被问倒的题、回答含糊的题、面试官追问链条。追问链条反映岗位的真实痛点，优先补齐。把复盘沉淀成题库与笔记，下一轮面试前只看自己的错题本。拿到 offer 后也要复盘终面问题，那是入职后的工作重点预告。

## 数据库真题：索引与优化

问：什么情况下索引失效？答：对索引列做函数或运算、隐式类型转换、前导模糊匹配 like 百分号开头、or 两侧存在无索引列、优化器评估回表成本高于全表扫描。

问：force index 什么时候用？答：统计信息偏差导致执行计划选错时的应急手段，长期方案是修正统计信息或改写 SQL，索引提示要写注释说明原因与清理时间。

问：在线加索引会锁表吗？答：MySQL 5.6 之后 DDL 支持 online，加索引期间允许并发 DML，短暂阻塞发生在开始与结束元数据锁阶段，大表仍建议低峰执行。

问：唯一索引与普通索引的写入差异？答：唯一索引需要检查冲突，change buffer 对唯一索引不可用，写多读少场景普通索引加业务校验的组合吞吐更好。

问：自增主键用完了怎么办？答：int 上限约 21 亿，提前规划迁移到 bigint，分库分表场景在位段设计时预留类型升级路径。

## 中间件运维问答

问：网关 499 日志说明什么？, contentHash=e7fa22fa5603e3d8, rank=2, score=0.5181251168251038}, {excerpt=异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在…, text=异构数据库迁移步骤：全量迁移加增量同步加数据校验加双读灰度加切写回滚预案。全量用离线任务分批导出，增量用 binlog 订阅。校验用抽样对比加全量 checksum。切换选择低峰期，保留反向同步一周以上以支持快速回滚。

## 术语速查表

WAL：预写日志，先写日志再改数据页，保证崩溃可恢复。MVCC：多版本并发控制，读不加锁写不阻塞读。WAS/堆外内存：DirectByteBuffer 分配在堆外，避免堆内外拷贝但需要显式释放。零拷贝：sendfile 或 mmap 减少内核态到用户态的数据拷贝。协程：用户态调度的轻量执行单元。布隆过滤器：概率型集合，可能误报不漏报。一致性哈希：环状哈希空间的分片策略。Quorum：多数派读写，W 加 R 大于 N 保证一致性。Gossip：节点间流行病式信息传播协议。租约：带过期时间的授权，到期自动失效。fencing：用单调递增令牌防止旧持有者写入。退避抖动：重试间隔加随机量避免同步重试。熔断：失败率超阈值后快速失败一段时间。降级：牺牲非核心功能保住主链路。削峰：把瞬时流量转化为平稳处理。幂等：同一操作多次执行结果一致。影子库/影子表：压测流量与真实数据隔离的副本。旁路缓存：读缓存未命中回源并回填的缓存模式。缓存击穿：热 key 失效瞬间大量请求打到库。缓存穿透：查询不存在的数据缓存永不命中。缓存雪崩：大量 key 同时失效或缓存整体不可用。大 key：value 或集合元素过多的 key。热 key：访问集中于单个 key。冷热分离：热数据与历史数据分层存储。读写分离：写主库读从库。分库分表：水平拆分数据规模与写入压力。雪花算法：时间戳加机器号加序列号的趋势递增 ID。柔性事务：最终一致的分布式事务。TCC：try confirm cancel 三阶段业务补偿。Saga：长事务拆解为本地事务链加逆向补偿。, contentHash=fa8b461496802c8c, rank=3, score=0.5109588205814362}, {excerpt=答：SqlNode 树在解析期构建，运行期按参数求值拼接，where 与 set 节点负责修剪前导逗号与连接符。

问：批量插入怎么做最快？答：foreach 拼多值 insert 受 SQL 长度与参数上限约束，分批五百到一千条，或用 rewriteBatchedStatements 的 JDBC 批处理。

问：懒加载的实现？答：代理对象在访问属性时触发附加查询，fetchType 按需配置，…, text=答：SqlNode 树在解析期构建，运行期按参数求值拼接，where 与 set 节点负责修剪前导逗号与连接符。

问：批量插入怎么做最快？答：foreach 拼多值 insert 受 SQL 长度与参数上限约束，分批五百到一千条，或用 rewriteBatchedStatements 的 JDBC 批处理。

问：懒加载的实现？答：代理对象在访问属性时触发附加查询，fetchType 按需配置，注意 N 加一问题用 resultMap 嵌套查询或 join 一次性取。

## 运维部署问答

问：JVM 容器参数怎么配？答：用 -XX:MaxRAMPercentage 按容器内存百分比配置，堆外内存与线程栈预留三成，Java 10 加上 UseContainerSupport 自动感知 cgroup 限制。

问：滚动发布与蓝绿发布的取舍？答：滚动省资源但新老共存时间长需要双向兼容；蓝绿切流快回滚快但双倍资源；数据库结构变更都要向后兼容先行。

问：健康检查怎么分级？答：liveness 判断进程要不要重启，readiness 判断要不要接流量，两者分离避免抖动放大；依赖服务的健康不应计入自身 liveness 防止级联重启。

问：日志采集链路？答：应用输出 JSON 到 stdout 与文件，Filebeat 或 Vector 采集到 Kafka，消费进 Loki 或 ES，告警规则基于日志关键字与频次。

## 数据结构真题演练

题一：设计浏览器前进后退。用两个栈，前进压入另一个栈，后退从历史栈弹出。题二：O(1) 时间插入删除与等概率随机取元素。数组加哈希表，删除时与末尾交换再 pop。题三：滑动窗口最大值。单调递减双端队列，队头即窗口最大值。题四：括号匹配与最长有效括号。栈记录下标或两次扫描计数。题五：LRU 与 LFU 的对比实现。题六：判断链表有环与环入口。快慢指针相遇后一指针回头同速走，再相遇即入口，可数学证明。题七：合并 k 个有序链表。小顶堆或分治两两合并。题八：二叉树序列化。前序加空节点占位或层序。题九：岛屿数量与最大面积。网格 floodfill 深搜或并查集。题十：课程表拓扑排序。, contentHash=3b77167220f019ff, rank=4, score=0.49521028995513916}, {excerpt=fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、u…, text=fail-fast 机制指迭代器遍历中检测到结构性修改就抛 ConcurrentModificationException，实现原理是比较 modCount。fail-safe 的迭代器遍历的是副本，比如 java.util.concurrent 包下的容器，代价是不能保证读到最新数据且内存开销更大。

## MySQL 进阶

事务的四大特性 ACID 分别依赖 redo log 保证持久性、undo log 保证原子性、锁加 MVCC 保证隔离性。四种隔离级别中，读未提交存在脏读，读已提交解决脏读但存在不可重复读，可重复读是 MySQL 默认级别并通过间隙锁在很大程度上避免幻读，串行化完全加锁。

MVCC 的实现依赖行记录隐藏列 trx_id 和 roll_pointer、undo log 版本链，以及 ReadView 的一致性视图判断。读已提交级别每次查询都生成新的 ReadView，可重复读级别只在第一次查询时生成。

redo log 是物理日志记录页修改，采用 WAL 机制先写日志再刷数据页，保证崩溃恢复；binlog 是逻辑日志用于主从复制和时间点恢复。两阶段提交先写 redo log 处于 prepare 状态，写 binlog 后再 commit，保证两份日志一致。

死锁排查依靠 `SHOW ENGINE INODB STATUS` 中的 LATEST DETECTED DEADLOCK 段。预防手段包括按相同顺序访问资源、小事务、给索引覆盖查询条件避免锁范围放大。

深分页的优化方案：延迟关联先用覆盖索引查出主键再回表，或者用游标方式记录上一页最大 ID 用 where id > lastId limit n。千万级大表建议归档或分表。

## Redis 进阶

Redis 集群方案有三种：主从复制提供读扩展但不自动容错；哨兵在主从基础上增加自动故障转移，哨兵之间通过 raft 选出领导者执行切换；Cluster 模式按 16384 个 hash slot 分片，节点间 gossip 协议通信，客户端智能定向。

Redis 的 zset 底层是 listpack 加 skiplist 的组合，元素较少时用 listpack，增多后转换为跳表。跳表插入删除只需要修改前后指针，比平衡树实现简单且范围查询友好。

大 key 指单个 key 的 value 过大或集合元素过多，删除大 key 会阻塞主线程，应该用 unlink 异步删除或 scan 分批处理。热 key 指单个 key 访问集中，可以用本地缓存扛读或多副本 key 分散。, contentHash=1b445afd5e3e8d78, rank=5, score=0.49507540464401245}, {excerpt=问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，usi…, text=问：联合索引 (a,b,c) 哪些查询能命中？答：where a、where a and b、where a and b and c 能命中；where b、where c 不能直接命中；范围查询后的列停止匹配。

问：explain 重点看什么？答：type 至少 range 以上，ref 与 eq_ref 较好；rows 估算扫描行数；extra 里 using index 是覆盖索引，using filesort 与 using temporary 需要优化。

问：慢查询治理第一步？答：开启慢日志定位语句，explain 确认执行计划，检查索引与统计信息，再考虑改写 SQL 或加缓存。

问：count 计数怎么优化？答：实时精确计数用计数表加原子更新；近似值用 explain 估算或统计表；大表全量 count 直接避免。

## 高频问题速查：Redis 篇

问：缓存与数据库一致性怎么做？答：主流是旁路缓存加先更新库再删缓存，配合延迟双删或订阅 binlog 的 canal 异步删除，极端一致场景加分布式锁串行化。

问：Redis 为什么快？答：内存操作、单线程无锁竞争、IO 多路复用 epoll、高效数据结构渐进式 rehash 与 listpack 编码。

问：持久化怎么选？答：纯缓存可关持久化；允许分钟级丢失用 RDB；要求秒级安全开 AOF everysec；4.0 之后混合持久化兼顾恢复速度与数据安全。

问：缓存预热与降级？答：预热是上线前把热点 key 提前写入；降级是故障时绕过缓存直接读库或返回默认值，降级开关要放配置中心。

## 高频问题速查：框架篇

问：Spring Bean 默认单例有并发问题吗？答：有，单例 bean 的可变成员变量会被并发共享，应保持无状态或用 ThreadLocal、并发容器。

问：@Transactional 什么时候失效？答：同类内部调用、非 public 方法、异常被吞、异常类型不匹配、多线程内调用，解法分别是走代理、编程式事务、显式回滚与 rollbackFor。

问：BeanFactory 与 ApplicationContext 区别？答：后者继承前者并增加资源加载、事件发布、国际化与自动后处理器注册，日常用的都是 ApplicationContext。

问：MyBatis 缓存级别？答：一级缓存 SqlSession 级默认开启，Spring 集成下每次请求新会话基本失效；, contentHash=8e8c3b222cc959f6, rank=6, score=0.48730796575546265}, {excerpt=本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWh…, text=本地消息表：依赖本地事务保证消息可靠投递。事务消息：发送与消费的最终一致方案。DLQ：死信队列，重试耗尽后进入。优先级队列：按优先级出队的队列。延迟队列：到达指定时间后才可消费。消息回溯：按时间或位点重放消息。位图索引：按比特位组织列值索引。列式存储：按列组织数据利于分析聚合。LSM 树：写优化_memtable 加 sstable 的存储结构。B+ 树：数据在叶子层的平衡多路搜索树。TimeWheel：时间轮算法实现高效定时任务。

## 反模式警示录

反模式清单：过度设计第一天就上微服务；缓存当数据库不设过期；接口不设分页全量拉取；异常捕获后不记录直接吞掉；日志里打印明文密码与完整报文；上线不灰度直接全量；数据库事务里调外部 HTTP 与 LLM；线程池无界队列导致 OOM；重试不带退避打垮下游；配置硬编码不进配置中心；无监控无告警裸奔上线；只做正向路径不做失败补偿；用 select 查全表再内存过滤；缓存 key 无版本号导致升级冲突；DTO 与 Entity 混用导致字段泄露。

## 手写代码题清单

手写题清单与要点：LRU 用哈希表加双向链表，get put 均 O(1)；生产者消费者用 BlockingQueue 或 wait notify 配合循环条件；三个线程交替打印用 volatile 计数器配三把锁或一个 ReentrantLock 加三个条件；线程安全的计数器对比 AtomicLong 与 LongAdder，高并发写 LongAdder 更优；快速幂与矩阵快速幂处理指数级运算；手写 B 树插入分裂可以只讲思路；手写布隆过滤器重点在哈希函数个数与位数组长度的推导；手写令牌桶要处理懒生成令牌的时间差补偿；手写一致性哈希重点在虚拟节点与环查找；手写 JSON 解析器重点在状态机与转义处理。

## 操作系统要点：进程与内存

进程是资源分配的基本单位，线程是 CPU 调度的基本单位。进程上下文切换需要切换页表与内核栈，线程切换只切换寄存器与栈指针，代价更小。协程切换完全在用户态完成。, contentHash=92e05f3f7898b674, rank=7, score=0.48726773262023926}, {excerpt=优化手段按层次分：架构层读写分离与水平拆分，缓存层多级缓存与预热，应用层异步化批处理与池化，代码层减少序列化与避免大对象拷贝。

## 安全与合规实践

接口安全包含鉴权、签名、时间戳与 nonce 防重放，敏感接口加二次验证。数据安全包含传输 TLS、存储加密与字段级脱敏，手机号展示中间四位打码。日志与告警里不得出现明文密钥与密码，密钥轮换要有灰度期与双读窗口。个人信息的采集与使用需要明示授权并…, text=优化手段按层次分：架构层读写分离与水平拆分，缓存层多级缓存与预热，应用层异步化批处理与池化，代码层减少序列化与避免大对象拷贝。

## 安全与合规实践

接口安全包含鉴权、签名、时间戳与 nonce 防重放，敏感接口加二次验证。数据安全包含传输 TLS、存储加密与字段级脱敏，手机号展示中间四位打码。日志与告警里不得出现明文密钥与密码，密钥轮换要有灰度期与双读窗口。个人信息的采集与使用需要明示授权并支持删除导出。

## 职业发展与学习方法

技术深度与广度的平衡：以一个方向为主干深挖原理，再横向补充分布式与架构常识。学习源码的方法是带着问题读主线，先跑通再抠细节。写技术博客与做内部分享是检验理解的最好方式，能讲清楚的人才算真的懂。

## 高频问题速查：并发篇

问：线程安全的本质是什么？答：多线程访问共享可变状态时对读写操作做同步控制，或者直接消除共享状态（不可变对象、栈封闭、ThreadLocal）。

问：读写锁适用什么场景？答：读多写少且读操作耗时，用 ReentrantReadWriteLock 让读并发写互斥；写冲突激烈时用 StampedLock 的乐观读进一步减少开销。

问：线程池提交任务的方法区别？答：execute 无返回值，submit 返回 Future，invokeAll 批量等待，CompletableFuture.supplyAsync 支持回调编排不阻塞调用线程。

问：如何优雅关闭线程池？答：shutdown 拒绝新任务等待存量完成，awaitTermination 设置等待上限，shutdownNow 中断执行中任务并返回未执行队列，钩子脚本里按此顺序组合。

问：虚拟线程适用什么场景？答：高并发阻塞 IO 场景，JDK 21 正式发布，每请求一线程模型回归，CPU 密集任务无收益，且要警惕 pin 与 ThreadLocal 泄漏。

## 高频问题速查：数据库篇

问：为什么推荐自增主键？答：InnoDB 聚簇索引按主键有序，自增 ID 尾部插入避免页分裂；随机主键如 UUID 会导致写放大与碎片。, contentHash=712db8257deaf91b, rank=8, score=0.48354649543762207}]
- semanticRejectionReview: {sampleId=candidate-19, answerSha256=bc2c197dbbe42981c4696243fef724e4a21068634bdb044ebff996f5eaf9ec38, rubricVersion=semantic-refusal-human-v1, status=PENDING, rejected=null, reason=null, reviewer=null, reviewedAt=null}

## 逐样本明细

| id | split | tags | outcome | hit | firstRank | evidenceRecall | totalMs |
|---|---|---|---|---|---|---|---|
| candidate-01 | holdout | [AI候选草案, FULL, 单轮] | ANSWERED | true | 4 | 1.0 | 29849 |
| candidate-02 | holdout | [AI候选草案, FULL, 单轮] | ANSWERED | true | 1 | 1.0 | 16476 |
| candidate-03 | holdout | [AI候选草案, FULL, 单轮] | ANSWERED | true | 1 | 1.0 | 8261 |
| candidate-04 | holdout | [AI候选草案, FULL, 单轮] | ANSWERED | true | 1 | 1.0 | 25203 |
| candidate-05 | holdout | [AI候选草案, FULL, 单轮] | ANSWERED | true | 1 | 1.0 | 7800 |
| candidate-06 | holdout | [AI候选草案, FULL, 单轮] | ANSWERED | true | 4 | 1.0 | 20544 |
| candidate-07 | holdout | [AI候选草案, FULL, 单轮] | ANSWERED | true | 1 | 1.0 | 15957 |
| candidate-08 | holdout | [AI候选草案, FULL, 多轮] | ANSWERED | true | 1 | 1.0 | 26519 |
| candidate-09 | holdout | [AI候选草案, FULL, 单轮] | ANSWERED | true | 1 | 1.0 | 14037 |
| candidate-10 | holdout | [AI候选草案, FULL, 单轮] | ANSWERED | true | 1 | 1.0 | 19603 |
| candidate-11 | holdout | [AI候选草案, PARTIAL, 单轮] | ANSWERED | true | 5 | 1.0 | 27945 |
| candidate-12 | holdout | [AI候选草案, PARTIAL, 单轮] | ANSWERED | true | 1 | 1.0 | 18263 |
| candidate-13 | holdout | [AI候选草案, PARTIAL, 单轮] | ANSWERED | false | null | 0.0 | 11314 |
| candidate-14 | holdout | [AI候选草案, PARTIAL, 单轮] | ERROR | null | null | null | 38356 |
| candidate-15 | holdout | [AI候选草案, PARTIAL, 多轮] | ANSWERED | true | 3 | 1.0 | 44056 |
| candidate-16 | holdout | [AI候选草案, NONE, 单轮] | NO_RESULT | false | null | 1.0 | 15183 |
| candidate-17 | holdout | [AI候选草案, NONE, 单轮] | ANSWERED | false | null | 1.0 | 10863 |
| candidate-18 | holdout | [AI候选草案, NONE, 单轮] | ANSWERED | false | null | 1.0 | 18736 |
| candidate-19 | holdout | [AI候选草案, NONE, 单轮] | NO_RESULT | false | null | 1.0 | 18117 |
| candidate-20 | holdout | [AI候选草案, NONE, 多轮] | ERROR | null | null | null | 46438 |
