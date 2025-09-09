export interface User {
  id: string;
  email: string;
  fullName: string;
  role: UserRole;
  tenantId?: string;
  tenantName?: string;
  isActive: boolean;
  lastLoginAt?: Date;
  createdAt: Date;
  updatedAt: Date;
}

export enum UserRole {
  PLATFORM_ADMIN = 'PLATFORM_ADMIN',
  PLATFORM_TENANT_ADMIN = 'PLATFORM_TENANT_ADMIN',
  PLATFORM_USER = 'PLATFORM_USER'
}

export interface LoginCredentials {
  email: string;
  password: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  user: User;
  expiresIn: number;
}

export interface RefreshTokenRequest {
  refreshToken: string;
}

export interface UserProfile {
  id: string;
  email: string;
  fullName: string;
  role: UserRole;
  tenantId?: string;
  tenantName?: string;
  preferences?: UserPreferences;
}

export interface UserPreferences {
  theme: 'light' | 'dark' | 'auto';
  language: string;
  timezone: string;
  notifications: NotificationSettings;
}

export interface NotificationSettings {
  email: boolean;
  push: boolean;
  sms: boolean;
}
