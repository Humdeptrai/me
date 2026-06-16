package com.antidev.be.serviceImpl;

import com.antidev.be.constant.CommentStatus;
import com.antidev.be.constant.EmoteType;
import com.antidev.be.dto.request.community.AddEmoteRequest;
import com.antidev.be.dto.response.community.EmoteSummaryResponse;
import com.antidev.be.entity.Comment;
import com.antidev.be.entity.CommentEmote;
import com.antidev.be.entity.User;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.repository.CommentEmoteRepository;
import com.antidev.be.repository.CommentRepository;
import com.antidev.be.repository.UserRepository;
import com.antidev.be.security.CustomUserDetails;
import com.antidev.be.security.SecurityUtils;
import com.antidev.be.service.CommentEmoteService;
import com.antidev.be.service.NotificationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CommentEmoteServiceImpl implements CommentEmoteService {

    CommentRepository commentRepository;
    UserRepository userRepository;
    CommentEmoteRepository commentEmoteRepository;
    NotificationService notificationService;

    @Override
    @Transactional
    public EmoteSummaryResponse addEmote(UUID commentId, AddEmoteRequest request) {
        User currentUser = requireActiveCurrentUser();
        Comment comment = requireActiveComment(commentId);

        if (request == null || request.getEmoteType() == null) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        Optional<CommentEmote> existingEmote = commentEmoteRepository.findByCommentAndUser(comment, currentUser);
        boolean isNewEmote = existingEmote.isEmpty();
        CommentEmote emote = existingEmote.orElse(CommentEmote.builder()
                .comment(comment)
                .user(currentUser)
                .build());

        emote.setEmoteType(request.getEmoteType());
        commentEmoteRepository.save(emote);

        if (isNewEmote) {
            notificationService.notifyCommentEmoted(comment, currentUser);
        }

        return buildEmoteSummary(comment, currentUser);
    }

    @Override
    @Transactional
    public void removeEmote(UUID commentId) {
        User currentUser = requireActiveCurrentUser();
        Comment comment = requireExistingComment(commentId);
        commentEmoteRepository.findByCommentAndUser(comment, currentUser)
                .ifPresent(commentEmoteRepository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public EmoteSummaryResponse getEmoteSummary(UUID commentId) {
        Comment comment = requireExistingComment(commentId);
        User currentUser = getCurrentUserOrNull();
        return buildEmoteSummary(comment, currentUser);
    }

    private EmoteSummaryResponse buildEmoteSummary(Comment comment, User currentUser) {
        Map<EmoteType, Long> counts = new EnumMap<>(EmoteType.class);
        long total = 0;

        for (EmoteType type : EmoteType.values()) {
            long count = commentEmoteRepository.countByCommentAndEmoteType(comment, type);
            counts.put(type, count);
            total += count;
        }

        EmoteType currentUserEmote = null;
        if (currentUser != null) {
            currentUserEmote = commentEmoteRepository.findByCommentAndUser(comment, currentUser)
                    .map(CommentEmote::getEmoteType)
                    .orElse(null);
        }

        return EmoteSummaryResponse.builder()
                .counts(counts)
                .currentUserEmote(currentUserEmote)
                .total(total)
                .build();
    }

    private Comment requireActiveComment(UUID commentId) {
        Comment comment = requireExistingComment(commentId);
        if (comment.getStatus() == CommentStatus.DELETED || comment.getStatus() == CommentStatus.HIDDEN) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        return comment;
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

    private User getCurrentUserOrNull() {
        try {
            CustomUserDetails currentUserDetails = SecurityUtils.requireCurrentUser();
            return userRepository.findByUserId(currentUserDetails.getUserId());
        } catch (AppException ex) {
            return null;
        }
    }
}
