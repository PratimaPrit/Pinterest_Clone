import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { BusinessService, CampaignDTO, SponsoredPinDTO } from '../../services/business.service';
import { PinService } from '../../services/pin.service';
import { forkJoin } from 'rxjs';

@Component({
    selector: 'app-campaign-detail',
    templateUrl: './campaign-detail.component.html',
    styleUrls: ['./campaign-detail.component.css']
})
export class CampaignDetailComponent implements OnInit {
    campaign: CampaignDTO | null = null;
    sponsoredPins: SponsoredPinDTO[] = [];
    campaignId!: number;
    loading = true;
    error = '';
    updating = false;

    constructor(
        private route: ActivatedRoute,
        private router: Router,
        private businessService: BusinessService,
        private pinService: PinService
    ) { }

    ngOnInit(): void {
        this.route.params.subscribe(params => {
            this.campaignId = +params['id'];
            this.loadCampaign();
            this.loadSponsoredPins();
        });
    }

    loadSponsoredPins(): void {
        this.businessService.getSponsoredPinsByCampaign(this.campaignId).subscribe({
            next: (res) => {
                console.log('Sponsored Pins Response:', res); // Debug log
                if (res.success && res.data) {
                    this.sponsoredPins = res.data.content;
                    console.log('Sponsored Pins Data:', this.sponsoredPins); // Debug log
                    // Fetch pin details for each sponsored pin
                    this.enrichSponsoredPinsWithDetails();
                }
            },
            error: (err) => console.error('Failed to load sponsored pins', err)
        });
    }

    private enrichSponsoredPinsWithDetails(): void {
        if (this.sponsoredPins.length === 0) return;

        const pinRequests = this.sponsoredPins.map(sp => this.pinService.getPin(sp.pinId));
        
        forkJoin(pinRequests).subscribe({
            next: (pinResponses) => {
                pinResponses.forEach((pinRes, index) => {
                    if (pinRes.success && pinRes.data) {
                        this.sponsoredPins[index].imageUrl = pinRes.data.imageUrl;
                        this.sponsoredPins[index].title = pinRes.data.title;
                        this.sponsoredPins[index].description = pinRes.data.description;
                    }
                });
            },
            error: (err) => console.error('Failed to fetch pin details', err)
        });
    }

    loadCampaign(): void {
        this.loading = true;
        this.businessService.getCampaignById(this.campaignId).subscribe({
            next: (res) => {
                if (res.success && res.data) {
                    this.campaign = res.data;
                }
                this.loading = false;
            },
            error: () => {
                this.error = 'Failed to load campaign';
                this.loading = false;
            }
        });
    }

    getStatusBadgeClass(status: string): string {
        switch (status) {
            case 'ACTIVE': return 'bg-success';
            case 'DRAFT': return 'bg-secondary';
            case 'PAUSED': return 'bg-warning text-dark';
            case 'COMPLETED': return 'bg-info';
            case 'CANCELLED': return 'bg-danger';
            default: return 'bg-secondary';
        }
    }

    updateStatus(newStatus: string): void {
        if (!this.campaign) return;

        this.updating = true;
        this.businessService.updateCampaignStatus(this.campaignId, newStatus).subscribe({
            next: (res) => {
                if (res.success && res.data) {
                    this.campaign = res.data;
                }
                this.updating = false;
            },
            error: () => {
                alert('Failed to update campaign status');
                this.updating = false;
            }
        });
    }

    goBack(): void {
        this.router.navigate(['/campaigns']);
    }
}
