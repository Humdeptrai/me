package com.antidev.be.serviceImpl;

import com.antidev.be.constant.CommentStatus;
import com.antidev.be.constant.EmoteType;
import com.antidev.be.constant.PostStatus;
import com.antidev.be.dto.request.community.CreateCommentRequest;
import com.antidev.be.dto.request.community.UpdateCommentRequest;
import com.antidev.be.dto.response.community.AttachmentResponse;
import com.antidev.be.dto.response.community.CommentResponse;
import com.antidev.be.dto.response.community.EmoteSummaryResponse;
import com.antidev.be.dto.response.community.UserSummaryResponse;
import com.antidev.be.dto.response.media.UploadedMedia;
import com.antidev.be.entity.Comment;
import com.antidev.be.entity.CommentAttachment;
import com.antidev.be.entity.CommentEmote;
import com.antidev.be.entity.Post;
import com.antidev.be.entity.User;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.repository.CommentAttachmentRepository;
import com.antidev.be.repository.CommentEmoteRepository;
import com.antidev.be.repository.CommentRepository;
import com.antidev.be.repository.PostRepository;
import com.antidev.be.repository.UserRepository;
import com.antidev.be.security.CustomUserDetails;
import com.antidev.be.security.SecurityUtils;
import com.antidev.be.service.CommentService;
import com.antidev.be.service.NotificationService;
import com.antidev.be.service.storage.MediaStorageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CommentServiceImpl implements CommentService {

    static final int MAX_ATTACHMENTS_PER_COMMENT = 5;
    static final String COMMENT_MEDIA_FOLDER = "community/comments";

    CommentRepository commentRepository;
    PostRepository postRepository;
    UserRepository userRepository;
    CommentAttachmentRepository commentAttachmentRepository;
    CommentEmoteRepository commentEmoteRepository;
    MediaStorageService mediaStorageService;
    NotificationService notificationService;

    @Override
    @Transactional
    public CommentResponse createComment(UUID postId, CreateCommentRequest request) {
        User currentUser = requireActiveCurrentUser();
        Post post = requirePublishedPost(postId);

        if (request == null || !StringUtils.hasText(request.getContent())) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        Comment parentComment = resolveParentComment(post, request.getParentCommentId());
        Comment savedComment = saveComment(post, currentUser, parentComment, request.getContent().trim());
        notifyCommentCreated(post, savedComment, currentUser, parentComment);

        return toCommentResponse(savedComment, true, currentUser);
    }

    @Override
    @Transactional
    public CommentResponse createCommentWithMedia(UUID postId, String content, UUID parentCommentId, List<MultipartFile> files) {
        User currentUser = requireActiveCurrentUser();
        Post post = requirePublishedPost(postId);
        List<MultipartFile> normalizedFiles = normalizeFiles(files);

        if (!StringUtils.hasText(content) && normalizedFiles.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        validateCommentAttachmentLimit(0, normalizedFiles.size());

        Comment parentComment = resolveParentComment(post, parentCommentId);
        Comment savedComment = saveComment(post, currentUser, parentComment, normalizeOptionalText(content));
        saveCommentAttachments(savedComment, normalizedFiles, 0);
        notifyCommentCreated(post, savedComment, currentUser, parentComment);

        return toCommentResponse(savedComment, true, currentUser);
    }

    @Override
    @Transactional
    public CommentResponse addAttachments(UUID commentId, List<MultipartFile> files) {
        User currentUser = requireActiveCurrentUser();
        Comment comment = requireExistingComment(commentId);
        ensureCommentAuthor(comment, currentUser);
        ensureCommentCanAcceptAttachments(comment);

        List<MultipartFile> normalizedFiles = normalizeFiles(files);
        if (normalizedFiles.isEmpty()) {
            throw new AppException(ErrorCode.MEDIA_FILE_REQUIRED);
        }

        long currentCount = commentAttachmentRepository.countByComment(comment);
        validateCommentAttachmentLimit(currentCount, normalizedFiles.size());
        saveCommentAttachments(comment, normalizedFiles, (int) currentCount);
        return toCommentResponse(comment, true, currentUser);
    }

    @Override
    @Transactional
    public void deleteAttachment(UUID commentId, UUID attachmentId) {
        User currentUser = requireActiveCurrentUser();
        Comment comment = requireExistingComment(commentId);
        ensureCommentAuthor(comment, currentUser);

        CommentAttachment attachment = commentAttachmentRepository.findByAttachmentIdAndComment(attachmentId, comment)
                .orElseThrow(() -> new AppException(ErrorCode.ATTACHMENT_NOT_FOUND));
        mediaStorageService.delete(attachment.getPublicId(), resolveResourceType(attachment));
        commentAttachmentRepository.delete(attachment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByPost(UUID postId) {
        Post post = requirePublishedPost(postId);
        User currentUser = getCurrentUserOrNull();
        return commentRepository.findByPostAndParentCommentIsNullAndStatusOrderByCreatedAtAsc(post, CommentStatus.ACTIVE)
                .stream()
                .map(comment -> toCommentResponse(comment, true, currentUser))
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
        return toCommentResponse(commentRepository.save(comment), true, currentUser);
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

    private Comment saveComment(Post post, User currentUser, Comment parentComment, String content) {
        Comment comment = Comment.builder()
                .post(post)
                .user(currentUser)
                .parentComment(parentComment)
                .content(content)
                .status(CommentStatus.ACTIVE)
                .build();
        return commentRepository.save(comment);
    }

    private Comment resolveParentComment(Post post, UUID parentCommentId) {
        if (parentCommentId == null) {
            return null;
        }

        Comment parentComment = commentRepository.findById(parentCommentId)
                .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));

        if (!parentComment.getPost().getPostId().equals(post.getPostId())
                || parentComment.getStatus() != CommentStatus.ACTIVE) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        return parentComment;
    }

    private void saveCommentAttachments(Comment comment, List<MultipartFile> files, int startOrder) {
        for (int i = 0; i < files.size(); i++) {
            UploadedMedia uploadedMedia = mediaStorageService.upload(files.get(i), COMMENT_MEDIA_FOLDER, comment.getCommentId());
            CommentAttachment attachment = CommentAttachment.builder()
                    .comment(comment)
                    .attachmentType(uploadedMedia.getAttachmentType())
                    .url(uploadedMedia.getUrl())
                    .publicId(uploadedMedia.getPublicId())
                    .originalFileName(uploadedMedia.getOriginalFileName())
                    .storedFileName(uploadedMedia.getStoredFileName())
                    .contentType(uploadedMedia.getContentType())
                    .fileSize(uploadedMedia.getFileSize())
                    .sortOrder(startOrder + i)
                    .build();
            commentAttachmentRepository.save(attachment);
        }
    }

    private void notifyCommentCreated(Post post, Comment savedComment, User currentUser, Comment parentComment) {
        if (parentComment == null) {
            notificationService.notifyPostCommented(post, savedComment, currentUser);
        } else {
            notificationService.notifyCommentReplied(parentComment, savedComment, currentUser);
        }
    }

    private CommentResponse toCommentResponse(Comment comment, boolean includeReplies, User currentUser) {
        if (comment == null) {
            return null;
        }

        List<CommentResponse> replies = includeReplies
                ? commentRepository.findByParentCommentAndStatusOrderByCreatedAtAsc(comment, CommentStatus.ACTIVE)
                .stream()
                .map(reply -> toCommentResponse(reply, true, currentUser))
                .toList()
                : List.of();

        return CommentResponse.builder()
                .commentId(comment.getCommentId())
                .postId(comment.getPost() == null ? null : comment.getPost().getPostId())
                .user(toUserSummaryResponse(comment.getUser()))
                .parentCommentId(comment.getParentComment() == null ? null : comment.getParentComment().getCommentId())
                .content(comment.getContent())
                .status(comment.getStatus())
                .attachments(commentAttachmentRepository.findByCommentOrderBySortOrderAscCreatedAtAsc(comment).stream()
                        .map(this::toAttachmentResponse)
                        .toList())
                .replyCount(commentRepository.countByParentCommentAndStatus(comment, CommentStatus.ACTIVE))
                .emoteSummary(buildEmoteSummary(comment, currentUser))
                .replies(replies)
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }

    private AttachmentResponse toAttachmentResponse(CommentAttachment attachment) {
        return AttachmentResponse.builder()
                .attachmentId(attachment.getAttachmentId())
                .attachmentType(attachment.getAttachmentType())
                .url(attachment.getUrl())
                .publicId(attachment.getPublicId())
                .storedFileName(attachment.getStoredFileName())
                .originalFileName(attachment.getOriginalFileName())
                .contentType(attachment.getContentType())
                .fileSize(attachment.getFileSize())
                .sortOrder(attachment.getSortOrder())
                .createdAt(attachment.getCreatedAt())
                .build();
    }

    private EmoteSummaryResponse buildEmoteSummary(Comment comment, User currentUser) {
        Map<EmoteType, Long> counts = new EnumMap<>(EmoteType.class);
        long total = 0;
        for (EmoteType type : EmoteType.values()) {
            long count = commentEmoteRepository.countByCommentAndEmoteType(comment, type);
            counts.put(type, count);
            total += count;
        }

        EmoteType currentUserEmote = currentUser == null ? null : commentEmoteRepository.findByCommentAndUser(comment, currentUser)
                .map(CommentEmote::getEmoteType)
                .orElse(null);

        return EmoteSummaryResponse.builder()
                .counts(counts)
                .currentUserEmote(currentUserEmote)
                .total(total)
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

    private User getCurrentUserOrNull() {
        try {
            CustomUserDetails currentUserDetails = SecurityUtils.requireCurrentUser();
            return userRepository.findByUserId(currentUserDetails.getUserId());
        } catch (AppException ex) {
            return null;
        }
    }

    private void ensureCommentAuthor(Comment comment, User currentUser) {
        if (comment.getUser() == null || !comment.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
    }

    private void ensureCommentCanAcceptAttachments(Comment comment) {
        if (comment.getStatus() == CommentStatus.DELETED || comment.getStatus() == CommentStatus.HIDDEN) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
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

    private void validateCommentAttachmentLimit(long currentCount, int newCount) {
        if (currentCount + newCount > MAX_ATTACHMENTS_PER_COMMENT) {
            throw new AppException(ErrorCode.MEDIA_LIMIT_EXCEEDED);
        }
    }

    private String resolveResourceType(CommentAttachment attachment) {
        return attachment.getAttachmentType() != null && attachment.getAttachmentType().name().equals("VIDEO") ? "video" : "image";
    }

    private String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
