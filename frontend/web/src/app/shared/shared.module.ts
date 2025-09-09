import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';

// Components
import { BaseLayoutComponent } from './components/layout/base-layout/base-layout.component';
import { LoadingSpinnerComponent } from './components/common/loading-spinner/loading-spinner.component';

// Services
import { AuthService } from './services/auth.service';
import { LayoutService } from './services/layout.service';
import { NavigationService } from './services/navigation.service';
import { PermissionService } from './services/permission.service';

// Guards
import { AuthGuard } from './guards/auth.guard';
import { RoleGuard } from './guards/role.guard';
import { GuestGuard } from './guards/guest.guard';

@NgModule({
  declarations: [
    BaseLayoutComponent,
    LoadingSpinnerComponent
  ],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    FormsModule,
    RouterModule
  ],
  exports: [
    // Modules
    CommonModule,
    ReactiveFormsModule,
    FormsModule,
    RouterModule,
    
    // Components
    BaseLayoutComponent,
    LoadingSpinnerComponent
  ],
  providers: [
    // Services
    AuthService,
    LayoutService,
    NavigationService,
    PermissionService,
    
    // Guards
    AuthGuard,
    RoleGuard,
    GuestGuard
  ]
})
export class SharedModule { }
