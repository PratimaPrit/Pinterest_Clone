import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { BusinessService, CreateBusinessProfileRequest } from '../../services/business.service';
import { AuthService } from '../../services/auth.service';

@Component({
    selector: 'app-create-business',
    templateUrl: './create-business.component.html',
    styleUrls: ['./create-business.component.css']
})
export class CreateBusinessComponent implements OnInit {
    businessForm: FormGroup;
    loading = false;
    error = '';
    success = '';

    businessTypes = [
        { value: 'RETAIL', label: 'Retail' },
        { value: 'FOOD_BEVERAGE', label: 'Food & Beverage' },
        { value: 'FASHION', label: 'Fashion' },
        { value: 'TECHNOLOGY', label: 'Technology' },
        { value: 'HEALTHCARE', label: 'Healthcare' },
        { value: 'EDUCATION', label: 'Education' },
        { value: 'ENTERTAINMENT', label: 'Entertainment' },
        { value: 'OTHER', label: 'Other' }
    ];

    constructor(
        private fb: FormBuilder,
        private businessService: BusinessService,
        private authService: AuthService,
        private router: Router
    ) {
        this.businessForm = this.fb.group({
            businessName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(255)]],
            businessType: [''],
            description: ['', [Validators.maxLength(2000)]],
            websiteUrl: [''],
            contactEmail: ['', [Validators.email]],
            contactPhone: [''],
            logoUrl: [''],
            coverImageUrl: ['']
        });
    }

    ngOnInit(): void {
        // Check if user already has a business profile
        const userId = this.authService.getUserId();
        if (userId) {
            this.businessService.getProfileByUserId(userId).subscribe({
                next: (res) => {
                    if (res.success && res.data) {
                        // Already has business profile, redirect to it
                        this.router.navigate(['/business', res.data.id]);
                    }
                },
                error: () => {
                    // No business profile found, allow creation
                }
            });
        }
    }

    onSubmit(): void {
        if (this.businessForm.valid && !this.loading) {
            this.loading = true;
            this.error = '';

            const data: CreateBusinessProfileRequest = this.businessForm.value;

            this.businessService.createProfile(data).subscribe({
                next: (res) => {
                    if (res.success && res.data) {
                        this.success = 'Business profile created successfully!';
                        setTimeout(() => {
                            this.router.navigate(['/business', res.data.id]);
                        }, 1500);
                    } else {
                        this.error = res.message || 'Failed to create business profile';
                    }
                    this.loading = false;
                },
                error: (err) => {
                    this.error = err.error?.message || 'Failed to create business profile. Please try again.';
                    this.loading = false;
                }
            });
        }
    }
}
