import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-forgot-password',
  templateUrl: './forgot-password.component.html',
  styleUrls: ['./forgot-password.component.css']
})
export class ForgotPasswordComponent {
  form: FormGroup;
  message: string = '';
  error: string = '';
  submitted = false;

  constructor(private fb: FormBuilder, private authService: AuthService) {
    this.form = this.fb.group({
      emailOrMobile: ['', [Validators.required, Validators.email]]
    });
  }

  onSubmit() {
    if (this.form.valid) {
      this.authService.forgotPassword(this.form.value.emailOrMobile).subscribe({
        next: (res) => {
          this.submitted = true;
          this.message = res.message || 'Password reset instructions sent to your email.';
        },
        error: (err) => {
          this.error = 'Failed to send reset instructions. Please try again.';
        }
      });
    }
  }
}
