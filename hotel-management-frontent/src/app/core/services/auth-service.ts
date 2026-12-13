import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { LoginRequest, AuthResponse, RegisterRequest, RefreshTokenRequest, AuthUser } from '../model/auth.model';
import { environment } from '../../../environments/environment';
import { TokenStorageService } from './token-storage.service';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly apiUrl = `${environment.apiUrl}/api/v1/auth`;
  private readonly currentUserSubject: BehaviorSubject<AuthUser | null>;
  readonly currentUser$;

  public constructor(
    private readonly httpClient: HttpClient,
    private readonly tokenStorageService: TokenStorageService
  ) {
    this.currentUserSubject = new BehaviorSubject<AuthUser | null>(this.tokenStorageService.getCurrentUser());
    this.currentUser$ = this.currentUserSubject.asObservable();
  }

  public login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.httpClient.post<AuthResponse>(`${this.apiUrl}/login`, credentials).pipe(
      tap((response: AuthResponse) => {
        const accessToken = response.accessToken ?? response.token ?? response.jwt;

        if (!accessToken) {
          throw new Error('Authentication response is missing an access token.');
        }

        this.tokenStorageService.saveAccessToken(accessToken);
        if (response.refreshToken) {
          this.tokenStorageService.saveRefreshToken(response.refreshToken);
        }
        this.tokenStorageService.saveTokenType(response.tokenType ?? 'Bearer');

        const user = this.buildCurrentUser(accessToken, credentials.email);
        this.tokenStorageService.saveCurrentUser(user);
        this.currentUserSubject.next(user);
      })
    );
  }

  register(request: RegisterRequest): Observable<unknown> {
    return this.httpClient.post(`${environment.apiUrl}/api/v1/users`, request);
  }

  public logout(): void {
    this.tokenStorageService.clear();
    this.currentUserSubject.next(null);
  }

  public refreshToken(): Observable<AuthResponse> {
    const refreshToken = this.tokenStorageService.getRefreshToken();
    if (!refreshToken) {
      throw new Error('No refresh token available');
    }

    const request: RefreshTokenRequest = { refreshToken };

    return this.httpClient.post<AuthResponse>(`${this.apiUrl}/refresh`, request).pipe(
      tap((response: AuthResponse) => {
        const accessToken = response.accessToken ?? response.token ?? response.jwt;
        if (!accessToken) {
          throw new Error('Authentication response is missing an access token.');
        }
        this.tokenStorageService.saveAccessToken(accessToken);
        if (response.refreshToken) {
          this.tokenStorageService.saveRefreshToken(response.refreshToken);
        }
        this.tokenStorageService.saveTokenType(response.tokenType ?? 'Bearer');

        const user = this.buildCurrentUser(accessToken);
        this.tokenStorageService.saveCurrentUser(user);
        this.currentUserSubject.next(user);
      })
    );
  }

  public isLoggedIn(): boolean {
    const token = this.tokenStorageService.getAccessToken();
    if (!token?.trim()) {
      return false;
    }

    return !this.isTokenExpired(token);
  }

  public getAccessToken(): string | null {
    return this.tokenStorageService.getAccessToken();
  }

  public getRefreshToken(): string | null {
    return this.tokenStorageService.getRefreshToken();
  }

  public getCurrentUser(): AuthUser | null {
    const user = this.tokenStorageService.getCurrentUser();
    if (user) {
      return user;
    }
    const token = this.getAccessToken();
    if (!token) {
      return null;
    }

    const parsedUser = this.buildCurrentUser(token);
    this.tokenStorageService.saveCurrentUser(parsedUser);
    this.currentUserSubject.next(parsedUser);
    return parsedUser;
  }

  public getTokenType(): string | null {
    return this.tokenStorageService.getTokenType() ?? 'Bearer';
  }

  private isTokenExpired(token: string): boolean {
    try {
      const payload = this.decodeToken(token);
      const exp = Number(payload['exp'] ?? 0);
      if (!exp) {
        return false;
      }
      return Date.now() >= exp * 1000;
    } catch {
      return true;
    }
  }

  private decodeToken(token: string): Record<string, unknown> {
    const parts = token.split('.');
    if (parts.length < 2) {
      throw new Error('Invalid JWT payload.');
    }

    const base64Payload = parts[1].replace(/-/g, '+').replace(/_/g, '/');
    const pad = base64Payload.length % 4;
    const normalized = pad === 0 ? base64Payload : base64Payload + '='.repeat(4 - pad);
    const json = atob(normalized);
    return JSON.parse(json) as Record<string, unknown>;
  }

  private buildCurrentUser(token: string, fallbackEmail?: string): AuthUser {
    const payload = this.decodeToken(token);
    const email = (payload['sub'] as string) ?? fallbackEmail ?? 'guest@hotelms.local';
    const role = (payload['role'] as string) ?? (payload['roles'] as string) ?? 'GUEST';
    const roleName = role.toString().replace(/^ROLE_/, '').replace(/_/g, ' ');
    const nameFromEmail = email.split('@')[0]
      .split(/[._-]+/)
      .filter(Boolean)
      .map(part => part.charAt(0).toUpperCase() + part.slice(1))
      .join(' ');

    return {
      email,
      name: nameFromEmail || 'Guest',
      role: roleName || 'GUEST'
    };
  }
}
