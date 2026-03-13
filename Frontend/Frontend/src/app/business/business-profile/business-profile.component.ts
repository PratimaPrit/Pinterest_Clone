import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { BusinessService, BusinessProfileDTO, CreateBusinessProfileRequest } from '../../services/business.service';
import { BoardService, BoardDTO } from '../../services/board.service';
import { AuthService } from '../../services/auth.service';

@Component({
    selector: 'app-business-profile',
    templateUrl: './business-profile.component.html',
    styleUrls: ['./business-profile.component.css']
})
export class BusinessProfileComponent implements OnInit {
    businessProfile: BusinessProfileDTO | null = null;
    businessId!: number;
    boards: BoardDTO[] = [];
    isOwnBusiness = false;
    isFollowing = false;
    followersCount = 0;
    loading = true;
    error: string = '';

    // Edit mode
    isEditing = false;
    editForm: CreateBusinessProfileRequest = {
        businessName: '',
        businessType: '',
        description: '',
        websiteUrl: '',
        contactEmail: '',
        contactPhone: '',
        logoUrl: '',
        coverImageUrl: ''
    };

    constructor(
        private route: ActivatedRoute,
        private router: Router,
        private businessService: BusinessService,
        private boardService: BoardService,
        private authService: AuthService
    ) { }

    ngOnInit(): void {
        this.route.params.subscribe(params => {
            this.businessId = +params['id'];
            this.loadBusinessProfile();
        });
    }

    loadBusinessProfile(): void {
        this.loading = true;
        this.businessService.getProfileById(this.businessId).subscribe({
            next: (res) => {
                if (res.success && res.data) {
                    this.businessProfile = res.data;
                    this.isOwnBusiness = this.authService.getUserId() === this.businessProfile.userId;
                    this.loadBoards(this.businessProfile.userId);
                    this.loadFollowers();
                    if (!this.isOwnBusiness) {
                        this.loadFollowStatus();
                    }
                    this.initEditForm();
                }
                this.loading = false;
            },
            error: () => {
                this.error = 'Failed to load business profile';
                this.loading = false;
            }
        });
    }

    loadBoards(userId: number): void {
        this.boardService.getPublicBoardsByUser(userId).subscribe({
            next: (res: any) => {
                if (res.success && res.data) {
                    this.boards = res.data;
                }
            }
        });
    }

    loadFollowers(): void {
        this.businessService.getBusinessFollowers(this.businessId).subscribe({
            next: (res) => {
                if (res.success && res.data) {
                    this.followersCount = res.data.length;
                }
            }
        });
    }

    initEditForm(): void {
        if (this.businessProfile) {
            this.editForm = {
                businessName: this.businessProfile.businessName,
                businessType: this.businessProfile.businessType || '',
                description: this.businessProfile.description || '',
                websiteUrl: this.businessProfile.websiteUrl || '',
                contactEmail: this.businessProfile.contactEmail || '',
                contactPhone: this.businessProfile.contactPhone || '',
                logoUrl: this.businessProfile.logoUrl || '',
                coverImageUrl: this.businessProfile.coverImageUrl || '',
                showcaseBoardIds: this.businessProfile.showcaseBoardIds || []
            };
        }
    }

    loadFollowStatus(): void {
        this.businessService.isFollowing(this.businessId).subscribe({
            next: (res) => {
                if (res.success && res.data !== undefined) {
                    this.isFollowing = res.data;
                }
            }
        });
    }

    // Toggle board selection for showcase
    toggleShowcaseBoard(boardId: number): void {
        const currentIds = this.editForm.showcaseBoardIds || [];
        if (currentIds.includes(boardId)) {
            this.editForm.showcaseBoardIds = currentIds.filter(id => id !== boardId);
        } else {
            this.editForm.showcaseBoardIds = [...currentIds, boardId];
        }
    }

    isShowcase(boardId: number): boolean {
        return (this.editForm.showcaseBoardIds || []).includes(boardId);
    }

    toggleFollow(): void {
        if (this.isFollowing) {
            this.businessService.unfollowBusiness(this.businessId).subscribe({
                next: () => {
                    this.isFollowing = false;
                    this.followersCount--;
                }
            });
        } else {
            this.businessService.followBusiness(this.businessId).subscribe({
                next: () => {
                    this.isFollowing = true;
                    this.followersCount++;
                }
            });
        }
    }

    toggleEdit(): void {
        this.isEditing = !this.isEditing;
        if (!this.isEditing) {
            this.initEditForm();
        }
    }

    saveProfile(): void {
        this.businessService.updateProfile(this.editForm).subscribe({
            next: (res) => {
                if (res.success && res.data) {
                    this.businessProfile = res.data;
                    this.isEditing = false;
                }
            },
            error: () => {
                alert('Failed to update profile');
            }
        });
    }

    navigateToBoard(boardId: number): void {
        this.router.navigate(['/board', boardId]);
    }
}
