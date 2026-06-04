package com.antidev.be.controller;

import com.antidev.be.base.ApiResponse;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.dto.request.auth.LoginGoogleRequest;
import com.antidev.be.dto.request.auth.LoginRequest;
import com.antidev.be.dto.request.auth.ResetPasswordRequest;
import com.antidev.be.dto.request.user.CreateUsersRequest;
import com.antidev.be.dto.response.auth.LoginGoogleResponse;
import com.antidev.be.dto.response.auth.LoginResponse;
import com.antidev.be.service.AuthGoogleService;
import com.antidev.be.service.AuthService;
import com.antidev.be.service.EmailService;
import com.antidev.be.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/auth")
@Tag(name = "1. Authentication")
public class AuthController {

    AuthService authService;
    AuthGoogleService authGoogleService;
    UserService userService;
    EmailService emailService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request,
                                                            HttpServletResponse response) {
        LoginResponse loginResponse = authService.login(request);
        return ResponseEntity.ok(ApiResponse.<LoginResponse>builder()
                .code(200)
                .message("Login successfully")
                .result(loginResponse)
                .build());
    }

    @PostMapping("/google")
    public ResponseEntity<ApiResponse<LoginResponse>> loginGoogle(@RequestBody LoginGoogleRequest request) {
        LoginGoogleResponse googleInfo = authGoogleService.authenticate(request.getCode());
        LoginResponse tokens = authService.loginWithGoogle(
                googleInfo.getEmail(), googleInfo.getName(), googleInfo.getId());
        return ResponseEntity.ok(ApiResponse.<LoginResponse>builder()
                .code(200)
                .message("Google Login successfully")
                .result(tokens)
                .build());
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(HttpServletRequest request,
                                                               HttpServletResponse response) {
        LoginResponse newTokens = authService.refresh(request);
        return ResponseEntity.ok(ApiResponse.<LoginResponse>builder()
                .code(200)
                .message("Refresh successfully")
                .result(newTokens)
                .build());
    }

    @PostMapping("/register/request")
    public ResponseEntity<ApiResponse<?>> sendOtp(@RequestBody CreateUsersRequest user) {
        user.setRoleName("LEARNER");
        emailService.sendOtpRegister(user);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .code(200)
                .message("Verification code has been sent to your email.")
                .build());
    }

    @GetMapping("/register/confirm")
    public ResponseEntity<ApiResponse<LoginResponse>> confirmRegister(@RequestParam String email,
                                                                       @RequestParam String otp) {
        // If user already exists, just log them in
        if (userService.existsByEmail(email)) {
            LoginResponse tokens = authService.generateTokensForUser(email);
            return ResponseEntity.ok(ApiResponse.<LoginResponse>builder()
                    .code(200)
                    .message("Account already verified. Logged in successfully!")
                    .result(tokens)
                    .build());
        }

        // Verify OTP and get pending registration data
        CreateUsersRequest userRequest;
        try {
            userRequest = emailService.verifyAndGetPendingUser(email, otp);
        } catch (RuntimeException e) {
            throw new AppException(ErrorCode.VERIFICATION_FAILED);
        }

        // Create user and clean up pending registration
        userService.createUser(userRequest);
        emailService.deletePendingUser(email);

        // Generate tokens and log in
        LoginResponse tokens = authService.generateTokensForUser(email);
        return ResponseEntity.ok(ApiResponse.<LoginResponse>builder()
                .code(200)
                .message("Registration successful!")
                .result(tokens)
                .build());
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<?>> forgotPassword(@RequestParam String email) {
        userService.processForgotPassword(email);
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .message("Please check your email to reset your password.")
                .build());
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<?>> resetPassword(@RequestBody ResetPasswordRequest request) {
        userService.processResetPassword(request);
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .message("Password changed successfully.")
                .build());
    }
}
