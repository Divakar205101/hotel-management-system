import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { BookingConfirmation, BookingService } from '../../services/booking.service';

@Component({
  selector: 'app-booking-confirmation',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatCardModule, MatIconModule, MatProgressSpinnerModule],
  templateUrl: './booking-confirmation.component.html',
  styleUrls: ['./booking-confirmation.component.scss']
})
export class BookingConfirmationComponent implements OnInit {
  confirmation: BookingConfirmation | null = null;
  isLoading = true;
  errorMessage = '';

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly bookingService: BookingService
  ) {}

  ngOnInit(): void {
    const bookingId = Number(this.route.snapshot.paramMap.get('bookingId'));
    if (!Number.isInteger(bookingId) || bookingId <= 0) {
      this.isLoading = false;
      this.errorMessage = 'The booking confirmation could not be found.';
      return;
    }

    this.bookingService.confirm(bookingId).subscribe({
      next: confirmation => {
        this.confirmation = confirmation;
        this.isLoading = false;
      },
      error: () => {
        this.isLoading = false;
        this.errorMessage = 'We could not confirm this booking. Please contact support.';
      }
    });
  }

  viewBooking(): void {
    if (this.confirmation) {
      this.router.navigate(['/booking/confirmation', this.confirmation.bookingId]);
    }
  }

  viewBookings(): void {
    this.router.navigate(['/bookings']);
  }
}
