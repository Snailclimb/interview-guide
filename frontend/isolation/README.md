# 多账号隔离回归

在 `frontend/` 下执行，要求 JDK 25、Node.js 24、pnpm、Docker Compose v2 和 OpenSSL。

```sh
pnpm install --frozen-lockfile
pnpm exec playwright install chromium
pnpm run test:e2e:isolation
```

GitHub Actions 在推送到 `master` 和以它为目标的 PR 上运行同一命令。普通 Playwright 配置只运行 `e2e/`，本目录使用独立配置和单个 worker。可在命令后加 `accounts.spec.ts` 或 `switch.spec.ts` 单独运行。

- 每次构建 Spring Boot JAR，启动独立的 PostgreSQL/pgvector、Redis、RustFS 容器，使用随机凭据和宿主机端口。脚本退出时移除本次容器和卷。不要指定已有数据库或开发环境的凭据。
- Vite、Spring Boot 和本地模型服务分别使用 127.0.0.1 的 14773、18771、14774 端口。端口被占用时测试失败，避免误连开发服务。
- 浏览器与 HTTP 客户端通过 Vite 使用真实登录、Cookie、CSRF、WebSocket 和应用 API。只有模型应答和语音识别上游使用本地模拟，未启用云端语音合成。JD 用例故意让出题失败，预期业务码为 3006。
- `accounts.spec.ts` 核对账号归属、管理员边界、关联简历、读写和导出、评分与级联删除。跨账号操作必须返回约定的业务码且没有数据，普通的网络失败或 500 不算通过。
- `switch.spec.ts` 检查切换账号后退不会重发旧 JD，并覆盖退出登录前后关闭语音连接的两种顺序。测试会等待真实的 10 秒断线宽限期。
