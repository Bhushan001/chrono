import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Routes } from '@angular/router';
import { Component } from '@angular/core';

// Placeholder component
@Component({ 
  selector: 'app-console-portal', 
  template: '<h1>Console Portal - Coming Soon</h1>',
  standalone: false
})
class ConsolePortalComponent {}

const routes: Routes = [
  { path: '', component: ConsolePortalComponent }
];

@NgModule({
  declarations: [ConsolePortalComponent],
  imports: [
    CommonModule,
    RouterModule.forChild(routes)
  ]
})
export class ConsolePortalModule { }
