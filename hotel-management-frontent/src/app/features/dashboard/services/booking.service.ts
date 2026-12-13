import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';

export interface BookingHold {
  bookingId: number;
  hotelName: string | null;
  location: string | null;
  roomType: string | null;
  checkIn: string;
  checkOut: string;
  guests: number;
  numberOfNights: number;
  pricePerNight: number;
  totalAmount: number;
  expiresAt: string | null;
  status: string;
}

export interface BookingConfirmation {
  bookingId: number;
  status: string;
  hotelName: string | null;
  roomType: string | null;
  checkIn: string;
  checkOut: string;
  guests: number;
  totalAmount: number;
}

@Injectable({ providedIn: 'root' })
export class BookingService {
  private readonly apiUrl = `${environment.apiUrl}/api/v1/bookings`;

  constructor(private readonly httpClient: HttpClient) {}

  getHold(bookingId: number): Observable<BookingHold> {
    return this.httpClient.get<BookingHold>(`${this.apiUrl}/${bookingId}/hold`);
  }

  confirm(bookingId: number): Observable<BookingConfirmation> {
    return this.httpClient.post<BookingConfirmation>(`${this.apiUrl}/${bookingId}/confirm`, {});
  }
}
