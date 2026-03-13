import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { BusinessService } from '../../services/business.service';
import { PinService, Pin } from '../../services/pin.service';
import { AuthService } from '../../services/auth.service';

@Component({
    selector: 'app-create-campaign',
    templateUrl: './create-campaign.component.html',
    styleUrls: ['./create-campaign.component.css']
})
export class CreateCampaignComponent implements OnInit {
    userPins: Pin[] = [];
    selectedPinIds: number[] = [];
    loading = false;
    submitting = false;
    error = '';
    successMessage = '';

    constructor(
        private businessService: BusinessService,
        private pinService: PinService,
        private authService: AuthService,
        private router: Router
    ) { }

    ngOnInit(): void {
        this.loadUserPins();
    }

    loadUserPins(): void {
        const userId = this.authService.getUserId();
        if (!userId) return;

        this.loading = true;
        this.pinService.getPinsByUser(userId, 0, 100).subscribe({
            next: (res) => {
                if (res.success && res.data) {
                    this.userPins = res.data.content;
                }
                this.loading = false;
            },
            error: () => {
                this.error = 'Failed to load your pins';
                this.loading = false;
            }
        });
    }

    togglePinSelection(pinId: number): void {
        // Don't allow selecting already sponsored pins
        const pin = this.userPins.find(p => p.id === pinId);
        if (pin?.isSponsored) {
            return;
        }

        const index = this.selectedPinIds.indexOf(pinId);
        if (index > -1) {
            this.selectedPinIds.splice(index, 1);
        } else {
            this.selectedPinIds.push(pinId);
        }
    }

    isPinSelected(pinId: number): boolean {
        return this.selectedPinIds.includes(pinId);
    }

    clearSelection(): void {
        this.selectedPinIds = [];
    }

    publishCampaign(): void {
        if (this.selectedPinIds.length === 0) {
            this.error = 'Please select at least one pin to promote.';
            return;
        }

        this.submitting = true;
        this.error = '';
        this.successMessage = '';

        // Create a simple campaign with just the sponsored pins
        const request = {
            name: `Sponsored Campaign - ${new Date().toLocaleDateString()}`,
            objective: 'BRAND_AWARENESS',
            targetAudience: 'General',
            sponsoredPinIds: this.selectedPinIds,
            startDate: new Date().toISOString()
        };

        this.businessService.createCampaign(request).subscribe({
            next: (res) => {
                if (res.success) {
                    this.successMessage = 'Campaign published successfully! Your pins are now marked as sponsored.';
                    // Update local pins to show sponsored status
                    this.selectedPinIds.forEach(pinId => {
                        const pin = this.userPins.find(p => p.id === pinId);
                        if (pin) {
                            pin.isSponsored = true;
                        }
                    });
                    this.selectedPinIds = [];
                    // Navigate to campaigns after a short delay
                    setTimeout(() => {
                        this.router.navigate(['/campaigns']);
                    }, 2000);
                } else {
                    this.error = res.message || 'Failed to publish campaign';
                }
                this.submitting = false;
            },
            error: (err) => {
                this.error = err.error?.message || 'An error occurred while publishing the campaign';
                this.submitting = false;
            }
        });
    }
}
