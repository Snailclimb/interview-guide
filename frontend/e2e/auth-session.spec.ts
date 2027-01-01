import { expect, test, type BrowserContext, type Page, type Route } from '@playwright/test';
import type { UserSession } from '../src/types/auth';

const alice = { id: 2, username: 'alice', admin: false };
const bob = { id: 3, username: 'bob', admin: false };
const file = (name: string) => ({ name, mimeType: 'text/plain', buffer: Buffer.from(name) });
const success = (route: Route, data: unknown) =>
  route.fulfill({ json: { code: 200, message: 'success', data } });

async function mockAccounts(context: BrowserContext) {
  const state = { user: alice as UserSession | null, uploads: [] as string[] };
  await context.route('/api/**', route => {
    const request = route.request();
    const expected = request.headers()['x-expected-user-id'];
    const path = new URL(request.url()).pathname;
    if (path === '/api/resumes/upload') state.uploads.push(expected);
    if (expected && !state.user) return route.fulfill({ status: 401 });
    if (expected && expected !== String(state.user?.id)) {
      return route.fulfill({ status: 409, json: { code: 409, message: '登录账号已切换' } });
    }
    switch (path) {
      case '/api/auth/config':
        return success(route, { authEnabled: true, registrationEnabled: true });
      case '/api/auth/session':
        return state.user ? success(route, state.user) : route.fulfill({ status: 401 });
      case '/api/auth/csrf':
        return success(route, { headerName: 'X-CSRF-TOKEN', token: 'test-csrf' });
      case '/api/auth/logout':
      case '/api/auth/password':
        state.user = null;
        return success(route, null);
      case '/api/auth/login':
      case '/api/auth/register':
        state.user = bob;
        return success(route, bob);
      case '/api/resumes':
        return success(route, []);
      case '/api/resumes/upload':
        return success(route, { resume: { id: 1, analyzeStatus: 'COMPLETED' } });
      default:
        return route.abort();
    }
  });
  return state;
}

async function selectResume(page: Page) {
  await page.goto('/upload');
  await expect(page.getByTitle('alice')).toBeVisible();
  await page.locator('input[type=file]').setInputFiles(file('alice.txt'));
  await expect(page.getByText('alice.txt')).toBeVisible();
  return page.getByRole('button', { name: '加入上传队列 1 个文件' });
}

test('其他标签页退出再登录后丢弃旧文件，新选择的简历归属新账号', async ({ page, context }) => {
  const state = await mockAccounts(context);
  const other = await context.newPage();
  await other.goto('/history');
  await selectResume(page);
  await other.getByRole('button', { name: '退出登录' }).click();
  await expect(page.getByRole('heading', { name: '登录面试工作台' })).toBeVisible();
  await other.getByLabel('账号', { exact: true }).fill('bob');
  await other.getByLabel('密码', { exact: true }).fill('Pass1234');
  await other.getByRole('button', { name: '登录', exact: true }).click();
  await expect(page.getByTitle('bob')).toBeVisible();
  await expect(page).toHaveURL(/\/history$/);
  await page.goto('/upload');
  await expect(page.getByTitle('bob')).toBeVisible();
  await expect(page.getByText('alice.txt')).toHaveCount(0);
  await page.locator('input[type=file]').setInputFiles(file('bob.txt'));
  await page.getByRole('button', { name: '加入上传队列 1 个文件' }).click();
  await expect(page.getByText('已完成 1 个', { exact: true })).toBeVisible();
  expect(state.uploads).toEqual(['3']);
});

test('错过切换通知时，在获取 CSRF 时拦截旧账号的文件，不发送上传请求', async ({ page, context }) => {
  const state = await mockAccounts(context);
  const upload = await selectResume(page);
  state.user = bob;
  const csrf = page.waitForRequest('**/api/auth/csrf');
  await upload.click();
  expect((await csrf).headers()['x-expected-user-id']).toBe('2');
  await expect(page.getByTitle('bob')).toBeVisible();
  await expect(page).toHaveURL(/\/history$/);
  expect(state.uploads).toEqual([]);
});

