package com.antidev.be.controller;

import com.antidev.be.base.ApiResponse;
import com.antidev.be.dto.request.community.AddEmoteRequest;
import com.antidev.be.dto.request.community.SavePostRequest;
import com.antidev.be.dto.response.community.EmoteSummaryResponse;
import com.antidev.be.dto.response.community.SavedPostResponse;
import com.antidev.be.service.CommentEmoteService;
import com.antidev.be.service.PostEmoteService;
import com.antidev.be.service.SavedPostService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/posts")
@Tag(name = "Community - Interactions")
public class PostInteractionController {

    PostEmoteService postEmoteService;
    CommentEmoteService commentEmoteService;
    SavedPostService savedPostService;

    @PostMapping("/{postId}/emotes")
    public ResponseEntity<ApiResponse<EmoteSummaryResponse>> addEmote(
            @PathVariable UUID postId,
            @Valid @RequestBody AddEmoteRequest request) {
        EmoteSummaryResponse response = postEmoteService.addEmote(postId, request);
        return ResponseEntity.ok(ApiResponse.<EmoteSummaryResponse>builder()
                .message("Post emote updated successfully")
                .result(response)
                .build());
    }

    @DeleteMapping("/{postId}/emotes")
    public ResponseEntity<ApiResponse<Void>> removeEmote(@PathVariable UUID postId) {
        postEmoteService.removeEmote(postId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("Post emote removed successfully")
                .build());
    }

    @GetMapping("/{postId}/emotes/summary")
    public ResponseEntity<ApiResponse<EmoteSummaryResponse>> getEmoteSummary(@PathVariable UUID postId) {
        EmoteSummaryResponse response = postEmoteService.getEmoteSummary(postId);
        return ResponseEntity.ok(ApiResponse.<EmoteSummaryResponse>builder()
                .message("Post emote summary fetched successfully")
                .result(response)
                .build());
    }


    @PostMapping("/comments/{commentId}/emotes")
    public ResponseEntity<ApiResponse<EmoteSummaryResponse>> addCommentEmote(
            @PathVariable UUID commentId,
            @Valid @RequestBody AddEmoteRequest request) {
        EmoteSummaryResponse response = commentEmoteService.addEmote(commentId, request);
        return ResponseEntity.ok(ApiResponse.<EmoteSummaryResponse>builder()
                .message("Comment emote updated successfully")
                .result(response)
                .build());
    }

    @DeleteMapping("/comments/{commentId}/emotes")
    public ResponseEntity<ApiResponse<Void>> removeCommentEmote(@PathVariable UUID commentId) {
        commentEmoteService.removeEmote(commentId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("Comment emote removed successfully")
                .build());
    }

    @GetMapping("/comments/{commentId}/emotes/summary")
    public ResponseEntity<ApiResponse<EmoteSummaryResponse>> getCommentEmoteSummary(@PathVariable UUID commentId) {
        EmoteSummaryResponse response = commentEmoteService.getEmoteSummary(commentId);
        return ResponseEntity.ok(ApiResponse.<EmoteSummaryResponse>builder()
                .message("Comment emote summary fetched successfully")
                .result(response)
                .build());
    }

    @PostMapping("/{postId}/save")
    public ResponseEntity<ApiResponse<SavedPostResponse>> savePost(
            @PathVariable UUID postId,
            @Valid @RequestBody(required = false) SavePostRequest request) {
        SavedPostResponse response = savedPostService.savePost(postId, request);
        return ResponseEntity.ok(ApiResponse.<SavedPostResponse>builder()
                .message("Post saved successfully")
                .result(response)
                .build());
    }

    @DeleteMapping("/{postId}/save")
    public ResponseEntity<ApiResponse<Void>> unsavePost(@PathVariable UUID postId) {
        savedPostService.unsavePost(postId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("Post unsaved successfully")
                .build());
    }

    @GetMapping("/{postId}/save")
    public ResponseEntity<ApiResponse<Boolean>> isPostSaved(@PathVariable UUID postId) {
        boolean response = savedPostService.isPostSaved(postId);
        return ResponseEntity.ok(ApiResponse.<Boolean>builder()
                .message("Post saved status fetched successfully")
                .result(response)
                .build());
    }
}
