import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { SearchService } from '../services/search.service';
import { Pin } from '../services/pin.service';
import { BoardDTO } from '../services/board.service';

@Component({
  selector: 'app-search',
  templateUrl: './search.component.html',
  styleUrls: ['./search.component.css']
})
export class SearchComponent implements OnInit {
  query: string = '';
  pins: Pin[] = [];
  boards: BoardDTO[] = [];
  suggestions: string[] = [];
  activeTab: 'pins' | 'boards' = 'pins';
  loading = false;

  // Sorting & Filtering
  sortBy: 'relevance' | 'date' | 'popular' = 'relevance';

  // Pagination
  currentPage = 0;
  pageSize = 20;
  totalElements = 0;

  // Trending suggestions for empty state
  trendingSuggestions: string[] = ['Nature', 'Food', 'Travel', 'Fashion', 'Art', 'DIY'];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private searchService: SearchService
  ) { }

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      this.query = params['q'] || '';
      this.sortBy = params['sort'] || 'relevance';
      if (this.query) {
        this.currentPage = 0;
        this.search();
      }
    });
  }

  search() {
    this.loading = true;
    this.suggestions = [];

    const sortParam = this.getSortParam();

    if (this.activeTab === 'pins') {
      this.searchService.searchPins(this.query, this.currentPage, this.pageSize, sortParam).subscribe({
        next: (res) => {
          this.pins = res.success && res.data ? res.data.content : [];
          this.totalElements = res.success && res.data ? res.data.totalElements : 0;
          this.loading = false;
        },
        error: () => {
          this.pins = [];
          this.loading = false;
        }
      });
    } else {
      this.searchService.searchBoards(this.query, this.currentPage, this.pageSize).subscribe({
        next: (res) => {
          this.boards = res.success && res.data ? res.data.content : [];
          this.totalElements = res.success && res.data ? res.data.totalElements : 0;
          this.loading = false;
        },
        error: () => {
          this.boards = [];
          this.loading = false;
        }
      });
    }
  }

  getSortParam(): string {
    switch (this.sortBy) {
      case 'date': return 'recency';
      case 'popular': return 'popular';
      default: return 'relevance';
    }
  }

  onSearch(event: Event) {
    event.preventDefault();
    if (this.query.trim()) {
      this.router.navigate(['/search'], {
        queryParams: { q: this.query, sort: this.sortBy }
      });
    }
  }

  switchTab(tab: 'pins' | 'boards') {
    this.activeTab = tab;
    this.currentPage = 0;
    if (this.query) {
      this.search();
    }
  }

  onSortChange(sort: 'relevance' | 'date' | 'popular') {
    this.sortBy = sort;
    this.currentPage = 0;
    this.router.navigate(['/search'], {
      queryParams: { q: this.query, sort: this.sortBy }
    });
  }

  fetchSuggestions() {
    if (this.query.length > 1) {
      this.searchService.getSuggestions(this.query).subscribe(res => {
        this.suggestions = res.success && res.data ? res.data : [];
      });
    } else {
      this.suggestions = [];
    }
  }

  selectSuggestion(s: string) {
    this.query = s;
    this.suggestions = [];
    this.router.navigate(['/search'], { queryParams: { q: s, sort: this.sortBy } });
  }

  searchTrending(term: string) {
    this.query = term;
    this.router.navigate(['/search'], { queryParams: { q: term } });
  }

  loadMore() {
    this.currentPage++;
    this.loading = true;

    const sortParam = this.getSortParam();

    if (this.activeTab === 'pins') {
      this.searchService.searchPins(this.query, this.currentPage, this.pageSize, sortParam).subscribe({
        next: (res) => {
          if (res.success && res.data) {
            this.pins = [...this.pins, ...res.data.content];
          }
          this.loading = false;
        },
        error: () => { this.loading = false; }
      });
    } else {
      this.searchService.searchBoards(this.query, this.currentPage, this.pageSize).subscribe({
        next: (res) => {
          if (res.success && res.data) {
            this.boards = [...this.boards, ...res.data.content];
          }
          this.loading = false;
        },
        error: () => { this.loading = false; }
      });
    }
  }

  get hasMoreResults(): boolean {
    const currentCount = this.activeTab === 'pins' ? this.pins.length : this.boards.length;
    return currentCount < this.totalElements;
  }
}
