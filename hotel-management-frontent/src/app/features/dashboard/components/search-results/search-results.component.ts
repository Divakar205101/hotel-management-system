import { CommonModule } from '@angular/common';
import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { AvailabilityService, HotelSearchQuery, HotelSearchResult } from '../../services/availability.service';

@Component({
  selector: 'app-search-results',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule],
  templateUrl: './search-results.component.html',
  styleUrls: ['./search-results.component.scss']
})
export class SearchResultsComponent implements OnInit {
  readonly results = signal<HotelSearchResult[]>([]);
  readonly isLoading = signal(true);
  readonly errorMessage = signal('');
  readonly query = signal<(HotelSearchQuery & { cityName: string }) | null>(null);
  readonly staticHotelImage = '/assets/images/hotel-bg.png';

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly availabilityService: AvailabilityService
  ) {}

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(params => {
      const query = {
        cityId: Number(params.get('cityId')),
        cityName: params.get('cityName') ?? '',
        checkIn: params.get('checkIn') ?? '',
        checkOut: params.get('checkOut') ?? '',
        guests: Number(params.get('guests')) || 1,
        rooms: Number(params.get('rooms')) || 1
      };
      this.query.set(query);

      this.isLoading.set(true);
      this.errorMessage.set('');
      this.availabilityService.searchHotels(query).subscribe({
        next: results => {
          this.results.set(results);
          this.isLoading.set(false);
        },
        error: response => {
          this.errorMessage.set(response.status === 401 || response.status === 403
            ? 'Your session has expired. Please log in again before searching.'
            : 'We could not load available rooms. Please try again.');
          this.isLoading.set(false);
        }
      });
    });
  }

  viewDetails(hotel: HotelSearchResult): void {
    this.navigateToExistingRoomFlow(hotel);
  }

  bookNow(hotel: HotelSearchResult): void {
    this.navigateToExistingRoomFlow(hotel);
  }

  private navigateToExistingRoomFlow(hotel: HotelSearchResult): void {
    const searchQuery = this.query();
    if (!searchQuery) {
      return;
    }
    this.router.navigate(['/rooms', hotel.representativeRoomTypeId], {
      queryParams: { ...searchQuery, hotelId: hotel.hotelId }
    });
  }

}
