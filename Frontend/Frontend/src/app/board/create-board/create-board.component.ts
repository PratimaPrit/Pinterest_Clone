import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { BoardService } from '../../services/board.service';

@Component({
  selector: 'app-create-board',
  templateUrl: './create-board.component.html',
  styleUrls: ['./create-board.component.css']
})
export class CreateBoardComponent {
  form: FormGroup;
  error: string = '';

  constructor(private fb: FormBuilder, private boardService: BoardService, private router: Router) {
    this.form = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(255)]],
      description: [''],
      coverImageUrl: [''],
      isPrivate: [false],
      isCollaborative: [false]
    });
  }

  onSubmit() {
    if (this.form.valid) {
      this.boardService.createBoard(this.form.value).subscribe({
        next: (res) => {
          if (res.success && res.data) {
            this.router.navigate(['/board', res.data.id]);
          }
        },
        error: (err) => {
          this.error = 'Failed to create board.';
        }
      });
    }
  }
}
