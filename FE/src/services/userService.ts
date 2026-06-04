import api from "../config/axios";
import type { UserResponse, UpdateUserRequest } from "../types/user";
import type { ApiResponse } from "../types/auth";

export const userService = {
  getMe: () => {
    return api.get<any, ApiResponse<UserResponse>>("/users/me");
  },

  getAllUsers: (
    page: number,
    size: number,
    role?: string,
    active?: boolean,
    keyword?: string,
  ) => {
    const params: any = { page, size };

    if (role) params.role = role;
    if (active !== undefined) params.active = active;
    if (keyword) params.keyword = keyword;
    return api.get("/users", { params });
  },

  updateUser: (userId: string, data: UpdateUserRequest) => {
    return api.put<any, ApiResponse<UserResponse>>(`/users/${userId}`, data);
  },

  updateStatus: (userId: string, newStatus: boolean) => {
    return api.patch<any, ApiResponse<void>>(`/users/${userId}`, {
      status: newStatus,
    });
  },
};
