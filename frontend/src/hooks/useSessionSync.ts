import { useCallback, useEffect, useRef } from 'react';
import { authApi } from '../api/auth';
import type { UserSession } from '../types/auth';

const SESSION_CHANGE = 'interview:session-change';

/** 标签页间只发送变更通知，身份始终由服务端确认。 */
export function useSessionSync(
  enabled: boolean,
  session: UserSession | null | undefined,
  onChange: () => void,
) {
  const channel = useRef<BroadcastChannel | null>(null);

  useEffect(() => {
    if (!enabled) return;
    if (typeof BroadcastChannel !== 'undefined') {
      const current = new BroadcastChannel(SESSION_CHANGE);
      channel.current = current;
      current.onmessage = onChange;
      return () => {
        current.close();
        channel.current = null;
      };
    }
    const onStorage = (event: StorageEvent) => {
      if (event.key === SESSION_CHANGE) onChange();
    };
    window.addEventListener('storage', onStorage);
    return () => window.removeEventListener('storage', onStorage);
  }, [enabled, onChange]);

  useEffect(() => {
    if (!enabled || session === undefined) return;
    let active = true;
    let checking = false;
    // 休眠或从浏览器历史缓存恢复时可能错过通知。同一账号继续保留待上传文件。
    const verify = async () => {
      if (checking || document.hidden) return;
      checking = true;
      try {
        const current = await authApi.session();
        if (active && current.id !== session?.id) onChange();
      } catch {
        // 401/409 由请求拦截器处理，短暂断网时不丢弃用户输入。
      } finally {
        checking = false;
      }
    };
    const onPageShow = (event: PageTransitionEvent) => {
      if (event.persisted) void verify();
    };
    document.addEventListener('visibilitychange', verify);
    window.addEventListener('focus', verify);
    window.addEventListener('pageshow', onPageShow);
    return () => {
      active = false;
      document.removeEventListener('visibilitychange', verify);
      window.removeEventListener('focus', verify);
      window.removeEventListener('pageshow', onPageShow);
    };
  }, [enabled, session, onChange]);

  return useCallback(() => {
    if (channel.current) {
      channel.current.postMessage(SESSION_CHANGE);
    } else {
      try {
        localStorage.setItem(SESSION_CHANGE, String(Date.now()));
      } catch {
        // 存储不可用时仍会在页面重新激活和发起请求时校验。
      }
    }
  }, []);
}
