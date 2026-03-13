import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CollaborationService, InvitationDTO } from '../../services/collaboration.service';
import { UserService, UserDTO } from '../../services/user.service';
import { forkJoin, map, of } from 'rxjs';

@Component({
    selector: 'app-invitations',
    templateUrl: './invitations.component.html',
    styleUrls: ['./invitations.component.css']
})
export class InvitationsComponent implements OnInit {
    invitations: any[] = [];
    filteredInvitations: any[] = [];
    userId!: number;
    loading = true;

    // Sorting and Filtering
    sortBy: 'newest' | 'oldest' = 'newest';
    filterBy: 'all' | 'board' | 'connection' = 'all';

    constructor(
        private route: ActivatedRoute,
        private collaborationService: CollaborationService,
        private userService: UserService
    ) { }

    ngOnInit(): void {
        this.userId = +this.route.snapshot.paramMap.get('userId')!;
        this.loadInvitations();
    }

    loadInvitations() {
        this.loading = true;
        this.collaborationService.getPendingInvitations().subscribe({
            next: (res) => {
                if (res.success && res.data && res.data.content) {
                    const rawInvitations = res.data.content;
                    if (rawInvitations.length > 0) {
                        this.enrichInvitations(rawInvitations);
                    } else {
                        this.invitations = [];
                        this.loading = false;
                    }
                } else {
                    this.invitations = [];
                    this.loading = false;
                }
            },
            error: () => {
                this.invitations = [];
                this.loading = false;
            }
        });
    }

    enrichInvitations(invitations: InvitationDTO[]) {
        // For each invitation, fetch sender details individually
        const senderIds = Array.from(new Set(invitations.map(i => i.senderId)));

        const enrichedInvitations: any[] = [];
        let fetchedCount = 0;

        senderIds.forEach(senderId => {
            this.userService.getUserById(senderId).subscribe({
                next: (res) => {
                    const sender = res.success && res.data ? res.data : null;

                    // Add sender info to all invitations from this sender
                    invitations.forEach(inv => {
                        if (inv.senderId === senderId) {
                            enrichedInvitations.push({
                                ...inv,
                                sender: sender
                            });
                        }
                    });

                    fetchedCount++;
                    if (fetchedCount === senderIds.length) {
                        this.invitations = enrichedInvitations;
                        this.applyFiltersAndSort();
                        this.loading = false;
                    }
                },
                error: () => {
                    fetchedCount++;
                    // Add invitations without sender info
                    invitations.forEach(inv => {
                        if (inv.senderId === senderId) {
                            enrichedInvitations.push({ ...inv, sender: null });
                        }
                    });

                    if (fetchedCount === senderIds.length) {
                        this.invitations = enrichedInvitations;
                        this.applyFiltersAndSort();
                        this.loading = false;
                    }
                }
            });
        });
    }

    applyFiltersAndSort() {
        // Apply filter
        let result = [...this.invitations];
        if (this.filterBy === 'board') {
            result = result.filter(i => i.type === 'BOARD_COLLABORATION');
        } else if (this.filterBy === 'connection') {
            result = result.filter(i => i.type === 'CONNECTION');
        }

        // Apply sort
        if (this.sortBy === 'newest') {
            result.sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());
        } else {
            result.sort((a, b) => new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime());
        }

        this.filteredInvitations = result;
    }

    onSortChange(sortBy: 'newest' | 'oldest') {
        this.sortBy = sortBy;
        this.applyFiltersAndSort();
    }

    onFilterChange(filterBy: 'all' | 'board' | 'connection') {
        this.filterBy = filterBy;
        this.applyFiltersAndSort();
    }

    accept(invitationId: number) {
        this.collaborationService.acceptInvitation(invitationId).subscribe({
            next: (res) => {
                if (res.success) {
                    this.invitations = this.invitations.filter(i => i.id !== invitationId);
                    alert('Invitation accepted!');
                }
            },
            error: () => alert('Failed to accept invitation')
        });
    }

    decline(invitationId: number) {
        this.collaborationService.declineInvitation(invitationId).subscribe({
            next: (res) => {
                if (res.success) {
                    this.invitations = this.invitations.filter(i => i.id !== invitationId);
                    alert('Invitation declined');
                }
            },
            error: () => alert('Failed to decline invitation')
        });
    }

    ignore(invitationId: number) {
        this.collaborationService.ignoreInvitation(invitationId).subscribe({
            next: (res) => {
                if (res.success) {
                    this.invitations = this.invitations.filter(i => i.id !== invitationId);
                    alert('Invitation ignored');
                }
            },
            error: () => alert('Failed to ignore invitation')
        });
    }
}
