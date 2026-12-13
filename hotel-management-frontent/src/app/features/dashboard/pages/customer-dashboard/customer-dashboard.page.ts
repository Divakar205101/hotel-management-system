import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { CustomerSidebarComponent } from '../../components/customer-sidebar/customer-sidebar.component';
import { CustomerHeaderComponent } from '../../components/customer-header/customer-header.component';
import { WelcomeBannerComponent } from '../../components/welcome-banner/welcome-banner.component';
import { RoomSearchComponent } from '../../components/room-search/room-search.component';
import { UpcomingBookingComponent } from '../../components/upcoming-booking/upcoming-booking.component';
import { StatisticsCardsComponent } from '../../components/statistics-cards/statistics-cards.component';
import { FeaturedRoomsComponent } from '../../components/featured-rooms/featured-rooms.component';
import { BookingHistoryComponent } from '../../components/booking-history/booking-history.component';
import { BenefitsSectionComponent } from '../../components/benefits-section/benefits-section.component';

@Component({
  selector: 'app-customer-dashboard-page',
  standalone: true,
  imports: [CommonModule, RouterModule, CustomerSidebarComponent, CustomerHeaderComponent, WelcomeBannerComponent, RoomSearchComponent, UpcomingBookingComponent, StatisticsCardsComponent, FeaturedRoomsComponent, BookingHistoryComponent, BenefitsSectionComponent],
  templateUrl: './customer-dashboard.page.html',
  styleUrls: ['./customer-dashboard.page.scss']
})
export class CustomerDashboardPage {}
