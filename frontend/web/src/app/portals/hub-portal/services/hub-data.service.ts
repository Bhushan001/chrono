import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of, delay, map, catchError } from 'rxjs';
import { 
  User, 
  UsersResponse, 
  CreateUserRequest, 
  UpdateUserRequest, 
  UserFilters,
  Tenant,
  TenantsResponse,
  CreateTenantRequest,
  UpdateTenantRequest,
  TenantFilters,
  Notification,
  NotificationsResponse,
  NotificationFilters,
  DashboardStats,
  AuditLog,
  AuditLogResponse,
  AuditLogFilters
} from '../models';

// Asset paths for HTTP requests
const ASSETS_BASE_PATH = 'assets/hub-portal/mock-data';

@Injectable({
  providedIn: 'root'
})
export class HubDataService {

  constructor(private http: HttpClient) { }

  // User Management Methods
  getUsers(filters?: UserFilters): Observable<UsersResponse> {
    return this.http.get<any>(`${ASSETS_BASE_PATH}/users.json`).pipe(
      map((data: any) => {
        let users = [...(data.users as User[])];

        // Apply filters
        if (filters) {
          if (filters.role) {
            users = users.filter(user => user.role === filters.role);
          }
          if (filters.tenantId) {
            users = users.filter(user => user.tenantId === filters.tenantId);
          }
          if (filters.isActive !== undefined) {
            users = users.filter(user => user.isActive === filters.isActive);
          }
          if (filters.search) {
            const searchLower = filters.search.toLowerCase();
            users = users.filter(user => 
              user.fullName.toLowerCase().includes(searchLower) ||
              user.email.toLowerCase().includes(searchLower)
            );
          }
        }

        return {
          users,
          totalCount: users.length,
          activeCount: users.filter(u => u.isActive).length,
          inactiveCount: users.filter(u => !u.isActive).length
        };
      }),
      catchError(error => {
        console.error('Error loading users:', error);
        return of({
          users: [],
          totalCount: 0,
          activeCount: 0,
          inactiveCount: 0
        });
      })
    );
  }

  getUserById(id: string): Observable<User | null> {
    return this.http.get<any>(`${ASSETS_BASE_PATH}/users.json`).pipe(
      map((data: any) => {
        const user = (data.users as User[]).find(u => u.id === id);
        return user || null;
      }),
      catchError(error => {
        console.error('Error loading user:', error);
        return of(null);
      })
    );
  }

  createUser(userData: CreateUserRequest): Observable<User> {
    // In a real application, this would make a POST request to the API
    // For now, we'll simulate the creation
    const newUser: User = {
      id: Date.now().toString(), // Generate a unique ID
      ...userData,
      isActive: true,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
      lastLoginAt: null
    };
    
    return of(newUser).pipe(delay(500));
  }

  updateUser(userData: UpdateUserRequest): Observable<User> {
    // In a real application, this would make a PUT request to the API
    // For now, we'll simulate the update
    const updatedUser: User = {
      id: userData.id,
      email: userData.email || '',
      fullName: userData.fullName || '',
      role: userData.role || 'PLATFORM_USER' as any,
      isActive: userData.isActive !== undefined ? userData.isActive : true,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
      lastLoginAt: null
    };
    
    return of(updatedUser).pipe(delay(400));
  }

  deleteUser(id: string): Observable<boolean> {
    // In a real application, this would make a DELETE request to the API
    // For now, we'll simulate the deletion
    return of(true).pipe(delay(300));
  }

  // Tenant Management Methods
  getTenants(filters?: TenantFilters): Observable<TenantsResponse> {
    return this.http.get<any>(`${ASSETS_BASE_PATH}/tenants.json`).pipe(
      map((data: any) => {
        let tenants = [...(data.tenants as Tenant[])];

        // Apply filters
        if (filters) {
          if (filters.status) {
            tenants = tenants.filter(tenant => tenant.status === filters.status);
          }
          if (filters.plan) {
            tenants = tenants.filter(tenant => tenant.plan === filters.plan);
          }
          if (filters.search) {
            const searchLower = filters.search.toLowerCase();
            tenants = tenants.filter(tenant => 
              tenant.name.toLowerCase().includes(searchLower) ||
              tenant.domain.toLowerCase().includes(searchLower)
            );
          }
        }

        return {
          tenants,
          totalCount: tenants.length,
          activeCount: tenants.filter(t => t.status === 'ACTIVE').length,
          pendingCount: tenants.filter(t => t.status === 'PENDING').length,
          suspendedCount: tenants.filter(t => t.status === 'SUSPENDED').length
        };
      }),
      catchError(error => {
        console.error('Error loading tenants:', error);
        return of({
          tenants: [],
          totalCount: 0,
          activeCount: 0,
          pendingCount: 0,
          suspendedCount: 0
        });
      })
    );
  }

  getTenantById(id: string): Observable<Tenant | null> {
    return this.http.get<any>(`${ASSETS_BASE_PATH}/tenants.json`).pipe(
      map((data: any) => {
        const tenant = (data.tenants as Tenant[]).find(t => t.id === id);
        return tenant || null;
      }),
      catchError(error => {
        console.error('Error loading tenant:', error);
        return of(null);
      })
    );
  }

