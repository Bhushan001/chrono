export interface TenantSettings {
  maxUsers: number;
  dataRetentionDays: number;
  features: {
    advancedAnalytics: boolean;
    customBranding: boolean;
    apiAccess: boolean;
    prioritySupport: boolean;
  };
}

export interface TenantContact {
  primaryContact: string;
  email: string;
  phone: string;
  address: {
    street: string;
    city: string;
    state: string;
    zipCode: string;
    country: string;
  };
}

export interface TenantUsage {
  totalUsers: number;
  activeUsers: number;
  monthlyApiCalls: number;
  storageUsed: string;
  lastActivity?: string | null;
}

export interface Tenant {
  id: string;
  name: string;
  domain: string;
  status: TenantStatus;
  plan: TenantPlan;
  createdAt: string;
  updatedAt: string;
  settings: TenantSettings;
  contact: TenantContact;
  usage: TenantUsage;
}

export enum TenantStatus {
  ACTIVE = 'ACTIVE',
  PENDING = 'PENDING',
  SUSPENDED = 'SUSPENDED',
  INACTIVE = 'INACTIVE'
}

export enum TenantPlan {
  BASIC = 'BASIC',
  PROFESSIONAL = 'PROFESSIONAL',
  ENTERPRISE = 'ENTERPRISE'
}

export interface TenantsResponse {
  tenants: Tenant[];
  totalCount: number;
  activeCount: number;
  pendingCount: number;
  suspendedCount: number;
}

export interface CreateTenantRequest {
  name: string;
  domain: string;
  plan: TenantPlan;
  contact: Omit<TenantContact, 'primaryContact'>;
  settings?: Partial<TenantSettings>;
}

export interface UpdateTenantRequest {
  id: string;
  name?: string;
  domain?: string;
  status?: TenantStatus;
  plan?: TenantPlan;
  settings?: Partial<TenantSettings>;
  contact?: Partial<TenantContact>;
}

export interface TenantFilters {
  status?: TenantStatus;
  plan?: TenantPlan;
  search?: string;
  page?: number;
  limit?: number;
}
