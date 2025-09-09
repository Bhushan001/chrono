import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-landing',
  templateUrl: './landing.component.html',
  standalone: false
})
export class LandingComponent {
  constructor(private router: Router) { }

  onSignUp() {
    console.log('Sign up button clicked');
    this.router.navigate(['/signup']).then(success => {
      console.log('Navigation to signup:', success);
      if (!success) {
        console.error('Failed to navigate to signup');
      }
    }).catch(error => {
      console.error('Navigation error:', error);
    });
  }

  onSignUpPlatformAdmin() {
    console.log('Platform Admin signup button clicked');
    this.router.navigate(['/signup/platform-admin']).then(success => {
      console.log('Navigation to platform admin signup:', success);
      if (!success) {
        console.error('Failed to navigate to platform admin signup');
      }
    }).catch(error => {
      console.error('Navigation error:', error);
    });
  }

  onSignUpTenantAdmin() {
    console.log('Tenant Admin signup button clicked');
    this.router.navigate(['/signup/tenant-admin']).then(success => {
      console.log('Navigation to tenant admin signup:', success);
      if (!success) {
        console.error('Failed to navigate to tenant admin signup');
      }
    }).catch(error => {
      console.error('Navigation error:', error);
    });
  }

  onSignUpUser() {
    console.log('User signup button clicked');
    this.router.navigate(['/signup/user']).then(success => {
      console.log('Navigation to user signup:', success);
      if (!success) {
        console.error('Failed to navigate to user signup');
      }
    }).catch(error => {
      console.error('Navigation error:', error);
    });
  }

  onSignIn() {
    console.log('Sign in button clicked');
    this.router.navigate(['/login']).then(success => {
      console.log('Navigation to login:', success);
      if (!success) {
        console.error('Failed to navigate to login');
      }
    }).catch(error => {
      console.error('Navigation error:', error);
    });
  }
}
