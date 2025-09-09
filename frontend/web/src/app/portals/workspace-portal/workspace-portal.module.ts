import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SharedModule } from '../../shared/shared.module';
import { WorkspacePortalRoutingModule } from './workspace-portal-routing.module';

// Layout components
import { WorkspaceLayoutComponent } from './components/layout/workspace-layout.component';
import { WorkspaceSidebarComponent } from './components/layout/workspace-sidebar.component';
import { WorkspaceNavbarComponent } from './components/layout/workspace-navbar.component';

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

@NgModule({
  declarations: [
    WorkspaceLayoutComponent,
    WorkspaceSidebarComponent,
    WorkspaceNavbarComponent,
    WorkspaceDashboardComponent,
    WorkspaceMappingComponent,
    WorkspaceWorkflowsComponent,
    WorkspaceProcessingComponent,
    WorkspaceReportsComponent
  ],
  imports: [
    CommonModule,
    SharedModule,
    WorkspacePortalRoutingModule
  ]
})
export class WorkspacePortalModule { }
