package com.antidev.be.controller;

import com.antidev.be.base.ApiResponse;
import com.antidev.be.dto.response.community.CommentResponse;
import com.antidev.be.dto.response.community.PostResponse;
import com.antidev.be.service.ModerationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/admin")
@Tag(name = "Admin - Community Moderation")
@PreAuthorize("hasRole('ADMIN')")
public class AdminModerationController {

    ModerationService moderationService;

    @PostMapping("/posts/{postId}/hide")
    public ResponseEntity<ApiResponse<PostResponse>> hidePost(@PathVariable UUID postId) {
        PostResponse response = moderationService.hidePost(postId);
        return ResponseEntity.ok(ApiResponse.<PostResponse>builder()
                .message("Post hidden successfully")
                .result(response)
                .build());
    }

    @DeleteMapping("/posts/{postId}")
    public ResponseEntity<ApiResponse<Void>> deletePostByAdmin(@PathVariable UUID postId) {
        moderationService.deletePostByAdmin(postId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("Post deleted successfully")
                .build());
    }

    @PostMapping("/comments/{commentId}/hide")
    public ResponseEntity<ApiResponse<CommentResponse>> hideComment(@PathVariable UUID commentId) {
        CommentResponse response = moderationService.hideComment(commentId);
        return ResponseEntity.ok(ApiResponse.<CommentResponse>builder()
                .message("Comment hidden successfully")
                .result(response)
                .build());
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<ApiResponse<Void>> deleteCommentByAdmin(@PathVariable UUID commentId) {
        moderationService.deleteCommentByAdmin(commentId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("Comment deleted successfully")
                .build());
    }
}
