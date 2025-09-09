import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { SharedPortalComponent } from './shared-portal.component';
import { LandingComponent } from './components/landing/landing.component';
import { LoginComponent } from './components/login/login.component';
import { SignupComponent } from './components/signup/signup.component';
import { SignupPlatformAdminComponent } from './components/signup/signup-platform-admin.component';
import { SignupTenantAdminComponent } from './components/signup/signup-tenant-admin.component';
import { SignupUserComponent } from './components/signup/signup-user.component';

const routes: Routes = [
  {
    path: '',
    redirectTo: 'landing',
    pathMatch: 'full'
  },
  {
    path: 'landing',
    component: LandingComponent
  },
  {
    path: 'login',
    component: LoginComponent
  },
  {
    path: 'signup',
    component: SignupComponent
  },
  {
    path: 'signup/platform-admin',
    component: SignupPlatformAdminComponent
  },
  {
    path: 'signup/tenant-admin',
    component: SignupTenantAdminComponent
  },
  {
    path: 'signup/user',
    component: SignupUserComponent
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class SharedPortalRoutingModule { }
