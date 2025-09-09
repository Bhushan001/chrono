import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { RoleGuard } from '../../shared/guards/role.guard';
import { UserRole } from '../../shared/interfaces/user.interface';
import { HubLayoutComponent } from './components/layout/hub-layout.component';

const routes: Routes = [
  {
    path: '',
    component: HubLayoutComponent,
    canActivate: [RoleGuard],
    data: {
      roles: [UserRole.PLATFORM_ADMIN]
    },
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        loadComponent: () => import('./components/features/dashboard/hub-dashboard.component').then(m => m.HubDashboardComponent),
        data: {
          title: 'Dashboard',
          breadcrumb: 'Dashboard'
        }
      },
      {
        path: 'tenants',
        loadComponent: () => import('./components/features/tenant-management/hub-tenant-management.component').then(m => m.HubTenantManagementComponent),
        data: {
          title: 'Tenant Management',
          breadcrumb: 'Tenants'
        }
      },
      {
        path: 'users',
        loadComponent: () => import('./components/features/user-management/hub-user-management.component').then(m => m.HubUserManagementComponent),
        data: {
          title: 'User Management',
          breadcrumb: 'Users'
        }
      },
      {
        path: 'settings',
        loadComponent: () => import('./components/features/system-settings/hub-system-settings.component').then(m => m.HubSystemSettingsComponent),
        data: {
          title: 'System Settings',
          breadcrumb: 'Settings'
        }
      },
      {
        path: 'audit',
        loadComponent: () => import('./components/features/audit-logs/hub-audit-logs.component').then(m => m.HubAuditLogsComponent),
        data: {
          title: 'Audit Logs',
          breadcrumb: 'Audit'
        }
      }
    ]
  },
  {
    path: '**',
    redirectTo: ''
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class HubPortalRoutingModule { }
