import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { AvailabilityQuery, AvailabilityService } from '../../services/availability.service';
import { RoomDetails, RoomService } from '../../services/room.service';

@Component({
  selector: 'app-room-details',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatCardModule, MatChipsModule, MatIconModule, MatProgressSpinnerModule, MatSnackBarModule],
  templateUrl: './room-details.component.html',
  styleUrls: ['./room-details.component.scss']
})
export class RoomDetailsComponent implements OnInit {
  room: RoomDetails | null = null;
  query: AvailabilityQuery | null = null;
  isLoading = true;
  isContinuing = false;
  notFound = false;
  errorMessage = '';
  readonly fallbackImage = '/assets/images/hotel-bg.png';

  constructor(
    private readonly route: ActivatedRoute,
    private readonly roomService: RoomService,
    private readonly availabilityService: AvailabilityService,
    private readonly snackBar: MatSnackBar
  ) {}

  get numberOfNights(): number {
    if (!this.query?.checkIn || !this.query.checkOut) return 0;
    return Math.max(0, Math.round((Date.parse(this.query.checkOut) - Date.parse(this.query.checkIn)) / 86400000));
  }

  get estimatedTotal(): number {
    return (this.room?.pricePerNight ?? 0) * this.numberOfNights * (this.query?.rooms ?? 1);
  }

  ngOnInit(): void {
    const roomTypeId = Number(this.route.snapshot.paramMap.get('roomTypeId'));
    this.route.queryParamMap.subscribe(params => {
      this.query = {
        hotelId: Number(params.get('hotelId')),
        checkIn: params.get('checkIn') ?? '',
        checkOut: params.get('checkOut') ?? '',
        guests: Number(params.get('guests')) || 1,
        rooms: Number(params.get('rooms')) || 1
      };
    });

    if (!Number.isInteger(roomTypeId) || roomTypeId <= 0) {
      this.isLoading = false;
      this.notFound = true;
      return;
    }

    this.roomService.getRoomDetails(roomTypeId).subscribe({
      next: room => { this.room = room; this.isLoading = false; },
      error: response => {
        this.isLoading = false;
        this.notFound = response.status === 404;
        this.errorMessage = this.notFound ? '' : 'We could not load this room. Please try again.';
      }
    });
  }

  imageFor(): string { return this.room?.imageUrls?.[0] || this.fallbackImage; }

  useFallbackImage(event: Event): void {
    const image = event.target as HTMLImageElement;
    if (!image.src.endsWith(this.fallbackImage)) image.src = this.fallbackImage;
  }

  continueBooking(): void {
    if (!this.room || !this.query) return;
    this.isContinuing = true;
    this.availabilityService.search(this.query).subscribe({
      next: results => {
        const current = results.find(result => result.roomTypeId === this.room?.roomTypeId);
        this.isContinuing = false;
        if (!current || current.availableRooms < this.query!.rooms) {
          this.snackBar.open('This room is no longer available for the selected dates.', 'Close', { duration: 4500 });
          return;
        }
        this.snackBar.open('Room availability confirmed. Booking can continue.', 'Close', { duration: 3500 });
      },
      error: () => {
        this.isContinuing = false;
        this.snackBar.open('We could not verify availability. Please try again.', 'Close', { duration: 4500 });
      }
    });
  }
}
