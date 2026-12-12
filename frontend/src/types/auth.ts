export type AccountRole = 'ADMIN' | 'USER';

export interface AuthConfig {
  authEnabled: boolean;
  registrationEnabled: boolean;
}

export interface CsrfToken {
  headerName: string;
  token: string;
}

export interface UserSession {
  id: number;
  username: string;
  admin: boolean;
}

export interface UserAccountItem {
  id: number;
  username: string;
  role: AccountRole;
  enabled: boolean;
  createdAt: string;
}
