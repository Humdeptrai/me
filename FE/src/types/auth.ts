
export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

export interface PageResponse<T> {
  currentPage: number;
  totalPages: number;
  pageSize: number;
  totalElements: number;
  data: T[];
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginGoogleRequest {
  code: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
}

export interface LoginGoogleResponse {
  id: string;
  email: string;
  verified_email: boolean;
  name: string;
  picture: string;
}

export interface CreateUsersAuthRequest {
  userName: string;
  gender: string;
  email: string;
  password?: string;
  phone: string;
  dateOfBirth: string;
  roleName: string;
  otp?: string;
}

export interface ResetPasswordRequest {
  token: string;
  newPassword: string;
}
