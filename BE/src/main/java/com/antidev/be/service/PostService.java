package com.antidev.be.service;

import com.antidev.be.base.PageResponse;
import com.antidev.be.dto.request.community.CreatePostRequest;
import com.antidev.be.dto.request.community.UpdatePostRequest;
import com.antidev.be.dto.response.community.PostResponse;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface PostService {
    PostResponse createPost(CreatePostRequest request);

    PostResponse createPostWithMedia(String title, String content, UUID categoryId, List<MultipartFile> files);

    PostResponse addAttachments(UUID postId, List<MultipartFile> files);

    void deleteAttachment(UUID postId, UUID attachmentId);

    PostResponse getPostById(UUID postId);

    PageResponse<PostResponse> getAllPublishedPosts(int page, int size);

    PageResponse<PostResponse> searchPosts(String keyword, int page, int size);

    PageResponse<PostResponse> getPostsByCategory(UUID categoryId, int page, int size);

    PageResponse<PostResponse> getUserPosts(UUID userId, int page, int size);

    PostResponse updatePost(UUID postId, UpdatePostRequest request);

    void deletePost(UUID postId);
}

