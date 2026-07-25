import { Injectable } from '@angular/core';
import { TokenStorageService } from './token-storage.service';

export interface JwtPayload {
  sub?: string;
  role?: string;
  exp?: number;
  iat?: number;
  [key: string]: string | number | undefined;
}

@Injectable({
  providedIn: 'root'
})
export class JwtService {
  public constructor(private readonly tokenStorageService: TokenStorageService) {}

  public getUserEmail(): string | null {
    return this.getClaim('sub');
  }

  public getUserRole(): string | null {
    return this.getClaim('role');
  }

  private getClaim(claim: string): string | null {
    const token = this.tokenStorageService.getAccessToken();
    if (!token) {
      return null;
    }

    const payload = this.decodePayload(token);
    return payload && payload[claim] ? String(payload[claim]) : null;
  }

  private decodePayload(token: string): JwtPayload | null {
    const parts = token.split('.');
    if (parts.length !== 3) {
      return null;
    }

    try {
      const decoded = this.decodeBase64Url(parts[1]);
      return JSON.parse(decoded) as JwtPayload;
    } catch {
      return null;
    }
  }

  private decodeBase64Url(value: string): string {
    const normalized = value.replace(/-/g, '+').replace(/_/g, '/');
    const padded = normalized.padEnd(Math.ceil(normalized.length / 4) * 4, '=');
    const decoded = window.atob(padded);

    return decodeURIComponent(
      Array.from(decoded)
        .map((char) => `%${('00' + char.charCodeAt(0).toString(16)).slice(-2)}`)
        .join('')
    );
  }
}
