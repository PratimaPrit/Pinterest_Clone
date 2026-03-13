import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { UserService, UserDTO } from '../services/user.service';
import { PinService, Pin } from '../services/pin.service';
import { BoardService, BoardDTO } from '../services/board.service';
import { CollaborationService } from '../services/collaboration.service';
import { AuthService } from '../services/auth.service';
import { BusinessService, BusinessProfileDTO } from '../services/business.service';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css']
})
export class ProfileComponent implements OnInit {
  user: UserDTO | null = null;
  pins: Pin[] = [];
  draftPins: Pin[] = [];
  boards: BoardDTO[] = [];
  collaboratingBoards: BoardDTO[] = [];
  sharedBoards: { board: BoardDTO, collaboratorCount: number }[] = [];
  userId!: number;
  isOwnProfile = false;
  isFollowing = false;
  isBlocked = false;
  followersCount = 0;
  followingCount = 0;
  activeTab: 'created' | 'saved' | 'collaborating' | 'drafts' = 'created';

  // Report modal
  showReportModal = false;
  reportReason = '';
  reportDescription = '';
  reportSubmitting = false;

  // Invite modal
  showInviteModal = false;
  followingUsers: UserDTO[] = [];
  loadingFollowing = false;
  selectedBoardId: number | null = null;
  selectedBoardName = '';

  // Sorting
  pinSortBy: 'newest' | 'oldest' | 'alphabetical' = 'newest';
  boardSortBy: 'newest' | 'oldest' | 'alphabetical' | 'custom' = 'newest';

  // Board management
  isManagingBoards = false;
  editingBoardId: number | null = null;
  editingBoardName = '';
  showDeleteBoardModal = false;
  boardToDelete: BoardDTO | null = null;

