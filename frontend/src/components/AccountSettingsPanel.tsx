import { useCallback, useEffect, useState, type FormEvent } from 'react';
import {
  Ban, CheckCircle2, Info, KeyRound, Loader2, RefreshCw, Shield, UserCheck, UserPlus, Users,
} from 'lucide-react';
import { authApi } from '../api/auth';
import { getErrorMessage } from '../api/request';
import ConfirmDialog from './ConfirmDialog';
import type { UserAccountItem, UserSession } from '../types/auth';

interface AccountSettingsPanelProps {
  session: UserSession;
  onNotify?: (message: string, type?: 'success' | 'error') => void;
}

const inputClass =
  'w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-slate-900 outline-none ' +
  'focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 ' +
  'dark:border-slate-600 dark:bg-slate-700 dark:text-white dark:focus:border-primary-400';

function formatDateTime(value: string): string {
  if (!value) return '-';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return date.toLocaleString('zh-CN', { hour12: false });
}

export default function AccountSettingsPanel({ session, onNotify }: AccountSettingsPanelProps) {
  // 普通用户修改密码状态
  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [passwordSubmitting, setPasswordSubmitting] = useState(false);
  const [passwordError, setPasswordError] = useState('');
  const [passwordSuccess, setPasswordSuccess] = useState('');

  // 管理员用户管理状态
  const [users, setUsers] = useState<UserAccountItem[]>([]);
  const [loadingUsers, setLoadingUsers] = useState(false);
  const [usersError, setUsersError] = useState('');

  // 新建用户弹窗
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [createUsername, setCreateUsername] = useState('');
  const [createPassword, setCreatePassword] = useState('');
  const [createConfirmPassword, setCreateConfirmPassword] = useState('');
  const [creating, setCreating] = useState(false);
  const [createError, setCreateError] = useState('');

  // 重置密码弹窗
  const [resetTarget, setResetTarget] = useState<UserAccountItem | null>(null);
  const [resetPassword, setResetPassword] = useState('');
  const [resetConfirmPassword, setResetConfirmPassword] = useState('');
  const [resetting, setResetting] = useState(false);
  const [resetError, setResetError] = useState('');

  // 启用/禁用状态操作
  const [disableTarget, setDisableTarget] = useState<UserAccountItem | null>(null);
  const [updatingUserId, setUpdatingUserId] = useState<number | null>(null);

  const notify = useCallback((message: string, type: 'success' | 'error' = 'success') => {
    onNotify?.(message, type);
  }, [onNotify]);

  const loadUsers = useCallback(async () => {
    if (!session.admin) return;
    setLoadingUsers(true);
    setUsersError('');
    try {
      const list = await authApi.listUsers();
      setUsers(list);
    } catch (error) {
      setUsersError(getErrorMessage(error));
    } finally {
      setLoadingUsers(false);
    }
  }, [session.admin]);

  useEffect(() => {
    if (session.admin) {
      loadUsers();
    }
  }, [session.admin, loadUsers]);

  async function handleChangeOwnPassword(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (passwordSubmitting) return;
    setPasswordError('');
    setPasswordSuccess('');

    if (!currentPassword) {
      setPasswordError('请输入当前密码');
      return;
    }
    if (newPassword.length < 8 || newPassword.length > 256) {
      setPasswordError('新密码长度需在 8–256 个字符之间');
      return;
    }
    if (newPassword !== confirmPassword) {
      setPasswordError('两次输入的新密码不一致');
      return;
    }

    setPasswordSubmitting(true);
    try {
      await authApi.changePassword(currentPassword, newPassword);
      setCurrentPassword('');
      setNewPassword('');
      setConfirmPassword('');
      setPasswordSuccess('密码已更新');
      notify('密码已更新', 'success');
    } catch (error) {
      const message = getErrorMessage(error);
      setPasswordError(message);
      notify(message, 'error');
    } finally {
      setPasswordSubmitting(false);
    }
  }

  async function handleCreateUser(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (creating) return;
    setCreateError('');

    const trimmed = createUsername.trim();
    if (!trimmed) {
      setCreateError('请输入账号');
      return;
    }
    if (createPassword.length < 8 || createPassword.length > 256) {
      setCreateError('密码长度需在 8–256 个字符之间');
      return;
    }
    if (createPassword !== createConfirmPassword) {
      setCreateError('两次输入的密码不一致');
      return;
    }

    setCreating(true);
    try {
      await authApi.createUser(trimmed, createPassword);
      setShowCreateModal(false);
      setCreateUsername('');
      setCreatePassword('');
      setCreateConfirmPassword('');
      notify(`已创建账号 ${trimmed}`, 'success');
      await loadUsers();
    } catch (error) {
      setCreateError(getErrorMessage(error));
    } finally {
      setCreating(false);
    }
  }

  async function handleToggleUserStatus(user: UserAccountItem, nextEnabled: boolean) {
    setUpdatingUserId(user.id);
    try {
      const updated = await authApi.updateUserStatus(user.id, nextEnabled);
      setUsers(prev => prev.map(item => (item.id === updated.id ? updated : item)));
      setDisableTarget(null);
      notify(`已${nextEnabled ? '启用' : '禁用'}账号 ${updated.username}`, 'success');
    } catch (error) {
      notify(getErrorMessage(error), 'error');
    } finally {
      setUpdatingUserId(null);
    }
  }

  async function handleResetUserPassword(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!resetTarget || resetting) return;
    setResetError('');

    if (resetPassword.length < 8 || resetPassword.length > 256) {
      setResetError('新密码长度需在 8–256 个字符之间');
      return;
    }
    if (resetPassword !== resetConfirmPassword) {
      setResetError('两次输入的密码不一致');
      return;
    }

    setResetting(true);
    try {
      await authApi.resetUserPassword(resetTarget.id, resetPassword);
      const targetName = resetTarget.username;
      setResetTarget(null);
      setResetPassword('');
      setResetConfirmPassword('');
      notify(`已重置账号 ${targetName} 的密码`, 'success');
    } catch (error) {
      setResetError(getErrorMessage(error));
    } finally {
      setResetting(false);
    }
  }

  if (!session.admin) {
    return (
      <div className="space-y-6">
        <div className="flex items-start gap-3 rounded-xl border border-indigo-200 bg-indigo-50/70 p-4 text-sm text-indigo-800 dark:border-indigo-900/50 dark:bg-indigo-950/30 dark:text-indigo-200">
          <Info className="mt-0.5 h-5 w-5 flex-shrink-0" />
          <div>
            <p className="font-medium">业务模块正在分阶段开放</p>
            <p className="mt-1 text-xs text-indigo-700/90 dark:text-indigo-300/90">
              当前账号为普通用户（{session.username}），已开放「简历管理」与个人账号设置；模拟面试、日程、知识库等模块将在完成账号数据隔离后陆续向普通账号开放。
            </p>
          </div>
        </div>

        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-700 dark:bg-slate-800">
          <div className="mb-5 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary-50 text-primary-600 dark:bg-primary-900/30 dark:text-primary-300">
              <KeyRound className="h-5 w-5" />
            </div>
            <div>
              <h2 className="text-lg font-bold text-slate-800 dark:text-white">修改登录密码</h2>
              <p className="text-xs text-slate-500 dark:text-slate-400">当前账号：{session.username}</p>
            </div>
          </div>

          <form onSubmit={handleChangeOwnPassword} className="max-w-md space-y-4">
            <div>
              <label htmlFor="own-current-password" className="mb-1.5 block text-sm font-medium text-slate-700 dark:text-slate-300">
                当前密码
              </label>
              <input
                id="own-current-password"
                type="password"
                autoComplete="current-password"
                value={currentPassword}
                onChange={e => setCurrentPassword(e.target.value)}
                className={inputClass}
                required
              />
            </div>
            <div>
              <label htmlFor="own-new-password" className="mb-1.5 block text-sm font-medium text-slate-700 dark:text-slate-300">
                新密码
              </label>
              <input
                id="own-new-password"
                type="password"
                autoComplete="new-password"
                minLength={8}
                maxLength={256}
                value={newPassword}
                onChange={e => setNewPassword(e.target.value)}
                placeholder="至少 8 个字符"
                className={inputClass}
                required
              />
            </div>
            <div>
              <label htmlFor="own-confirm-password" className="mb-1.5 block text-sm font-medium text-slate-700 dark:text-slate-300">
                确认新密码
              </label>
              <input
                id="own-confirm-password"
                type="password"
                autoComplete="new-password"
                minLength={8}
                maxLength={256}
                value={confirmPassword}
                onChange={e => setConfirmPassword(e.target.value)}
                className={inputClass}
                required
              />
            </div>

            {passwordError && (
              <p role="alert" className="text-sm text-red-600 dark:text-red-400">{passwordError}</p>
            )}
            {passwordSuccess && (
              <p role="status" className="flex items-center gap-1.5 text-sm text-emerald-600 dark:text-emerald-400">
                <CheckCircle2 className="h-4 w-4" />
                {passwordSuccess}
              </p>
            )}

            <button
              type="submit"
              disabled={passwordSubmitting}
              className="inline-flex items-center gap-2 rounded-xl bg-gradient-to-r from-primary-500 to-primary-600 px-5 py-2.5 text-sm font-medium text-white shadow-sm transition-all hover:from-primary-600 hover:to-primary-700 disabled:cursor-not-allowed disabled:opacity-50"
            >
              {passwordSubmitting && <Loader2 className="h-4 w-4 animate-spin" />}
              {passwordSubmitting ? '保存中...' : '更新密码'}
            </button>
          </form>
        </section>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* 管理员账号说明 */}
      <div className="flex items-start gap-3 rounded-xl border border-amber-200 bg-amber-50/70 p-4 text-sm text-amber-900 dark:border-amber-900/50 dark:bg-amber-950/30 dark:text-amber-200">
        <Shield className="mt-0.5 h-5 w-5 flex-shrink-0" />
        <div>
          <p className="font-medium">管理员账号由部署环境变量托管</p>
          <p className="mt-1 text-xs text-amber-800/90 dark:text-amber-300/90">
            管理员（{session.username}）的登录名与密码由环境变量
            <code className="mx-1 rounded bg-amber-100 px-1.5 py-0.5 font-mono dark:bg-amber-900/60">APP_AUTH_USERNAME</code>
            与
            <code className="mx-1 rounded bg-amber-100 px-1.5 py-0.5 font-mono dark:bg-amber-900/60">APP_AUTH_PASSWORD</code>
            管理，如需修改请更新配置后重启服务。
          </p>
        </div>
      </div>

      {/* 用户列表卡片 */}
      <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-700 dark:bg-slate-800">
        <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary-50 text-primary-600 dark:bg-primary-900/30 dark:text-primary-300">
              <Users className="h-5 w-5" />
            </div>
            <div>
              <h2 className="text-lg font-bold text-slate-800 dark:text-white">账号管理</h2>
              <p className="text-xs text-slate-500 dark:text-slate-400">共 {users.length} 个账号</p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={loadUsers}
              disabled={loadingUsers}
              className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 px-3 py-2 text-xs font-medium text-slate-600 transition-colors hover:bg-slate-50 disabled:opacity-50 dark:border-slate-600 dark:text-slate-300 dark:hover:bg-slate-700"
            >
              <RefreshCw className={`h-3.5 w-3.5 ${loadingUsers ? 'animate-spin' : ''}`} />
              刷新
            </button>
            <button
              type="button"
              onClick={() => {
                setCreateError('');
                setShowCreateModal(true);
              }}
              className="inline-flex items-center gap-1.5 rounded-xl bg-gradient-to-r from-primary-500 to-primary-600 px-4 py-2 text-xs font-medium text-white shadow-sm transition-all hover:from-primary-600 hover:to-primary-700"
            >
              <UserPlus className="h-3.5 w-3.5" />
              新建用户
            </button>
          </div>
        </div>

        {usersError && (
          <p role="alert" className="mb-4 text-sm text-red-600 dark:text-red-400">{usersError}</p>
        )}

        {loadingUsers && users.length === 0 ? (
          <div className="flex items-center justify-center py-12">
            <Loader2 className="h-6 w-6 animate-spin text-primary-500" />
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead>
                <tr className="border-b border-slate-100 text-xs text-slate-500 dark:border-slate-700 dark:text-slate-400">
                  <th className="py-3 pr-4 font-medium">账号</th>
                  <th className="px-4 py-3 font-medium">角色</th>
                  <th className="px-4 py-3 font-medium">状态</th>
                  <th className="px-4 py-3 font-medium">创建时间</th>
                  <th className="py-3 pl-4 text-right font-medium">操作</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-700/70">
                {users.map(user => {
                  const isAdminRow = user.role === 'ADMIN';
                  const isUpdating = updatingUserId === user.id;
                  return (
                    <tr key={user.id} className="text-slate-700 dark:text-slate-200">
                      <td className="py-3.5 pr-4 font-medium">{user.username}</td>
                      <td className="px-4 py-3.5">
                        <span
                          className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${
                            isAdminRow
                              ? 'bg-primary-50 text-primary-700 dark:bg-primary-900/30 dark:text-primary-300'
                              : 'bg-slate-100 text-slate-700 dark:bg-slate-700 dark:text-slate-300'
                          }`}
                        >
                          {isAdminRow ? '管理员' : '普通用户'}
                        </span>
                      </td>
                      <td className="px-4 py-3.5">
                        <span
                          className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${
                            user.enabled
                              ? 'bg-emerald-50 text-emerald-700 dark:bg-emerald-900/30 dark:text-emerald-300'
                              : 'bg-red-50 text-red-700 dark:bg-red-900/30 dark:text-red-300'
                          }`}
                        >
                          {user.enabled ? '已启用' : '已禁用'}
                        </span>
                      </td>
                      <td className="px-4 py-3.5 text-xs text-slate-500 dark:text-slate-400">
                        {formatDateTime(user.createdAt)}
                      </td>
                      <td className="py-3.5 pl-4 text-right">
                        {isAdminRow ? (
                          <span className="text-xs text-slate-400 dark:text-slate-500">环境变量托管</span>
                        ) : (
                          <div className="inline-flex items-center gap-2">
                            <button
                              type="button"
                              disabled={isUpdating}
                              onClick={() => {
                                if (user.enabled) {
                                  setDisableTarget(user);
                                } else {
                                  handleToggleUserStatus(user, true);
                                }
                              }}
                              className={`inline-flex items-center gap-1 rounded-lg px-2.5 py-1.5 text-xs font-medium transition-colors disabled:opacity-50 ${
                                user.enabled
                                  ? 'bg-red-50 text-red-700 hover:bg-red-100 dark:bg-red-900/30 dark:text-red-300 dark:hover:bg-red-900/50'
                                  : 'bg-emerald-50 text-emerald-700 hover:bg-emerald-100 dark:bg-emerald-900/30 dark:text-emerald-300 dark:hover:bg-emerald-900/50'
                              }`}
                            >
                              {user.enabled ? <Ban className="h-3.5 w-3.5" /> : <UserCheck className="h-3.5 w-3.5" />}
                              {user.enabled ? '禁用' : '启用'}
                            </button>
                            <button
                              type="button"
                              disabled={isUpdating}
                              onClick={() => {
                                setResetTarget(user);
                                setResetPassword('');
                                setResetConfirmPassword('');
                                setResetError('');
                              }}
                              className="inline-flex items-center gap-1 rounded-lg border border-slate-200 px-2.5 py-1.5 text-xs font-medium text-slate-700 transition-colors hover:bg-slate-50 disabled:opacity-50 dark:border-slate-600 dark:text-slate-200 dark:hover:bg-slate-700"
                            >
                              <KeyRound className="h-3.5 w-3.5" />
                              重置密码
                            </button>
                          </div>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {/* 禁用确认弹窗 */}
      <ConfirmDialog
        open={disableTarget !== null}
        title="禁用账号"
        message={`确定要禁用账号 "${disableTarget?.username ?? ''}" 吗？禁用后该用户当前会话将立即失效且无法继续登录。`}
        confirmText="确认禁用"
        cancelText="取消"
        confirmVariant="danger"
        loading={disableTarget !== null && updatingUserId === disableTarget.id}
        onConfirm={() => {
          if (disableTarget) {
            handleToggleUserStatus(disableTarget, false);
          }
        }}
        onCancel={() => {
          if (updatingUserId === null) {
            setDisableTarget(null);
          }
        }}
      />

      {/* 新建用户弹窗 */}
      {showCreateModal && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4 backdrop-blur-sm"
          onClick={() => !creating && setShowCreateModal(false)}
        >
          <div
            className="w-full max-w-md rounded-2xl bg-white p-6 shadow-2xl dark:bg-slate-800"
            onClick={e => e.stopPropagation()}
          >
            <h3 className="mb-4 text-xl font-bold text-slate-900 dark:text-white">新建普通用户</h3>
            <form onSubmit={handleCreateUser} className="space-y-4">
              <div>
                <label htmlFor="create-user-username" className="mb-1.5 block text-sm font-medium text-slate-700 dark:text-slate-300">
                  账号
                </label>
                <input
                  id="create-user-username"
                  type="text"
                  maxLength={64}
                  value={createUsername}
                  onChange={e => setCreateUsername(e.target.value)}
                  placeholder="1–64 个字符"
                  className={inputClass}
                  required
                />
              </div>
              <div>
                <label htmlFor="create-user-password" className="mb-1.5 block text-sm font-medium text-slate-700 dark:text-slate-300">
                  初始密码
                </label>
                <input
                  id="create-user-password"
                  type="password"
                  minLength={8}
                  maxLength={256}
                  value={createPassword}
                  onChange={e => setCreatePassword(e.target.value)}
                  placeholder="至少 8 个字符"
                  className={inputClass}
                  required
                />
              </div>
              <div>
                <label htmlFor="create-user-confirm" className="mb-1.5 block text-sm font-medium text-slate-700 dark:text-slate-300">
                  确认密码
                </label>
                <input
                  id="create-user-confirm"
                  type="password"
                  minLength={8}
                  maxLength={256}
                  value={createConfirmPassword}
                  onChange={e => setCreateConfirmPassword(e.target.value)}
                  className={inputClass}
                  required
                />
              </div>
              {createError && (
                <p role="alert" className="text-sm text-red-600 dark:text-red-400">{createError}</p>
              )}
              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  disabled={creating}
                  onClick={() => setShowCreateModal(false)}
                  className="rounded-xl border border-slate-200 px-4 py-2 text-sm font-medium text-slate-600 hover:bg-slate-50 disabled:opacity-50 dark:border-slate-600 dark:text-slate-300 dark:hover:bg-slate-700"
                >
                  取消
                </button>
                <button
                  type="submit"
                  disabled={creating}
                  className="inline-flex items-center gap-2 rounded-xl bg-primary-600 px-4 py-2 text-sm font-medium text-white hover:bg-primary-700 disabled:opacity-50"
                >
                  {creating && <Loader2 className="h-4 w-4 animate-spin" />}
                  {creating ? '创建中...' : '创建'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* 重置密码弹窗 */}
      {resetTarget && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4 backdrop-blur-sm"
          onClick={() => !resetting && setResetTarget(null)}
        >
          <div
            className="w-full max-w-md rounded-2xl bg-white p-6 shadow-2xl dark:bg-slate-800"
            onClick={e => e.stopPropagation()}
          >
            <h3 className="mb-1 text-xl font-bold text-slate-900 dark:text-white">重置用户密码</h3>
            <p className="mb-4 text-sm text-slate-500 dark:text-slate-400">目标账号：{resetTarget.username}</p>
            <form onSubmit={handleResetUserPassword} className="space-y-4">
              <div>
                <label htmlFor="reset-user-password" className="mb-1.5 block text-sm font-medium text-slate-700 dark:text-slate-300">
                  新密码
                </label>
                <input
                  id="reset-user-password"
                  type="password"
                  minLength={8}
                  maxLength={256}
                  value={resetPassword}
                  onChange={e => setResetPassword(e.target.value)}
                  placeholder="至少 8 个字符"
                  className={inputClass}
                  required
                />
              </div>
              <div>
                <label htmlFor="reset-user-confirm" className="mb-1.5 block text-sm font-medium text-slate-700 dark:text-slate-300">
                  确认新密码
                </label>
                <input
                  id="reset-user-confirm"
                  type="password"
                  minLength={8}
                  maxLength={256}
                  value={resetConfirmPassword}
                  onChange={e => setResetConfirmPassword(e.target.value)}
                  className={inputClass}
                  required
                />
              </div>
              {resetError && (
                <p role="alert" className="text-sm text-red-600 dark:text-red-400">{resetError}</p>
              )}
              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  disabled={resetting}
                  onClick={() => setResetTarget(null)}
                  className="rounded-xl border border-slate-200 px-4 py-2 text-sm font-medium text-slate-600 hover:bg-slate-50 disabled:opacity-50 dark:border-slate-600 dark:text-slate-300 dark:hover:bg-slate-700"
                >
                  取消
                </button>
                <button
                  type="submit"
                  disabled={resetting}
                  className="inline-flex items-center gap-2 rounded-xl bg-primary-600 px-4 py-2 text-sm font-medium text-white hover:bg-primary-700 disabled:opacity-50"
                >
                  {resetting && <Loader2 className="h-4 w-4 animate-spin" />}
                  {resetting ? '保存中...' : '确认重置'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
