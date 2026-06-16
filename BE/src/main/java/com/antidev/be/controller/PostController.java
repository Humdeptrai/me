package com.antidev.be.controller;

import com.antidev.be.base.ApiResponse;
import com.antidev.be.base.PageResponse;
import com.antidev.be.dto.request.community.CreatePostRequest;
import com.antidev.be.dto.request.community.UpdatePostRequest;
import com.antidev.be.dto.response.community.PostResponse;
import com.antidev.be.service.PostService;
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
@Tag(name = "Community - Posts")
public class PostController {

    PostService postService;

    @PostMapping
    public ResponseEntity<ApiResponse<PostResponse>> createPost(@Valid @RequestBody CreatePostRequest request) {
        PostResponse response = postService.createPost(request);
        return ResponseEntity.ok(ApiResponse.<PostResponse>builder()
                .message("Post created successfully")
                .result(response)
                .build());
    }


    @GetMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostResponse>> getPostById(@PathVariable UUID postId) {
        PostResponse response = postService.getPostById(postId);
        return ResponseEntity.ok(ApiResponse.<PostResponse>builder()
                .message("Post fetched successfully")
                .result(response)
                .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PostResponse>>> getAllPublishedPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<PostResponse> response = postService.getAllPublishedPosts(page, size);
        return ResponseEntity.ok(ApiResponse.<PageResponse<PostResponse>>builder()
                .message("Posts fetched successfully")
                .result(response)
                .build());
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<PostResponse>>> searchPosts(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<PostResponse> response = postService.searchPosts(keyword, page, size);
        return ResponseEntity.ok(ApiResponse.<PageResponse<PostResponse>>builder()
                .message("Posts searched successfully")
                .result(response)
                .build());
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<PageResponse<PostResponse>>> getPostsByCategory(
            @PathVariable UUID categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<PostResponse> response = postService.getPostsByCategory(categoryId, page, size);
        return ResponseEntity.ok(ApiResponse.<PageResponse<PostResponse>>builder()
                .message("Category posts fetched successfully")
                .result(response)
                .build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<PageResponse<PostResponse>>> getUserPosts(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<PostResponse> response = postService.getUserPosts(userId, page, size);
        return ResponseEntity.ok(ApiResponse.<PageResponse<PostResponse>>builder()
                .message("User posts fetched successfully")
                .result(response)
                .build());
    }

    @PatchMapping("/{postId}")
    public ResponseEntity<ApiResponse<PostResponse>> updatePost(@PathVariable UUID postId,
                                                                @Valid @RequestBody UpdatePostRequest request) {
        PostResponse response = postService.updatePost(postId, request);
        return ResponseEntity.ok(ApiResponse.<PostResponse>builder()
                .message("Post updated successfully")
                .result(response)
                .build());
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<ApiResponse<Void>> deletePost(@PathVariable UUID postId) {
        postService.deletePost(postId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("Post deleted successfully")
                .build());
    }
}

