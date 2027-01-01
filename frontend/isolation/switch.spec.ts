import { expect, test } from '@playwright/test';
import { Account, connectVoice, texts, voices, voiceConfig } from './account';

test('无简历 JD 出题失败后离开，换号后退不会替 B 提交 A 的 JD', async ({ page, request }) => {
  const a = new Account(page.request, 'jd_alice');
  const b = new Account(request, 'jd_bob');
  await a.authenticate();
  await b.authenticate();

  const jd = 'ISOLATION_JD 虚构甲公司订单平台 Java 开发岗位，负责缓存、事务和消息队列。'.repeat(3);
  const owners: string[] = [];
  page.on('request', req => {
    if (req.method() === 'POST' && new URL(req.url()).pathname === texts) {
      owners.push(req.headers()['x-expected-user-id']);
    }
  });
  await page.goto('/interview-hub');
  await page.getByRole('button', { name: '自定义 JD' }).click();
  await page.locator('textarea').fill(jd);
  await page.getByRole('button', { name: '解析面试方向' }).click();
  const creation = page.waitForResponse(res =>
    res.request().method() === 'POST' && new URL(res.url()).pathname === texts);
  await page.getByRole('button', { name: '开始文字面试' }).click();
  const response = await creation;
  expect(response.request().postDataJSON().jdText).toBe(jd);
  expect((await response.json()).code).toBe(3006);
  await expect(page.getByText('创建面试失败，请重试')).toBeVisible();

  await page.getByRole('navigation').getByText('简历管理', { exact: true }).click();
  await expect(page).toHaveURL(/\/history$/);
  await page.getByRole('button', { name: '退出登录' }).click();
  await page.getByLabel('账号', { exact: true }).fill(b.username);
  await page.getByLabel('密码', { exact: true }).fill(b.password);
  await page.getByRole('button', { name: '登录', exact: true }).click();
  await expect(page.getByTitle(b.username)).toBeVisible();
  await page.goBack();
  await expect(page).toHaveURL(/\/interview-hub$/);
  await expect(page.getByRole('button', { name: '自定义 JD' })).toBeVisible();
  expect((await (await page.request.get('/api/auth/session')).json()).data.id).toBe(b.id);
  expect(await b.get(texts)).toEqual([]);
  expect(owners).toEqual([String(a.id)]);
});

test('跨标签退出和关闭语音连接的两种顺序都只暂停，重登后可继续', async ({
  page, context,
}) => {
  const a = new Account(context.request, 'voice_alice');
  await a.authenticate();
  const session = await a.call('POST', voices, { skillId: voiceConfig.skillId });
  expect(session).toMatchObject({ currentPhase: 'TECH', plannedDuration: 30, status: 'IN_PROGRESS' });
  const second = await a.call('POST', voices, {
    skillId: voiceConfig.skillId, introEnabled: null, techEnabled: false, plannedDuration: 15,
  });
  expect(second).toMatchObject({ currentPhase: 'PROJECT', plannedDuration: 15 });
  const path = voices + '/' + session.sessionId;
  const secondPath = voices + '/' + second.sessionId;
  const other = await context.newPage();
  await other.goto('/history');
  const logout = other.getByRole('button', { name: '退出登录' });
  await expect(logout).toBeVisible();
  await page.goto('/history');
  const socket = await connectVoice(page, session.webSocketUrl);
  const opened = page.waitForEvent('websocket', ws => ws.url().endsWith(second.webSocketUrl));
  await connectVoice(page, second.webSocketUrl);
  const otherSocket = await opened;
  await expect.poll(async () => (await a.get(path + '/messages')).length).toBeGreaterThan(0);

  // 先正常关闭再立即退出，确保走 10 秒延迟任务，避免 5 秒鉴权轮询抢先关闭连接。
  const closed = await socket.evaluate(ws => new Promise<number>(resolve => {
    ws.onclose = event => resolve(event.code);
    ws.close(1000);
  }));
  expect(closed).toBe(1000);
  const loggedOut = other.waitForResponse('**/api/auth/logout');
  // 另一条连接由退出通知触发的真实页面重载关闭。重载会销毁原页面的 JS 上下文。
  expect(otherSocket.isClosed()).toBe(false);
  const disconnected = otherSocket.waitForEvent('close', { timeout: 5000 });
  await logout.click();
  const [response] = await Promise.all([loggedOut, disconnected]);
  expect((await response.json()).code).toBe(200);
  await expect(page.getByRole('heading', { name: '登录面试工作台' })).toBeVisible();
  await a.authenticate('login');
  await expect.poll(async () => [
    (await a.get(path)).status, (await a.get(secondPath)).status,
  ], {
    timeout: 22_000, intervals: [500, 1000, 2000],
  }).toEqual(['PAUSED', 'PAUSED']);
  expect((await a.call('PUT', path + '/resume')).status).toBe('IN_PROGRESS');
  await a.call('PUT', path + '/pause', { reason: 'user_initiated' });
  expect((await a.get(path)).status).toBe('PAUSED');
  await a.call('PUT', path + '/resume');
  await a.call('POST', path + '/end');
  expect((await a.get(path)).status).toBe('COMPLETED');
  await expect.poll(async () => (await a.get(path + '/evaluation')).evaluateStatus).toBe('COMPLETED');
  const { evaluation } = await a.get(path + '/evaluation');
  expect(evaluation.overallScore).toBe(0);
  expect(await a.get(voices)).toEqual(expect.arrayContaining([
    expect.objectContaining({ sessionId: session.sessionId, overallScore: 0 }),
    expect.objectContaining({ sessionId: second.sessionId, overallScore: null }),
  ]));
});
