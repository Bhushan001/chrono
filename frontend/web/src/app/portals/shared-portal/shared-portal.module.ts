import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';

import { SharedPortalRoutingModule } from './shared-portal-routing.module';
import { SharedPortalComponent } from './shared-portal.component';

// Layout Components
import { SharedMainComponent } from './components/layout/shared-main/shared-main.component';

// Feature Components
import { LandingComponent } from './components/landing/landing.component';
import { LoginComponent } from './components/login/login.component';
import { SignupComponent } from './components/signup/signup.component';
import { SignupPlatformAdminComponent } from './components/signup/signup-platform-admin.component';
import { SignupTenantAdminComponent } from './components/signup/signup-tenant-admin.component';
import { SignupUserComponent } from './components/signup/signup-user.component';
import { BackgroundSvgsComponent } from './components/landing/background-svgs.component';

@NgModule({
  declarations: [
    SharedPortalComponent,
    SharedMainComponent,
    LandingComponent,
    LoginComponent,
    SignupComponent,
    SignupPlatformAdminComponent,
    SignupTenantAdminComponent,
    SignupUserComponent,
    BackgroundSvgsComponent
  ],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule,
    SharedPortalRoutingModule
  ]
})
export class SharedPortalModule { }
