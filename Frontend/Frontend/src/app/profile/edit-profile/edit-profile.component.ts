import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { UserService, UserDTO } from '../../services/user.service';

@Component({
  selector: 'app-edit-profile',
  templateUrl: './edit-profile.component.html',
  styleUrls: ['./edit-profile.component.css']
})
export class EditProfileComponent implements OnInit {
  form: FormGroup;
  userId: number | null = null;
  error: string = '';
  success: string = '';

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private userService: UserService,
    private router: Router
  ) {
    this.form = this.fb.group({
      fullName: [''],
      bio: [''],
      profileImageUrl: ['']
    });
  }

  ngOnInit(): void {
    this.userId = this.authService.getUserId();
    if (this.userId) {
      this.userService.getUserById(this.userId).subscribe(res => {
        if (res.success && res.data) {
          this.form.patchValue({
            fullName: res.data.fullName || '',
            bio: res.data.bio || '',
            profileImageUrl: res.data.profileImage || ''
          });
        }
      });
    }
  }

  onSubmit() {
    if (this.userId) {
      this.userService.updateUser(this.userId, this.form.value).subscribe({
        next: (res) => {
          this.success = 'Profile updated successfully!';
          setTimeout(() => this.router.navigate(['/profile', this.userId]), 1500);
        },
        error: (err) => {
          this.error = 'Failed to update profile.';
        }
      });
    }
  }
}