  createTenant(tenantData: CreateTenantRequest): Observable<Tenant> {
    // In a real application, this would make a POST request to the API
    // For now, we'll simulate the creation
    const newTenant: Tenant = {
      id: `tenant-${Date.now()}`,
      name: tenantData.name,
      domain: tenantData.domain,
      plan: tenantData.plan,
      status: 'PENDING' as any,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
      settings: {
        maxUsers: 20,
        dataRetentionDays: 1095,
        features: {
          advancedAnalytics: false,
          customBranding: false,
          apiAccess: false,
          prioritySupport: false
        },
        ...tenantData.settings
      },
      contact: {
        primaryContact: tenantData.contact.email, // Use email as primary contact
        ...tenantData.contact
      },
      usage: {
        totalUsers: 0,
        activeUsers: 0,
        monthlyApiCalls: 0,
        storageUsed: '0 MB',
        lastActivity: null
      }
    };

    return of(newTenant).pipe(delay(500));
  }

  updateTenant(tenantData: UpdateTenantRequest): Observable<Tenant> {
    // In a real application, this would make a PUT request to the API
    // For now, we'll simulate the update
    const updatedTenant: Tenant = {
      id: tenantData.id,
      name: tenantData.name || '',
      domain: tenantData.domain || '',
      status: tenantData.status || 'ACTIVE' as any,
      plan: tenantData.plan || 'BASIC' as any,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
      settings: {
        maxUsers: 20,
        dataRetentionDays: 1095,
        features: {
          advancedAnalytics: false,
          customBranding: false,
          apiAccess: false,
          prioritySupport: false
        }
      },
      contact: {
        primaryContact: '',
        email: '',
        phone: '',
        address: {
          street: '',
          city: '',
          state: '',
          zipCode: '',
          country: ''
        }
      },
      usage: {
        totalUsers: 0,
        activeUsers: 0,
        monthlyApiCalls: 0,
        storageUsed: '0 MB',
        lastActivity: null
      }
    };

    return of(updatedTenant).pipe(delay(400));
  }

  // Notification Methods
  getNotifications(filters?: NotificationFilters): Observable<NotificationsResponse> {
    return this.http.get<any>(`${ASSETS_BASE_PATH}/notifications.json`).pipe(
      map((data: any) => {
        let notifications = [...(data.notifications as Notification[])];

        // Apply filters
        if (filters) {
          if (filters.type) {
            notifications = notifications.filter(n => n.type === filters.type);
          }
          if (filters.priority) {
            notifications = notifications.filter(n => n.priority === filters.priority);
          }
          if (filters.isRead !== undefined) {
            notifications = notifications.filter(n => n.isRead === filters.isRead);
          }
        }

        return {
          notifications,
          unreadCount: notifications.filter(n => !n.isRead).length,
          totalCount: notifications.length
        };
      }),
      catchError(error => {
        console.error('Error loading notifications:', error);
        return of({
          notifications: [],
          unreadCount: 0,
          totalCount: 0
        });
      })
    );
  }

  markNotificationsAsRead(notificationIds: string[]): Observable<boolean> {
    // In a real application, this would make a PUT request to the API
    // For now, we'll simulate the operation
    return of(true).pipe(delay(300));
  }

  // Dashboard Methods
  getDashboardStats(): Observable<DashboardStats> {
    return this.http.get<DashboardStats>(`${ASSETS_BASE_PATH}/dashboard-stats.json`).pipe(
      catchError(error => {
        console.error('Error loading dashboard stats:', error);
        return of({
          overview: {
            totalTenants: 0,
            activeTenants: 0,
            totalUsers: 0,
            activeUsers: 0,
            totalApiCalls: 0,
            systemUptime: '0%'
          },
          recentActivity: [],
          systemHealth: {
            status: 'offline' as any,
            cpuUsage: 0,
            memoryUsage: 0,
            diskUsage: 0,
            networkLatency: 0
          },
          usageMetrics: {
            dailyApiCalls: [],
            monthlyGrowth: {
              tenants: 0,
              users: 0,
              apiCalls: 0
            }
          },
          alerts: []
        });
      })
    );
  }

  // Audit Log Methods
  getAuditLogs(filters?: AuditLogFilters): Observable<AuditLogResponse> {
    return this.http.get<any>(`${ASSETS_BASE_PATH}/audit-logs.json`).pipe(
      map((data: any) => {
        let auditLogs = [...(data.auditLogs as AuditLog[])];

        // Apply filters
        if (filters) {
          if (filters.actions && filters.actions.length > 0) {
            auditLogs = auditLogs.filter(log => filters.actions!.includes(log.action as any));
          }
          if (filters.userId) {
            auditLogs = auditLogs.filter(log => log.userId === filters.userId);
          }
          if (filters.tenantId) {
            auditLogs = auditLogs.filter(log => log.tenantId === filters.tenantId);
          }
          if (filters.search) {
            const searchLower = filters.search.toLowerCase();
            auditLogs = auditLogs.filter(log => 
              log.userName?.toLowerCase().includes(searchLower) ||
              log.userEmail?.toLowerCase().includes(searchLower) ||
              log.action.toLowerCase().includes(searchLower)
            );
          }
        }

        return {
          auditLogs,
          totalCount: auditLogs.length,
          filters: data.filters as any
        };
      }),
      catchError(error => {
        console.error('Error loading audit logs:', error);
        return of({
          auditLogs: [],
          totalCount: 0,
          filters: {
            actions: [],
            tenants: []
          }
        });
      })
    );
  }
}
