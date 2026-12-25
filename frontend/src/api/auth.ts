import { request } from './request';
import type { AuthConfig, UserAccountItem, UserSession } from '../types/auth';

export const authApi = {
  config: () => request.get<AuthConfig>('/api/auth/config'),
  session: () => request.get<UserSession>('/api/auth/session'),
  login: (username: string, password: string) =>
    request.post<UserSession>('/api/auth/login', { username, password }),
  register: (username: string, password: string) =>
    request.post<UserSession>('/api/auth/register', { username, password }),
  logout: () => request.post<null>('/api/auth/logout'),
  changePassword: (currentPassword: string, newPassword: string) =>
    request.put<null>('/api/auth/password', { currentPassword, newPassword }),
  listUsers: () => request.get<UserAccountItem[]>('/api/auth/users'),
  createUser: (username: string, password: string) =>
    request.post<UserAccountItem>('/api/auth/users', { username, password }),
  updateUserStatus: (id: number, enabled: boolean) =>
    request.patch<UserAccountItem>(`/api/auth/users/${id}/status`, { enabled }),
  resetUserPassword: (id: number, newPassword: string) =>
    request.put<null>(`/api/auth/users/${id}/password`, { newPassword }),
};
