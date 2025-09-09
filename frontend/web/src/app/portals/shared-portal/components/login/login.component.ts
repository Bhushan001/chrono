import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MockDataService } from '../../../../shared/services/mock-data.service';
import { AuthService } from '../../../../shared/services/auth.service';
import { UserRole } from '../../../../shared/interfaces/user.interface';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  standalone: false
})
export class LoginComponent {
  loginForm: FormGroup;
  UserRole = UserRole; // Make UserRole available in template

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private mockDataService: MockDataService,
    private authService: AuthService
  ) {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]]
    });
  }

  onSubmit() {
    if (this.loginForm.valid) {
      console.log('Login form submitted:', this.loginForm.value);
      // TODO: Implement login logic
      
      // Determine role based on email for demo purposes
      // In real implementation, this would be determined by the backend response
      const email = this.loginForm.value.email;
      const role = this.determineRoleFromEmail(email);
      
      // Simulate login with determined role
      this.quickLogin(role);
    }
  }

  /**
   * Determine user role based on email for demo purposes
   * In real implementation, this would come from the backend
   */
  private determineRoleFromEmail(email: string): UserRole {
    if (email.includes('admin@chrono.com')) {
      return UserRole.PLATFORM_ADMIN;
    } else if (email.includes('tenant@')) {
      return UserRole.PLATFORM_TENANT_ADMIN;
    } else if (email.includes('user@')) {
      return UserRole.PLATFORM_USER;
    } else {
      // Default to platform admin for any other email
      return UserRole.PLATFORM_ADMIN;
    }
  }

  /**
   * Quick login with mock data for a specific role
   */
  quickLogin(role: UserRole): void {
    const credentials = this.mockDataService.getLoginCredentialsByRole(role);
    const user = this.mockDataService.getUserByRole(role);
    const authResponse = this.mockDataService.getMockAuthResponse(user);
    
    // Simulate login by setting auth data
    this.authService.setMockAuthData(authResponse);
    
    // Navigate to appropriate portal
    this.router.navigate([this.getPortalRoute(role)]);
  }

  /**
   * Fill form with sample credentials for a specific role
   */
  fillSampleCredentials(role: UserRole): void {
    const credentials = this.mockDataService.getLoginCredentialsByRole(role);
    this.loginForm.patchValue(credentials);
  }

  /**
   * Get portal route based on user role
   */
  private getPortalRoute(role: UserRole): string {
    switch (role) {
      case UserRole.PLATFORM_ADMIN:
        return '/hub/dashboard';
      case UserRole.PLATFORM_TENANT_ADMIN:
        return '/console/dashboard';
      case UserRole.PLATFORM_USER:
        return '/workspace/dashboard';
      default:
        return '/landing';
    }
  }
}
