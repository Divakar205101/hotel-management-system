import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';

export interface RoomDetails {
  hotelId: number;
  hotelName: string;
  location: string;
  roomTypeId: number;
  roomType: string;
  description: string | null;
  imageUrls: string[];
  amenities: string[];
  maxGuests: number;
  pricePerNight: number;
}

@Injectable({ providedIn: 'root' })
export class RoomService {
  private readonly apiUrl = `${environment.apiUrl}/api/v1/rooms`;

  constructor(private readonly httpClient: HttpClient) {}

  getRoomDetails(roomTypeId: number): Observable<RoomDetails> {
    return this.httpClient.get<RoomDetails>(`${this.apiUrl}/${roomTypeId}`);
  }
}
