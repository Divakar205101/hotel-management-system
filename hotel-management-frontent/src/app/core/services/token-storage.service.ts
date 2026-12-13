import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class TokenStorageService {
  private readonly accessTokenKey = 'access_token';
  private readonly refreshTokenKey = 'refresh_token';
  private readonly tokenTypeKey = 'token_type';
  private readonly currentUserKey = 'current_user';

  public saveAccessToken(token: string): void {
    if (typeof window !== 'undefined' && window.localStorage) {
      localStorage.setItem(this.accessTokenKey, token);
    }
  }

  public saveRefreshToken(token: string): void {
    if (typeof window !== 'undefined' && window.localStorage) {
      localStorage.setItem(this.refreshTokenKey, token);
    }
  }

  public saveTokenType(tokenType: string): void {
    if (typeof window !== 'undefined' && window.localStorage) {
      localStorage.setItem(this.tokenTypeKey, tokenType);
    }
  }

  public saveCurrentUser(user: { email: string; name: string; role: string } | null): void {
    if (typeof window !== 'undefined' && window.localStorage) {
      if (!user) {
        localStorage.removeItem(this.currentUserKey);
        return;
      }
      localStorage.setItem(this.currentUserKey, JSON.stringify(user));
    }
  }

  public getAccessToken(): string | null {
    if (typeof window !== 'undefined') {
      try {
        if (window.localStorage) {
          const v = localStorage.getItem(this.accessTokenKey);
          if (v) return v;
        }
      } catch (e) {}
      try {
        if (window.sessionStorage) {
          const v = sessionStorage.getItem(this.accessTokenKey);
          if (v) return v;
        }
      } catch (e) {}
    }
    return null;
  }

  public getRefreshToken(): string | null {
    if (typeof window !== 'undefined' && window.localStorage) {
      return localStorage.getItem(this.refreshTokenKey);
    }
    return null;
  }

  public getTokenType(): string | null {
    if (typeof window !== 'undefined' && window.localStorage) {
      return localStorage.getItem(this.tokenTypeKey);
    }
    return null;
  }

  public getCurrentUser(): { email: string; name: string; role: string } | null {
    if (typeof window === 'undefined' || !window.localStorage) {
      return null;
    }

    const raw = localStorage.getItem(this.currentUserKey);
    if (!raw) {
      return null;
    }

    try {
      return JSON.parse(raw) as { email: string; name: string; role: string };
    } catch {
      return null;
    }
  }

  public clear(): void {
    if (typeof window === 'undefined') {
      return;
    }

    try {
      window.localStorage?.removeItem(this.accessTokenKey);
      window.localStorage?.removeItem(this.refreshTokenKey);
      window.localStorage?.removeItem(this.tokenTypeKey);
      window.localStorage?.removeItem(this.currentUserKey);
    } catch {
      // Storage can be unavailable in a restricted browser context.
    }

    try {
      window.sessionStorage?.removeItem(this.accessTokenKey);
      window.sessionStorage?.removeItem(this.refreshTokenKey);
      window.sessionStorage?.removeItem(this.tokenTypeKey);
      window.sessionStorage?.removeItem(this.currentUserKey);
    } catch {
      // Storage can be unavailable in a restricted browser context.
    }
  }
}
