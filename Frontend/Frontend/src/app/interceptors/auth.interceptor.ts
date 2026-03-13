import { Injectable } from '@angular/core';
import {
  HttpRequest,
  HttpHandler,
  HttpEvent,
  HttpInterceptor
} from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from '../services/auth.service';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {

  constructor(private authService: AuthService) { }

intercept(request: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
  const token = this.authService.getToken();
  const userId = this.authService.getUserId(); 

  let headers = request.headers;

  if (token) {
    headers = headers.set('Authorization', `Bearer ${token}`);
  }

  if (userId !== null) {
    headers = headers.set('X-USER-ID', String(userId)); 
  }

  const authReq = request.clone({ headers });

  return next.handle(authReq);
}
}




