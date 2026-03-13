import { Injectable } from '@angular/core';
import { ApiService } from './api.service';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { Router } from '@angular/router';

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  userId: number;
  username: string;
  email: string;
  role: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private userSubject = new BehaviorSubject<AuthResponse | null>(null);
  public user$ = this.userSubject.asObservable();

  constructor(
    private apiService: ApiService,
    private router: Router
  ) {
    this.loadUser();
  }

  private loadUser() {
    const userStr = localStorage.getItem('user_data');
    if (userStr) {
      try {
        this.userSubject.next(JSON.parse(userStr));
      } catch (e) {
        console.error('Failed to parse user data', e);
        localStorage.removeItem('user_data');
      }
    }
  }

  register(credentials: any): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>('/api/users/register', credentials);
  }

  login(credentials: any): Observable<ApiResponse<AuthResponse>> {
    return this.apiService.post<ApiResponse<AuthResponse>>('/api/users/login', credentials).pipe(
      tap(response => {
        if (response.success && response.data) {
          this.setSession(response.data);
        }
      })
    );
  }

  private setSession(authResult: AuthResponse) {
    localStorage.setItem('token', authResult.accessToken);
    localStorage.setItem('user_data', JSON.stringify(authResult));
    this.userSubject.next(authResult);
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user_data');
    this.userSubject.next(null);
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  getUserId(): number | null {
    const user = this.userSubject.value;
    return user ? user.userId : null;
  }

  forgotPassword(emailOrMobile: string): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>('/api/users/forgot-password', { emailOrMobile });
  }

  resetPassword(token: string, newPassword: string, confirmPassword: string): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>('/api/users/reset-password', { token, newPassword, confirmPassword });
  }

  serverLogout(): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>('/api/users/logout', {});
  }
}
