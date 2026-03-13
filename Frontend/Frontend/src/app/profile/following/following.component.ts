import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CollaborationService } from '../../services/collaboration.service';
import { UserService, UserDTO } from '../../services/user.service';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-following',
  templateUrl: './following.component.html',
  styleUrls: ['./following.component.css']
})
export class FollowingComponent implements OnInit {
  following: UserDTO[] = [];
  userId!: number;
  loading = true;

  // Sorting & filtering
  sortBy: 'recent' | 'alphabetical' = 'recent';
  searchQuery = '';
  filteredFollowing: UserDTO[] = [];

  constructor(
    private route: ActivatedRoute,
    private collaborationService: CollaborationService,
    private userService: UserService
  ) { }

  ngOnInit(): void {
    this.userId = +this.route.snapshot.paramMap.get('userId')!;
    this.loadFollowing();
  }

  loadFollowing() {
    this.loading = true;
    this.collaborationService.getFollowing(this.userId).subscribe({
      next: (res) => {
        if (res.success && res.data && res.data.content) {
          // The API returns user IDs, we need to fetch user details
          const userIds = res.data.content as unknown as number[];
          if (userIds.length > 0) {
            this.fetchUserDetails(userIds);
          } else {
            this.following = [];
            this.filteredFollowing = [];
            this.loading = false;
          }
        } else {
          this.following = [];
          this.filteredFollowing = [];
          this.loading = false;
        }
      },
      error: () => {
        this.following = [];
        this.filteredFollowing = [];
        this.loading = false;
      }
    });
  }

  fetchUserDetails(userIds: number[]) {
    const userRequests = userIds.map(id => this.userService.getUserById(id));

    forkJoin(userRequests).subscribe({
      next: (responses) => {
        this.following = responses
          .filter(res => res.success && res.data)
          .map(res => res.data!);
        this.applyFilters();
        this.loading = false;
      },
      error: () => {
        this.following = [];
        this.filteredFollowing = [];
        this.loading = false;
      }
    });
  }

  applyFilters() {
    let result = [...this.following];

    // Apply search filter
    if (this.searchQuery.trim()) {
      const query = this.searchQuery.toLowerCase();
      result = result.filter(user =>
        user.username.toLowerCase().includes(query) ||
        (user.fullName && user.fullName.toLowerCase().includes(query))
      );
    }

    // Apply sorting
    if (this.sortBy === 'alphabetical') {
      result.sort((a, b) => {
        const nameA = (a.fullName || a.username).toLowerCase();
        const nameB = (b.fullName || b.username).toLowerCase();
        return nameA.localeCompare(nameB);
      });
    }

    this.filteredFollowing = result;
  }

  onSearchChange() {
    this.applyFilters();
  }

  onSortChange(sort: 'recent' | 'alphabetical') {
    this.sortBy = sort;
    this.applyFilters();
  }
}
