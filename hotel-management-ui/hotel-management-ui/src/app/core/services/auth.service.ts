import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthResponse, LoginRequest, RefreshTokenRequest } from '../models/auth.model';
import { TokenStorageService } from './token-storage.service';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly apiUrl = `${environment.apiUrl}/api/v1/auth`;

  public constructor(
    private readonly httpClient: HttpClient,
    private readonly tokenStorageService: TokenStorageService
  ) {}

  public login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.httpClient.post<AuthResponse>(`${this.apiUrl}/login`, credentials).pipe(
      tap((response: AuthResponse) => {
        this.tokenStorageService.saveAccessToken(response.accessToken);
        this.tokenStorageService.saveRefreshToken(response.refreshToken);
        this.tokenStorageService.saveTokenType(response.tokenType);
      })
    );
  }

  public logout(): void {
    this.tokenStorageService.clear();
  }

  public refreshToken(): Observable<AuthResponse> {
    const refreshToken = this.tokenStorageService.getRefreshToken();
    if (!refreshToken) {
      throw new Error('No refresh token available');
    }

    const request: RefreshTokenRequest = { refreshToken };

    return this.httpClient.post<AuthResponse>(`${this.apiUrl}/refresh`, request).pipe(
      tap((response: AuthResponse) => {
        this.tokenStorageService.saveAccessToken(response.accessToken);
        this.tokenStorageService.saveRefreshToken(response.refreshToken);
        this.tokenStorageService.saveTokenType(response.tokenType);
      })
    );
  }

  public isLoggedIn(): boolean {
    return !!this.tokenStorageService.getAccessToken();
  }

  public getAccessToken(): string | null {
    return this.tokenStorageService.getAccessToken();
  }

  public getRefreshToken(): string | null {
    return this.tokenStorageService.getRefreshToken();
  }
}
