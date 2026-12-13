import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { BookingHold, BookingService } from '../../services/booking.service';

@Component({
  selector: 'app-booking-checkout',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatCardModule, MatIconModule, MatProgressSpinnerModule],
  templateUrl: './booking-checkout.component.html',
  styleUrls: ['./booking-checkout.component.scss']
})
export class BookingCheckoutComponent implements OnInit, OnDestroy {
  hold: BookingHold | null = null;
  isLoading = true;
  errorMessage = '';
  secondsRemaining = 0;
  private timerId: ReturnType<typeof setInterval> | null = null;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly bookingService: BookingService
  ) {}

  get isExpired(): boolean {
    return !this.hold?.expiresAt || this.secondsRemaining <= 0 || ['EXPIRED', 'CANCELLED', 'FAILED'].includes(this.hold.status);
  }

  get countdown(): string {
    const minutes = Math.floor(this.secondsRemaining / 60).toString().padStart(2, '0');
    const seconds = (this.secondsRemaining % 60).toString().padStart(2, '0');
    return `${minutes}:${seconds}`;
  }

  ngOnInit(): void {
    const bookingId = Number(this.route.snapshot.queryParamMap.get('bookingId'));
    if (!Number.isInteger(bookingId) || bookingId <= 0) {
      this.isLoading = false;
      this.errorMessage = 'No booking hold was provided.';
      return;
    }

    this.bookingService.getHold(bookingId).subscribe({
      next: hold => {
        this.hold = hold;
        this.isLoading = false;
        this.updateCountdown();
        this.timerId = setInterval(() => this.updateCountdown(), 1000);
      },
      error: () => {
        this.isLoading = false;
        this.errorMessage = 'We could not load your reservation. Please search again.';
      }
    });
  }

  updateCountdown(): void {
    if (!this.hold?.expiresAt) {
      this.secondsRemaining = 0;
      this.stopTimer();
      return;
    }
    this.secondsRemaining = Math.max(0, Math.ceil((Date.parse(this.hold.expiresAt) - Date.now()) / 1000));
    if (this.secondsRemaining === 0) {
      this.stopTimer();
    }
  }

  searchAgain(): void {
    this.router.navigate(['/dashboard']);
  }

  ngOnDestroy(): void {
    this.stopTimer();
  }

  private stopTimer(): void {
    if (this.timerId) {
      clearInterval(this.timerId);
      this.timerId = null;
    }
  }
}
