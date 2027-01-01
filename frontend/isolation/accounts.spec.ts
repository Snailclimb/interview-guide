import { expect, test, type BrowserContext } from '@playwright/test';
import WebSocket from 'ws';
import { randomUUID } from 'node:crypto';
import { Account, connectVoice, resumes, schedules, texts, voices, voiceConfig } from './account';

const statistics = resumes + '/statistics';
const emptyStats = { totalCount: 0, totalInterviewCount: 0, totalAccessCount: 0 };
const skillId = 'java-backend';
const schedule = { companyName: '虚构甲公司', position: '开发工程师', interviewTime: '2035-01-05T09:00:00' };
const answer = { questionIndex: 0, answer: '使用数据库事务保证一致性。' };

async function expectDeniedSocket(context: BrowserContext, origin: string, path: string) {
  const cookies = await context.cookies(origin);
  const cookie = cookies.map(c => c.name + '=' + c.value).join('; ');
  const socket = new WebSocket(origin.replace(/^http/, 'ws') + path, {
    origin, headers: { cookie }, handshakeTimeout: 5000,
  });
  const status = await new Promise<number | undefined>((resolve, reject) => {
    socket.once('error', reject);
    socket.once('open', () => { socket.close(); resolve(101); });
    socket.once('unexpected-response', (_, response) => {
      response.resume();
      resolve(response.statusCode);
    });
  });
  expect(status).toBe(404);
}

