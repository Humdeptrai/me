package com.antidev.be.serviceImpl;

import com.antidev.be.constant.EmoteType;
import com.antidev.be.constant.PostStatus;
import com.antidev.be.dto.request.community.AddEmoteRequest;
import com.antidev.be.dto.response.community.EmoteSummaryResponse;
import com.antidev.be.entity.Post;
import com.antidev.be.entity.PostEmote;
import com.antidev.be.entity.User;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.repository.PostEmoteRepository;
import com.antidev.be.repository.PostRepository;
import com.antidev.be.repository.UserRepository;
import com.antidev.be.security.CustomUserDetails;
import com.antidev.be.security.SecurityUtils;
import com.antidev.be.service.NotificationService;
import com.antidev.be.service.PostEmoteService;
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
public class PostEmoteServiceImpl implements PostEmoteService {

    PostRepository postRepository;
    UserRepository userRepository;
    PostEmoteRepository postEmoteRepository;
    NotificationService notificationService;

    @Override
    @Transactional
    public EmoteSummaryResponse addEmote(UUID postId, AddEmoteRequest request) {
        User currentUser = requireActiveCurrentUser();
        Post post = requirePublishedPost(postId);

        if (request.getEmoteType() == null) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        Optional<PostEmote> existingEmote = postEmoteRepository.findByPostAndUser(post, currentUser);
        boolean isNewEmote = existingEmote.isEmpty();

        PostEmote emote = existingEmote.orElse(PostEmote.builder()
                .post(post)
                .user(currentUser)
                .build());

        emote.setEmoteType(request.getEmoteType());
        postEmoteRepository.save(emote);

        if (isNewEmote) {
            notificationService.notifyPostEmoted(post, currentUser);
        }

        return buildEmoteSummary(post, currentUser);
    }

    @Override
    @Transactional
    public void removeEmote(UUID postId) {
        User currentUser = requireActiveCurrentUser();
        Post post = requireExistingPost(postId);

        postEmoteRepository.findByPostAndUser(post, currentUser)
                .ifPresent(postEmoteRepository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public EmoteSummaryResponse getEmoteSummary(UUID postId) {
        Post post = requireExistingPost(postId);
        User currentUser = getCurrentUserOrNull();
        return buildEmoteSummary(post, currentUser);
    }

    private EmoteSummaryResponse buildEmoteSummary(Post post, User currentUser) {
        Map<EmoteType, Long> counts = new EnumMap<>(EmoteType.class);
        long total = 0;

        for (EmoteType type : EmoteType.values()) {
            long count = postEmoteRepository.countByPostAndEmoteType(post, type);
            counts.put(type, count);
            total += count;
        }

        EmoteType currentUserEmote = null;
        if (currentUser != null) {
            currentUserEmote = postEmoteRepository.findByPostAndUser(post, currentUser)
                    .map(PostEmote::getEmoteType)
                    .orElse(null);
        }

        return EmoteSummaryResponse.builder()
                .counts(counts)
                .currentUserEmote(currentUserEmote)
                .total(total)
                .build();
    }

    private Post requirePublishedPost(UUID postId) {
        Post post = requireExistingPost(postId);
        if (post.getStatus() != PostStatus.PUBLISHED) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        return post;
    }

    private Post requireExistingPost(UUID postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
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
