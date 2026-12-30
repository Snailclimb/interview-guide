import { expect, test, type Route } from '@playwright/test';

function success(route: Route, data: unknown) {
  return route.fulfill({ json: { code: 200, message: 'success', data } });
}

test('旧密码错误时留在设置页，更新成功后立即提示使用新密码登录', async ({ page }) => {
  await page.route('**/api/auth/config', route =>
    success(route, { authEnabled: true, registrationEnabled: false }));
  await page.route('**/api/auth/session', route =>
    success(route, { id: 2, username: 'alice', admin: false }));
  await page.route('**/api/auth/csrf', route =>
    success(route, { headerName: 'X-CSRF-TOKEN', token: 'test-csrf' }));
  await page.route('**/api/auth/password', route => {
    if (route.request().postDataJSON().currentPassword === 'WrongPass') {
      return route.fulfill({ json: { code: 400, message: '当前密码不正确' } });
    }
    return success(route, null);
  });

  await page.goto('/settings');
  await expect(page.getByText('修改成功后，所有设备都需要使用新密码重新登录。')).toBeVisible();
  const current = page.getByLabel('当前密码', { exact: true });
  await current.fill('WrongPass');
  await page.getByLabel('新密码', { exact: true }).fill('NewPass12');
  await page.getByLabel('确认新密码').fill('NewPass12');
  const submit = page.getByRole('button', { name: '更新密码' });
  await submit.click();
  await expect(page.locator('form [role=alert]')).toHaveText('当前密码不正确');
  await expect(page).toHaveURL(/\/settings$/);

  await current.fill('OldPass12');
  const change = page.waitForRequest('**/api/auth/password');
  await submit.click();
  expect((await change).headers()['x-csrf-token']).toBe('test-csrf');
  await expect(page).toHaveURL(/\/login$/);
  await expect(page.getByRole('status')).toHaveText('密码已更新，请使用新密码重新登录。');
});

test('配置超时后停留在错误页，重试恢复多账号登录、CSRF 和会话过期跳转', async ({ page }) => {
  let available = false;
  let sessionRequests = 0;
  await page.route('**/api/auth/config', route => available
    ? success(route, { authEnabled: true, registrationEnabled: false })
    : route.abort('timedout'));
  await page.route('**/api/auth/session', route => {
    sessionRequests++;
    return route.fulfill({ status: 401 });
  });
  await page.route('**/api/auth/csrf', route =>
    success(route, { headerName: 'X-CSRF-TOKEN', token: 'test-csrf' }));
  await page.route('**/api/auth/login', route =>
    success(route, { id: 2, username: 'alice', admin: false }));
  await page.route('**/api/resumes', route => route.fulfill({ status: 401 }));

  await page.goto('/upload');
  await expect(page.getByRole('alert')).toContainText('无法加载登录配置');
  await expect(page.locator('input[type=file]')).toHaveCount(0);
  expect(sessionRequests).toBe(0);

  available = true;
  await page.getByRole('button', { name: '重试' }).click();
  await expect(page).toHaveURL(/\/login$/);
  await expect(page.getByRole('tab', { name: '注册' })).toHaveCount(0);
  await page.getByLabel('账号', { exact: true }).fill('alice');
  await page.getByLabel('密码', { exact: true }).fill('Pass1234');
  const login = page.waitForRequest('**/api/auth/login');
  const history = page.waitForRequest('**/api/resumes');
  await page.getByRole('button', { name: '登录', exact: true }).click();
  expect((await login).headers()['x-csrf-token']).toBe('test-csrf');
  await history;
  await expect(page).toHaveURL(/\/login$/);
  await expect(page.getByRole('heading', { name: '登录面试工作台' })).toBeVisible();
});

test('缺失认证开关时拒绝进入业务页面，明确关闭认证后才进入单人模式', async ({ page }) => {
  let valid = false;
  await page.route('**/api/auth/config', route => success(route,
    valid ? { authEnabled: false, registrationEnabled: false } : {}));
  await page.goto('/upload');
  await expect(page.getByRole('alert')).toContainText('无法加载登录配置');
  valid = true;
  await page.getByRole('button', { name: '重试' }).click();
  await expect(page.locator('input[type=file]')).toHaveCount(1);
  await expect(page).toHaveURL(/\/upload$/);
});

for (const { mode, authEnabled, admin } of [
  { mode: '普通用户', authEnabled: true, admin: false },
  { mode: '管理员', authEnabled: true, admin: true },
  { mode: '单人模式', authEnabled: false, admin: false },
]) {
  test(`${mode}简历列表和删除提示显示面试信息`, async ({ page }) => {
    await page.route('https://cdn.jsdelivr.net/**', route => route.abort());
    await page.route('**/api/auth/config', route =>
      success(route, { authEnabled, registrationEnabled: false }));
    await page.route('**/api/auth/session', route =>
      success(route, { id: 2, username: 'alice', admin }));
    await page.route('**/api/resumes', route => success(route, [0, 1].map(interviewCount => ({
      id: interviewCount + 1, filename: `简历${interviewCount}.pdf`, interviewCount,
      uploadedAt: '2026-01-01T12:00:00', analyzeStatus: 'COMPLETED', latestScore: 88,
    }))));

    await page.goto('/history');
    const table = page.getByRole('table');
    await expect(table.getByText('简历1.pdf')).toBeVisible();
    await expect(table.getByRole('columnheader', { name: '面试状态' })).toHaveCount(1);
    for (const name of ['待面试', '已完成']) {
      await expect(table.getByRole('cell', { name, exact: true })).toHaveCount(1);
    }

    await table.getByRole('row', { name: /简历1\.pdf/ }).getByRole('button', { name: '删除简历' }).click();
    await expect(page.getByText('简历评价记录', { exact: true })).toBeVisible();
    await expect(page.getByText('所有模拟面试记录', { exact: true })).toHaveCount(1);
    await page.getByRole('button', { name: '取消' }).click();
    await expect(page.getByText('简历评价记录', { exact: true })).toHaveCount(0);
    await expect(table.getByText('简历1.pdf')).toBeVisible();
  });
}

test('普通账号可进入模拟面试、记录和日程，知识库仍不开放', async ({ page }) => {
  await page.route('https://cdn.jsdelivr.net/**', route => route.abort());
  await page.route('**/api/auth/config', route =>
    success(route, { authEnabled: true, registrationEnabled: false }));
  await page.route('**/api/auth/session', route =>
    success(route, { id: 2, username: 'alice', admin: false }));
  for (const path of ['resumes', 'interview/skills', 'interview/sessions',
    'voice-interview/sessions', 'interview-schedule*']) {
    await page.route('**/api/' + path, route => success(route, []));
  }
  await page.goto('/interview-hub');
  await expect(page.getByRole('heading', { name: '模拟面试' })).toBeVisible();
  const nav = page.getByRole('navigation');
  await expect(nav.getByText('知识库管理')).toHaveCount(0);
  await nav.getByText('面试记录', { exact: true }).click();
  await expect(page).toHaveURL(/\/interviews$/);
  await nav.getByText('面试日程', { exact: true }).click();
  await expect(page.getByRole('button', { name: '添加面试' })).toBeVisible();
  await page.goto('/knowledgebase');
  await expect(page).toHaveURL(/\/history$/);
});
