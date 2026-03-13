import { Injectable } from '@angular/core';
import { ApiService, ApiResponse } from './api.service';
import { Observable } from 'rxjs';

export type ReportReason =
  | 'SPAM'
  | 'INAPPROPRIATE_CONTENT'
  | 'COPYRIGHT_ISSUE'
  | 'HARASSMENT'
  | 'OTHER';

export interface ReportPinRequest {
  reason: ReportReason;
  comments?: string;
}

export interface ReportPinResponse {
  reportId: number;
  message: string;
}

export interface Pin {
  id: number;
  title: string;
  description: string;
  imageUrl: string;
  sourceUrl?: string;
  destinationLink?: string;
  altText?: string;
  attribution?: string;
  userId: number;
  boardId?: number;
  isDraft?: boolean;
  isPrivate?: boolean;
  keywords?: string[];
  createdAt?: string;
  userName?: string;
  userProfileImageUrl?: string;
  boardName?: string;
  likesCount?: number;
  savesCount?: number;
  viewsCount?: number;
  isSponsored?: boolean;
}

export interface PageResponse<T> {
  content: T[];
  pageNo: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class PinService {

  constructor(private apiService: ApiService) { }

  // FIX: Remove nested ApiResponse - should be PageResponse<Pin> directly
  getPublicFeed(page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<Pin>>> {
    return this.apiService.get<ApiResponse<PageResponse<Pin>>>(`/api/pins/feed?page=${page}&size=${size}`);
  }

  createPin(pin: any): Observable<ApiResponse<Pin>> {
    return this.apiService.post<ApiResponse<Pin>>('/api/pins', pin);
  }

  getPin(id: number): Observable<ApiResponse<Pin>> {
    return this.apiService.get<ApiResponse<Pin>>(`/api/pins/${id}`);
  }

  getPinsByUser(userId: number, page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<Pin>>> {
    return this.apiService.get<ApiResponse<PageResponse<Pin>>>(`/api/pins/user/${userId}?page=${page}&size=${size}`);
  }

  getPinsByBoard(boardId: number, page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<Pin>>> {
    return this.apiService.get<ApiResponse<PageResponse<Pin>>>(`/api/pins/board/${boardId}?page=${page}&size=${size}`);
  }

  getDraftPins(): Observable<ApiResponse<Pin[]>> {
    return this.apiService.get<ApiResponse<Pin[]>>('/api/pins/drafts');
  }

  updatePin(id: number, pin: any): Observable<ApiResponse<Pin>> {
    return this.apiService.put<ApiResponse<Pin>>(`/api/pins/${id}`, pin);
  }

  deletePin(id: number): Observable<ApiResponse<any>> {
    return this.apiService.delete<ApiResponse<any>>(`/api/pins/${id}`);
  }

  reportPin(pinId: number, payload: ReportPinRequest): Observable<ApiResponse<ReportPinResponse>> {
    return this.apiService.post<ApiResponse<ReportPinResponse>>(
      `/api/pins/${pinId}/report`,
      payload
    );
  }
}
