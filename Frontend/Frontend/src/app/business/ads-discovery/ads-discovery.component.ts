import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { AdsService } from '../../services/ads.service';
import { Pin, PinService } from '../../services/pin.service';
import { BoardService } from '../../services/board.service';
import { AuthService } from '../../services/auth.service';

export interface SponsoredPin extends Pin {
    pinId?: number;
    isSponsored: boolean;
    sponsorName?: string;
    destinationUrl?: string;
}

@Component({
    selector: 'app-ads-discovery',
    templateUrl: './ads-discovery.component.html',
    styleUrls: ['./ads-discovery.component.css']
})
export class AdsDiscoveryComponent implements OnInit {
    sponsoredPins: SponsoredPin[] = [];
    loading = false;
    page = 0;
    size = 20;
    hasMore = true;
    selectedInterest = '';

    interests = [
        { value: '', label: 'All Ads' },
        { value: 'fashion', label: 'Fashion' },
        { value: 'home-decor', label: 'Home Decor' },
        { value: 'food', label: 'Food & Recipes' },
        { value: 'travel', label: 'Travel' },
        { value: 'technology', label: 'Technology' },
        { value: 'fitness', label: 'Fitness & Health' },
        { value: 'beauty', label: 'Beauty' }
    ];

    showSaveModal = false;
    userBoards: any[] = [];
    selectedPinForSave: SponsoredPin | null = null;

    constructor(
        private adsService: AdsService,
        private router: Router,
        private boardService: BoardService,
        private authService: AuthService,
        private pinService: PinService
    ) { }

    ngOnInit(): void {
        this.loadSponsoredPins();
    }

    loadSponsoredPins(append = false): void {
        this.loading = true;

        const request = this.selectedInterest
            ? this.adsService.getTargetedAds(this.selectedInterest, this.page, this.size)
            : this.adsService.getSponsoredPins(this.page, this.size);

        request.subscribe({
            next: (res) => {
                if (res.success && res.data) {
                    const sponsoredPinsData = res.data.content;
                    this.hasMore = this.page < res.data.totalPages - 1;

                    // Fetch pin details for each sponsored pin to get imageUrl, title, etc.
                    if (sponsoredPinsData.length > 0) {
                        const pinRequests = sponsoredPinsData.map((sp: any) =>
                            this.pinService.getPin(sp.pinId).pipe(
                                map(pinRes => ({
                                    ...sp,
                                    imageUrl: pinRes.data?.imageUrl,
                                    title: pinRes.data?.title || 'Sponsored Pin',
                                    description: pinRes.data?.description,
                                    isSponsored: true
                                })),
                                catchError(() => of({
                                    ...sp,
                                    imageUrl: null,
                                    title: 'Sponsored Pin',
                                    isSponsored: true
                                }))
                            )
                        );

                        forkJoin(pinRequests).subscribe({
                            next: (enrichedPins: any) => {
                                this.sponsoredPins = append ? [...this.sponsoredPins, ...enrichedPins] : enrichedPins;
                                this.loading = false;
                            },
                            error: () => {
                                this.loading = false;
                            }
                        });
                    } else {
                        this.sponsoredPins = append ? this.sponsoredPins : [];
                        this.loading = false;
                    }
                } else {
                    this.loading = false;
                }
            },
            error: () => {
                this.loading = false;
            }
        });
    }

    onInterestChange(): void {
        this.page = 0;
        this.sponsoredPins = [];
        this.loadSponsoredPins();
    }

    loadMore(): void {
        if (this.hasMore && !this.loading) {
            this.page++;
            this.loadSponsoredPins(true);
        }
    }

    viewPin(pin: SponsoredPin): void {
        // Record click interaction
        this.adsService.recordInteraction(pin.id, 'CLICK').subscribe();
        this.router.navigate(['/pin', pin.pinId]);
    }

    // ... loadSponsoredPins ...

    savePin(pin: SponsoredPin, event: Event): void {
        event.stopPropagation();
        this.selectedPinForSave = pin;
        this.showSaveModal = true;
        this.loadUserBoards();
    }

    loadUserBoards(): void {
        const userId = this.authService.getUserId();
        if (userId) {
            this.boardService.getBoardsByUser(userId).subscribe({
                next: (res: any) => {
                    if (res.success && res.data) {
                        this.userBoards = res.data.content || res.data;
                    }
                }
            });
        }
    }

    confirmSave(boardId: number): void {
        if (!this.selectedPinForSave) return;

        this.adsService.saveAd(this.selectedPinForSave.id, boardId).subscribe({
            next: () => {
                // Record SAVE interaction
                this.adsService.recordInteraction(this.selectedPinForSave!.id, 'SAVE').subscribe();
                alert('Saved to board!');
                this.closeSaveModal();
            },
            error: () => {
                alert('Failed to save to board');
            }
        });
    }

    closeSaveModal(): void {
        this.showSaveModal = false;
        this.selectedPinForSave = null;
    }
}
