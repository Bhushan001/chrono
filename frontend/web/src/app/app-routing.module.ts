import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

const routes: Routes = [
  {
    path: '',
    loadChildren: () => import('./portals/shared-portal/shared-portal.module').then(m => m.SharedPortalModule)
  },
  {
    path: 'hub',
    loadChildren: () => import('./portals/hub-portal/hub-portal.module').then(m => m.HubPortalModule)
  },
  {
    path: 'console',
    loadChildren: () => import('./portals/console-portal/console-portal.module').then(m => m.ConsolePortalModule)
  },
  {
    path: 'workspace',
    loadChildren: () => import('./portals/workspace-portal/workspace-portal.module').then(m => m.WorkspacePortalModule)
  },
  {
    path: '**',
    redirectTo: ''
  }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
