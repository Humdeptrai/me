package com.antidev.be.service;

import com.antidev.be.dto.request.community.CreateCommentRequest;
import com.antidev.be.dto.request.community.UpdateCommentRequest;
import com.antidev.be.dto.response.community.CommentResponse;

import java.util.List;
import java.util.UUID;

public interface CommentService {
    CommentResponse createComment(UUID postId, CreateCommentRequest request);

    List<CommentResponse> getCommentsByPost(UUID postId);

    CommentResponse updateComment(UUID commentId, UpdateCommentRequest request);

    void deleteComment(UUID commentId);
}

