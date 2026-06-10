package com.antidev.be.serviceImpl;

import com.antidev.be.base.PageResponse;
import com.antidev.be.constant.PostStatus;
import com.antidev.be.dto.request.community.SavePostRequest;
import com.antidev.be.dto.response.community.PostResponse;
import com.antidev.be.dto.response.community.SavedPostFolderResponse;
import com.antidev.be.dto.response.community.SavedPostResponse;
import com.antidev.be.entity.Post;
import com.antidev.be.entity.SavedPost;
import com.antidev.be.entity.SavedPostFolder;
import com.antidev.be.entity.User;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.mapper.CommunityMapper;
import com.antidev.be.repository.PostRepository;
import com.antidev.be.repository.SavedPostFolderRepository;
import com.antidev.be.repository.SavedPostRepository;
import com.antidev.be.repository.UserRepository;
import com.antidev.be.security.CustomUserDetails;
import com.antidev.be.security.SecurityUtils;
import com.antidev.be.service.SavedPostService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SavedPostServiceImpl implements SavedPostService {

    PostRepository postRepository;
    UserRepository userRepository;
    SavedPostRepository savedPostRepository;
    SavedPostFolderRepository savedPostFolderRepository;
    CommunityMapper communityMapper;

    @Override
    @Transactional
    public SavedPostResponse savePost(UUID postId, SavePostRequest request) {
        User currentUser = requireActiveCurrentUser();
        Post post = requirePublishedPost(postId);

        if (savedPostRepository.existsByPostAndUser(post, currentUser)) {
            throw new AppException(ErrorCode.ALREADY_SAVED);
        }

        SavedPostFolder folder = null;
        if (request != null && request.getFolderId() != null) {
            folder = savedPostFolderRepository.findByFolderIdAndUser(request.getFolderId(), currentUser)
                    .orElseThrow(() -> new AppException(ErrorCode.FOLDER_NOT_FOUND));
        }

        SavedPost savedPost = SavedPost.builder()
                .user(currentUser)
                .post(post)
                .folder(folder)
                .build();

        return toSavedPostResponse(savedPostRepository.save(savedPost));
    }

    @Override
    @Transactional
    public void unsavePost(UUID postId) {
        User currentUser = requireActiveCurrentUser();
        Post post = requireExistingPost(postId);

        savedPostRepository.findByPostAndUser(post, currentUser)
                .ifPresent(savedPostRepository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isPostSaved(UUID postId) {
        User currentUser = requireActiveCurrentUser();
        Post post = requireExistingPost(postId);
        return savedPostRepository.existsByPostAndUser(post, currentUser);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SavedPostResponse> getSavedPostsByFolder(UUID folderId, int page, int size) {
        User currentUser = requireActiveCurrentUser();
        SavedPostFolder folder = savedPostFolderRepository.findByFolderIdAndUser(folderId, currentUser)
                .orElseThrow(() -> new AppException(ErrorCode.FOLDER_NOT_FOUND));

        Pageable pageable = PageRequest.of(normalizePage(page), normalizeSize(size), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<SavedPost> savedPostPage = savedPostRepository.findByUserAndFolder(currentUser, folder, pageable);
        return toPageResponse(savedPostPage);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SavedPostResponse> getSavedPostsWithoutFolder(int page, int size) {
        User currentUser = requireActiveCurrentUser();
        Pageable pageable = PageRequest.of(normalizePage(page), normalizeSize(size), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<SavedPost> savedPostPage = savedPostRepository.findByUserAndFolderIsNull(currentUser, pageable);
        return toPageResponse(savedPostPage);
    }

    private SavedPostResponse toSavedPostResponse(SavedPost savedPost) {
        SavedPostResponse response = communityMapper.toSavedPostResponse(savedPost);
        if (response == null) {
            return null;
        }

        PostResponse postResponse = response.getPost();
        if (postResponse != null) {
            postResponse.setSavedByCurrentUser(true);
            postResponse.setSaveCount(savedPostRepository.countByPost(savedPost.getPost()));
        }

        SavedPostFolderResponse folderResponse = response.getFolder();
        if (folderResponse != null && savedPost.getFolder() != null) {
            folderResponse.setPostCount(savedPostRepository.countByFolder(savedPost.getFolder()));
        }

        return response;
    }

    private PageResponse<SavedPostResponse> toPageResponse(Page<SavedPost> savedPostPage) {
        List<SavedPostResponse> responses = savedPostPage.getContent().stream()
                .map(this::toSavedPostResponse)
                .toList();

        return PageResponse.<SavedPostResponse>builder()
                .currentPage(savedPostPage.getNumber() + 1)
                .totalPages(savedPostPage.getTotalPages())
                .pageSize(savedPostPage.getSize())
                .totalElements(savedPostPage.getTotalElements())
                .data(responses)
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

    private int normalizePage(int page) {
        return Math.max(page, 1) - 1;
    }

    private int normalizeSize(int size) {
        return size <= 0 ? 10 : size;
    }
}
