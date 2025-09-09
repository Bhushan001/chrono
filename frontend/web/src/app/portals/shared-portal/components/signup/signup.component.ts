import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MockDataService } from '../../../../shared/services/mock-data.service';
import { UserRole } from '../../../../shared/interfaces/user.interface';

@Component({
  selector: 'app-signup',
  templateUrl: './signup.component.html',
  standalone: false
})
export class SignupComponent {
  signupForm: FormGroup;
  UserRole = UserRole; // Make UserRole available in template

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private mockDataService: MockDataService
  ) {
    this.signupForm = this.fb.group({
      fullName: ['', [Validators.required]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', [Validators.required]],
      company: ['', [Validators.required]]
    }, { validators: this.passwordMatchValidator });
  }

  passwordMatchValidator(form: FormGroup) {
    const password = form.get('password');
    const confirmPassword = form.get('confirmPassword');
    
    if (password && confirmPassword && password.value !== confirmPassword.value) {
      confirmPassword.setErrors({ passwordMismatch: true });
      return { passwordMismatch: true };
    }
    
    return null;
  }

  onSubmit() {
    if (this.signupForm.valid) {
      console.log('Signup form submitted:', this.signupForm.value);
      // TODO: Implement signup logic
      
      // Redirect to login page after successful signup
      this.router.navigate(['/login']);
    }
  }

  /**
   * Navigate to role-specific signup page
   */
  navigateToRoleSignup(role: UserRole): void {
    switch (role) {
      case UserRole.PLATFORM_ADMIN:
        this.router.navigate(['/signup/platform-admin']);
        break;
      case UserRole.PLATFORM_TENANT_ADMIN:
        this.router.navigate(['/signup/tenant-admin']);
        break;
      case UserRole.PLATFORM_USER:
        this.router.navigate(['/signup/user']);
        break;
      default:
        console.error('Unknown role:', role);
    }
  }

  /**
   * Navigate back to landing page
   */
  goBack(): void {
    this.router.navigate(['/landing']);
  }
}
