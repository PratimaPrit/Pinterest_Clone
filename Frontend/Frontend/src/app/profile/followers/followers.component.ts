import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CollaborationService } from '../../services/collaboration.service';
import { UserService, UserDTO } from '../../services/user.service';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-followers',
  templateUrl: './followers.component.html',
  styleUrls: ['./followers.component.css']
})
export class FollowersComponent implements OnInit {
  followers: UserDTO[] = [];
  userId!: number;
  loading = true;

  // Sorting & filtering
  sortBy: 'recent' | 'alphabetical' = 'recent';
  searchQuery = '';
  filteredFollowers: UserDTO[] = [];

  constructor(
    private route: ActivatedRoute,
    private collaborationService: CollaborationService,
    private userService: UserService
  ) { }

  ngOnInit(): void {
    this.userId = +this.route.snapshot.paramMap.get('userId')!;
    this.loadFollowers();
  }

  loadFollowers() {
    this.loading = true;
    this.collaborationService.getFollowers(this.userId).subscribe({
      next: (res) => {
        if (res.success && res.data && res.data.content) {
          // The API returns user IDs, we need to fetch user details
          const userIds = res.data.content as unknown as number[];
          if (userIds.length > 0) {
            this.fetchUserDetails(userIds);
          } else {
            this.followers = [];
            this.filteredFollowers = [];
            this.loading = false;
          }
        } else {
          this.followers = [];
          this.filteredFollowers = [];
          this.loading = false;
        }
      },
      error: () => {
        this.followers = [];
        this.filteredFollowers = [];
        this.loading = false;
      }
    });
  }

  fetchUserDetails(userIds: number[]) {
    // Fetch each user's details
    const userRequests = userIds.map(id => this.userService.getUserById(id));

    forkJoin(userRequests).subscribe({
      next: (responses) => {
        this.followers = responses
          .filter(res => res.success && res.data)
          .map(res => res.data!);
        this.applyFilters();
        this.loading = false;
      },
      error: () => {
        this.followers = [];
        this.filteredFollowers = [];
        this.loading = false;
      }
    });
  }

  applyFilters() {
    let result = [...this.followers];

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

    this.filteredFollowers = result;
  }

  onSearchChange() {
    this.applyFilters();
  }

  onSortChange(sort: 'recent' | 'alphabetical') {
    this.sortBy = sort;
    this.applyFilters();
  }
}
