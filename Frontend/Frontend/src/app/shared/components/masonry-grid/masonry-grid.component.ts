import { Component, Input } from '@angular/core';
import { Pin } from '../../../services/pin.service';

@Component({
  selector: 'app-masonry-grid',
  templateUrl: './masonry-grid.component.html',
  styleUrls: ['./masonry-grid.component.css']
})
export class MasonryGridComponent {
  @Input() pins: Pin[] = [];
}
