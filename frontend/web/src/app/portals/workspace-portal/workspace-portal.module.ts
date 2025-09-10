import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SharedModule } from '../../shared/shared.module';
import { WorkspacePortalRoutingModule } from './workspace-portal-routing.module';

// Layout components (now standalone)
import { WorkspaceLayoutComponent } from './components/layout/workspace-layout.component';
import { WorkspaceSidebarComponent } from './components/layout/workspace-sidebar.component';
import { WorkspaceNavbarComponent } from './components/layout/workspace-navbar.component';

// Feature components (now standalone)
import { WorkspaceDashboardComponent } from './components/features/dashboard/workspace-dashboard.component';
import { WorkspaceAnalyticsComponent } from './components/features/analytics/workspace-analytics.component';
import { WorkspaceEtlComponent } from './components/features/etl/workspace-etl.component';
import { WorkspaceMappingComponent } from './components/features/mapping/workspace-mapping.component';
import { WorkspaceOrchestrationComponent } from './components/features/orchestration/workspace-orchestration.component';

@NgModule({
  declarations: [
    // No declarations needed as all components are now standalone
  ],
  imports: [
    CommonModule,
    SharedModule,
    WorkspacePortalRoutingModule,
    // Import standalone components
    WorkspaceLayoutComponent,
    WorkspaceSidebarComponent,
    WorkspaceNavbarComponent,
    WorkspaceDashboardComponent,
    WorkspaceAnalyticsComponent,
    WorkspaceEtlComponent,
    WorkspaceMappingComponent,
    WorkspaceOrchestrationComponent
  ]
})
export class WorkspacePortalModule { }
