import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { BusinessService, BusinessProfileDTO } from '../../services/business.service';

@Component({
    selector: 'app-business-list',
    templateUrl: './business-list.component.html',
    styleUrls: ['./business-list.component.css']
})
export class BusinessListComponent implements OnInit {
    businesses: BusinessProfileDTO[] = [];
    searchQuery = '';
    loading = false;
    page = 0;
    size = 12;
    totalPages = 0;
    hasMore = true;

    businessTypes = [
        { value: '', label: 'All Types' },
        { value: 'RETAIL', label: 'Retail' },
        { value: 'FOOD_BEVERAGE', label: 'Food & Beverage' },
        { value: 'FASHION', label: 'Fashion' },
        { value: 'TECHNOLOGY', label: 'Technology' },
        { value: 'HEALTHCARE', label: 'Healthcare' },
        { value: 'EDUCATION', label: 'Education' },
        { value: 'ENTERTAINMENT', label: 'Entertainment' }
    ];
    selectedType = '';

    constructor(
        private businessService: BusinessService,
        private router: Router
    ) { }

    filter = 'all'; // all, verified, popular

    // ... existing properties

    ngOnInit(): void {
        this.loadBusinesses();
    }

    setFilter(filter: string): void {
        this.filter = filter;
        this.page = 0;
        this.searchQuery = '';
        this.selectedType = '';
        this.loadBusinesses();
    }

    loadBusinesses(append = false): void {
        this.loading = true;
        let request;

        if (this.searchQuery) {
            request = this.businessService.searchBusinesses(this.searchQuery, this.page, this.size);
        } else if (this.selectedType) {
            request = this.businessService.getBusinessesByType(this.selectedType, this.page, this.size);
        } else if (this.filter === 'verified') {
            request = this.businessService.getVerifiedBusinesses(this.page, this.size);
        } else {
            // Default to all businesses
            request = this.businessService.getAllBusinesses(this.page, this.size);
        }

        request.subscribe({
            next: (res) => {
                if (res.success && res.data) {
                    const newBusinesses = res.data.content;
                    this.businesses = append ? [...this.businesses, ...newBusinesses] : newBusinesses;
                    this.totalPages = res.data.totalPages;
                    this.hasMore = this.page < this.totalPages - 1;
                }
                this.loading = false;
            },
            error: () => {
                this.loading = false;
            }
        });
    }

    onSearch(): void {
        this.page = 0;
        this.filter = 'search';
        this.selectedType = '';
        this.loadBusinesses();
    }

    onTypeChange(): void {
        this.page = 0;
        this.filter = 'type';
        this.searchQuery = '';
        this.loadBusinesses();
    }

    loadMore(): void {
        if (this.hasMore && !this.loading) {
            this.page++;
            this.loadBusinesses(true);
        }
    }

    viewBusiness(business: BusinessProfileDTO): void {
        this.router.navigate(['/business', business.id]);
    }
}
