package com.antidev.be.serviceImpl;

import com.antidev.be.constant.CommentStatus;
import com.antidev.be.constant.PostStatus;
import com.antidev.be.dto.request.community.CreateCommentRequest;
import com.antidev.be.dto.request.community.UpdateCommentRequest;
import com.antidev.be.dto.response.community.CommentResponse;
import com.antidev.be.dto.response.community.UserSummaryResponse;
import com.antidev.be.entity.Comment;
import com.antidev.be.entity.Post;
import com.antidev.be.entity.User;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.repository.CommentRepository;
import com.antidev.be.repository.PostRepository;
import com.antidev.be.repository.UserRepository;
import com.antidev.be.security.CustomUserDetails;
import com.antidev.be.security.SecurityUtils;
import com.antidev.be.service.CommentService;
import com.antidev.be.service.NotificationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CommentServiceImpl implements CommentService {

    CommentRepository commentRepository;
    PostRepository postRepository;
    UserRepository userRepository;
    NotificationService notificationService;

    @Override
    @Transactional
    public CommentResponse createComment(UUID postId, CreateCommentRequest request) {
        User currentUser = requireActiveCurrentUser();
        Post post = requirePublishedPost(postId);

        if (request == null || !StringUtils.hasText(request.getContent())) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        Comment parentComment = null;
        if (request.getParentCommentId() != null) {
            parentComment = commentRepository.findById(request.getParentCommentId())
                    .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));

            if (!parentComment.getPost().getPostId().equals(post.getPostId())
                    || parentComment.getStatus() != CommentStatus.ACTIVE) {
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

        Comment savedComment = commentRepository.save(comment);

        if (parentComment == null) {
            notificationService.notifyPostCommented(post, currentUser);
        } else {
            notificationService.notifyCommentReplied(parentComment, currentUser);
        }

        return toCommentResponse(savedComment, true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByPost(UUID postId) {
        Post post = requirePublishedPost(postId);
        return commentRepository.findByPostAndParentCommentIsNullAndStatusOrderByCreatedAtAsc(post, CommentStatus.ACTIVE)
                .stream()
                .map(comment -> toCommentResponse(comment, true))
                .toList();
    }

    @Override
    @Transactional
    public CommentResponse updateComment(UUID commentId, UpdateCommentRequest request) {
        User currentUser = requireActiveCurrentUser();
        Comment comment = requireExistingComment(commentId);

        if (!comment.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
        if (comment.getStatus() == CommentStatus.DELETED || comment.getStatus() == CommentStatus.HIDDEN) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        if (request == null || !StringUtils.hasText(request.getContent())) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        comment.setContent(request.getContent().trim());
        return toCommentResponse(commentRepository.save(comment), true);
    }

    @Override
    @Transactional
    public void deleteComment(UUID commentId) {
        User currentUser = requireActiveCurrentUser();
        Comment comment = requireExistingComment(commentId);

        if (!comment.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }

        comment.setStatus(CommentStatus.DELETED);
        commentRepository.save(comment);
    }

    private CommentResponse toCommentResponse(Comment comment, boolean includeReplies) {
        if (comment == null) {
            return null;
        }

        List<CommentResponse> replies = includeReplies
                ? commentRepository.findByParentCommentAndStatusOrderByCreatedAtAsc(comment, CommentStatus.ACTIVE)
                .stream()
                .map(reply -> toCommentResponse(reply, true))
                .toList()
                : List.of();

        return CommentResponse.builder()
                .commentId(comment.getCommentId())
                .postId(comment.getPost() == null ? null : comment.getPost().getPostId())
                .user(toUserSummaryResponse(comment.getUser()))
                .parentCommentId(comment.getParentComment() == null ? null : comment.getParentComment().getCommentId())
                .content(comment.getContent())
                .status(comment.getStatus())
                .replies(replies)
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }

    private UserSummaryResponse toUserSummaryResponse(User user) {
        if (user == null) {
            return null;
        }

        return UserSummaryResponse.builder()
                .userId(user.getUserId())
                .userName(user.getUserName())
                .email(user.getEmail())
                .build();
    }

    private Post requirePublishedPost(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
        if (post.getStatus() != PostStatus.PUBLISHED) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }
        return post;
    }

    private Comment requireExistingComment(UUID commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));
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
}
