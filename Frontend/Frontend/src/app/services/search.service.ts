import { Injectable } from '@angular/core';
import { ApiService, ApiResponse } from './api.service';
import { Observable } from 'rxjs';
import { Pin, PageResponse } from './pin.service';
import { BoardDTO } from './board.service';

export interface SearchResult {
  id: number;
  title: string;
  description?: string;
  imageUrl?: string;
  score?: number;
}

@Injectable({
  providedIn: 'root'
})
export class SearchService {

  constructor(private apiService: ApiService) { }

  searchPins(query: string, page: number = 0, size: number = 20, sortBy: string = 'relevance'): Observable<ApiResponse<PageResponse<Pin>>> {
    return this.apiService.get<ApiResponse<PageResponse<Pin>>>(`/api/search/pins?q=${encodeURIComponent(query)}&page=${page}&size=${size}&sortBy=${sortBy}`);
  }

  searchBoards(query: string, page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<BoardDTO>>> {
    return this.apiService.get<ApiResponse<PageResponse<BoardDTO>>>(`/api/search/boards?q=${encodeURIComponent(query)}&page=${page}&size=${size}`);
  }

  getSuggestions(query: string): Observable<ApiResponse<string[]>> {
    return this.apiService.get<ApiResponse<string[]>>(`/api/search/suggestions?q=${encodeURIComponent(query)}`);
  }

  getPopularPins(page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<Pin>>> {
    return this.apiService.get<ApiResponse<PageResponse<Pin>>>(`/api/search/pins/popular?page=${page}&size=${size}`);
  }

  getRecentPins(page: number = 0, size: number = 20): Observable<ApiResponse<PageResponse<Pin>>> {
    return this.apiService.get<ApiResponse<PageResponse<Pin>>>(`/api/search/pins/recent?page=${page}&size=${size}`);
  }
}
