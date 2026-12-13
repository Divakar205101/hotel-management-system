import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';

export interface AvailabilityQuery {
  hotelId: number;
  checkIn: string;
  checkOut: string;
  guests: number;
  rooms: number;
}

export interface AvailabilityResult {
  hotelId: number;
  hotelName: string;
  location: string;
  roomTypeId: number;
  roomType: string;
  maxGuests: number;
  availableRooms: number;
  pricePerNight: number;
  numberOfNights: number;
  totalPrice: number;
  imageUrl?: string;
  rating?: number;
  amenities?: string[];
}

export interface HotelSearchQuery {
  cityId: number;
  checkIn: string;
  checkOut: string;
  guests: number;
  rooms: number;
}

export interface HotelSearchResult {
  hotelId: number;
  hotelName: string;
  cityId: number;
  cityName: string;
  state: string | null;
  country: string;
  address: string;
  pricePerNight: number | null;
  representativeRoomTypeId: number;
}

@Injectable({ providedIn: 'root' })
export class AvailabilityService {
  private readonly apiUrl = `${environment.apiUrl}/api/v1/availability`;

  constructor(private readonly httpClient: HttpClient) {}

  search(query: AvailabilityQuery): Observable<AvailabilityResult[]> {
    const params = new HttpParams()
      .set('hotelId', query.hotelId)
      .set('checkIn', query.checkIn)
      .set('checkOut', query.checkOut)
      .set('guests', query.guests)
      .set('rooms', query.rooms);

    return this.httpClient.get<AvailabilityResult[]>(this.apiUrl, { params });
  }

  searchHotels(query: HotelSearchQuery): Observable<HotelSearchResult[]> {
    const params = new HttpParams()
      .set('cityId', query.cityId)
      .set('checkIn', query.checkIn)
      .set('checkOut', query.checkOut)
      .set('guests', query.guests)
      .set('rooms', query.rooms);

    return this.httpClient.get<HotelSearchResult[]>(`${environment.apiUrl}/api/v1/hotels/search`, { params });
  }
}
