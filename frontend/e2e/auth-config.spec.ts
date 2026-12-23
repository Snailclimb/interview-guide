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
