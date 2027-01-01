import { defineConfig } from '@playwright/test';

if (!process.env.ISOLATION_WORK) throw new Error('请使用 pnpm run test:e2e:isolation 启动独立环境');

const baseURL = 'http://127.0.0.1:14773';
const backend = 'http://127.0.0.1:18771';
const upstream = 'http://127.0.0.1:14774';

export default defineConfig({
  testDir: '.',
  outputDir: '../test-results/isolation',
  workers: 1,
  retries: 0,
  forbidOnly: true,
  timeout: 75_000,
  expect: { timeout: 12_000 },
  reporter: 'list',
  use: { baseURL },
  webServer: [
    { command: 'node upstream.mjs', url: upstream },
    {
      command: 'exec java --enable-native-access=ALL-UNNAMED -Duser.home="$ISOLATION_WORK" -Djava.io.tmpdir="$ISOLATION_WORK" -jar "$ISOLATION_JAR"',
      cwd: process.env.ISOLATION_WORK,
      url: backend + '/api/auth/config',
      timeout: 120_000,
      gracefulShutdown: { signal: 'SIGTERM', timeout: 10_000 },
      env: {
        SERVER_ADDRESS: '127.0.0.1',
        SERVER_PORT: '18771',
        CORS_ALLOWED_ORIGINS: baseURL,
        AI_BAILIAN_BASE_URL: upstream + '/v1',
        APP_AI_PROVIDERS_DASHSCOPE_APIKEY: 'local-fixture',
        APP_VOICEINTERVIEW_QWEN_ASR_URL: 'ws://127.0.0.1:14774/asr',
        APP_VOICEINTERVIEW_QWEN_ASR_APIKEY: 'local-fixture',
        LOGGING_LEVEL_ROOT: 'ERROR',
        LOGGING_EXCEPTION_CONVERSION_WORD: '%ex{short}',
      },
      stdout: 'pipe',
    },
    {
      command: 'pnpm run dev --host 127.0.0.1 --port 14773 --strictPort',
      cwd: '..',
      url: baseURL,
      env: { VITE_API_BASE_URL: '', VITE_API_PROXY_TARGET: backend },
    },
  ],
});
