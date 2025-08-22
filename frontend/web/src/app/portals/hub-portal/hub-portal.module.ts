import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Routes } from '@angular/router';
import { Component } from '@angular/core';

// Placeholder component
@Component({ 
  selector: 'app-hub-portal', 
  template: '<h1>Hub Portal - Coming Soon</h1>',
  standalone: false
})
class HubPortalComponent {}

const routes: Routes = [
  { path: '', component: HubPortalComponent }
];

@NgModule({
  declarations: [HubPortalComponent],
  imports: [
    CommonModule,
    RouterModule.forChild(routes)
  ]
})
export class HubPortalModule { }
