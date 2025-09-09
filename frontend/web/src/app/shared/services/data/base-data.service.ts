import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, BehaviorSubject, throwError } from 'rxjs';
import { map, catchError, tap } from 'rxjs/operators';
import { environment } from '../../../environments/environment';

export interface PaginationConfig {
  page: number;
  limit: number;
  total?: number;
  totalPages?: number;
}

export interface SortConfig {
  field: string;
  direction: 'asc' | 'desc';
}

export interface FilterConfig {
  field: string;
  operator: 'eq' | 'ne' | 'gt' | 'gte' | 'lt' | 'lte' | 'like' | 'in' | 'nin';
  value: any;
}

export interface QueryParams {
  page?: number;
  limit?: number;
  sort?: SortConfig[];
  filters?: FilterConfig[];
  search?: string;
}

export interface ApiResponse<T> {
  data: T;
  message?: string;
  success: boolean;
  pagination?: PaginationConfig;
}

export interface ListResponse<T> {
  items: T[];
  pagination: PaginationConfig;
  total: number;
}

@Injectable({
  providedIn: 'root'
})
export class BaseDataService {
  protected readonly API_URL = environment.apiUrl;
  protected loadingSubject = new BehaviorSubject<boolean>(false);
  public loading$ = this.loadingSubject.asObservable();

  constructor(protected http: HttpClient) {}

  /**
   * Set loading state
   */
  protected setLoading(loading: boolean): void {
    this.loadingSubject.next(loading);
  }

  /**
   * Build query parameters
   */
  protected buildQueryParams(params: QueryParams): HttpParams {
    let httpParams = new HttpParams();

    if (params.page) {
      httpParams = httpParams.set('page', params.page.toString());
    }

    if (params.limit) {
      httpParams = httpParams.set('limit', params.limit.toString());
    }

    if (params.search) {
      httpParams = httpParams.set('search', params.search);
    }

    if (params.sort && params.sort.length > 0) {
      const sortString = params.sort
        .map(s => `${s.field}:${s.direction}`)
        .join(',');
      httpParams = httpParams.set('sort', sortString);
    }

    if (params.filters && params.filters.length > 0) {
      params.filters.forEach((filter, index) => {
        httpParams = httpParams.set(`filter[${index}][field]`, filter.field);
        httpParams = httpParams.set(`filter[${index}][operator]`, filter.operator);
        httpParams = httpParams.set(`filter[${index}][value]`, filter.value.toString());
      });
    }

    return httpParams;
  }

  /**
   * Generic GET request
   */
  protected get<T>(endpoint: string, params?: QueryParams): Observable<T> {
    this.setLoading(true);
    const httpParams = params ? this.buildQueryParams(params) : undefined;

    return this.http.get<ApiResponse<T>>(`${this.API_URL}${endpoint}`, { params: httpParams })
      .pipe(
        map(response => response.data),
        tap(() => this.setLoading(false)),
        catchError(this.handleError)
      );
  }

  /**
   * Generic POST request
   */
  protected post<T>(endpoint: string, data: any): Observable<T> {
    this.setLoading(true);

    return this.http.post<ApiResponse<T>>(`${this.API_URL}${endpoint}`, data)
      .pipe(
        map(response => response.data),
        tap(() => this.setLoading(false)),
        catchError(this.handleError)
      );
  }

  /**
   * Generic PUT request
   */
  protected put<T>(endpoint: string, data: any): Observable<T> {
    this.setLoading(true);

    return this.http.put<ApiResponse<T>>(`${this.API_URL}${endpoint}`, data)
      .pipe(
        map(response => response.data),
        tap(() => this.setLoading(false)),
        catchError(this.handleError)
      );
  }

  /**
   * Generic PATCH request
   */
  protected patch<T>(endpoint: string, data: any): Observable<T> {
    this.setLoading(true);

    return this.http.patch<ApiResponse<T>>(`${this.API_URL}${endpoint}`, data)
      .pipe(
        map(response => response.data),
        tap(() => this.setLoading(false)),
        catchError(this.handleError)
      );
  }

  /**
   * Generic DELETE request
   */
  protected delete<T>(endpoint: string): Observable<T> {
    this.setLoading(true);

    return this.http.delete<ApiResponse<T>>(`${this.API_URL}${endpoint}`)
      .pipe(
        map(response => response.data),
        tap(() => this.setLoading(false)),
        catchError(this.handleError)
      );
  }

  /**
   * Get list with pagination
   */
  protected getList<T>(endpoint: string, params?: QueryParams): Observable<ListResponse<T>> {
    this.setLoading(true);
    const httpParams = params ? this.buildQueryParams(params) : undefined;

    return this.http.get<ApiResponse<ListResponse<T>>>(`${this.API_URL}${endpoint}`, { params: httpParams })
      .pipe(
        map(response => response.data),
        tap(() => this.setLoading(false)),
        catchError(this.handleError)
      );
  }

  /**
   * Handle API errors
   */
  protected handleError = (error: any): Observable<never> => {
    this.setLoading(false);
    
    let errorMessage = 'An error occurred';
    
    if (error.error?.message) {
      errorMessage = error.error.message;
    } else if (error.message) {
      errorMessage = error.message;
    }

    console.error('API Error:', error);
    return throwError(() => new Error(errorMessage));
  };

  /**
   * Create mock data for development
   */
  protected createMockData<T>(data: T[], delay: number = 500): Observable<T[]> {
    this.setLoading(true);
    
    return new Observable(observer => {
      setTimeout(() => {
        this.setLoading(false);
        observer.next(data);
        observer.complete();
      }, delay);
    });
  }

  /**
   * Create mock list response
   */
  protected createMockListResponse<T>(
    data: T[], 
    page: number = 1, 
    limit: number = 10,
    delay: number = 500
  ): Observable<ListResponse<T>> {
    this.setLoading(true);
    
    return new Observable(observer => {
      setTimeout(() => {
        this.setLoading(false);
        
        const total = data.length;
        const totalPages = Math.ceil(total / limit);
        const startIndex = (page - 1) * limit;
        const endIndex = startIndex + limit;
        const items = data.slice(startIndex, endIndex);

        const response: ListResponse<T> = {
          items,
          pagination: {
            page,
            limit,
            total,
            totalPages
          },
          total
        };

        observer.next(response);
        observer.complete();
      }, delay);
    });
  }
}
