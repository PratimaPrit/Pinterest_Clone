import { Injectable } from '@angular/core';
import { ApiService, ApiResponse } from './api.service';
import { Observable } from 'rxjs';

export interface UserDTO {
  id: number;
  username: string;
  email: string;
  fullName?: string;
  profileImage?: string;
  bio?: string;
}

@Injectable({
  providedIn: 'root'
})
export class UserService {

  constructor(private apiService: ApiService) { }

  getUserById(id: number): Observable<ApiResponse<UserDTO>> {
    return this.apiService.get<ApiResponse<UserDTO>>(`/api/users/${id}`);
  }

  getUserByUsername(username: string): Observable<ApiResponse<UserDTO>> {
    return this.apiService.get<ApiResponse<UserDTO>>(`/api/users/username/${username}`);
  }

  updateUser(id: number, userData: Partial<UserDTO>): Observable<ApiResponse<UserDTO>> {
    return this.apiService.put<ApiResponse<UserDTO>>(`/api/users/${id}`, userData);
  }

  getUsersByIds(ids: number[]): Observable<ApiResponse<UserDTO[]>> {
    return this.apiService.post<ApiResponse<UserDTO[]>>('/api/users/batch', { ids });
  }
}
