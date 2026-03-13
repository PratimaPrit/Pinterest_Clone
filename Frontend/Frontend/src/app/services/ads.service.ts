import { Injectable } from '@angular/core';
import { ApiService, ApiResponse } from './api.service';
import { Observable } from 'rxjs';
import { Pin, PageResponse } from './pin.service';

@Injectable({
  providedIn: 'root'
})
export class AdsService {

  constructor(private apiService: ApiService) { }

  getSponsoredPins(page: number = 0, size: number = 10): Observable<ApiResponse<PageResponse<Pin>>> {
    return this.apiService.get<ApiResponse<PageResponse<Pin>>>(`/api/ads/sponsored-pins?page=${page}&size=${size}`);
  }

  getTargetedAds(audience: string, page: number = 0, size: number = 10): Observable<ApiResponse<PageResponse<any>>> {
    return this.apiService.get<ApiResponse<PageResponse<any>>>(`/api/ads/targeted?audience=${encodeURIComponent(audience)}&page=${page}&size=${size}`);
  }

  recordInteraction(adId: number, type: 'CLICK' | 'SAVE'): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>(`/api/business/ads/${adId}/interact?type=${type}`, {});
  }

  saveAd(pinId: number, boardId: number): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>(`/api/pins/${pinId}/save?boardId=${boardId}`, {});
  }
}
