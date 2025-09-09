import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard, RoleGuard, GuestGuard } from './shared/guards';
import { UserRole } from './shared/interfaces/user.interface';

const routes: Routes = [
  {
    path: '',
    loadChildren: () => import('./portals/shared-portal/shared-portal.module').then(m => m.SharedPortalModule),
    canActivate: [GuestGuard]
  },
  {
    path: 'hub',
    loadChildren: () => import('./portals/hub-portal/hub-portal.module').then(m => m.HubPortalModule),
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: [UserRole.PLATFORM_ADMIN] }
  },
  {
    path: 'console',
    loadChildren: () => import('./portals/console-portal/console-portal.module').then(m => m.ConsolePortalModule),
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: [UserRole.PLATFORM_TENANT_ADMIN] }
  },
  {
    path: 'workspace',
    loadChildren: () => import('./portals/workspace-portal/workspace-portal.module').then(m => m.WorkspacePortalModule),
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: [UserRole.PLATFORM_USER] }
  },
  {
    path: '**',
    redirectTo: '/landing'
  }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
