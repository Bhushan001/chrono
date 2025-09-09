import { Injectable } from '@angular/core';
import { Observable, BehaviorSubject } from 'rxjs';
import { UserRole } from '../interfaces/user.interface';
import { AuthService } from './auth.service';

export interface Permission {
  id: string;
  name: string;
  description: string;
  roles: UserRole[];
}

export interface PermissionCheck {
  permission: string;
  hasPermission: boolean;
  userRole?: UserRole;
}

@Injectable({
  providedIn: 'root'
})
export class PermissionService {
  private permissionsSubject = new BehaviorSubject<Permission[]>([]);
  public permissions$ = this.permissionsSubject.asObservable();

  private readonly systemPermissions: Permission[] = [
    // Platform Admin Permissions
    {
      id: 'platform.tenant.create',
      name: 'Create Tenant',
      description: 'Create new tenants in the system',
      roles: [UserRole.PLATFORM_ADMIN]
    },
    {
      id: 'platform.tenant.read',
      name: 'View Tenants',
      description: 'View all tenants in the system',
      roles: [UserRole.PLATFORM_ADMIN]
    },
    {
      id: 'platform.tenant.update',
      name: 'Update Tenant',
      description: 'Update tenant information',
      roles: [UserRole.PLATFORM_ADMIN]
    },
    {
      id: 'platform.tenant.delete',
      name: 'Delete Tenant',
      description: 'Delete tenants from the system',
      roles: [UserRole.PLATFORM_ADMIN]
    },
    {
      id: 'platform.user.create',
      name: 'Create User',
      description: 'Create users across all tenants',
      roles: [UserRole.PLATFORM_ADMIN]
    },
    {
      id: 'platform.user.read',
      name: 'View Users',
      description: 'View all users in the system',
      roles: [UserRole.PLATFORM_ADMIN]
    },
    {
      id: 'platform.user.update',
      name: 'Update User',
      description: 'Update user information',
      roles: [UserRole.PLATFORM_ADMIN]
    },
    {
      id: 'platform.user.delete',
      name: 'Delete User',
      description: 'Delete users from the system',
      roles: [UserRole.PLATFORM_ADMIN]
    },
    {
      id: 'platform.system.settings',
      name: 'System Settings',
      description: 'Access system-wide settings',
      roles: [UserRole.PLATFORM_ADMIN]
    },
    {
      id: 'platform.audit.read',
      name: 'View Audit Logs',
      description: 'View system audit logs',
      roles: [UserRole.PLATFORM_ADMIN]
    },

    // Tenant Admin Permissions
    {
      id: 'tenant.user.create',
      name: 'Create Tenant User',
      description: 'Create users within tenant',
      roles: [UserRole.PLATFORM_TENANT_ADMIN]
    },
    {
      id: 'tenant.user.read',
      name: 'View Tenant Users',
      description: 'View users within tenant',
      roles: [UserRole.PLATFORM_TENANT_ADMIN]
    },
    {
      id: 'tenant.user.update',
      name: 'Update Tenant User',
      description: 'Update tenant user information',
      roles: [UserRole.PLATFORM_TENANT_ADMIN]
    },
    {
      id: 'tenant.user.delete',
      name: 'Delete Tenant User',
      description: 'Delete users within tenant',
      roles: [UserRole.PLATFORM_TENANT_ADMIN]
    },
    {
      id: 'tenant.mapping.configure',
      name: 'Configure Mapping',
      description: 'Configure data mapping for tenant',
      roles: [UserRole.PLATFORM_TENANT_ADMIN]
    },
    {
      id: 'tenant.workflow.configure',
      name: 'Configure Workflow',
      description: 'Configure workflows for tenant',
      roles: [UserRole.PLATFORM_TENANT_ADMIN]
    },
    {
      id: 'tenant.settings.update',
      name: 'Update Tenant Settings',
      description: 'Update tenant-specific settings',
      roles: [UserRole.PLATFORM_TENANT_ADMIN]
    },

    // User Permissions
    {
      id: 'user.mapping.execute',
      name: 'Execute Mapping',
      description: 'Execute data mapping operations',
      roles: [UserRole.PLATFORM_USER]
    },
    {
      id: 'user.workflow.execute',
      name: 'Execute Workflow',
      description: 'Execute workflow operations',
      roles: [UserRole.PLATFORM_USER]
    },
    {
      id: 'user.data.process',
      name: 'Process Data',
      description: 'Process data through ETL operations',
      roles: [UserRole.PLATFORM_USER]
    },
    {
      id: 'user.reports.view',
      name: 'View Reports',
      description: 'View reports and analytics',
      roles: [UserRole.PLATFORM_USER]
    },
    {
      id: 'user.profile.update',
      name: 'Update Profile',
      description: 'Update own user profile',
      roles: [UserRole.PLATFORM_USER, UserRole.PLATFORM_TENANT_ADMIN, UserRole.PLATFORM_ADMIN]
    }
  ];

