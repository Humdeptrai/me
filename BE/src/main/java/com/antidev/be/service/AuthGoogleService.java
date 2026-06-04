package com.antidev.be.service;

import com.antidev.be.dto.response.auth.LoginGoogleResponse;

public interface AuthGoogleService {
    LoginGoogleResponse authenticate(String code);
}
