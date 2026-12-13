import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { CityOption, CityService } from '../../services/city.service';

@Component({
  selector: 'app-room-search',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, MatIconModule, MatSnackBarModule],
  templateUrl: './room-search.component.html',
  styleUrls: ['./room-search.component.scss']
})
export class RoomSearchComponent {
  destination = '';
  citySuggestions: CityOption[] = [];
  selectedCity: CityOption | null = null;
  checkIn = '';
  checkOut = '';
  guests = 1;
  rooms = 1;
  isLoading = false;
  errorMessage = '';
  guestOptions = [{label: '1 Guest', value:1},{label:'2 Guests',value:2},{label:'3 Guests',value:3},{label:'4+ Guests',value:4}];

  constructor(
    private readonly router: Router,
    private readonly snackBar: MatSnackBar,
    private readonly cityService: CityService
  ) {}

  onCityInput(value: string): void {
    this.destination = value;
    this.selectedCity = null;
    if (value.trim().length < 2) {
      this.citySuggestions = [];
      return;
    }

    this.cityService.findCities(value).subscribe({
      next: cities => { this.citySuggestions = cities; },
      error: () => { this.citySuggestions = []; }
    });
  }

  selectCity(city: CityOption): void {
    this.selectedCity = city;
    this.destination = city.cityName;
    this.citySuggestions = [];
  }

  search(): void {
    this.errorMessage = '';

    if (!this.selectedCity) {
      this.errorMessage = 'Please select a city.';
    } else if (!this.checkIn) {
      this.errorMessage = 'Please select check-in date.';
    } else if (!this.checkOut) {
      this.errorMessage = 'Please select check-out date.';
    } else if (this.checkOut <= this.checkIn) {
      this.errorMessage = 'Check-out date must be after check-in date.';
    } else if (this.guests < 1) {
      this.errorMessage = 'Please select number of guests.';
    } else if (this.rooms < 1) {
      this.errorMessage = 'Rooms must be at least 1.';
    }

    if (this.errorMessage) {
      this.snackBar.open(this.errorMessage, 'Close', { duration: 3500 });
      return;
    }

    const selectedCity = this.selectedCity;

    this.router.navigate(['/search-results'], {
      queryParams: {
        cityId: selectedCity!.cityId,
        cityName: selectedCity!.cityName,
        checkIn: this.checkIn,
        checkOut: this.checkOut,
        guests: this.guests,
        rooms: this.rooms
      }
    });
  }
}
