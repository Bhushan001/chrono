import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { RoleGuard } from '../../shared/guards/role.guard';
import { UserRole } from '../../shared/interfaces/user.interface';
import { ConsoleLayoutComponent } from './components/layout/console-layout.component';

// Placeholder components - will be replaced with actual components in Phase 4C
import { Component } from '@angular/core';

@Component({
  selector: 'app-console-dashboard',
  template: '<div class="p-6"><h1 class="text-2xl font-bold text-gray-900">Console Dashboard</h1><p class="text-gray-600 mt-2">Tenant administration dashboard - Coming Soon</p></div>',
  standalone: false
})
class ConsoleDashboardComponent {}

@Component({
  selector: 'app-console-users',
  template: '<div class="p-6"><h1 class="text-2xl font-bold text-gray-900">User Management</h1><p class="text-gray-600 mt-2">Manage users within your tenant - Coming Soon</p></div>',
  standalone: false
})
class ConsoleUsersComponent {}

@Component({
  selector: 'app-console-mapping',
  template: '<div class="p-6"><h1 class="text-2xl font-bold text-gray-900">Mapping Configuration</h1><p class="text-gray-600 mt-2">Configure data mapping for your tenant - Coming Soon</p></div>',
  standalone: false
})
class ConsoleMappingComponent {}

@Component({
  selector: 'app-console-workflows',
  template: '<div class="p-6"><h1 class="text-2xl font-bold text-gray-900">Workflow Settings</h1><p class="text-gray-600 mt-2">Configure workflows for your tenant - Coming Soon</p></div>',
  standalone: false
})
class ConsoleWorkflowsComponent {}

@Component({
  selector: 'app-console-settings',
  template: '<div class="p-6"><h1 class="text-2xl font-bold text-gray-900">Tenant Settings</h1><p class="text-gray-600 mt-2">Configure tenant-specific settings - Coming Soon</p></div>',
  standalone: false
})
class ConsoleSettingsComponent {}

const routes: Routes = [
  {
    path: '',
    component: ConsoleLayoutComponent,
    canActivate: [RoleGuard],
    data: { 
      roles: [UserRole.PLATFORM_TENANT_ADMIN]
    },
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        component: ConsoleDashboardComponent,
        data: { 
          title: 'Dashboard',
          breadcrumb: 'Dashboard'
        }
      },
      {
        path: 'users',
        component: ConsoleUsersComponent,
        data: { 
          title: 'User Management',
          breadcrumb: 'Users'
        }
      },
      {
        path: 'mapping',
        component: ConsoleMappingComponent,
        data: { 
          title: 'Mapping Configuration',
          breadcrumb: 'Mapping'
        }
      },
      {
        path: 'workflows',
        component: ConsoleWorkflowsComponent,
        data: { 
          title: 'Workflow Settings',
          breadcrumb: 'Workflows'
        }
      },
      {
        path: 'settings',
        component: ConsoleSettingsComponent,
        data: { 
          title: 'Tenant Settings',
          breadcrumb: 'Settings'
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
export class ConsolePortalRoutingModule { }
