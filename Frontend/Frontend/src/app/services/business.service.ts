import { Injectable } from '@angular/core';
import { ApiService, ApiResponse } from './api.service';
import { Observable } from 'rxjs';
import { PageResponse } from './pin.service';

export interface BusinessProfileDTO {
  id: number;
  userId: number;
  businessName: string;
  businessType?: string;
  description?: string;
  websiteUrl?: string;
  contactEmail?: string;
  contactPhone?: string;
  logoUrl?: string;
  coverImageUrl?: string;
  verified: boolean;
  createdAt: string;
  showcaseBoardIds?: number[];
}

export interface CampaignDTO {
  id: number;
  name: string;
  description?: string;
  objective: 'BRAND_AWARENESS' | 'TRAFFIC' | 'CONVERSIONS' | 'VIDEO_VIEWS' | 'CATALOG_SALES';
  status: 'DRAFT' | 'PENDING_REVIEW' | 'ACTIVE' | 'PAUSED' | 'COMPLETED' | 'REJECTED';
  budget?: number;
  dailyBudget?: number;
  startDate?: string;
  endDate?: string;
  targetAudience?: string;
  ctaText?: string;
  createdAt: string;
}

export interface CreateBusinessProfileRequest {
  businessName: string;
  businessType?: string;
  description?: string;
  websiteUrl?: string;
  contactEmail?: string;
  contactPhone?: string;
  logoUrl?: string;
  coverImageUrl?: string;
  showcaseBoardIds?: number[];
}

export interface CreateCampaignRequest {
  name: string;
  description?: string;
  objective: string;
  budget?: number;
  dailyBudget?: number;
  startDate?: string;
  endDate?: string;
  targetAudience?: string;

  ctaText?: string;
  destinationUrl?: string;
  sponsoredPinIds?: number[];
}

@Injectable({
  providedIn: 'root'
})
export class BusinessService {

  constructor(private apiService: ApiService) { }

  // Business Profile
  createProfile(data: CreateBusinessProfileRequest): Observable<ApiResponse<BusinessProfileDTO>> {
    return this.apiService.post<ApiResponse<BusinessProfileDTO>>('/api/business/profile', data);
  }

  getProfileById(id: number): Observable<ApiResponse<BusinessProfileDTO>> {
    return this.apiService.get<ApiResponse<BusinessProfileDTO>>(`/api/business/profile/${id}`);
  }

  getProfileByUserId(userId: number): Observable<ApiResponse<BusinessProfileDTO>> {
    return this.apiService.get<ApiResponse<BusinessProfileDTO>>(`/api/business/profile/user/${userId}`);
  }

  updateProfile(data: CreateBusinessProfileRequest): Observable<ApiResponse<BusinessProfileDTO>> {
    return this.apiService.put<ApiResponse<BusinessProfileDTO>>('/api/business/profile', data);
  }

  searchBusinesses(query: string, page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<BusinessProfileDTO>>> {
    return this.apiService.get<ApiResponse<PageResponse<BusinessProfileDTO>>>(`/api/business/search?q=${encodeURIComponent(query)}&page=${page}&size=${size}`);
  }

  followBusiness(id: number): Observable<ApiResponse<any>> {
    return this.apiService.post<ApiResponse<any>>(`/api/business/${id}/follow`, {});
  }

  unfollowBusiness(id: number): Observable<ApiResponse<any>> {
    return this.apiService.delete<ApiResponse<any>>(`/api/business/${id}/follow`);
  }

  getBusinessFollowers(id: number): Observable<ApiResponse<any[]>> {
    return this.apiService.get<ApiResponse<any[]>>(`/api/business/${id}/followers`);
  }

  // Campaigns
  createCampaign(data: CreateCampaignRequest): Observable<ApiResponse<CampaignDTO>> {
    return this.apiService.post<ApiResponse<CampaignDTO>>('/api/business/campaign', data);
  }

  getCampaigns(): Observable<ApiResponse<CampaignDTO[]>> {
    return this.apiService.get<ApiResponse<CampaignDTO[]>>('/api/business/campaigns');
  }

  // Get all businesses (for listing)
  getAllBusinesses(page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<BusinessProfileDTO>>> {
    return this.apiService.get<ApiResponse<PageResponse<BusinessProfileDTO>>>(`/api/business/all?page=${page}&size=${size}`);
  }

  // Get verified businesses only
  getVerifiedBusinesses(page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<BusinessProfileDTO>>> {
    return this.apiService.get<ApiResponse<PageResponse<BusinessProfileDTO>>>(`/api/business/verified?page=${page}&size=${size}`);
  }

  // Get businesses by type
  getBusinessesByType(type: string, page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<BusinessProfileDTO>>> {
    return this.apiService.get<ApiResponse<PageResponse<BusinessProfileDTO>>>(`/api/business/type/${encodeURIComponent(type)}?page=${page}&size=${size}`);
  }

  // Check if user is following a business
  isFollowing(businessId: number): Observable<ApiResponse<boolean>> {
    return this.apiService.get<ApiResponse<boolean>>(`/api/business/${businessId}/is-following`);
  }

  // Get follower count - uses existing endpoint
  getFollowerCount(businessId: number): Observable<ApiResponse<any>> {
    return this.apiService.get<ApiResponse<any>>(`/api/business/${businessId}/followers?page=0&size=1`);
  }
}
