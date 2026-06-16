package com.antidev.be.controller;

import com.antidev.be.base.ApiResponse;
import com.antidev.be.dto.request.community.CreateCommentRequest;
import com.antidev.be.dto.request.community.UpdateCommentRequest;
import com.antidev.be.dto.response.community.CommentResponse;
import com.antidev.be.service.CommentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/posts")
@Tag(name = "Community - Comments")
public class CommentController {

    CommentService commentService;

    @PostMapping("/{postId}/comments")
    public ResponseEntity<ApiResponse<CommentResponse>> createComment(@PathVariable UUID postId,
                                                                      @Valid @RequestBody CreateCommentRequest request) {
        CommentResponse response = commentService.createComment(postId, request);
        return ResponseEntity.ok(ApiResponse.<CommentResponse>builder()
                .message("Comment created successfully")
                .result(response)
                .build());
    }


    @PostMapping(value = "/{postId}/comments/with-media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CommentResponse>> createCommentWithMedia(
            @PathVariable UUID postId,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) UUID parentCommentId,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        CommentResponse response = commentService.createCommentWithMedia(postId, content, parentCommentId, files);
        return ResponseEntity.ok(ApiResponse.<CommentResponse>builder()
                .message("Comment with media created successfully")
                .result(response)
                .build());
    }

    @PostMapping(value = "/comments/{commentId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CommentResponse>> addCommentAttachments(
            @PathVariable UUID commentId,
            @RequestPart("files") List<MultipartFile> files) {
        CommentResponse response = commentService.addAttachments(commentId, files);
        return ResponseEntity.ok(ApiResponse.<CommentResponse>builder()
                .message("Comment attachments added successfully")
                .result(response)
                .build());
    }

    @DeleteMapping("/comments/{commentId}/attachments/{attachmentId}")
    public ResponseEntity<ApiResponse<Void>> deleteCommentAttachment(
            @PathVariable UUID commentId,
            @PathVariable UUID attachmentId) {
        commentService.deleteAttachment(commentId, attachmentId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("Comment attachment deleted successfully")
                .build());
    }

    @GetMapping("/{postId}/comments")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getCommentsByPost(@PathVariable UUID postId) {
        List<CommentResponse> response = commentService.getCommentsByPost(postId);
        return ResponseEntity.ok(ApiResponse.<List<CommentResponse>>builder()
                .message("Comments fetched successfully")
                .result(response)
                .build());
    }

    @PatchMapping("/comments/{commentId}")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(@PathVariable UUID commentId,
                                                                      @Valid @RequestBody UpdateCommentRequest request) {
        CommentResponse response = commentService.updateComment(commentId, request);
        return ResponseEntity.ok(ApiResponse.<CommentResponse>builder()
                .message("Comment updated successfully")
                .result(response)
                .build());
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(@PathVariable UUID commentId) {
        commentService.deleteComment(commentId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("Comment deleted successfully")
                .build());
    }
}

