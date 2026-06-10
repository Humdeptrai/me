package com.antidev.be.controller;

import com.antidev.be.base.ApiResponse;
import com.antidev.be.base.PageResponse;
import com.antidev.be.dto.response.community.NotificationResponse;
import com.antidev.be.service.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/notifications")
@Tag(name = "Notifications")
public class NotificationController {

    NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> getMyNotifications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<NotificationResponse> response = notificationService.getMyNotifications(page, size);
        return ResponseEntity.ok(ApiResponse.<PageResponse<NotificationResponse>>builder()
                .message("Notifications fetched successfully")
                .result(response)
                .build());
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount() {
        long response = notificationService.getUnreadCount();
        return ResponseEntity.ok(ApiResponse.<Long>builder()
                .message("Unread notification count fetched successfully")
                .result(response)
                .build());
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsRead(@PathVariable UUID notificationId) {
        NotificationResponse response = notificationService.markAsRead(notificationId);
        return ResponseEntity.ok(ApiResponse.<NotificationResponse>builder()
                .message("Notification marked as read successfully")
                .result(response)
                .build());
    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead() {
        notificationService.markAllAsRead();
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("All notifications marked as read successfully")
                .build());
    }
}
