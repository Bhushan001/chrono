import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { RoleGuard } from '../../shared/guards/role.guard';
import { UserRole } from '../../shared/interfaces/user.interface';
import { ConsoleLayoutComponent } from './components/layout/console-layout.component';

// Feature components
import { ConsoleDashboardComponent } from './components/features/dashboard/console-dashboard.component';
import { ConsoleUsersComponent } from './components/features/users/console-users.component';
import { ConsoleMappingComponent } from './components/features/mapping/console-mapping.component';
import { ConsoleWorkflowsComponent } from './components/features/workflows/console-workflows.component';
import { ConsoleSettingsComponent } from './components/features/settings/console-settings.component';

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
