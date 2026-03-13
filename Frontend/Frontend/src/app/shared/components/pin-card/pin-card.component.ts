import { Component, Input, OnInit } from '@angular/core';
import { Pin, PinService } from '../../../services/pin.service';
import { Router } from '@angular/router';
import { AuthService } from '../../../services/auth.service';
import { BoardService, BoardDTO } from '../../../services/board.service';
import { CollaborationService } from '../../../services/collaboration.service';

@Component({
  selector: 'app-pin-card',
  templateUrl: './pin-card.component.html',
  styleUrls: ['./pin-card.component.css']
})
export class PinCardComponent implements OnInit {
  @Input() pin!: Pin;

  showBoardSelector = false;
  userBoards: BoardDTO[] = [];
  isSaved = false;

  constructor(
    private router: Router,
    private authService: AuthService,
    private boardService: BoardService,
    private pinService: PinService,
    private collaborationService: CollaborationService
  ) { }

  ngOnInit() {
    // Check if pin is already saved (simplification: locally tracked for now)
    // Ideally we'd check against backend if user has saved this pin
  }

  viewPin() {
    this.router.navigate(['/pin', this.pin.id]);
  }

  toggleBoardSelector(event: Event) {
    event.stopPropagation();
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login']);
      return;
    }
    this.showBoardSelector = !this.showBoardSelector;

    if (this.showBoardSelector && this.userBoards.length === 0) {
      this.loadBoards();
    }
  }

  loadBoards() {
    const userId = this.authService.getUserId();
    if (userId) {
      // 1. Get User's Created Boards
      this.boardService.getBoardsByUser(userId).subscribe(res => {
        if (res.success && res.data) {
          const personalBoards = res.data.content;

          // 2. Get Collaborating Boards
          this.collaborationService.getCollaboratingBoards().subscribe(collabRes => {
            let collabBoards: BoardDTO[] = [];

            if (collabRes.success && collabRes.data && collabRes.data.length > 0) {
              const boardIds = collabRes.data as number[];
              // We need to fetch details for each board. 
              // Note: For a list of components, this might be N+1 requests. 
              // Optimized approach would be a bulk endpoint, but reusing existing for now.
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

  saveToBoard(boardId: number, event: Event) {
    event.stopPropagation();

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
          // Optional: Show toast
        }
      },
      error: () => {
        alert('Failed to save pin');
      }
    });
  }

  getDomain(url: string): string {
    try {
      const urlObj = new URL(url);
      return urlObj.hostname.replace('www.', '');
    } catch {
      return url;
    }
  }
}


// pratima.prit@ad.infosys.com