package com.antidev.be.controller;

import com.antidev.be.base.ApiResponse;
import com.antidev.be.dto.response.UserResponse;
import com.antidev.be.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/users")
@Tag(name = "2. User")
public class UserController {

    UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMyProfile() {
        UserResponse user = userService.getProfileUser();
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .code(200)
                .message("User profile fetched successfully")
                .result(user)
                .build());
    }
}
