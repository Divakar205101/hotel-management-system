import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';

export interface CityOption {
  cityId: number;
  cityName: string;
  state: string | null;
  country: string;
}

@Injectable({ providedIn: 'root' })
export class CityService {
  private readonly apiUrl = `${environment.apiUrl}/api/v1/cities`;

  constructor(private readonly httpClient: HttpClient) {}

  findCities(search = ''): Observable<CityOption[]> {
    const params = search.trim() ? new HttpParams().set('search', search.trim()) : undefined;
    return this.httpClient.get<CityOption[]>(this.apiUrl, { params });
  }
}