  constructor(private authService: AuthService) {
    this.permissionsSubject.next(this.systemPermissions);
  }

  /**
   * Check if current user has specific permission
   */
  hasPermission(permissionId: string): boolean {
    const userRole = this.authService.getCurrentUserRole();
    if (!userRole) return false;

    const permission = this.systemPermissions.find(p => p.id === permissionId);
    if (!permission) return false;

    return permission.roles.includes(userRole);
  }

  /**
   * Check if current user has any of the specified permissions
   */
  hasAnyPermission(permissionIds: string[]): boolean {
    return permissionIds.some(permissionId => this.hasPermission(permissionId));
  }

  /**
   * Check if current user has all of the specified permissions
   */
  hasAllPermissions(permissionIds: string[]): boolean {
    return permissionIds.every(permissionId => this.hasPermission(permissionId));
  }

  /**
   * Check permission for specific role
   */
  hasPermissionForRole(permissionId: string, role: UserRole): boolean {
    const permission = this.systemPermissions.find(p => p.id === permissionId);
    if (!permission) return false;

    return permission.roles.includes(role);
  }

  /**
   * Get all permissions for current user role
   */
  getPermissionsForCurrentUser(): Permission[] {
    const userRole = this.authService.getCurrentUserRole();
    if (!userRole) return [];

    return this.systemPermissions.filter(permission => 
      permission.roles.includes(userRole)
    );
  }

  /**
   * Get all permissions for specific role
   */
  getPermissionsForRole(role: UserRole): Permission[] {
    return this.systemPermissions.filter(permission => 
      permission.roles.includes(role)
    );
  }

  /**
   * Get permission by ID
   */
  getPermission(permissionId: string): Permission | undefined {
    return this.systemPermissions.find(p => p.id === permissionId);
  }

  /**
   * Get all system permissions
   */
  getAllPermissions(): Permission[] {
    return [...this.systemPermissions];
  }

  /**
   * Check if user can access specific portal
   */
  canAccessPortal(portal: 'hub' | 'console' | 'workspace'): boolean {
    const userRole = this.authService.getCurrentUserRole();
    if (!userRole) return false;

    switch (portal) {
      case 'hub':
        return userRole === UserRole.PLATFORM_ADMIN;
      case 'console':
        return userRole === UserRole.PLATFORM_TENANT_ADMIN;
      case 'workspace':
        return userRole === UserRole.PLATFORM_USER;
      default:
        return false;
    }
  }

  /**
   * Check if user can access specific route
   */
  canAccessRoute(route: string): boolean {
    const userRole = this.authService.getCurrentUserRole();
    if (!userRole) return false;

    // Check portal access
    if (route.startsWith('/hub')) {
      return this.canAccessPortal('hub');
    }
    if (route.startsWith('/console')) {
      return this.canAccessPortal('console');
    }
    if (route.startsWith('/workspace')) {
      return this.canAccessPortal('workspace');
    }

    // Public routes
    if (route.startsWith('/landing') || route.startsWith('/login') || route.startsWith('/signup')) {
      return true;
    }

    return false;
  }

  /**
   * Get permission check result
   */
  getPermissionCheck(permissionId: string): PermissionCheck {
    const userRole = this.authService.getCurrentUserRole();
    const hasPermission = this.hasPermission(permissionId);

    return {
      permission: permissionId,
      hasPermission,
      userRole: userRole || undefined
    };
  }

  /**
   * Get multiple permission checks
   */
  getPermissionChecks(permissionIds: string[]): PermissionCheck[] {
    return permissionIds.map(permissionId => this.getPermissionCheck(permissionId));
  }

  /**
   * Check if user has elevated permissions (admin level)
   */
  hasElevatedPermissions(): boolean {
    const userRole = this.authService.getCurrentUserRole();
    return userRole === UserRole.PLATFORM_ADMIN || userRole === UserRole.PLATFORM_TENANT_ADMIN;
  }

  /**
   * Check if user is platform admin
   */
  isPlatformAdmin(): boolean {
    const userRole = this.authService.getCurrentUserRole();
    return userRole === UserRole.PLATFORM_ADMIN;
  }

  /**
   * Check if user is tenant admin
   */
  isTenantAdmin(): boolean {
    const userRole = this.authService.getCurrentUserRole();
    return userRole === UserRole.PLATFORM_TENANT_ADMIN;
  }

  /**
   * Check if user is regular user
   */
  isRegularUser(): boolean {
    const userRole = this.authService.getCurrentUserRole();
    return userRole === UserRole.PLATFORM_USER;
  }
}
