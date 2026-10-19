# 阶段 F：真实运行前的执行与取证工具

状态：**工具及本地回归完成，真实重跑未执行**。阶段 E 已提交为 `d2c0379`。本轮没有连接数据库、启动容器或调用真实模型；这里的参数文件只是可校验的示例，不是已验证的模型配置。D 的人工标签和 E 的独立性要求仍待完成。

## 1. 只检查配置

在仓库根目录执行：

```bash
POSTGRES_HOST=127.0.0.1 POSTGRES_PORT=15432 POSTGRES_DB=interview_guide \
REDIS_HOST=127.0.0.1 REDIS_PORT=16379 REDIS_DATABASE=1 \
RAG_EVAL_DATASET=v2 RAG_EVAL_SPLIT=dev RAG_EVAL_GENERATION=all \
RAG_EVAL_MODEL_OPTIONS_FILE=rag-eval/execution-f/model-options-example.json \
./gradlew :app:ragEvalPreflight --args='app/build/reports/rag-preflight' --no-daemon
```

预检查只读取显式环境变量和本地数据，不加载 `.env`、不连接服务、不重建库、不探测模型。返回 `configurationValid`、样本选择、未确认标签数、模型参数和隔离目标；报告不含密码或 Provider 密钥。配置错误也先保存新的 UUID 报告再失败退出。`services=NOT_CHECKED`，不能据此认为端口对应的服务可用或已隔离；`releaseQuality=UNEVALUATED`，40 条 PENDING 不会被当作人工验收通过。

真实任务仍会加载 `.env`（命令行环境优先）；正式运行时必须使用与预检查相同的显式参数，并自行核对 `.env` 中的其余配置。不要将预检查报告当成真实执行配置的签名。

## 2. 环境与请求参数

- 只允许 `localhost` / `127.0.0.1`，必须明确 PostgreSQL/Redis 端口和 Redis DB；拒绝默认 5432/6379 以及 Redis DB 0。端口数字本身不能证明隔离，仍需核对服务归属，不能停止其他项目服务。
- 只重建固定库 `interview_guide_rag_eval`，源库不能与评测库、postgres 或 template 库同名。源库连接设置为只读，仅复制 Provider 配置到评测库；密钥不写报告。
- 在管理库 `postgres` 取得会话级 advisory lock 后才 DROP/CREATE，锁保持到清理完成。未取得锁不执行 DDL；失去连接时不会另开无锁连接删库。初始化或清理异常必须处理，异常退出可能留下评测库，不能据此认为已清理。
- `RAG_EVAL_MODEL_OPTIONS_FILE` 严格要求 temperature/topP/maxTokens/seed 四个数值字段。仅包装评测中 RAG 实际取得的 Plain ChatClient，同步、流式及改写共用；不会修改 Provider 表默认参数或生产代码。
- 不提供参数文件时仍记录 `UNPINNED_PROVIDER_DEFAULT`，比较降级为描述性。提供文件后记录 `EVAL_CHAT_CLIENT_OVERRIDE` 和请求值。请求携带 seed 不等于供应商支持或保证复现；需要在真实运行中核对支持情况，不能悄悄删除不支持的参数后仍称固定条件。

隔离锁用 JDBC mock 验证，实际 Spring AI PgVectorStore 的查询向量捕获用 mock SQL/Embedding 验证；真实 PostgreSQL 锁争用、Provider 参数接受和端到端运行仍属于 F 未执行项。

## 3. 旧分隔符与生产配置的对照

`RAG_EVAL_SPLITTER=production` 使用当前修复后的 LF；`legacy-backslash` 只在测试配置中把有效 LF 替换为反斜杠，其余配置保留。快照与 metadata 的策略版本带 `-legacy-backslash-replay`。Spring 绑定后也校验实际有效字符与策略标识，生产解析器不退回旧实现。

以下命令会付费且重建评测库，本轮未执行。先准备独立 PostgreSQL+pgvector、Redis 和源库的 Provider 配置；密钥只从本地 `.env` 提供。