test('重新聚焦仅在账号变化时清空待上传文件', async ({ page, context }) => {
  const state = await mockAccounts(context);
  await selectResume(page);
  const check = page.waitForResponse('**/api/auth/session');
  await page.evaluate(() => window.dispatchEvent(new Event('focus')));
  expect((await check).ok()).toBe(true);
  await expect(page.getByText('alice.txt')).toBeVisible();
  state.user = bob;
  await page.evaluate(() => window.dispatchEvent(new Event('focus')));
  await expect(page.getByTitle('bob')).toBeVisible();
  await expect(page.getByText('alice.txt')).toHaveCount(0);
});

test('不支持 BroadcastChannel 时，改密通知也能中止其他标签页等待 CSRF 的上传', async ({ page, context }) => {
  await context.addInitScript(() => { Reflect.deleteProperty(window, 'BroadcastChannel'); });
  const state = await mockAccounts(context);
  const other = await context.newPage();
  await other.goto('/settings');
  await other.getByLabel('当前密码', { exact: true }).fill('OldPass12');
  await other.getByLabel('新密码', { exact: true }).fill('NewPass12');
  await other.getByLabel('确认新密码').fill('NewPass12');
  let release!: () => void;
  const pending = new Promise<void>(resolve => { release = resolve; });
  await page.route('**/api/auth/csrf', async route => {
    await pending;
    await success(route, { headerName: 'X-CSRF-TOKEN', token: 'old-csrf' });
  });
  try {
    await page.goto('/upload');
    await page.locator('input[type=file]').setInputFiles([file('first.txt'), file('queued.txt')]);
    const csrf = page.waitForRequest('**/api/auth/csrf');
    await page.getByRole('button', { name: '加入上传队列 2 个文件' }).click();
    await csrf;
    await other.getByRole('button', { name: '更新密码' }).click();
    await expect(page.getByRole('heading', { name: '登录面试工作台' })).toBeVisible();
    release();
    await expect(other.getByRole('status')).toContainText('密码已更新');
    expect(state.uploads).toEqual([]);
  } finally {
    release();
  }
});

for (const mode of ['文字', '语音']) {
  test(`换号后退到${mode}创建页不会代新账号再次发起面试`, async ({ page, context }) => {
    await mockAccounts(context);
    const owners: string[] = [];
    await page.route('**/api/interview/skills', route => success(route, []));
    await page.route('**/api/interview/skills/parse-jd', route =>
      success(route, [{ key: 'JAVA', label: 'Java', priority: 'CORE' }]));
    await page.route('**/api/*/sessions', route => {
      const req = route.request();
      if (req.method() === 'GET') return success(route, []);
      owners.push(req.headers()['x-expected-user-id']);
      return route.fulfill({ json: { code: 500, message: '模拟创建失败' } });
    });

    await page.goto('/interview-hub');
    if (mode === '文字') {
      await page.getByRole('button', { name: '自定义 JD' }).click();
      await page.locator('textarea').fill('仅属于 Alice 的虚构订单平台 Java 后端研发岗位。'.repeat(3));
      await page.getByRole('button', { name: '解析面试方向' }).click();
    } else {
      await page.getByRole('button', { name: /^语音面试/ }).click();
    }
    await page.getByRole('button', { name: `开始${mode}面试` }).click();
    await expect.poll(() => owners).toEqual(['2']);
    await page.getByRole('navigation').getByText('简历管理', { exact: true }).click();
    await expect(page).toHaveURL(/\/history$/);
    await page.getByRole('button', { name: '退出登录' }).click();
    await page.getByLabel('账号', { exact: true }).fill('bob');
    await page.getByLabel('密码', { exact: true }).fill('Pass1234');
    await page.getByRole('button', { name: '登录', exact: true }).click();
    await expect(page.getByTitle('bob')).toBeVisible();
    await page.goBack();
    await expect(page).toHaveURL(/\/interview-hub$/);
    expect(owners).toEqual(['2']);
  });
}
