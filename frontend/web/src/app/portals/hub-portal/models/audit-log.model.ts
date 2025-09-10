export interface AuditLogDetails {
  [key: string]: any;
}

export interface AuditLog {
  id: string;
  timestamp: string;
  action: AuditAction;
  userId?: string | null;
  userEmail?: string | null;
  userName?: string | null;
  tenantId?: string | null;
  tenantName?: string | null;
  ipAddress?: string | null;
  userAgent?: string | null;
  details?: AuditLogDetails;
}

export enum AuditAction {
  USER_LOGIN = 'USER_LOGIN',
  USER_LOGOUT = 'USER_LOGOUT',
  USER_CREATED = 'USER_CREATED',
  USER_UPDATED = 'USER_UPDATED',
  USER_DELETED = 'USER_DELETED',
  TENANT_CREATED = 'TENANT_CREATED',
  TENANT_UPDATED = 'TENANT_UPDATED',
  TENANT_DELETED = 'TENANT_DELETED',
  TENANT_REGISTERED = 'TENANT_REGISTERED',
  TENANT_SETTINGS_UPDATED = 'TENANT_SETTINGS_UPDATED',
  API_CALL = 'API_CALL',
  USER_LOGIN_FAILED = 'USER_LOGIN_FAILED',
  PASSWORD_CHANGED = 'PASSWORD_CHANGED',
  ROLE_CHANGED = 'ROLE_CHANGED',
  PERMISSION_CHANGED = 'PERMISSION_CHANGED',
  SYSTEM_CONFIGURATION_CHANGED = 'SYSTEM_CONFIGURATION_CHANGED'
}

export interface AuditLogFilters {
  actions?: AuditAction[];
  userId?: string;
  tenantId?: string;
  dateFrom?: string;
  dateTo?: string;
  search?: string;
  page?: number;
  limit?: number;
}

export interface AuditLogResponse {
  auditLogs: AuditLog[];
  totalCount: number;
  filters: {
    actions: AuditAction[];
    tenants: Array<{
      id: string;
      name: string;
    }>;
  };
}

export interface AuditLogSummary {
  totalLogs: number;
  logsByAction: Record<AuditAction, number>;
  logsByTenant: Record<string, number>;
  logsByDate: Record<string, number>;
}
