package com.antidev.be.service;

import com.antidev.be.dto.request.auth.ResetPasswordRequest;
import com.antidev.be.dto.request.user.CreateUsersRequest;
import com.antidev.be.dto.request.user.UpdateUserRequest;
import com.antidev.be.dto.response.UserResponse;
import com.antidev.be.entity.User;

import java.util.UUID;

public interface UserService {
    UserResponse createUser(CreateUsersRequest users);
    UserResponse getProfileUser();
    User findByEmail(String email);
    User findByUserId(UUID id);
    boolean existsByEmail(String email);
    void processForgotPassword(String email);
    void processResetPassword(ResetPasswordRequest request);
    void updateStatus(UUID id, Boolean active);
    UserResponse updateUser(UUID id, UpdateUserRequest request);
    User getCurrentUserEntity();
}