```bash
# 单次开发回归，全部 40 题生成；不是独立 holdout 验收。
RUN_RAG_EVAL=true POSTGRES_HOST=127.0.0.1 POSTGRES_PORT=15432 POSTGRES_DB=interview_guide \
REDIS_HOST=127.0.0.1 REDIS_PORT=16379 REDIS_DATABASE=1 \
APP_AI_RAG_REWRITE_ENABLED=false APP_AI_RAG_MERGE_ORIGINAL_QUERY=false \
APP_AI_RAG_VECTORIZATION_CHUNK_SIZE=800 RAG_EVAL_RUN_TAG=f-production \
RAG_EVAL_DATASET=v2 RAG_EVAL_SPLIT=dev RAG_EVAL_GENERATION=all \
RAG_EVAL_SPLITTER=production \
RAG_EVAL_MODEL_OPTIONS_FILE=rag-eval/execution-f/model-options-example.json \
./gradlew :app:ragEvaluation --no-daemon
```

分隔符消融应另做一对同代码、同数据、同模型参数的运行：先 `legacy-backslash`，再 `production`。仅检索实验可固定 `RAG_EVAL_GENERATION=none`（仍会产生 Embedding 调用）；不能用它替代上述生成验证。第二次运行前按 [E 的实验声明流程](../evaluation-e/README.md) 创建声明并传入 `RAG_EVAL_EXPERIMENT_FILE`，声明 `environment.vectorization.effectivePunctuationMarks` 和 `environment.vectorization.strategyVersion` 的确切 from/to 值；固定 Top K、阈值、Prompt、改写/融合等其他变量，不在两臂之间改代码或标签。比较工具会逐字段检查，未控制的差异不得手工改报告消除。

每轮重建库并重新 Embedding，可能存在供应商差异；有 seed 也不能承诺完全确定性。保留每轮成功/失败报告，不挑最好一次；追加重复次数与预算另行明确。历史 v1/v3 缺少参数等证据，与新运行只能做描述性比较。v2 预期未确认时质量矩阵保持未评估，不能为了取得数值把 PENDING 改成 REVIEWED。

## 4. 候选取证与验收

报告新增 `retrievalCorpus`（完整 chunk、索引、向量）、逐样本 `candidateAudit` 和单独的 `candidateAuditMs`。在实际 PgVectorStore 请求中捕获同一次查询向量，校验其顺序与 `attemptedQueries` 一致，再对该题 fixture 的全部 chunk 计算余弦参考排名，无额外 Embedding 请求。

每条候选记录正文哈希、证据锚点、相似度、参考排名、阈值与 Top K 位置、是否进入最终上下文；查询向量及其哈希一并保存。观察分为已选入、低于阈值、参考 Top K 外、并列/阈值边界、参考合格但未选入。**全量余弦参考排名不是 HNSW 实际候选轨迹**；多路融合、近似索引及浮点边界要独立分析，不能仅凭参考排名断言生产检索错误。

取证失败单列 `INCOMPLETE`，不把已经观测到的 ANSWERED/NO_RESULT 改成业务 ERROR。新报告声明 `candidateAuditRequired=true`，质量门禁检查逐题取证、查询顺序及候选数量，不只信顶层 COMPLETE；缺失时质量为 INCOMPLETE，业务执行是否成功仍独立报告。旧报告不追补字段。取证计算耗时不混入业务 `totalMs`，但取证本身会增加整轮执行开销。

真实交付仍须逐题说明 fact-03、para-02、ctx-04、fact-09、chunk-03/04 的锚点是否完整入块、候选排名、阈值/Top K 位置及检索得失，并统计 8 条 OOS 的业务/独立语义一致性。通过 D 工具导出新答案给人工复核；未确认的标签继续 PENDING。最后生成 E 的比较、固定回归证据与门禁报告，不以本轮工具测试替代发布质量验收。
