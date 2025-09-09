import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { RoleGuard } from '../../shared/guards/role.guard';
import { UserRole } from '../../shared/interfaces/user.interface';
import { WorkspaceLayoutComponent } from './components/layout/workspace-layout.component';

// Placeholder components - will be replaced with actual components in Phase 4C
import { Component } from '@angular/core';

@Component({
  selector: 'app-workspace-dashboard',
  template: '<div class="p-6"><h1 class="text-2xl font-bold text-gray-900">Workspace Dashboard</h1><p class="text-gray-600 mt-2">User workspace dashboard - Coming Soon</p></div>',
  standalone: false
})
class WorkspaceDashboardComponent {}

@Component({
  selector: 'app-workspace-mapping',
  template: '<div class="p-6"><h1 class="text-2xl font-bold text-gray-900">Data Mapping</h1><p class="text-gray-600 mt-2">Execute data mapping operations - Coming Soon</p></div>',
  standalone: false
})
class WorkspaceMappingComponent {}

@Component({
  selector: 'app-workspace-workflows',
  template: '<div class="p-6"><h1 class="text-2xl font-bold text-gray-900">Workflow Execution</h1><p class="text-gray-600 mt-2">Execute workflow operations - Coming Soon</p></div>',
  standalone: false
})
class WorkspaceWorkflowsComponent {}

@Component({
  selector: 'app-workspace-processing',
  template: '<div class="p-6"><h1 class="text-2xl font-bold text-gray-900">Data Processing</h1><p class="text-gray-600 mt-2">Process data through ETL operations - Coming Soon</p></div>',
  standalone: false
})
class WorkspaceProcessingComponent {}

@Component({
  selector: 'app-workspace-reports',
  template: '<div class="p-6"><h1 class="text-2xl font-bold text-gray-900">Reports</h1><p class="text-gray-600 mt-2">View reports and analytics - Coming Soon</p></div>',
  standalone: false
})
class WorkspaceReportsComponent {}

const routes: Routes = [
  {
    path: '',
    component: WorkspaceLayoutComponent,
    canActivate: [RoleGuard],
    data: { 
      roles: [UserRole.PLATFORM_USER]
    },
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        component: WorkspaceDashboardComponent,
        data: { 
          title: 'Dashboard',
          breadcrumb: 'Dashboard'
        }
      },
      {
        path: 'mapping',
        component: WorkspaceMappingComponent,
        data: { 
          title: 'Data Mapping',
          breadcrumb: 'Mapping'
        }
      },
      {
        path: 'workflows',
        component: WorkspaceWorkflowsComponent,
        data: { 
          title: 'Workflow Execution',
          breadcrumb: 'Workflows'
        }
      },
      {
        path: 'processing',
        component: WorkspaceProcessingComponent,
        data: { 
          title: 'Data Processing',
          breadcrumb: 'Processing'
        }
      },
      {
        path: 'reports',
        component: WorkspaceReportsComponent,
        data: { 
          title: 'Reports',
          breadcrumb: 'Reports'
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
export class WorkspacePortalRoutingModule { }
