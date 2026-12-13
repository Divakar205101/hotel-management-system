import { Routes } from '@angular/router';
import { LoginPage } from './features/auth/login-page/login-page';
import { Dashboard } from './features/dashboard/dashboard';
import { authGuard } from './guards/auth.guard';
import { RoomDetailsComponent } from './features/dashboard/components/room-details/room-details.component';
import { BookingCheckoutComponent } from './features/dashboard/components/booking-checkout/booking-checkout.component';
import { BookingConfirmationComponent } from './features/dashboard/components/booking-confirmation/booking-confirmation.component';

export const routes: Routes = [
 {
    path: 'login',
    component: LoginPage
  },
   {
    path: 'register',
    loadComponent: () =>
      import('./features/auth/registration/registration').then(c => c.Registration)
  },
  {
    path: '',
    canActivate: [authGuard],
    children: [
      {
        path: 'search',
        component: Dashboard
      },
      {
        path: 'dashboard',
        component: Dashboard
      },
      {
        path: 'search-results',
        component: Dashboard
      },
      {
        path: 'rooms/:roomTypeId',
        component: RoomDetailsComponent
      },
      {
        path: 'booking/checkout',
        component: BookingCheckoutComponent
      },
      {
        path: 'booking/confirmation/:bookingId',
        component: BookingConfirmationComponent
      },
      {
        path: '',
        redirectTo: '/dashboard',
        pathMatch: 'full'
      }
    ]
  },
  {
    path: '**',
    redirectTo: '/dashboard'
  }

];
