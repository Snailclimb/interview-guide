import { expect, type APIRequestContext, type APIResponse, type Page } from '@playwright/test';
import { randomUUID } from 'node:crypto';
import type { CsrfToken, UserSession } from '../src/types/auth';

export const resumes = '/api/resumes';
export const schedules = '/api/interview-schedule';
export const texts = '/api/interview/sessions';
export const voices = '/api/voice-interview/sessions';

type Method = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';

async function result(response: APIResponse, code = 200) {
  const path = new URL(response.url()).pathname;
  expect(response.status(), path).toBe(code === 403 || code === 409 ? code : 200);
  expect(response.headers()['content-type'], path).toContain('application/json');
  const body = await response.json();
  expect(body.code, `${path}: ${body.message}`).toBe(code);
  if (code !== 200) expect(body.data, path).toBeNull();
  return body.data;
}

// 每个账号使用独立 Cookie 容器，所有写入都使用对应会话的真实 CSRF 令牌。
export class Account {
  readonly password: string;
  id!: number;

  constructor(readonly api: APIRequestContext, readonly username: string, password: string = randomUUID()) {
    this.password = password;
  }

  private async csrf() {
    const token: CsrfToken = await result(await this.api.get('/api/auth/csrf'));
    return { [token.headerName]: token.token };
  }

  async authenticate(action: 'register' | 'login' = 'register') {
    const user: UserSession = await result(await this.api.post('/api/auth/' + action, {
      headers: await this.csrf(), data: { username: this.username, password: this.password },
    }));
    expect(user.username).toBe(this.username);
    expect(user.admin).toBe(this.username === 'admin');
    if (this.id) expect(user.id).toBe(this.id);
    this.id = user.id;
    expect(await this.get('/api/auth/session')).toEqual(user);
  }

  async call(method: Method, path: string, data?: object, code = 200, expectedId = this.id) {
    const headers = {
      ...(expectedId ? { 'X-Expected-User-Id': String(expectedId) } : {}),
      ...(method === 'GET' ? {} : await this.csrf()),
    };
    return result(await this.api.fetch(path, { method, headers, data }), code);
  }

  get(path: string) {
    return this.call('GET', path);
  }

  async denied(code: number, requests: [Method, string, object?][]) {
    for (const [method, path, data] of requests) {
      await this.call(method, path, data, code);
    }
  }

  async upload(filename: string, duplicate = false): Promise<number> {
    const buffer = Buffer.from('虚构候选人，擅长 Java、数据库事务及缓存设计，负责订单平台研发和压测。'.repeat(6));
    const data = await result(await this.api.post(resumes + '/upload', {
      headers: { ...await this.csrf(), 'X-Expected-User-Id': String(this.id) },
      multipart: { file: { name: filename, mimeType: 'text/plain', buffer } },
    }));
    expect(data.duplicate).toBe(duplicate);
    return data.resume.id;
  }

  async expectPdf(path: string) {
    const response = await this.api.get(path);
    expect(response.status()).toBe(200);
    expect((await response.body()).subarray(0, 5).toString()).toBe('%PDF-');
  }
}

// 与语音面试页面提交的阶段开关保持一致。
export const voiceConfig = {
  skillId: 'java-backend', difficulty: 'mid', plannedDuration: 15,
  introEnabled: false, techEnabled: true, projectEnabled: true, hrEnabled: true,
};

// 在真实浏览器里使用当前标签的 Cookie，经 Vite 代理连接 Spring WebSocket。
export async function connectVoice(page: Page, path: string) {
  return page.evaluateHandle(url => new Promise<WebSocket>((resolve, reject) => {
    const ws = new WebSocket(new URL(url, location.href));
    const timer = setTimeout(() => reject(new Error('未收到欢迎消息或 ASR 就绪事件')), 10_000);
    ws.onerror = () => reject(new Error('本人 WebSocket 连接失败'));
    const pending = new Set(['welcome', 'asr_ready']);
    ws.onmessage = event => {
      pending.delete(JSON.parse(event.data).action);
      if (!pending.size) {
        clearTimeout(timer);
        resolve(ws);
      }
    };
  }), path);
}
