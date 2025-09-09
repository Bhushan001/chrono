import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SharedModule } from '../../shared/shared.module';
import { HubPortalRoutingModule } from './hub-portal-routing.module';

// Layout components (standalone)
import { HubLayoutComponent } from './components/layout/hub-layout.component';
import { HubSidebarComponent } from './components/layout/hub-sidebar.component';
import { HubNavbarComponent } from './components/layout/hub-navbar.component';

@NgModule({
  declarations: [
    // No declarations needed for standalone components
  ],
  imports: [
    CommonModule,
    FormsModule,
    SharedModule,
    HubPortalRoutingModule,
    // Import standalone components
    HubLayoutComponent,
    HubSidebarComponent,
    HubNavbarComponent
  ]
})
export class HubPortalModule { }
