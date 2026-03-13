import { Injectable } from '@angular/core';
import { ApiService, ApiResponse } from './api.service';
import { Observable } from 'rxjs';

export interface BoardDTO {
  id: number;
  name: string;
  description?: string;
  userId: number;
  coverImageUrl?: string;
  isPrivate: boolean;
  isCollaborative: boolean;
  pinCount: number;
  pinsCount?: number;
  followersCount?: number;
  createdAt: string;
  // Creator info
  userName?: string;
  userProfileImageUrl?: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface CreateBoardRequest {
  name: string;
  description?: string;
  coverImageUrl?: string;
  isPrivate?: boolean;
  isCollaborative?: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class BoardService {

  constructor(private apiService: ApiService) { }

  createBoard(data: CreateBoardRequest): Observable<ApiResponse<BoardDTO>> {
    return this.apiService.post<ApiResponse<BoardDTO>>('/api/boards', data);
  }

  getBoardById(id: number): Observable<ApiResponse<BoardDTO>> {
    return this.apiService.get<ApiResponse<BoardDTO>>(`/api/boards/${id}`);
  }

  getBoardsByUser(userId: number, page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<BoardDTO>>> {
    return this.apiService.get<ApiResponse<PageResponse<BoardDTO>>>(`/api/boards/user/${userId}?page=${page}&size=${size}`);
  }

  getPublicBoardsByUser(userId: number): Observable<ApiResponse<BoardDTO[]>> {
    return this.apiService.get<ApiResponse<BoardDTO[]>>(`/api/boards/user/${userId}/public`);
  }

  updateBoard(id: number, data: CreateBoardRequest): Observable<ApiResponse<BoardDTO>> {
    return this.apiService.put<ApiResponse<BoardDTO>>(`/api/boards/${id}`, data);
  }

  deleteBoard(id: number): Observable<ApiResponse<any>> {
    return this.apiService.delete<ApiResponse<any>>(`/api/boards/${id}`);
  }

  reorderBoards(boardIds: number[]): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>('/api/boards/reorder', boardIds);
  }
}
