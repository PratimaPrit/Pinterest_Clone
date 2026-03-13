import { PinService, Pin, ReportReason, ReportPinRequest } from '../../services/pin.service';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { BoardService, BoardDTO } from '../../services/board.service';
import { CollaborationService } from '../../services/collaboration.service';
import { UserService, UserDTO } from '../../services/user.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-pin-detail',
  templateUrl: './pin-detail.component.html',
  styleUrls: ['./pin-detail.component.css']
})
export class PinDetailComponent implements OnInit {
  pin: Pin | null = null;
  pinOwner: UserDTO | null = null;
  userBoards: BoardDTO[] = [];
  isFollowing = false;
  isSaved = false;
  showBoardSelector = false;
  followersCount = 0;
  isEditMode = false;
  editedPin: any = {};
  showDeleteConfirm = false;
  showReportModal = false;
  reportReason: ReportReason | '' = '';
  reportComments = '';
  reportError = '';
  reportSuccess = '';
  reportLoading = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private pinService: PinService,
    private boardService: BoardService,
    private collaborationService: CollaborationService,
    private userService: UserService,
    private authService: AuthService
  ) { }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.pinService.getPin(+id).subscribe(res => {
        if (res.success) {
          this.pin = res.data;
          this.loadPinOwner();
          this.checkFollowStatus();
        }
      });
    }
    this.loadUserBoards();
  }

  loadPinOwner() {
    if (this.pin?.userId) {
      this.userService.getUserById(this.pin.userId).subscribe(res => {
        if (res.success) this.pinOwner = res.data;
      });
      this.collaborationService.getFollowersCount(this.pin.userId).subscribe(res => {
        if (res.success) this.followersCount = res.data;
      });
    }
  }

  loadUserBoards() {
    const userId = this.authService.getUserId();
    if (userId) {
      this.boardService.getBoardsByUser(userId).subscribe(res => {
        if (res.success && res.data) {
          const personalBoards = res.data.content;

          
          this.collaborationService.getCollaboratingBoards().subscribe(collabRes => {
            let collabBoards: BoardDTO[] = [];

            if (collabRes.success && collabRes.data && collabRes.data.length > 0) {
              const boardIds = collabRes.data as number[];
              let completed = 0;
              boardIds.forEach(id => {
                this.boardService.getBoardById(id).subscribe(bRes => {
                  if (bRes.success && bRes.data) {
                    collabBoards.push(bRes.data);
                  }
                  completed++;
                  if (completed === boardIds.length) {
                    this.userBoards = [...personalBoards, ...collabBoards];
                  }
                });
              });
            } else {
              this.userBoards = personalBoards;
            }
          });
        }
      });
    }
  }

  checkFollowStatus() {
    const myId = this.authService.getUserId();
    if (myId && this.pin?.userId && myId !== this.pin.userId) {
      this.collaborationService.isFollowing(myId, this.pin.userId).subscribe(res => {
        if (res.success) this.isFollowing = res.data;
      });
    }
  }

  toggleFollow() {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login']);
      return;
    }
    if (!this.pin?.userId) return;

    if (this.isFollowing) {
      this.collaborationService.unfollowUser(this.pin.userId).subscribe(() => {
        this.isFollowing = false;
        this.followersCount--;
      });
    } else {
      this.collaborationService.followUser(this.pin.userId).subscribe(() => {
        this.isFollowing = true;
        this.followersCount++;
      });
    }
  }

  toggleBoardSelector() {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login']);
      return;
    }
    this.showBoardSelector = !this.showBoardSelector;
  }

  saveToBoard(boardId: number) {
    if (!this.pin) return;

    // Create a copy of the pin to the selected board
    const pinData = {
      boardId: boardId,
      title: this.pin.title,
      description: this.pin.description,
      imageUrl: this.pin.imageUrl,
      sourceUrl: this.pin.destinationLink
    };

    this.pinService.createPin(pinData).subscribe({
      next: (res) => {
        if (res.success) {
          this.isSaved = true;
          this.showBoardSelector = false;
          alert('Pin saved to board!');
        }
      },
      error: () => {
        alert('Failed to save pin');
      }
    });
  }

  isOwnPin(): boolean {
    return this.authService.getUserId() === this.pin?.userId;
  }

  publishDraft() {
    if (this.pin && this.pin.isDraft) {
      const updateData = {
        boardId: this.pin.boardId,
        title: this.pin.title,
        isDraft: false
      };
      this.pinService.updatePin(this.pin.id, updateData).subscribe({
        next: (res) => {
          if (res.success) {
            this.pin = { ...this.pin!, isDraft: false };
            alert('Pin published successfully!');
          }
        },
        error: () => {
          alert('Failed to publish pin');
        }
      });
    }
  }

  enableEditMode() {
    if (this.pin) {
      this.editedPin = {
        boardId: this.pin.boardId,
        title: this.pin.title,
        description: this.pin.description || '',
        imageUrl: this.pin.imageUrl,
        sourceUrl: this.pin.destinationLink || this.pin.sourceUrl || '',
        altText: this.pin.altText || '',
        attribution: this.pin.attribution || ''
      };
      this.isEditMode = true;
    }
  }

  cancelEdit() {
    this.isEditMode = false;
    this.editedPin = {};
  }

  saveEdit() {
    if (this.pin && this.editedPin.title) {
      this.pinService.updatePin(this.pin.id, this.editedPin).subscribe({
        next: (res) => {
          if (res.success) {
            this.pin = { ...this.pin!, ...this.editedPin };
            this.isEditMode = false;
            this.editedPin = {};
          }
        },
        error: () => {
          alert('Failed to update pin');
        }
      });
    }
  }

  confirmDelete() {
    this.showDeleteConfirm = true;
  }

  cancelDelete() {
    this.showDeleteConfirm = false;
  }

  deletePin() {
    if (this.pin) {
      this.pinService.deletePin(this.pin.id).subscribe({
        next: (res) => {
          if (res.success) {
            this.router.navigate(['/home']);
          }
        },
        error: () => {
          alert('Failed to delete pin');
        }
      });
    }
  }

  openReportModal() {
  if (!this.authService.isAuthenticated()) {
    this.router.navigate(['/login']);
    return;
  }
  this.showReportModal = true;
  this.reportReason = '';
  this.reportComments = '';
  this.reportError = '';
  this.reportSuccess = '';
}

closeReportModal() {
  this.showReportModal = false;
}

submitReport() {
  this.reportError = '';
  this.reportSuccess = '';

  if (!this.pin?.id) {
    this.reportError = 'Pin not loaded';
    return;
  }

  if (!this.reportReason) {
    this.reportError = 'Reason is required';
    return;
  }

  if (this.reportReason === 'OTHER') {
    if (!this.reportComments || this.reportComments.trim().length < 10) {
      this.reportError = 'Comments must be at least 10 characters when reason is OTHER';
      return;
    }
  }

  if (this.reportComments && this.reportComments.length > 300) {
    this.reportError = 'Max 300 characters allowed';
    return;
  }

  const payload: ReportPinRequest = {
    reason: this.reportReason,
    comments: this.reportComments?.trim() || undefined
  };

  this.reportLoading = true;

  this.pinService.reportPin(this.pin.id, payload).subscribe({
    next: (res) => {
      this.reportLoading = false;
      if (res.success) {
        this.reportSuccess = res.data?.message || 'Your report has been submitted for review.';
      } else {
        this.reportError = res.message || 'Unable to submit report.';
      }
    },
    error: (err) => {
      this.reportLoading = false;
      this.reportError = err?.error?.error || 'Unable to submit report. Please try again later.';
    }
  });
}
}
