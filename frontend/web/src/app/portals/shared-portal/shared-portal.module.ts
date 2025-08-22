import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';

import { SharedPortalRoutingModule } from './shared-portal-routing.module';
import { SharedPortalComponent } from './shared-portal.component';

// Layout Components
import { SharedNavbarComponent } from './components/layout/shared-navbar/shared-navbar.component';
import { SharedMainComponent } from './components/layout/shared-main/shared-main.component';
import { ChronoLogoComponent } from './components/layout/shared-navbar/chrono-logo.component';

// Feature Components
import { LandingComponent } from './components/landing/landing.component';
import { LoginComponent } from './components/login/login.component';
import { SignupComponent } from './components/signup/signup.component';
import { BackgroundSvgsComponent } from './components/landing/background-svgs.component';

@NgModule({
  declarations: [
    SharedPortalComponent,
    SharedNavbarComponent,
    SharedMainComponent,
    ChronoLogoComponent,
    LandingComponent,
    LoginComponent,
    SignupComponent,
    BackgroundSvgsComponent
  ],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    SharedPortalRoutingModule
  ]
})
export class SharedPortalModule { }
