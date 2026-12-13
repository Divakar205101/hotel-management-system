import { Injectable } from '@angular/core';
import { Booking, Room } from '../models/dashboard.model';

@Injectable({ providedIn: 'root' })
export class DashboardService {
  getUpcoming(): Booking {
    return {
      id: 'b1',
      hotelName: 'Seaside Resort',
      location: 'Malibu, CA',
      status: 'Confirmed',
      checkIn: '2026-08-20',
      checkOut: '2026-08-25',
      guests: 2,
      price: 1250,
      image: 'https://images.unsplash.com/photo-1501117716987-c8e3d3a0c3c4?w=800&q=60&auto=format&fit=crop'
    };
  }

  getStats() {
    return {
      bookings: 5,
      points: 1200,
      wishlist: 3,
      offers: 2
    };
  }

  getFeaturedRooms(): Room[] {
    return [
      { id: 'r1', name: 'Deluxe Ocean View', price: 220, capacity: 2, image: 'https://images.unsplash.com/photo-1560448076-70f01f4a0b2d?w=800&q=60&auto=format&fit=crop' },
      { id: 'r2', name: 'City Suite', price: 150, capacity: 3, image: 'https://images.unsplash.com/photo-1505691723518-36a8d36c7baf?w=800&q=60&auto=format&fit=crop' }
    ];
  }

  getHistory(): Booking[] {
    return [
      { id: 'h1', hotelName: 'Mountain Lodge', location: 'Aspen, CO', status: 'Completed', checkIn: '2026-07-01', checkOut: '2026-07-04', guests: 2, price: 420 },
      { id: 'h2', hotelName: 'City Central Hotel', location: 'New York, NY', status: 'Completed', checkIn: '2026-06-10', checkOut: '2026-06-12', guests: 1, price: 260 }
    ];
  }
}
