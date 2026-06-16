package com.antidev.be.service;

import com.antidev.be.dto.request.community.CreateCommentRequest;
import com.antidev.be.dto.request.community.UpdateCommentRequest;
import com.antidev.be.dto.response.community.CommentResponse;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface CommentService {
    CommentResponse createComment(UUID postId, CreateCommentRequest request);

    CommentResponse createCommentWithMedia(UUID postId, String content, UUID parentCommentId, List<MultipartFile> files);

    CommentResponse addAttachments(UUID commentId, List<MultipartFile> files);

    void deleteAttachment(UUID commentId, UUID attachmentId);

    List<CommentResponse> getCommentsByPost(UUID postId);

    CommentResponse updateComment(UUID commentId, UpdateCommentRequest request);

    void deleteComment(UUID commentId);
}