test('真实账号之间隔离简历、日程、文字与语音面试，管理员也不能读取私人数据', async ({
  browser, context, page, baseURL,
}) => {
  const bob = await browser.newContext();
  const admin = await browser.newContext();
  const a = new Account(context.request, 'alice');
  const b = new Account(bob.request, 'bob');
  const root = new Account(admin.request, 'admin', process.env.APP_AUTH_PASSWORD);

  await test.step('创建两个独立普通账号并验证管理员权限', async () => {
    expect(await a.get('/api/auth/config')).toMatchObject({ authEnabled: true, registrationEnabled: true });
    await a.authenticate();
    await b.authenticate();
    await root.authenticate('login');
    expect(a.id).not.toEqual(b.id);
    expect(await a.get(statistics)).toEqual(emptyStats);
    await b.denied(403, [['GET', '/api/auth/users'], ['GET', '/api/knowledgebase/list'], ['GET', '/api/llm-provider/list']]);
    expect(await root.get('/api/knowledgebase/list')).toEqual([]);
    expect(await root.get('/api/auth/users')).toEqual(expect.arrayContaining([
      expect.objectContaining({ id: a.id, role: 'USER' }),
      expect.objectContaining({ id: b.id, role: 'USER' }),
    ]));
    await b.call('GET', resumes, undefined, 409, a.id);
    await b.call('POST', '/api/auth/logout', undefined, 409, a.id);
    expect((await b.get('/api/auth/session')).id).toBe(b.id);
  });

  const resumeId = await a.upload('alice.txt');
  const resume = resumes + '/' + resumeId;
  const bobId = await b.upload('bob.txt');
  await test.step('相同文件在账号内去重、跨账号独立建档', async () => {
    expect(await a.upload('renamed.txt', true)).toBe(resumeId);
    expect(bobId).not.toBe(resumeId);
    await expect.poll(async () => (await a.get(resume + '/detail')).analyzeStatus).toBe('COMPLETED');
    await a.expectPdf(resume + '/export');
    expect(await b.get(resumes)).toEqual([expect.objectContaining({ id: bobId, filename: 'bob.txt' })]);
    expect(await a.get(resumes)).toEqual([expect.objectContaining({ id: resumeId, filename: 'alice.txt' })]);
    await page.goto('/history');
    await expect(page.getByText('alice.txt', { exact: true })).toBeVisible();
    await expect(page.getByText('bob.txt', { exact: true })).toHaveCount(0);
    await expect(page.getByRole('navigation').getByText('知识库管理')).toHaveCount(0);
    const administrator = await admin.newPage();
    await administrator.goto('/history');
    await expect(administrator.getByRole('navigation').getByText('知识库管理')).toBeVisible();
  });

  const item = await a.call('POST', schedules, schedule);
  const event = schedules + '/' + item.id;
  // 创建响应可能保留纳秒，PostgreSQL 持久化到微秒。两次都从详情接口读回后比较完整记录。
  const savedSchedule = await a.get(event);
  const create = { skillId, questionCount: 3, resumeId, requestId: randomUUID() };
  const session = await a.call('POST', texts, create);
  const text = texts + '/' + session.sessionId;
  const voiceSession = await a.call('POST', voices, { ...voiceConfig, resumeId });
  const voice = voices + '/' + voiceSession.sessionId;
  await test.step('确认本人读写正常，B 和管理员的私人列表为空', async () => {
    expect(savedSchedule).toMatchObject({ ...schedule, id: item.id, status: 'PENDING' });
    expect((await a.get(texts + '/unfinished/' + resumeId)).sessionId).toBe(session.sessionId);
    expect((await a.get(text + '/question')).completed).toBe(false);
    await a.call('PUT', text + '/answers', answer);
    expect(await a.get(statistics)).toEqual({ totalCount: 1, totalInterviewCount: 1, totalAccessCount: 2 });
    expect(await b.get(statistics)).toEqual({ totalCount: 1, totalInterviewCount: 0, totalAccessCount: 1 });
    expect(await root.get(statistics)).toEqual(emptyStats);
    expect((await a.get(voice)).status).toBe('IN_PROGRESS');
    for (const other of [b, root]) {
      for (const path of [schedules, texts, voices]) expect(await other.get(path), path).toEqual([]);
      await other.denied(2001, [['GET', resume + '/detail']]);
      await other.denied(3001, [['GET', text]]);
      await other.denied(10001, [['GET', voice]]);
      await other.denied(9001, [['GET', event]]);
    }
  });

  await test.step('拒绝跨账号关联简历、写入、查询报告和删除，校验精确业务码', async () => {
    await b.denied(2001, [
      ['GET', resume + '/export'], ['POST', resume + '/reanalyze'], ['DELETE', resume],
      ['GET', texts + '/unfinished/' + resumeId], ['POST', texts, create], ['POST', voices, { ...voiceConfig, resumeId }],
    ]);
    await b.denied(9001, [
      ['PUT', event, { ...schedule, companyName: '越权修改' }],
      ['PATCH', event + '/status?status=CANCELLED'], ['DELETE', event],
    ]);
    const overwrite = { ...answer, answer: '越权答案' };
    await b.denied(3001, [
      ['GET', text + '/question'], ['GET', text + '/details'], ['PUT', text + '/answers', overwrite],
      ['POST', text + '/answers', overwrite], ['POST', text + '/complete'], ['DELETE', text],
    ]);
    await b.denied(10001, [
      ['GET', voice + '/messages'], ['GET', voice + '/evaluation'], ['POST', voice + '/evaluation'],
      ['PUT', voice + '/pause', { reason: 'test' }], ['PUT', voice + '/resume'],
      ['POST', voice + '/end'], ['DELETE', voice],
    ]);
    for (const other of [bob, admin]) await expectDeniedSocket(other, baseURL!, voiceSession.webSocketUrl);
  });

  await test.step('相同创建请求 ID 在不同账号下不会命中对方的面试', async () => {
    const own = await b.call('POST', texts, { ...create, resumeId: bobId });
    expect(own.sessionId).not.toBe(session.sessionId);
    expect(await b.get(texts)).toEqual([expect.objectContaining({ sessionId: own.sessionId, resumeId: bobId })]);
    await a.denied(3001, [['GET', texts + '/' + own.sessionId]]);
  });

  await test.step('A 重登后原数据完好，可以继续答题、提前交卷和导出报告', async () => {
    await a.call('POST', '/api/auth/logout');
    await a.authenticate('login');
    expect(await a.get(event)).toEqual(savedSchedule);
    expect((await a.get(resume + '/detail')).filename).toBe('alice.txt');
    expect((await a.get(voice)).status).toBe('IN_PROGRESS');
    expect((await a.get(text)).questions[0].userAnswer).toBe(answer.answer);
    await a.call('POST', text + '/answers', answer);
    await a.call('POST', text + '/complete');
    expect((await a.get(text + '/question')).completed).toBe(true);
    const reports = await Promise.all(Array.from({ length: 5 }, () => a.get(text + '/report')));
    expect(reports[0].overallScore).toBeGreaterThan(0);
    expect(reports[0].overallFeedback).toBe('综合评价完成');
    for (const report of reports) expect(report).toEqual(reports[0]);
    await a.expectPdf(text + '/export');
    await b.denied(3001, [['GET', text + '/report'], ['GET', text + '/export'], ['GET', text + '/details']]);
    expect(await a.get(texts)).toEqual([expect.objectContaining({
      sessionId: session.sessionId, evaluateStatus: 'COMPLETED', overallScore: reports[0].overallScore,
    })]);
  });

  await test.step('未评估语音不计入平均分，评估后零分计入且不能跨账号读取', async () => {
    const score = (await a.get(texts))[0].overallScore;
    await page.goto('/interviews');
    const average = page.getByText('平均分数', { exact: true }).locator('..');
    await expect(average).toHaveText('平均分数' + score + '分');
    const socket = await connectVoice(page, voiceSession.webSocketUrl);
    await expect.poll(async () => (await a.get(voice + '/messages')).length).toBeGreaterThan(0);
    await a.call('POST', voice + '/end');
    await socket.evaluate(ws => ws.close(1000));
    await expect.poll(async () => (await a.get(voice + '/evaluation')).evaluateStatus).toBe('COMPLETED');
    expect((await a.get(voices))[0].overallScore).toBe(0);
    await b.denied(10001, [['GET', voice + '/evaluation'], ['GET', voice + '/messages']]);
    await page.reload();
    await expect(average).toHaveText('平均分数' + Math.round(score / 2) + '分');
  });

  await test.step('删除本人的简历清理关联会话，B 的同内容简历保持可读', async () => {
    await a.call('DELETE', resume);
    expect(await a.get(statistics)).toEqual(emptyStats);
    expect(await b.get(statistics)).toEqual({ totalCount: 1, totalInterviewCount: 1, totalAccessCount: 1 });
    await a.denied(2001, [['GET', resume + '/detail']]);
    await a.denied(10001, [['GET', voice], ['GET', voice + '/messages']]);
    await a.denied(3001, [['GET', text], ['GET', text + '/report']]);
    for (const path of [resumes, texts, voices]) expect(await a.get(path), path).toEqual([]);
    expect((await b.get(resumes + '/' + bobId + '/detail')).filename).toBe('bob.txt');
    expect(await b.get(texts)).toEqual([expect.objectContaining({ resumeId: bobId })]);
  });
  await bob.close();
  await admin.close();
});
