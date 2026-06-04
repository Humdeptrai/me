package com.antidev.be.serviceImpl;

import com.antidev.be.constant.AuthProvider;
import com.antidev.be.dto.request.auth.LoginRequest;
import com.antidev.be.dto.response.auth.LoginResponse;
import com.antidev.be.entity.RefreshToken;
import com.antidev.be.entity.Role;
import com.antidev.be.entity.User;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.repository.RoleRepository;
import com.antidev.be.repository.UserRepository;
import com.antidev.be.repository.RefreshTokenRepository;
import com.antidev.be.security.CustomUserDetails;
import com.antidev.be.security.CustomUserDetailsService;
import com.antidev.be.security.JwtService;
import com.antidev.be.service.AuthService;
import com.antidev.be.utils.Hash;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtDecoder jwtDecoder;
    private final CustomUserDetailsService userDetailsService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Transactional
    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (user.getPasswordHash() == null) {
            throw new AppException(ErrorCode.SOCIAL_ACCOUNT_REQUIRED);
        }

        if (Boolean.FALSE.equals(user.getEmailVerified())) {
            throw new AppException(ErrorCode.EMAIL_NOT_VERIFIED);
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            assert userDetails != null;
            return generateAndSaveTokens(userDetails);
        } catch (BadCredentialsException e) {
            throw new AppException(ErrorCode.LOGIN_FAILED);
        }
    }

    @Transactional
    @Override
    public LoginResponse loginWithGoogle(String email, String name, String googleId) {
        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            Role learnerRole = roleRepository.findByRoleName("LEARNER")
                    .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));

            user = User.builder()
                    .email(email)
                    .userName(name)
                    .googleId(googleId)
                    .role(learnerRole)
                    .active(true)
                    .provider(AuthProvider.GOOGLE)
                    .passwordHash(null)
                    .emailVerified(true)
                    .build();
            userRepository.save(user);
        } else {
            user.setGoogleId(googleId);
            user.setUserName(name);
            if (user.getProvider() == AuthProvider.LOCAL) {
                user.setProvider(AuthProvider.BOTH);
            }
            if (user.getEmailVerified() == null) {
                user.setEmailVerified(true);
            }
            userRepository.save(user);
        }

        return generateAndSaveTokens(
                (CustomUserDetails) userDetailsService.loadUserByUsername(email));
    }

    @Transactional
    @Override
    public LoginResponse refresh(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new AppException(ErrorCode.REFRESH_TOKEN_NOT_FOUND);
        }

        String refreshToken = authHeader.substring(7);
        String hash = Hash.hashToken(refreshToken);

        RefreshToken stored = refreshTokenRepository
                .findByTokenHashAndRevokedFalse(hash)
                .orElseThrow(() -> new AppException(ErrorCode.REFRESH_TOKEN_REVOKED));

        Jwt jwt;
        try {
            jwt = jwtDecoder.decode(refreshToken);
        } catch (JwtException e) {
            throw new AppException(ErrorCode.REFRESH_TOKEN_EXPIRED);
        }

        if (!"refresh".equals(jwt.getClaim("type"))) {
            throw new AppException(ErrorCode.INVALID_TOKEN_TYPE);
        }

        if (stored.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(stored);
            throw new AppException(ErrorCode.REFRESH_TOKEN_EXPIRED);
        }

        String email = jwt.getClaim("email");
        return generateAndSaveTokens(
                (CustomUserDetails) userDetailsService.loadUserByUsername(email));
    }

    @Transactional
    @Override
    public LoginResponse generateTokensForUser(String email) {
        return generateAndSaveTokens(
                (CustomUserDetails) userDetailsService.loadUserByUsername(email));
    }

    /**
     * Deletes all existing refresh tokens for the user, then generates and saves new ones.
     * Must be called from a @Transactional context.
     */
    private LoginResponse generateAndSaveTokens(CustomUserDetails user) {
        // Revoke all existing refresh tokens for this user (single active session)
        refreshTokenRepository.deleteByEmail(user.getUsername());

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        RefreshToken entity = new RefreshToken();
        entity.setTokenHash(Hash.hashToken(refreshToken));
        entity.setEmail(user.getUsername());
        entity.setExpiresAt(Instant.now().plusSeconds(7 * 24 * 60 * 60)); // 7 days
        entity.setRevoked(false);
        refreshTokenRepository.save(entity);

        return new LoginResponse(accessToken, refreshToken);
    }
}