  // Business profile
  businessProfile: BusinessProfileDTO | null = null;
  hasBusinessProfile = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private userService: UserService,
    private pinService: PinService,
    private boardService: BoardService,
    private collaborationService: CollaborationService,
    private authService: AuthService,
    private businessService: BusinessService
  ) { }

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.userId = +params['userId'];
      this.isOwnProfile = this.authService.getUserId() === this.userId;
      this.loadProfile();
      this.loadPins();
      this.loadBoards();
      this.loadBusinessProfile();
      if (this.isOwnProfile) {
        this.loadCollaboratingBoards();
        this.loadSharedBoards();
        this.loadDraftPins();
      }
      this.loadFollowCounts();
      if (!this.isOwnProfile && this.authService.isAuthenticated()) {
        this.checkFollowing();
        this.checkBlocked();
      }
    });
  }

  loadProfile() {
    this.userService.getUserById(this.userId).subscribe(res => {
      if (res.success) this.user = res.data;
    });
  }

  loadBusinessProfile() {
    this.businessService.getProfileByUserId(this.userId).subscribe({
      next: (res) => {
        if (res.success && res.data) {
          this.businessProfile = res.data;
          this.hasBusinessProfile = true;
        }
      },
      error: () => {
        this.hasBusinessProfile = false;
        this.businessProfile = null;
      }
    });
  }

  goToBusinessProfile() {
    if (this.businessProfile) {
      this.router.navigate(['/business', this.businessProfile.id]);
    }
  }

  loadPins() {
    this.pinService.getPinsByUser(this.userId).subscribe(res => {
      if (res.success) this.pins = res.data.content;
    });
  }

  loadDraftPins() {
    this.pinService.getDraftPins().subscribe(res => {
      if (res.success) this.draftPins = res.data;
    });
  }

  loadBoards() {
    this.boardService.getBoardsByUser(this.userId).subscribe(res => {
      if (res.success && res.data) {
        this.boards = res.data.content;
      }
    });
  }

  loadCollaboratingBoards() {
    // Get board IDs where user is a collaborator (not owner)
    this.collaborationService.getCollaboratingBoards().subscribe(res => {
      if (res.success && res.data && res.data.length > 0) {
        const boardIds = res.data as number[];

        // Clear existing collaborated boards
        this.collaboratingBoards = [];

        // Fetch details for each board
        boardIds.forEach(boardId => {
          this.boardService.getBoardById(boardId).subscribe(boardRes => {
            if (boardRes.success && boardRes.data) {
              this.collaboratingBoards.push(boardRes.data);
            }
          });
        });
      }
    });
  }

  loadSharedBoards() {
    // Get boards the user owns that have collaborators
    this.boards.forEach(board => {
      this.collaborationService.getBoardCollaborators(board.id).subscribe({
        next: (res) => {
          if (res.success && res.data && res.data.length > 1) {
            // More than 1 means there are collaborators besides owner
            this.sharedBoards.push({
              board: board,
              collaboratorCount: res.data.length - 1 // Exclude owner
            });
          }
        }
      });
    });
  }

  loadFollowCounts() {
    this.collaborationService.getFollowersCount(this.userId).subscribe(res => {
      if (res.success) this.followersCount = res.data;
    });
    this.collaborationService.getFollowingCount(this.userId).subscribe(res => {
      if (res.success) this.followingCount = res.data;
    });
  }

  checkFollowing() {
    const myId = this.authService.getUserId();
    if (myId) {
      this.collaborationService.isFollowing(myId, this.userId).subscribe(res => {
        if (res.success) this.isFollowing = res.data;
      });
    }
  }

  checkBlocked() {
    this.collaborationService.isBlocked(this.userId).subscribe(res => {
      if (res.success) this.isBlocked = res.data;
    });
  }

  toggleFollow() {
    if (this.isFollowing) {
      this.collaborationService.unfollowUser(this.userId).subscribe(() => {
        this.isFollowing = false;
        this.followersCount--;
      });
    } else {
      this.collaborationService.followUser(this.userId).subscribe(() => {
        this.isFollowing = true;
        this.followersCount++;
      });
    }
  }

  toggleBlock() {
    if (this.isBlocked) {
      this.collaborationService.unblockUser(this.userId).subscribe({
        next: () => {
          this.isBlocked = false;
          alert('User unblocked');
        },
        error: () => alert('Failed to unblock user')
      });
    } else {
      if (confirm('Are you sure you want to block this user? They won\'t be able to see your content or contact you.')) {
        this.collaborationService.blockUser(this.userId).subscribe({
          next: () => {
            this.isBlocked = true;
            // Also unfollow if following
            if (this.isFollowing) {
              this.isFollowing = false;
              this.followersCount--;
            }
            alert('User blocked');
          },
          error: () => alert('Failed to block user')
        });
      }
    }
  }

  openReportModal() {
    this.showReportModal = true;
    this.reportReason = '';
    this.reportDescription = '';
  }

  closeReportModal() {
    this.showReportModal = false;
  }

  submitReport() {
    if (!this.reportReason.trim()) {
      alert('Please select a reason for reporting');
      return;
    }

    this.reportSubmitting = true;
    this.collaborationService.reportUser(this.userId, this.reportReason, this.reportDescription).subscribe({
      next: () => {
        this.reportSubmitting = false;
        this.showReportModal = false;
        alert('Report submitted. Thank you for helping keep Pinterest safe.');
      },
      error: () => {
        this.reportSubmitting = false;
        alert('Failed to submit report. Please try again.');
      }
    });
  }

  inviteCollaborator(board: BoardDTO, event: Event) {
    event.stopPropagation(); // Prevent navigating to board detail
    this.selectedBoardId = board.id;
    this.selectedBoardName = board.name;
    this.showInviteModal = true;
    this.loadFollowingUsers();
  }

  loadFollowingUsers() {
    this.loadingFollowing = true;
    const currentUserId = this.authService.getUserId();
    if (currentUserId) {
      this.collaborationService.getFollowing(currentUserId).subscribe({
        next: (res) => {
          if (res.success && res.data && res.data.content) {
            const userIds = res.data.content as unknown as number[];
            if (userIds.length > 0) {
              // Fetch user details for each ID
              userIds.forEach(userId => {
                this.userService.getUserById(userId).subscribe(userRes => {
                  if (userRes.success && userRes.data) {
                    this.followingUsers.push(userRes.data);
                  }
                });
              });
            }
          }
          this.loadingFollowing = false;
        },
        error: () => {
          this.loadingFollowing = false;
          this.followingUsers = [];
        }
      });
    }
  }

  sendInvitationToUser(user: UserDTO) {
    if (!this.selectedBoardId) return;

    this.collaborationService.sendInvitation({
      receiverId: user.id,
      type: 'BOARD_COLLABORATION',
      boardId: this.selectedBoardId,
      message: `Join my board: ${this.selectedBoardName}`
    }).subscribe({
      next: (res) => {
        if (res.success) {
          alert(`Invitation sent to ${user.username}!`);
          this.closeInviteModal();
        } else {
          alert(res.message || 'Failed to send invitation');
        }
      },
      error: (err) => {
        const errorMessage = err.error?.message || err.message || 'Failed to send invitation';
        alert(errorMessage);
      }
    });
  }

  closeInviteModal() {
    this.showInviteModal = false;
    this.followingUsers = [];
    this.selectedBoardId = null;
    this.selectedBoardName = '';
  }

  switchTab(tab: 'created' | 'saved' | 'collaborating' | 'drafts') {
    this.activeTab = tab;
  }

  // Sorting methods
  sortPins(sortBy: 'newest' | 'oldest' | 'alphabetical') {
    this.pinSortBy = sortBy;
    switch (sortBy) {
      case 'newest':
        this.pins.sort((a, b) => new Date(b.createdAt || '').getTime() - new Date(a.createdAt || '').getTime());
        break;
      case 'oldest':
        this.pins.sort((a, b) => new Date(a.createdAt || '').getTime() - new Date(b.createdAt || '').getTime());
        break;
      case 'alphabetical':
        this.pins.sort((a, b) => a.title.localeCompare(b.title));
        break;
    }
  }

  sortBoards(sortBy: 'newest' | 'oldest' | 'alphabetical' | 'custom') {
    this.boardSortBy = sortBy;
    switch (sortBy) {
      case 'newest':
        this.boards.sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());
        break;
      case 'oldest':
        this.boards.sort((a, b) => new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime());
        break;
      case 'alphabetical':
        this.boards.sort((a, b) => a.name.localeCompare(b.name));
        break;
      case 'custom':
        // Keep current order (user-defined)
        break;
    }
  }

  // Board management methods
  toggleManageBoards() {
    this.isManagingBoards = !this.isManagingBoards;
    if (!this.isManagingBoards) {
      this.editingBoardId = null;
      this.editingBoardName = '';
    }
  }

  startEditBoard(board: BoardDTO, event: Event) {
    event.stopPropagation();
    this.editingBoardId = board.id;
    this.editingBoardName = board.name;
  }

  saveEditBoard(board: BoardDTO, event: Event) {
    event.stopPropagation();
    if (this.editingBoardName.trim()) {
      this.boardService.updateBoard(board.id, { name: this.editingBoardName.trim() }).subscribe({
        next: (res) => {
          if (res.success) {
            board.name = this.editingBoardName.trim();
            this.editingBoardId = null;
            this.editingBoardName = '';
          }
        },
        error: () => alert('Failed to rename board')
      });
    }
  }

  cancelEditBoard(event: Event) {
    event.stopPropagation();
    this.editingBoardId = null;
    this.editingBoardName = '';
  }

  confirmDeleteBoard(board: BoardDTO, event: Event) {
    event.stopPropagation();
    this.boardToDelete = board;
    this.showDeleteBoardModal = true;
  }

  deleteBoard() {
    if (this.boardToDelete) {
      this.boardService.deleteBoard(this.boardToDelete.id).subscribe({
        next: (res) => {
          if (res.success) {
            this.boards = this.boards.filter(b => b.id !== this.boardToDelete!.id);
            this.showDeleteBoardModal = false;
            this.boardToDelete = null;
          }
        },
        error: () => alert('Failed to delete board')
      });
    }
  }

  cancelDeleteBoard() {
    this.showDeleteBoardModal = false;
    this.boardToDelete = null;
  }

  moveBoardUp(index: number, event: Event) {
    event.stopPropagation();
    if (index > 0) {
      [this.boards[index - 1], this.boards[index]] = [this.boards[index], this.boards[index - 1]];
      this.saveBoardOrder();
    }
  }

  moveBoardDown(index: number, event: Event) {
    event.stopPropagation();
    if (index < this.boards.length - 1) {
      [this.boards[index], this.boards[index + 1]] = [this.boards[index + 1], this.boards[index]];
      this.saveBoardOrder();
    }
  }

  saveBoardOrder() {
    const boardIds = this.boards.map(b => b.id);
    this.boardService.reorderBoards(boardIds).subscribe();
    this.boardSortBy = 'custom';
  }
}
