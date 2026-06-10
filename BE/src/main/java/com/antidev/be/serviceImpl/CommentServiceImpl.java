package com.antidev.be.serviceImpl;

import com.antidev.be.constant.CommentStatus;
import com.antidev.be.constant.PostStatus;
import com.antidev.be.dto.request.community.CreateCommentRequest;
import com.antidev.be.dto.request.community.UpdateCommentRequest;
import com.antidev.be.dto.response.community.CommentResponse;
import com.antidev.be.entity.Comment;
import com.antidev.be.entity.Post;
import com.antidev.be.entity.User;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.mapper.CommunityMapper;
import com.antidev.be.repository.CommentRepository;
import com.antidev.be.repository.PostRepository;
import com.antidev.be.repository.UserRepository;
import com.antidev.be.security.CustomUserDetails;
import com.antidev.be.security.SecurityUtils;
import com.antidev.be.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CommunityMapper communityMapper;

    @Override
    @Transactional
    public CommentResponse createComment(UUID postId, CreateCommentRequest request) {
        User currentUser = requireActiveCurrentUser();

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
        if (post.getStatus() != PostStatus.PUBLISHED) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        if (!StringUtils.hasText(request.getContent())) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        Comment parentComment = null;
        if (request.getParentCommentId() != null) {
            parentComment = commentRepository.findById(request.getParentCommentId())
                    .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));
            if (!parentComment.getPost().getPostId().equals(postId)) {
                throw new AppException(ErrorCode.INVALID_REQUEST);
            }
            if (parentComment.getStatus() != CommentStatus.ACTIVE) {
                throw new AppException(ErrorCode.INVALID_REQUEST);
            }
        }

        Comment comment = Comment.builder()
                .post(post)
                .user(currentUser)
                .parentComment(parentComment)
                .content(request.getContent().trim())
                .status(CommentStatus.ACTIVE)
                .build();

        Comment saved = commentRepository.save(comment);
        return toCommentResponseTree(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByPost(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
        if (post.getStatus() != PostStatus.PUBLISHED) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }

        return commentRepository.findByPostAndParentCommentIsNullAndStatusOrderByCreatedAtAsc(post, CommentStatus.ACTIVE)
                .stream()
                .map(this::toCommentResponseTree)
                .toList();
    }

    @Override
    @Transactional
    public CommentResponse updateComment(UUID commentId, UpdateCommentRequest request) {
        User currentUser = requireActiveCurrentUser();

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));
        if (!comment.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
        if (comment.getStatus() == CommentStatus.DELETED || comment.getStatus() == CommentStatus.HIDDEN) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        if (!StringUtils.hasText(request.getContent())) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        comment.setContent(request.getContent().trim());
        Comment saved = commentRepository.save(comment);
        return toCommentResponseTree(saved);
    }

    @Override
    @Transactional
    public void deleteComment(UUID commentId) {
        User currentUser = requireActiveCurrentUser();

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));
        if (!comment.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }

        comment.setStatus(CommentStatus.DELETED);
        commentRepository.save(comment);
    }

    private User requireActiveCurrentUser() {
        CustomUserDetails currentUserDetails = SecurityUtils.requireCurrentUser();
        User currentUser = userRepository.findByUserId(currentUserDetails.getUserId());
        if (currentUser == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        if (!currentUser.isActive()) {
            throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
        }
        return currentUser;
    }

    private CommentResponse toCommentResponseTree(Comment comment) {
        CommentResponse response = communityMapper.toCommentResponse(comment);
        if (response == null) {
            return null;
        }

        List<CommentResponse> replies = commentRepository
                .findByParentCommentAndStatusOrderByCreatedAtAsc(comment, CommentStatus.ACTIVE)
                .stream()
                .map(this::toCommentResponseTree)
                .toList();
        response.setReplies(replies);
        return response;
    }
}

