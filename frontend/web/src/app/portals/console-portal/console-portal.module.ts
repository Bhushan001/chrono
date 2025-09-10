import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SharedModule } from '../../shared/shared.module';
import { ConsolePortalRoutingModule } from './console-portal-routing.module';

// Layout components (standalone)
import { ConsoleLayoutComponent } from './components/layout/console-layout.component';
import { ConsoleSidebarComponent } from './components/layout/console-sidebar.component';
import { ConsoleNavbarComponent } from './components/layout/console-navbar.component';

// Feature components (standalone)
import { ConsoleDashboardComponent } from './components/features/dashboard/console-dashboard.component';
import { ConsoleUsersComponent } from './components/features/users/console-users.component';
import { ConsoleMappingComponent } from './components/features/mapping/console-mapping.component';
import { ConsoleWorkflowsComponent } from './components/features/workflows/console-workflows.component';
import { ConsoleSettingsComponent } from './components/features/settings/console-settings.component';

@NgModule({
  declarations: [
    // No declarations needed for standalone components
  ],
  imports: [
    CommonModule,
    FormsModule,
    SharedModule,
    ConsolePortalRoutingModule,
    // Import standalone layout components
    ConsoleLayoutComponent,
    ConsoleSidebarComponent,
    ConsoleNavbarComponent,
    // Import standalone feature components
    ConsoleDashboardComponent,
    ConsoleUsersComponent,
    ConsoleMappingComponent,
    ConsoleWorkflowsComponent,
    ConsoleSettingsComponent
  ]
})
export class ConsolePortalModule { }
