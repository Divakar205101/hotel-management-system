export interface LoginRequest {
  email: string;
  password: string;
}

export interface RefreshTokenRequest {
  refreshToken: string;
}

export interface AuthResponse {
  accessToken?: string;
  token?: string;
  jwt?: string;
  refreshToken?: string;
  tokenType?: string;
  expiresIn?: number;
}

export interface AuthUser {
  email: string;
  name: string;
  role: string;
}

export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
  password: string;
}
