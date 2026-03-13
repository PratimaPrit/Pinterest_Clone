import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { BusinessService, CampaignDTO } from '../../services/business.service';

@Component({
    selector: 'app-campaign-list',
    templateUrl: './campaign-list.component.html',
    styleUrls: ['./campaign-list.component.css']
})
export class CampaignListComponent implements OnInit {
    campaigns: CampaignDTO[] = [];
    loading = false;
    error = '';

    constructor(
        private businessService: BusinessService,
        private router: Router
    ) { }

    ngOnInit(): void {
        this.loadCampaigns();
    }

    loadCampaigns(): void {
        this.loading = true;
        this.businessService.getCampaigns().subscribe({
            next: (res: any) => {
                console.log('Campaigns API Response:', res); // Debug log
                if (res.success && res.data) {
                    let allCampaigns: CampaignDTO[] = [];
                    // Handle if data is paginated (has content array) or direct array
                    if (Array.isArray(res.data)) {
                        allCampaigns = res.data;
                    } else if (res.data.content && Array.isArray(res.data.content)) {
                        allCampaigns = res.data.content;
                    } else {
                        console.warn('Unexpected data structure:', res.data);
                        allCampaigns = [];
                    }
                    // Filter to show only ACTIVE (published/sponsored) campaigns
                    this.campaigns = allCampaigns.filter(c => c.status === 'ACTIVE');
                }
                this.loading = false;
            },
            error: () => {
                this.error = 'Failed to load campaigns';
                this.loading = false;
            }
        });
    }

    getStatusBadgeClass(status: string): string {
        switch (status) {
            case 'ACTIVE': return 'bg-success';
            case 'DRAFT': return 'bg-secondary';
            case 'PENDING_REVIEW': return 'bg-warning text-dark';
            case 'PAUSED': return 'bg-warning text-dark';
            case 'COMPLETED': return 'bg-info';
            case 'REJECTED': return 'bg-danger';
            default: return 'bg-secondary';
        }
    }

    getObjectiveIcon(objective: string): string {
        switch (objective) {
            case 'BRAND_AWARENESS': return 'bi-bullseye';
            case 'TRAFFIC': return 'bi-graph-up-arrow';
            case 'CONVERSIONS': return 'bi-cart-check';
            case 'VIDEO_VIEWS': return 'bi-play-circle';
            case 'APP_INSTALLS': return 'bi-phone';
            default: return 'bi-megaphone';
        }
    }

    createCampaign(): void {
        this.router.navigate(['/campaign/create']);
    }
}
