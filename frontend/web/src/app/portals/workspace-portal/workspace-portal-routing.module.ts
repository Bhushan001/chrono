import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { RoleGuard } from '../../shared/guards/role.guard';
import { UserRole } from '../../shared/interfaces/user.interface';

// Layout component
import { WorkspaceLayoutComponent } from './components/layout/workspace-layout.component';

// Feature components
import { WorkspaceDashboardComponent } from './components/features/dashboard/workspace-dashboard.component';
import { WorkspaceAnalyticsComponent } from './components/features/analytics/workspace-analytics.component';
import { WorkspaceEtlComponent } from './components/features/etl/workspace-etl.component';
import { WorkspaceMappingComponent } from './components/features/mapping/workspace-mapping.component';
import { WorkspaceOrchestrationComponent } from './components/features/orchestration/workspace-orchestration.component';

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
        path: 'analytics',
        component: WorkspaceAnalyticsComponent,
        data: { 
          title: 'Analytics',
          breadcrumb: 'Analytics'
        }
      },
      {
        path: 'etl',
        component: WorkspaceEtlComponent,
        data: { 
          title: 'ETL Processes',
          breadcrumb: 'ETL'
        }
      },
      {
        path: 'orchestration',
        component: WorkspaceOrchestrationComponent,
        data: { 
          title: 'Workflow Orchestration',
          breadcrumb: 'Orchestration'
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
