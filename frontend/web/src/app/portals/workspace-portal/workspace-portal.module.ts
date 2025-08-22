import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Routes } from '@angular/router';
import { Component } from '@angular/core';

// Placeholder component
@Component({ 
  selector: 'app-workspace-portal', 
  template: '<h1>Workspace Portal - Coming Soon</h1>',
  standalone: false
})
class WorkspacePortalComponent {}

const routes: Routes = [
  { path: '', component: WorkspacePortalComponent }
];

@NgModule({
  declarations: [WorkspacePortalComponent],
  imports: [
    CommonModule,
    RouterModule.forChild(routes)
  ]
})
export class WorkspacePortalModule { }
