import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { PinService } from '../../services/pin.service';
import { BoardService, BoardDTO } from '../../services/board.service';
import { AuthService } from '../../services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-create-pin',
  templateUrl: './create-pin.component.html',
  styleUrls: ['./create-pin.component.css']
})
export class CreatePinComponent implements OnInit {
  pinForm: FormGroup;
  boards: BoardDTO[] = [];
  keywordsInput: string = '';
  error: string = '';
  username: string = '';
  uploadType: 'file' | 'url' = 'file';
  selectedFile: File | null = null;
  filePreviewUrl: string = '';
  isVideo: boolean = false;

  constructor(
    private fb: FormBuilder,
    private pinService: PinService,
    private boardService: BoardService,
    private authService: AuthService,
    private router: Router
  ) {
    this.pinForm = this.fb.group({
      boardId: [null, Validators.required],
      title: ['', Validators.required],
      description: [''],
      imageUrl: ['', Validators.required],
      sourceUrl: [''],
      altText: [''],
      attribution: [''],
      isDraft: [false],
      isPrivate: [false],
      keywords: [[]]
    });
  }

  ngOnInit(): void {
    this.loadBoards();
    this.authService.user$.subscribe(user => {
      if (user) {
        this.username = user.username;
      }
    });
  }

  loadBoards() {
    const userId = this.authService.getUserId();
    if (userId) {
      this.boardService.getBoardsByUser(userId).subscribe(res => {
        if (res.success && res.data) {
          this.boards = res.data.content;
        }
      });
    }
  }

  addKeyword(event: Event) {
    event.preventDefault();
    if (this.keywordsInput.trim()) {
      const currentKeywords = this.pinForm.get('keywords')?.value || [];
      if (!currentKeywords.includes(this.keywordsInput.trim())) {
        this.pinForm.patchValue({
          keywords: [...currentKeywords, this.keywordsInput.trim()]
        });
      }
      this.keywordsInput = '';
    }
  }

  removeKeyword(keyword: string) {
    const currentKeywords = this.pinForm.get('keywords')?.value || [];
    this.pinForm.patchValue({
      keywords: currentKeywords.filter((k: string) => k !== keyword)
    });
  }

  onSubmit() {
    if (this.pinForm.valid) {
      this.error = '';
      this.pinService.createPin(this.pinForm.value).subscribe({
        next: (res) => {
          if (res.success) {
            this.router.navigate(['/pin', res.data.id]);
          } else {
            this.error = res.message || 'Failed to create pin';
          }
        },
        error: (err) => {
          this.error = 'Failed to create pin. Please try again.';
          console.error(err);
        }
      });
    }
  }

  createNewBoard() {
    this.router.navigate(['/board/create']);
  }

  setUploadType(type: 'file' | 'url') {
    this.uploadType = type;
    if (type === 'file') {
      this.pinForm.patchValue({ imageUrl: '' });
    } else {
      this.selectedFile = null;
      this.filePreviewUrl = '';
      this.isVideo = false;
    }
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files[0]) {
      const file = input.files[0];
      const validImageTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'];
      const validVideoTypes = ['video/mp4', 'video/webm', 'video/ogg'];
      
      if (validImageTypes.includes(file.type) || validVideoTypes.includes(file.type)) {
        this.selectedFile = file;
        this.isVideo = validVideoTypes.includes(file.type);
        this.filePreviewUrl = URL.createObjectURL(file);
        this.pinForm.patchValue({ imageUrl: this.filePreviewUrl });
        this.error = '';
      } else {
        this.error = 'Please select a valid image (JPEG, PNG, GIF, WebP) or video (MP4, WebM, OGG) file.';
        this.selectedFile = null;
        this.filePreviewUrl = '';
      }
    }
  }

  getFileSize(): string {
    if (this.selectedFile) {
      const sizeInMB = this.selectedFile.size / (1024 * 1024);
      return sizeInMB.toFixed(2) + ' MB';
    }
    return '';
  }
}
