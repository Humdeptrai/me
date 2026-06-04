package com.antidev.be.service;

import com.antidev.be.dto.request.auth.LoginRequest;
import com.antidev.be.dto.response.auth.LoginResponse;
import jakarta.servlet.http.HttpServletRequest;

public interface AuthService {
    LoginResponse login(LoginRequest loginRequest);
    LoginResponse refresh(HttpServletRequest refreshRequest);
    LoginResponse loginWithGoogle(String email, String name, String googleId);
    LoginResponse generateTokensForUser(String email);
}
