import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { JwtService } from '../../core/services/jwt.service';
import { AuthService } from '../../core/services/auth.service';
import { Router } from '@angular/router';

@Component({
    selector: 'app-dashboard-layout',
    imports: [
        CommonModule,
        RouterModule,
        MatIconModule,
        MatButtonModule,
        MatListModule,
        MatSidenavModule,
        MatToolbarModule
    ],
    templateUrl: './dashboard-layout.component.html',
    styleUrls: ['./dashboard-layout.component.scss']
})
export class DashboardLayoutComponent {
  public isSidebarOpen = true;
  public readonly currentYear = new Date().getFullYear();

  public readonly menuItems = [
    { label: 'Overview', path: '/dashboard', icon: 'dashboard' },
    { label: 'Reservations', path: '/dashboard', icon: 'event' },
    { label: 'Guests', path: '/dashboard', icon: 'group' },
    { label: 'Settings', path: '/dashboard', icon: 'settings' }
  ];

  public constructor(
    private readonly jwtService: JwtService,
    private readonly authService: AuthService,
    private readonly router: Router
  ) {}

  public get userEmail(): string {
    return this.jwtService.getUserEmail() ?? 'Unknown user';
  }

  public get userRole(): string {
    return this.jwtService.getUserRole() ?? 'Unknown role';
  }

  public toggleSidebar(): void {
    this.isSidebarOpen = !this.isSidebarOpen;
  }

  public logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
