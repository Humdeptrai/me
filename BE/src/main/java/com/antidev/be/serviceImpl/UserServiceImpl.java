package com.antidev.be.serviceImpl;

import com.antidev.be.constant.AuthProvider;
import com.antidev.be.dto.request.auth.ResetPasswordRequest;
import com.antidev.be.dto.request.user.CreateUsersRequest;
import com.antidev.be.dto.request.user.UpdateUserRequest;
import com.antidev.be.dto.response.UserResponse;
import com.antidev.be.entity.PasswordResetToken;
import com.antidev.be.entity.Role;
import com.antidev.be.entity.User;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.mapper.UserMapper;
import com.antidev.be.repository.RoleRepository;
import com.antidev.be.repository.UserRepository;
import com.antidev.be.repository.PasswordResetTokenRepository;
import com.antidev.be.service.EmailService;
import com.antidev.be.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${token_reset_password_expire_seconds}")
    private long EXPIRATION_SEC;

    @Override
    @Transactional
    public UserResponse createUser(CreateUsersRequest createUser) {
        if (userRepository.existsByEmail(createUser.getEmail())) {
            throw new AppException(ErrorCode.USER_EXISTED);
        }

        String normalizedRoleName = createUser.getRoleName() == null
                ? "" : createUser.getRoleName().trim().toUpperCase();

        // Normalize legacy role names
        if ("RENTER".equals(normalizedRoleName) || "STUDENT".equals(normalizedRoleName)) {
            normalizedRoleName = "LEARNER";
        }
        if ("MENTOR".equals(normalizedRoleName)) {
            normalizedRoleName = "TEACHER";
        }
        if (normalizedRoleName.isBlank()) {
            normalizedRoleName = "LEARNER";
        }

        Role role = roleRepository.findByRoleName(normalizedRoleName)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));

        User user = User.builder()
                .userName(createUser.getUserName())
                .email(createUser.getEmail())
                .gender(createUser.getGender())
                .passwordHash(passwordEncoder.encode(createUser.getPassword()))
                .phone(createUser.getPhone())
                .dateOfBirth(createUser.getDateOfBirth())
                .role(role)
                .active(true)
                .provider(AuthProvider.LOCAL)
                .emailVerified(true)
                .build();

        return userMapper.toUserResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse getProfileUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AppException(ErrorCode.USER_NOT_AUTHENTICATED);
        }
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return userMapper.toUserResponse(user);
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public User findByUserId(UUID id) {
        return userRepository.findByUserId(id);
    }

    @Override
    public void processForgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.EMAIL_NOT_FOUND));
        String token = createTokenResetPassword(email);
        String resetLink = "http://localhost:5173/reset-password?token=" + token;
        emailService.sendResetPasswordEmail(user.getEmail(), resetLink);
    }

    @Transactional
    @Override
    public void processResetPassword(ResetPasswordRequest request) {
        String email = validateTokenResetPassword(request.getToken());
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        deleteTokenResetPassword(request.getToken());
    }

    @Override
    public void updateStatus(UUID id, Boolean active) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        user.setActive(active);
        userRepository.save(user);
    }

    @Override
    public UserResponse updateUser(UUID id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (request.getUserName() != null) user.setUserName(request.getUserName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getGender() != null) user.setGender(request.getGender());
        if (request.getDateOfBirth() != null) user.setDateOfBirth(request.getDateOfBirth());
        return userMapper.toUserResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public User getCurrentUserEntity() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AppException(ErrorCode.USER_NOT_AUTHENTICATED);
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }

    private String createTokenResetPassword(String email) {
        passwordResetTokenRepository.deleteByEmail(email);
        String tokenString = UUID.randomUUID().toString();
        Instant expiryDate = Instant.now().plusSeconds(EXPIRATION_SEC);

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .email(email)
                .token(tokenString)
                .expiryDate(expiryDate)
                .build();
        passwordResetTokenRepository.save(resetToken);
        return tokenString;
    }

    private String validateTokenResetPassword(String token) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid or non-existent token"));
        if (resetToken.getExpiryDate().isBefore(Instant.now())) {
            passwordResetTokenRepository.delete(resetToken);
            throw new RuntimeException("Token has expired");
        }
        return resetToken.getEmail();
    }

    private void deleteTokenResetPassword(String token) {
        passwordResetTokenRepository.findByToken(token)
                .ifPresent(passwordResetTokenRepository::delete);
    }
}
