package com.antidev.be.serviceImpl;

import com.antidev.be.constant.CommentStatus;
import com.antidev.be.constant.PostStatus;
import com.antidev.be.dto.response.community.CommentResponse;
import com.antidev.be.dto.response.community.PostResponse;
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
import com.antidev.be.service.ModerationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ModerationServiceImpl implements ModerationService {

    PostRepository postRepository;
    CommentRepository commentRepository;
    UserRepository userRepository;
    CommunityMapper communityMapper;

    @Override
    @Transactional
    public PostResponse hidePost(UUID postId) {
        requireActiveAdmin();
        Post post = getPost(postId);
        post.setStatus(PostStatus.HIDDEN);
        return communityMapper.toPostResponse(postRepository.save(post));
    }

    @Override
    @Transactional
    public void deletePostByAdmin(UUID postId) {
        requireActiveAdmin();
        Post post = getPost(postId);
        post.setStatus(PostStatus.DELETED);
        postRepository.save(post);
    }

    @Override
    @Transactional
    public CommentResponse hideComment(UUID commentId) {
        requireActiveAdmin();
        Comment comment = getComment(commentId);
        comment.setStatus(CommentStatus.HIDDEN);
        return communityMapper.toCommentResponse(commentRepository.save(comment));
    }

    @Override
    @Transactional
    public void deleteCommentByAdmin(UUID commentId) {
        requireActiveAdmin();
        Comment comment = getComment(commentId);
        comment.setStatus(CommentStatus.DELETED);
        commentRepository.save(comment);
    }

    private Post getPost(UUID postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
    }

    private Comment getComment(UUID commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));
    }

    private User requireActiveAdmin() {
        CustomUserDetails currentUserDetails = SecurityUtils.requireCurrentUser();
        User currentUser = userRepository.findByUserId(currentUserDetails.getUserId());

        if (currentUser == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        if (!currentUser.isActive()) {
            throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
        }
        if (currentUser.getRole() == null
                || !"ADMIN".equalsIgnoreCase(currentUser.getRole().getRoleName())) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
        return currentUser;
    }
}
