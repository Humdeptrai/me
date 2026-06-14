package com.antidev.be.serviceImpl;

import com.antidev.be.base.PageResponse;
import com.antidev.be.constant.EmoteType;
import com.antidev.be.constant.PostStatus;
import com.antidev.be.dto.request.community.CreatePostRequest;
import com.antidev.be.dto.request.community.UpdatePostRequest;
import com.antidev.be.dto.response.community.EmoteSummaryResponse;
import com.antidev.be.dto.response.community.PostResponse;
import com.antidev.be.entity.Category;
import com.antidev.be.entity.Post;
import com.antidev.be.entity.User;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.mapper.CommunityMapper;
import com.antidev.be.repository.CategoryRepository;
import com.antidev.be.repository.CommentRepository;
import com.antidev.be.repository.PostAttachmentRepository;
import com.antidev.be.repository.PostEmoteRepository;
import com.antidev.be.repository.PostRepository;
import com.antidev.be.repository.SavedPostRepository;
import com.antidev.be.repository.UserRepository;
import com.antidev.be.security.CustomUserDetails;
import com.antidev.be.security.SecurityUtils;
import com.antidev.be.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final PostEmoteRepository postEmoteRepository;
    private final PostAttachmentRepository postAttachmentRepository;
    private final SavedPostRepository savedPostRepository;
    private final CommunityMapper communityMapper;

    @Override
    @Transactional
    public PostResponse createPost(CreatePostRequest request) {
        CustomUserDetails currentUserDetails = SecurityUtils.requireCurrentUser();
        User currentUser = userRepository.findByUserId(currentUserDetails.getUserId());
        if (currentUser == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        ensureActive(currentUser);

        Category category = resolveCategory(request.getCategoryId());
        Post post = Post.builder()
                .author(currentUser)
                .title(request.getTitle())
                .content(request.getContent())
                .category(category)
                .status(PostStatus.PUBLISHED)
                .build();

        Post saved = postRepository.save(post);
        return enrichPostResponse(saved, currentUserDetails.getUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public PostResponse getPostById(UUID postId) {
        Post post = postRepository.findById(postId).orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
        User currentUser = getCurrentUserOrNull();
        if (!canViewPost(post, currentUser)) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }
        return enrichPostResponse(post, currentUser != null ? currentUser.getUserId() : null);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PostResponse> getAllPublishedPosts(int page, int size) {
        Pageable pageable = PageRequest.of(normalizePage(page), normalizeSize(size), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Post> postPage = postRepository.findPublishedPosts(pageable);
        return toPageResponse(postPage, null);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PostResponse> searchPosts(String keyword, int page, int size) {
        if (!StringUtils.hasText(keyword)) {
            return getAllPublishedPosts(page, size);
        }
        Pageable pageable = PageRequest.of(normalizePage(page), normalizeSize(size), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Post> postPage = postRepository.searchPublicPosts(keyword.trim(), pageable);
        return toPageResponse(postPage, null);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PostResponse> getPostsByCategory(UUID categoryId, int page, int size) {
        Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
        Pageable pageable = PageRequest.of(normalizePage(page), normalizeSize(size), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Post> postPage = postRepository.findPublishedPostsByCategoryId(category.getCategoryId(), pageable);
        return toPageResponse(postPage, null);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PostResponse> getUserPosts(UUID userId, int page, int size) {
        User user = userRepository.findByUserId(userId);
        if (user == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        Pageable pageable = PageRequest.of(normalizePage(page), normalizeSize(size), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Post> postPage = postRepository.findPublishedPostsByAuthor(user, pageable);
        return toPageResponse(postPage, getCurrentUserIdOrNull());
    }

    @Override
    @Transactional
    public PostResponse updatePost(UUID postId, UpdatePostRequest request) {
        CustomUserDetails currentUserDetails = SecurityUtils.requireCurrentUser();
        User currentUser = userRepository.findByUserId(currentUserDetails.getUserId());
        if (currentUser == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        ensureActive(currentUser);

        Post post = postRepository.findById(postId).orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
        if (!post.getAuthor().getUserId().equals(currentUser.getUserId())) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
        if (post.getStatus() == PostStatus.DELETED) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }

        if (request.getTitle() != null) {
            post.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            post.setContent(request.getContent());
        }
        if (request.getCategoryId() != null) {
            post.setCategory(resolveCategory(request.getCategoryId()));
        }

        Post saved = postRepository.save(post);
        return enrichPostResponse(saved, currentUser.getUserId());
    }

    @Override
    @Transactional
    public void deletePost(UUID postId) {
        CustomUserDetails currentUserDetails = SecurityUtils.requireCurrentUser();
        User currentUser = userRepository.findByUserId(currentUserDetails.getUserId());
        if (currentUser == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        ensureActive(currentUser);

        Post post = postRepository.findById(postId).orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
        if (!post.getAuthor().getUserId().equals(currentUser.getUserId())) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
        post.setStatus(PostStatus.DELETED);
        postRepository.save(post);
    }

    private PostResponse enrichPostResponse(Post post, UUID currentUserId) {
        PostResponse response = communityMapper.toPostResponse(post);
        if (response == null) {
            return null;
        }

        long commentCount = commentRepository.countByPost(post);
        long saveCount = savedPostRepository.countByPost(post);
        Map<EmoteType, Long> counts = new EnumMap<>(EmoteType.class);
        for (EmoteType type : EmoteType.values()) {
            counts.put(type, postEmoteRepository.countByPostAndEmoteType(post, type));
        }

        response.setCommentCount(commentCount);
        response.setSaveCount(saveCount);
        response.setSavedByCurrentUser(currentUserId != null && savedPostRepository.existsByPostAndUser(post, new User().builder().userId(currentUserId).build()));
        response.setAttachments(communityMapper.toPostAttachmentResponseList(postAttachmentRepository.findByPostOrderBySortOrderAscCreatedAtAsc(post)));
        response.setEmoteSummary(EmoteSummaryResponse.builder()
                .counts(counts)
                .currentUserEmote(null)
                .total(postEmoteRepository.countByPost(post))
                .build());
        return response;
    }

    private PageResponse<PostResponse> toPageResponse(Page<Post> postPage, UUID currentUserId) {
        List<PostResponse> responses = postPage.getContent().stream()
                .map(post -> enrichPostResponse(post, currentUserId))
                .toList();
        return PageResponse.<PostResponse>builder()
                .currentPage(postPage.getNumber() + 1)
                .totalPages(postPage.getTotalPages())
                .pageSize(postPage.getSize())
                .totalElements(postPage.getTotalElements())
                .data(responses)
                .build();
    }

    private Category resolveCategory(UUID categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository.findById(categoryId).orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
    }

    private void ensureActive(User user) {
        if (!user.isActive()) {
            throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
        }
    }

    private boolean canViewPost(Post post, User currentUser) {
        if (post.getStatus() == PostStatus.PUBLISHED) {
            return true;
        }
        if (currentUser == null) {
            return false;
        }
        boolean isAuthor = post.getAuthor() != null && post.getAuthor().getUserId().equals(currentUser.getUserId());
        boolean isAdmin = currentUser.getRole() != null && "ADMIN".equalsIgnoreCase(currentUser.getRole().getRoleName());
        return isAuthor || isAdmin;
    }

    private User getCurrentUserOrNull() {
        try {
            CustomUserDetails details = SecurityUtils.requireCurrentUser();
            return userRepository.findByUserId(details.getUserId());
        } catch (AppException ex) {
            return null;
        }
    }

    private UUID getCurrentUserIdOrNull() {
        User currentUser = getCurrentUserOrNull();
        return currentUser != null ? currentUser.getUserId() : null;
    }

    private int normalizePage(int page) {
        return Math.max(page, 1) - 1;
    }

    private int normalizeSize(int size) {
        return size <= 0 ? 10 : size;
    }
}

