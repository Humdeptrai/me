import api from "../config/axios";
import type { UserResponse } from "../types/user";
import type {
  ApiResponse,
  LoginRequest,
  LoginGoogleResponse,
  CreateUsersAuthRequest,
  ResetPasswordRequest,
  LoginResponse,
} from "../types/auth";

const authService = {
  login: async (data: LoginRequest): Promise<ApiResponse<LoginResponse>> => {
    const response = await api.post<ApiResponse<LoginResponse>>(
      "/auth/login",
      data,
    );

    if (response.data && response.data.code === 200) {
      const { accessToken, refreshToken } = response.data.result;
      localStorage.setItem("accessToken", accessToken);
      localStorage.setItem("refreshToken", refreshToken);
    }

    return response.data;
  },

  loginGoogle: async (code: string): Promise<ApiResponse<LoginGoogleResponse>> => {
    const payload = { code };
    const response = await api.post<ApiResponse<LoginGoogleResponse>>(
      "/auth/google",
      payload,
    );
    return response.data;
  },

  refreshToken: async (): Promise<ApiResponse<void>> => {
    const response = await api.post<ApiResponse<void>>("/auth/refresh");
    return response.data;
  },

  registerRequest: async (data: CreateUsersAuthRequest): Promise<ApiResponse<void>> => {
    const response = await api.post<ApiResponse<void>>(
      "/auth/register/request",
      data,
    );
    return response.data;
  },

  registerConfirm: (email: string, otp: string): Promise<ApiResponse<void>> => {
    return api.get<unknown, ApiResponse<void>>("/auth/register/confirm", {
      params: { email, otp },
    });
  },

  forgotPassword: (email: string): Promise<ApiResponse<void>> => {
    return api.post<unknown, ApiResponse<void>>("/auth/forgot-password", null, {
      params: { email: email },
    });
  },

  resetPassword: (data: ResetPasswordRequest): Promise<ApiResponse<void>> => {
    return api.post<unknown, ApiResponse<void>>("/auth/reset-password", data);
  },

  getCurrentUser: async (): Promise<ApiResponse<UserResponse>> => {
    const response = await api.get<ApiResponse<UserResponse>>("/users/me");
    return response.data;
  },
};

export default authService;
export type { ApiResponse, LoginRequest, LoginGoogleResponse, CreateUsersAuthRequest, ResetPasswordRequest, LoginResponse };
