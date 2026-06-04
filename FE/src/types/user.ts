export interface UserResponse {
  userId: string;
  userName: string;
  email: string;
  gender: string;
  phone: string;
  dateOfBirth: string;
  age: number;
  role: string;
  createdAt: string;
  updatedAt: string;
  active: boolean;
}

export interface CreateUsersRequest {
  userName: string;
  gender: string;
  email: string;
  password?: string;
  phone: string;
  dateOfBirth: string;
  role: string;
  otp?: string;
}

export interface UpdateUserRequest {
  userName: string;
  phone: string;
  gender: string;
  dateOfBirth: string;
}

export interface UpdateUserStatusRequest {
  status: boolean;
}
