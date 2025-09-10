export interface DashboardOverview {
  totalTenants: number;
  activeTenants: number;
  totalUsers: number;
  activeUsers: number;
  totalApiCalls: number;
  systemUptime: string;
}

export interface RecentActivity {
  id: string;
  type: ActivityType;
  description: string;
  timestamp: string;
  user: string;
  tenant?: string;
}

export enum ActivityType {
  TENANT_REGISTRATION = 'tenant_registration',
  USER_LOGIN = 'user_login',
  USER_LOGOUT = 'user_logout',
  USER_CREATED = 'user_created',
  USER_UPDATED = 'user_updated',
  USER_DELETED = 'user_deleted',
  API_CALL = 'api_call',
  SYSTEM_MAINTENANCE = 'system_maintenance',
  BACKUP_COMPLETED = 'backup_completed',
  SECURITY_ALERT = 'security_alert'
}

export interface SystemHealth {
  status: HealthStatus;
  cpuUsage: number;
  memoryUsage: number;
  diskUsage: number;
  networkLatency: number;
}

export enum HealthStatus {
  HEALTHY = 'healthy',
  WARNING = 'warning',
  CRITICAL = 'critical',
  OFFLINE = 'offline'
}

export interface UsageMetric {
  date: string;
  calls: number;
}

export interface MonthlyGrowth {
  tenants: number;
  users: number;
  apiCalls: number;
}

export interface UsageMetrics {
  dailyApiCalls: UsageMetric[];
  monthlyGrowth: MonthlyGrowth;
}

export interface DashboardAlert {
  id: string;
  type: AlertType;
  title: string;
  message: string;
  timestamp: string;
}

export enum AlertType {
  INFO = 'info',
  WARNING = 'warning',
  ERROR = 'error',
  SUCCESS = 'success'
}

export interface DashboardStats {
  overview: DashboardOverview;
  recentActivity: RecentActivity[];
  systemHealth: SystemHealth;
  usageMetrics: UsageMetrics;
  alerts: DashboardAlert[];
}
