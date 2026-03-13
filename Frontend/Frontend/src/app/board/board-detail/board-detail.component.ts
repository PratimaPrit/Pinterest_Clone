import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { BoardService, BoardDTO } from '../../services/board.service';
import { PinService, Pin } from '../../services/pin.service';
import { AuthService } from '../../services/auth.service';
import { CollaborationService } from '../../services/collaboration.service';
import { UserService, UserDTO } from '../../services/user.service';

@Component({
  selector: 'app-board-detail',
  templateUrl: './board-detail.component.html',
  styleUrls: ['./board-detail.component.css']
})
export class BoardDetailComponent implements OnInit {
  board: BoardDTO | null = null;
  pins: Pin[] = [];
  boardId!: number;
  isOwner = false;
  canEdit = false;

  // Invite modal
  showInviteModal = false;
  followingUsers: UserDTO[] = [];
  loadingFollowing = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private boardService: BoardService,
    private pinService: PinService,
    private authService: AuthService,
    private collaborationService: CollaborationService,
    private userService: UserService
  ) { }

  ngOnInit(): void {
    this.boardId = +this.route.snapshot.paramMap.get('id')!;
    this.loadBoard();
    this.loadPins();
    this.checkEditPermission();
  }

  loadBoard() {
    this.boardService.getBoardById(this.boardId).subscribe(res => {
      if (res.success) {
        this.board = res.data;
        this.isOwner = this.authService.getUserId() === this.board?.userId;
      }
    });
  }

  loadPins() {
    this.pinService.getPinsByBoard(this.boardId).subscribe(res => {
      if (res.success) {
        this.pins = res.data.content;
      }
    });
  }

  checkEditPermission() {
    // Check if user can edit this board (owner or collaborator with edit rights)
    this.collaborationService.canEditBoard(this.boardId).subscribe({
      next: (res) => {
        if (res.success) {
          this.canEdit = res.data;
        }
      },
      error: () => {
        this.canEdit = this.isOwner;
      }
    });
  }

  deleteBoard() {
    if (confirm('Are you sure you want to delete this board?')) {
      this.boardService.deleteBoard(this.boardId).subscribe({
        next: () => this.router.navigate(['/']),
        error: () => alert('Failed to delete board')
      });
    }
  }

  inviteCollaborator() {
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
    this.collaborationService.sendInvitation({
      receiverId: user.id,
      type: 'BOARD_COLLABORATION',
      boardId: this.boardId,
      message: `Join my board: ${this.board?.name}`
    }).subscribe({
      next: (res) => {
        if (res.success) {
          alert(`Invitation sent to ${user.username}!`);
          this.closeInviteModal();
        } else {
          alert(res.message || 'Failed to send invitation');
        }
      },
      error: () => {
        alert('Failed to send invitation. They might already have a pending invitation.');
      }
    });
  }

  closeInviteModal() {
    this.showInviteModal = false;
    this.followingUsers = [];
  }
}
