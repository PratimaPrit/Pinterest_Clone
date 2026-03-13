import { Injectable } from '@angular/core';
import { ApiService, ApiResponse } from './api.service';
import { Observable } from 'rxjs';
import { UserDTO } from './user.service';
import { PageResponse } from './pin.service';

export interface InvitationDTO {
  id: number;
  senderId: number;
  receiverId: number;
  type: 'BOARD_COLLABORATION' | 'CONNECTION';
  boardId?: number;
  message?: string;
  status: 'PENDING' | 'ACCEPTED' | 'DECLINED' | 'IGNORED';
  createdAt: string;
}

export interface CollaboratorDTO {
  userId: number;
  username: string;
  role: 'OWNER' | 'EDITOR' | 'VIEWER';
}

@Injectable({
  providedIn: 'root'
})
export class CollaborationService {

  constructor(private apiService: ApiService) { }

  // Follow endpoints
  followUser(userId: number): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>(`/api/collaboration/users/${userId}/follow`, {});
  }

  unfollowUser(userId: number): Observable<ApiResponse<any>> {
    return this.apiService.delete<ApiResponse<any>>(`/api/collaboration/users/${userId}/follow`);
  }

  getFollowers(userId: number, page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<UserDTO>>> {
    return this.apiService.get<ApiResponse<PageResponse<UserDTO>>>(`/api/collaboration/users/${userId}/followers?page=${page}&size=${size}`);
  }

  getFollowing(userId: number, page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<UserDTO>>> {
    return this.apiService.get<ApiResponse<PageResponse<UserDTO>>>(`/api/collaboration/users/${userId}/following?page=${page}&size=${size}`);
  }

  isFollowing(userId: number, targetId: number): Observable<ApiResponse<boolean>> {
    return this.apiService.get<ApiResponse<boolean>>(`/api/collaboration/users/${userId}/is-following/${targetId}`);
  }

  getFollowersCount(userId: number): Observable<ApiResponse<number>> {
    return this.apiService.get<ApiResponse<number>>(`/api/collaboration/users/${userId}/followers/count`);
  }

  getFollowingCount(userId: number): Observable<ApiResponse<number>> {
    return this.apiService.get<ApiResponse<number>>(`/api/collaboration/users/${userId}/following/count`);
  }

  // Invitation endpoints
  sendInvitation(data: { receiverId: number; type: string; boardId?: number; message?: string }): Observable<ApiResponse<InvitationDTO>> {
    return this.apiService.post<ApiResponse<InvitationDTO>>('/api/collaboration/invitations', data);
  }

  getPendingInvitations(page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<InvitationDTO>>> {
    return this.apiService.get<ApiResponse<PageResponse<InvitationDTO>>>(`/api/collaboration/invitations?page=${page}&size=${size}`);
  }

  getSentInvitations(page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<InvitationDTO>>> {
    return this.apiService.get<ApiResponse<PageResponse<InvitationDTO>>>(`/api/collaboration/invitations/sent?page=${page}&size=${size}`);
  }

  acceptInvitation(id: number): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>(`/api/collaboration/invitations/${id}/accept`, {});
  }

  declineInvitation(id: number): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>(`/api/collaboration/invitations/${id}/decline`, {});
  }

  ignoreInvitation(id: number): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>(`/api/collaboration/invitations/${id}/ignore`, {});
  }

  // Board Collaboration
  getBoardCollaborators(boardId: number): Observable<ApiResponse<CollaboratorDTO[]>> {
    return this.apiService.get<ApiResponse<CollaboratorDTO[]>>(`/api/collaboration/boards/${boardId}/collaborators`);
  }

  addCollaborator(boardId: number, userId: number, role: string): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>(`/api/collaboration/boards/${boardId}/collaborators`, { userId, role });
  }

  removeCollaborator(boardId: number, userId: number): Observable<ApiResponse<any>> {
    return this.apiService.delete<ApiResponse<any>>(`/api/collaboration/boards/${boardId}/collaborators/${userId}`);
  }

  getCollaboratingBoards(): Observable<ApiResponse<any[]>> {
    return this.apiService.get<ApiResponse<any[]>>('/api/collaboration/boards/collaborating');
  }

  canEditBoard(boardId: number): Observable<ApiResponse<boolean>> {
    return this.apiService.get<ApiResponse<boolean>>(`/api/collaboration/boards/${boardId}/can-edit`);
  }

  // Block & Report
  blockUser(userId: number): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>(`/api/collaboration/users/${userId}/block`, {});
  }

  unblockUser(userId: number): Observable<ApiResponse<any>> {
    return this.apiService.delete<ApiResponse<any>>(`/api/collaboration/users/${userId}/block`);
  }

  isBlocked(userId: number): Observable<ApiResponse<boolean>> {
    return this.apiService.get<ApiResponse<boolean>>(`/api/collaboration/users/${userId}/is-blocked`);
  }

  getBlockedUsers(): Observable<ApiResponse<UserDTO[]>> {
    return this.apiService.get<ApiResponse<UserDTO[]>>('/api/collaboration/blocked');
  }

  reportUser(userId: number, reason: string, description: string): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>(`/api/collaboration/users/${userId}/report`, { reason, description });
  }
}
