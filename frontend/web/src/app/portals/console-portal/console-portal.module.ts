import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SharedModule } from '../../shared/shared.module';
import { ConsolePortalRoutingModule } from './console-portal-routing.module';

// Layout components
import { ConsoleLayoutComponent } from './components/layout/console-layout.component';
import { ConsoleSidebarComponent } from './components/layout/console-sidebar.component';
import { ConsoleNavbarComponent } from './components/layout/console-navbar.component';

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

@NgModule({
  declarations: [
    ConsoleLayoutComponent,
    ConsoleSidebarComponent,
    ConsoleNavbarComponent,
    ConsoleDashboardComponent,
    ConsoleUsersComponent,
    ConsoleMappingComponent,
    ConsoleWorkflowsComponent,
    ConsoleSettingsComponent
  ],
  imports: [
    CommonModule,
    SharedModule,
    ConsolePortalRoutingModule
  ]
})
export class ConsolePortalModule { }
