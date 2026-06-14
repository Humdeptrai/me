package com.antidev.be.controller;

import com.antidev.be.base.ApiResponse;
import com.antidev.be.dto.response.community.PostAttachmentResponse;
import com.antidev.be.dto.response.community.PostResponse;
import com.antidev.be.service.PostAttachmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Community - Post Media")
public class PostMediaController {

    PostAttachmentService postAttachmentService;

    @PostMapping(value = "/with-media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<PostResponse>> createPostWithMedia(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) UUID categoryId,
            @RequestPart(required = false) List<MultipartFile> files) {
        PostResponse response = postAttachmentService.createPostWithMedia(title, content, categoryId, files);
        return ResponseEntity.ok(ApiResponse.<PostResponse>builder()
                .message("Post created successfully")
                .result(response)
                .build());
    }

    @PostMapping(value = "/{postId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<List<PostAttachmentResponse>>> uploadAttachments(
            @PathVariable UUID postId,
            @RequestPart List<MultipartFile> files) {
        List<PostAttachmentResponse> response = postAttachmentService.uploadAttachments(postId, files);
        return ResponseEntity.ok(ApiResponse.<List<PostAttachmentResponse>>builder()
                .message("Post attachments uploaded successfully")
                .result(response)
                .build());
    }

    @GetMapping("/{postId}/attachments")
    public ResponseEntity<ApiResponse<List<PostAttachmentResponse>>> getAttachments(@PathVariable UUID postId) {
        List<PostAttachmentResponse> response = postAttachmentService.getAttachments(postId);
        return ResponseEntity.ok(ApiResponse.<List<PostAttachmentResponse>>builder()
                .message("Post attachments fetched successfully")
                .result(response)
                .build());
    }

    @DeleteMapping("/{postId}/attachments/{attachmentId}")
    public ResponseEntity<ApiResponse<Void>> deleteAttachment(@PathVariable UUID postId,
                                                              @PathVariable UUID attachmentId) {
        postAttachmentService.deleteAttachment(postId, attachmentId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("Post attachment deleted successfully")
                .build());
    }
}
