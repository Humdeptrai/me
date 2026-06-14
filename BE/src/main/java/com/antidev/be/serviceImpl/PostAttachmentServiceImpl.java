package com.antidev.be.serviceImpl;

import com.antidev.be.constant.PostAttachmentType;
import com.antidev.be.constant.PostStatus;
import com.antidev.be.dto.response.community.PostAttachmentResponse;
import com.antidev.be.dto.response.community.PostResponse;
import com.antidev.be.dto.response.community.StoredFile;
import com.antidev.be.entity.Category;
import com.antidev.be.entity.Post;
import com.antidev.be.entity.PostAttachment;
import com.antidev.be.entity.User;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.mapper.CommunityMapper;
import com.antidev.be.properties.CommunityMediaProperties;
import com.antidev.be.repository.CategoryRepository;
import com.antidev.be.repository.PostAttachmentRepository;
import com.antidev.be.repository.PostRepository;
import com.antidev.be.repository.UserRepository;
import com.antidev.be.security.CustomUserDetails;
import com.antidev.be.security.SecurityUtils;
import com.antidev.be.service.FileStorageService;
import com.antidev.be.service.PostAttachmentService;
import com.antidev.be.service.PostService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostAttachmentServiceImpl implements PostAttachmentService {

    PostRepository postRepository;
    CategoryRepository categoryRepository;
    UserRepository userRepository;
    PostAttachmentRepository postAttachmentRepository;
    CommunityMapper communityMapper;
    CommunityMediaProperties mediaProperties;
    FileStorageService fileStorageService;
    PostService postService;

    @Override
    @Transactional
    public PostResponse createPostWithMedia(String title, String content, UUID categoryId, List<MultipartFile> files) {
        User currentUser = requireActiveCurrentUser();
        List<MultipartFile> validFiles = normalizeFiles(files);
        String normalizedTitle = normalizeOptionalText(title);
        String normalizedContent = normalizeOptionalText(content);

        if (!StringUtils.hasText(normalizedTitle) && !StringUtils.hasText(normalizedContent) && validFiles.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        validateFiles(validFiles, 0);

        Category category = resolveCategory(categoryId);
        Post post = Post.builder()
                .author(currentUser)
                .title(normalizedTitle)
                .content(normalizedContent == null ? "" : normalizedContent)
                .category(category)
                .status(PostStatus.PUBLISHED)
                .build();

        Post savedPost = postRepository.save(post);
        List<String> storedFileNames = new ArrayList<>();
        try {
            saveAttachmentEntities(savedPost, currentUser, validFiles, storedFileNames);
        } catch (RuntimeException ex) {
            storedFileNames.forEach(fileStorageService::delete);
            throw ex;
        }

        return postService.getPostById(savedPost.getPostId());
    }

    @Override
    @Transactional
    public List<PostAttachmentResponse> uploadAttachments(UUID postId, List<MultipartFile> files) {
        User currentUser = requireActiveCurrentUser();
        Post post = getPost(postId);
        ensureAuthor(post, currentUser);
        ensurePostAcceptsMedia(post);

        List<MultipartFile> validFiles = normalizeFiles(files);
        if (validFiles.isEmpty()) {
            throw new AppException(ErrorCode.FILE_REQUIRED);
        }

        long existingCount = postAttachmentRepository.countByPost(post);
        validateFiles(validFiles, existingCount);

        List<String> storedFileNames = new ArrayList<>();
        try {
            saveAttachmentEntities(post, currentUser, validFiles, storedFileNames);
        } catch (RuntimeException ex) {
            storedFileNames.forEach(fileStorageService::delete);
            throw ex;
        }

        return getAttachments(postId);
    }

    @Override
    @Transactional
    public void deleteAttachment(UUID postId, UUID attachmentId) {
        User currentUser = requireActiveCurrentUser();
        Post post = getPost(postId);
        ensureAuthor(post, currentUser);

        PostAttachment attachment = postAttachmentRepository.findByAttachmentIdAndPost(attachmentId, post)
                .orElseThrow(() -> new AppException(ErrorCode.ATTACHMENT_NOT_FOUND));
        postAttachmentRepository.delete(attachment);
        fileStorageService.delete(attachment.getStoredFileName());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostAttachmentResponse> getAttachments(UUID postId) {
        Post post = getPost(postId);
        if (post.getStatus() == PostStatus.DELETED || post.getStatus() == PostStatus.HIDDEN) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }
        return postAttachmentRepository.findByPostOrderBySortOrderAscCreatedAtAsc(post).stream()
                .map(communityMapper::toPostAttachmentResponse)
                .toList();
    }

    private void saveAttachmentEntities(Post post, User currentUser, List<MultipartFile> files, List<String> storedFileNames) {
        int existingCount = (int) postAttachmentRepository.countByPost(post);
        int index = 0;
        for (MultipartFile file : files) {
            PostAttachmentType attachmentType = resolveAttachmentType(file);
            StoredFile storedFile = fileStorageService.storePostMedia(file);
            storedFileNames.add(storedFile.getStoredFileName());

            PostAttachment attachment = PostAttachment.builder()
                    .post(post)
                    .uploader(currentUser)
                    .attachmentType(attachmentType)
                    .fileUrl(storedFile.getFileUrl())
                    .storedFileName(storedFile.getStoredFileName())
                    .originalFileName(storedFile.getOriginalFileName())
                    .contentType(storedFile.getContentType())
                    .fileSize(storedFile.getFileSize())
                    .sortOrder(existingCount + index)
                    .build();
            postAttachmentRepository.save(attachment);
            index++;
        }
    }

    private void validateFiles(List<MultipartFile> files, long existingCount) {
        if (existingCount + files.size() > mediaProperties.getMaxFilesPerPost()) {
            throw new AppException(ErrorCode.MEDIA_LIMIT_EXCEEDED);
        }

        for (MultipartFile file : files) {
            validateFile(file);
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new AppException(ErrorCode.FILE_REQUIRED);
        }

        PostAttachmentType type = resolveAttachmentType(file);
        long maxBytes = (type == PostAttachmentType.IMAGE ? mediaProperties.getImageMaxSizeMb() : mediaProperties.getVideoMaxSizeMb()) * 1024L * 1024L;
        if (file.getSize() > maxBytes) {
            throw new AppException(ErrorCode.FILE_TOO_LARGE);
        }

        validateExtensionMatchesType(file, type);
    }

    private PostAttachmentType resolveAttachmentType(MultipartFile file) {
        String contentType = file.getContentType();
        if (!StringUtils.hasText(contentType)) {
            throw new AppException(ErrorCode.FILE_TYPE_NOT_ALLOWED);
        }

        String normalized = contentType.toLowerCase(Locale.ROOT);
        if (mediaProperties.getAllowedImageTypes().stream().anyMatch(allowed -> allowed.equalsIgnoreCase(normalized))) {
            return PostAttachmentType.IMAGE;
        }
        if (mediaProperties.getAllowedVideoTypes().stream().anyMatch(allowed -> allowed.equalsIgnoreCase(normalized))) {
            return PostAttachmentType.VIDEO;
        }
        throw new AppException(ErrorCode.FILE_TYPE_NOT_ALLOWED);
    }

    private void validateExtensionMatchesType(MultipartFile file, PostAttachmentType type) {
        String originalFilename = file.getOriginalFilename();
        if (!StringUtils.hasText(originalFilename)) {
            throw new AppException(ErrorCode.INVALID_FILE_NAME);
        }

        String lowerName = originalFilename.toLowerCase(Locale.ROOT);
        boolean valid = type == PostAttachmentType.IMAGE
                ? (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png") || lowerName.endsWith(".webp"))
                : (lowerName.endsWith(".mp4") || lowerName.endsWith(".webm") || lowerName.endsWith(".mov"));
        if (!valid) {
            throw new AppException(ErrorCode.FILE_TYPE_NOT_ALLOWED);
        }
    }

    private List<MultipartFile> normalizeFiles(List<MultipartFile> files) {
        if (files == null) {
            return List.of();
        }
        return files.stream()
                .filter(file -> file != null && !file.isEmpty())
                .toList();
    }

    private Post getPost(UUID postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
    }

    private void ensureAuthor(Post post, User user) {
        if (post.getAuthor() == null || !post.getAuthor().getUserId().equals(user.getUserId())) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
    }

    private void ensurePostAcceptsMedia(Post post) {
        if (post.getStatus() == PostStatus.DELETED || post.getStatus() == PostStatus.HIDDEN) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }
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

    private Category resolveCategory(UUID categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
    }

    private String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
