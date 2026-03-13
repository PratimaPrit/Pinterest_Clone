import { Component } from '@angular/core';
import { AbstractControl, FormBuilder, FormGroup, ValidationErrors, Validators } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  registerForm: FormGroup;
  error: string = '';
  accountType: 'USER' | 'BUSINESS' = 'USER';

  constructor(private fb: FormBuilder, private authService: AuthService, private router: Router) {
    this.registerForm = this.fb.group({
      username: ['', [Validators.required, this.usernameValidator]],
      email: ['', [Validators.required, this.emailValidator]],
      password: ['', [Validators.required, this.passwordValidator]],
      confirmPassword: ['', [Validators.required]],
      fullName: ['']
    });
  }

  // Email validator: valid format with domains like 'com', 'org', 'in'
  emailValidator(control: AbstractControl): ValidationErrors | null {
    const email = control.value;
    if (!email) return null;
    const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.(com|org|in)$/;
    return emailRegex.test(email) ? null : { invalidEmail: true };
  }

  // Username validator: only lowercase letters, digits, and special characters
  usernameValidator(control: AbstractControl): ValidationErrors | null {
    const username = control.value;
    if (!username) return null;
    const usernameRegex = /^[a-z0-9!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]+$/;
    return usernameRegex.test(username) ? null : { invalidUsername: true };
  }

  // Password validator: lowercase, uppercase, digits, special characters (at least one each), min 8, max 16
  passwordValidator(control: AbstractControl): ValidationErrors | null {
    const password = control.value;
    if (!password) return null;
    const hasLowercase = /[a-z]/.test(password);
    const hasUppercase = /[A-Z]/.test(password);
    const hasDigit = /[0-9]/.test(password);
    const hasSpecial = /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password);
    const validLength = password.length >= 8 && password.length <= 16;
    
    if (hasLowercase && hasUppercase && hasDigit && hasSpecial && validLength) {
      return null;
    }
    return { invalidPassword: true };
  }

  // Check if passwords match
  get passwordsDoNotMatch(): boolean {
    const password = this.registerForm.get('password')?.value;
    const confirmPassword = this.registerForm.get('confirmPassword')?.value;
    return confirmPassword && password !== confirmPassword;
  }

  setAccountType(type: 'USER' | 'BUSINESS') {
    this.accountType = type;
  }

  onSubmit() {
    if (this.registerForm.valid && !this.passwordsDoNotMatch) {
      const { confirmPassword, ...formValues } = this.registerForm.value;
      const formData = {
        ...formValues,
        role: this.accountType
      };
      this.authService.register(formData).subscribe({
        next: (res) => {
          if (res.success) {
            this.router.navigate(['/home']);
          } else {
            this.error = res.message || 'Registration failed';
          }
        },
        error: (err) => {
          if (err.error?.message?.toLowerCase().includes('email') || err.status === 409) {
            this.error = 'This email is already in use.';
          } else {
            this.error = 'Registration failed. Please try again.';
          }
        }
      });
    }
  }
}
