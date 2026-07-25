import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class TokenStorageService {
  private readonly accessTokenKey = 'access_token';
  private readonly refreshTokenKey = 'refresh_token';
  private readonly tokenTypeKey = 'token_type';

  public saveAccessToken(token: string): void {
    localStorage.setItem(this.accessTokenKey, token);
  }

  public saveRefreshToken(token: string): void {
    localStorage.setItem(this.refreshTokenKey, token);
  }

  public saveTokenType(tokenType: string): void {
    localStorage.setItem(this.tokenTypeKey, tokenType);
  }

  public getAccessToken(): string | null {
    return localStorage.getItem(this.accessTokenKey);
  }

  public getRefreshToken(): string | null {
    return localStorage.getItem(this.refreshTokenKey);
  }

  public getTokenType(): string | null {
    return localStorage.getItem(this.tokenTypeKey);
  }

  public clear(): void {
    localStorage.removeItem(this.accessTokenKey);
    localStorage.removeItem(this.refreshTokenKey);
    localStorage.removeItem(this.tokenTypeKey);
  }
}
