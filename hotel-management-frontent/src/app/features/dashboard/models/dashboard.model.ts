export interface Booking {
  id: string;
  hotelName: string;
  location: string;
  status: string;
  checkIn: string;
  checkOut: string;
  guests: number;
  price?: number;
  image?: string;
}

export interface Room {
  id: string;
  name: string;
  price: number;
  capacity: number;
  image?: string;
}
