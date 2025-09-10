export interface UserProfile {
  avatar?: string | null;
  phone?: string;
  department?: string;
  timezone?: string;
}

export interface User {
  id: string;
  email: string;
  fullName: string;
  role: UserRole;
  tenantId?: string | null;
  tenantName?: string | null;
  isActive: boolean;
  lastLoginAt?: string | null;
  createdAt: string;
  updatedAt: string;
  profile?: UserProfile;
}

export enum UserRole {
  PLATFORM_ADMIN = 'PLATFORM_ADMIN',
  PLATFORM_TENANT_ADMIN = 'PLATFORM_TENANT_ADMIN',
  PLATFORM_USER = 'PLATFORM_USER'
}

export interface UsersResponse {
  users: User[];
  totalCount: number;
  activeCount: number;
  inactiveCount: number;
}

export interface CreateUserRequest {
  email: string;
  fullName: string;
  role: UserRole;
  tenantId?: string;
  profile?: Partial<UserProfile>;
}

export interface UpdateUserRequest {
  id: string;
  email?: string;
  fullName?: string;
  role?: UserRole;
  isActive?: boolean;
  profile?: Partial<UserProfile>;
}

export interface UserFilters {
  role?: UserRole;
  tenantId?: string;
  isActive?: boolean;
  search?: string;
  page?: number;
  limit?: number;
}
