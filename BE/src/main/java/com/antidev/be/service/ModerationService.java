package com.antidev.be.service;

import com.antidev.be.dto.response.community.CommentResponse;
import com.antidev.be.dto.response.community.PostResponse;

import java.util.UUID;

public interface ModerationService {

    PostResponse hidePost(UUID postId);

    void deletePostByAdmin(UUID postId);

    CommentResponse hideComment(UUID commentId);

    void deleteCommentByAdmin(UUID commentId);
}
