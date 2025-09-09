import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MockDataService } from '../../../../shared/services/mock-data.service';
import { UserRole } from '../../../../shared/interfaces/user.interface';

@Component({
  selector: 'app-signup-tenant-admin',
  templateUrl: './signup-tenant-admin.component.html',
  standalone: false
})
export class SignupTenantAdminComponent {
  signupForm: FormGroup;

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private mockDataService: MockDataService
  ) {
    this.signupForm = this.fb.group({
      fullName: ['', [Validators.required]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(8)]],
      confirmPassword: ['', [Validators.required]],
      company: ['', [Validators.required]],
      department: ['', [Validators.required]],
      phoneNumber: ['', [Validators.required]],
      jobTitle: ['', [Validators.required]]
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
      console.log('Tenant Admin signup form submitted:', this.signupForm.value);
      // TODO: Implement tenant admin signup logic
      
      // Redirect to login page after successful signup
      this.router.navigate(['/login']);
    }
  }

  /**
   * Fill form with sample data for tenant admin
   */
  fillSampleData(): void {
    const sampleData = this.mockDataService.getSignupDataByRole(UserRole.PLATFORM_TENANT_ADMIN);
    this.signupForm.patchValue(sampleData);
  }

  /**
   * Navigate back to signup selection page
   */
  goBack(): void {
    this.router.navigate(['/signup']);
  }
}
