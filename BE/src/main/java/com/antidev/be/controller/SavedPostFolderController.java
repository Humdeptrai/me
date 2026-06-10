package com.antidev.be.controller;

import com.antidev.be.base.ApiResponse;
import com.antidev.be.base.PageResponse;
import com.antidev.be.dto.request.community.CreateSavedPostFolderRequest;
import com.antidev.be.dto.request.community.UpdateSavedPostFolderRequest;
import com.antidev.be.dto.response.community.SavedPostFolderResponse;
import com.antidev.be.dto.response.community.SavedPostResponse;
import com.antidev.be.service.SavedPostFolderService;
import com.antidev.be.service.SavedPostService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/saved-post-folders")
@Tag(name = "Community - Saved Post Folders")
public class SavedPostFolderController {

    SavedPostFolderService savedPostFolderService;
    SavedPostService savedPostService;

    @PostMapping
    public ResponseEntity<ApiResponse<SavedPostFolderResponse>> createFolder(
            @Valid @RequestBody CreateSavedPostFolderRequest request) {
        SavedPostFolderResponse response = savedPostFolderService.createFolder(request);
        return ResponseEntity.ok(ApiResponse.<SavedPostFolderResponse>builder()
                .message("Saved post folder created successfully")
                .result(response)
                .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SavedPostFolderResponse>>> getUserFolders() {
        List<SavedPostFolderResponse> response = savedPostFolderService.getUserFolders();
        return ResponseEntity.ok(ApiResponse.<List<SavedPostFolderResponse>>builder()
                .message("Saved post folders fetched successfully")
                .result(response)
                .build());
    }

    @GetMapping("/{folderId}")
    public ResponseEntity<ApiResponse<SavedPostFolderResponse>> getFolderById(@PathVariable UUID folderId) {
        SavedPostFolderResponse response = savedPostFolderService.getFolderById(folderId);
        return ResponseEntity.ok(ApiResponse.<SavedPostFolderResponse>builder()
                .message("Saved post folder fetched successfully")
                .result(response)
                .build());
    }

    @PatchMapping("/{folderId}")
    public ResponseEntity<ApiResponse<SavedPostFolderResponse>> updateFolder(
            @PathVariable UUID folderId,
            @Valid @RequestBody UpdateSavedPostFolderRequest request) {
        SavedPostFolderResponse response = savedPostFolderService.updateFolder(folderId, request);
        return ResponseEntity.ok(ApiResponse.<SavedPostFolderResponse>builder()
                .message("Saved post folder updated successfully")
                .result(response)
                .build());
    }

    @DeleteMapping("/{folderId}")
    public ResponseEntity<ApiResponse<Void>> deleteFolder(@PathVariable UUID folderId) {
        savedPostFolderService.deleteFolder(folderId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("Saved post folder deleted successfully")
                .build());
    }

    @GetMapping("/{folderId}/posts")
    public ResponseEntity<ApiResponse<PageResponse<SavedPostResponse>>> getSavedPostsByFolder(
            @PathVariable UUID folderId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<SavedPostResponse> response = savedPostService.getSavedPostsByFolder(folderId, page, size);
        return ResponseEntity.ok(ApiResponse.<PageResponse<SavedPostResponse>>builder()
                .message("Saved posts fetched successfully")
                .result(response)
                .build());
    }

    @GetMapping("/default/posts")
    public ResponseEntity<ApiResponse<PageResponse<SavedPostResponse>>> getSavedPostsWithoutFolder(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<SavedPostResponse> response = savedPostService.getSavedPostsWithoutFolder(page, size);
        return ResponseEntity.ok(ApiResponse.<PageResponse<SavedPostResponse>>builder()
                .message("Default saved posts fetched successfully")
                .result(response)
                .build());
    }
}
