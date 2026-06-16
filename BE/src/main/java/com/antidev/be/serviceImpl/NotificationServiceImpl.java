package com.antidev.be.serviceImpl;

import com.antidev.be.base.PageResponse;
import com.antidev.be.constant.NotificationReferenceType;
import com.antidev.be.constant.NotificationType;
import com.antidev.be.dto.response.community.NotificationActorResponse;
import com.antidev.be.dto.response.community.NotificationResponse;
import com.antidev.be.entity.Comment;
import com.antidev.be.entity.Notification;
import com.antidev.be.entity.Post;
import com.antidev.be.entity.Report;
import com.antidev.be.entity.User;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.repository.NotificationRepository;
import com.antidev.be.repository.NotificationUserRepository;
import com.antidev.be.security.CustomUserDetails;
import com.antidev.be.security.SecurityUtils;
import com.antidev.be.service.NotificationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationServiceImpl implements NotificationService {

    private static final String ADMIN_ROLE = "ADMIN";
    private static final String DEFAULT_ACTOR_NAME = "Người dùng";

    NotificationRepository notificationRepository;
    NotificationUserRepository notificationUserRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getMyNotifications(int page, int size) {
        User currentUser = requireActiveCurrentUser();
        Pageable pageable = buildPageable(page, size);
        Page<Notification> notifications = notificationRepository.findByRecipientOrderByCreatedAtDesc(currentUser, pageable);
        return toPageResponse(notifications);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        User currentUser = requireActiveCurrentUser();
        return notificationRepository.countByRecipientAndReadFalse(currentUser);
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(UUID notificationId) {
        User currentUser = requireActiveCurrentUser();
        Notification notification = notificationRepository.findByNotificationIdAndRecipient(notificationId, currentUser)
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_REQUEST));

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());
            notification = notificationRepository.save(notification);
        }
        return toNotificationResponse(notification);
    }

    @Override
    @Transactional
    public void markAllAsRead() {
        User currentUser = requireActiveCurrentUser();
        List<Notification> unreadNotifications = notificationRepository.findByRecipientAndReadFalse(currentUser);
        if (unreadNotifications.isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        unreadNotifications.forEach(notification -> {
            notification.setRead(true);
            notification.setReadAt(now);
        });
        notificationRepository.saveAll(unreadNotifications);
    }

    @Override
    @Transactional
    public void notifyPostCommented(Post post, Comment comment, User actor) {
        if (post == null || comment == null) {
            return;
        }

        String actorName = getDisplayName(actor);
        createNotification(
                post.getAuthor(),
                actor,
                NotificationType.POST_COMMENTED,
                NotificationReferenceType.POST,
                post.getPostId(),
                post.getPostId(),
                comment.getCommentId(),
                null,
                actorName + " đã bình luận về bài viết của bạn",
                preview(comment.getContent())
        );
    }

    @Override
    @Transactional
    public void notifyPostEmoted(Post post, User actor) {
        if (post == null) {
            return;
        }

        String actorName = getDisplayName(actor);
        createNotification(
                post.getAuthor(),
                actor,
                NotificationType.POST_EMOTED,
                NotificationReferenceType.POST,
                post.getPostId(),
                post.getPostId(),
                null,
                null,
                actorName + " đã bày tỏ cảm xúc về bài viết của bạn",
                preview(post.getContent())
        );
    }

    @Override
    @Transactional
    public void notifyCommentReplied(Comment parentComment, Comment replyComment, User actor) {
        if (parentComment == null || replyComment == null) {
            return;
        }

        Post post = replyComment.getPost();
        UUID postId = post == null ? null : post.getPostId();
        String actorName = getDisplayName(actor);

        createNotification(
                parentComment.getUser(),
                actor,
                NotificationType.COMMENT_REPLIED,
                NotificationReferenceType.COMMENT,
                replyComment.getCommentId(),
                postId,
                replyComment.getCommentId(),
                parentComment.getCommentId(),
                actorName + " đã trả lời bình luận của bạn",
                preview(replyComment.getContent())
        );

        if (post != null && post.getAuthor() != null
                && !sameUser(post.getAuthor(), actor)
                && !sameUser(post.getAuthor(), parentComment.getUser())) {
            createNotification(
                    post.getAuthor(),
                    actor,
                    NotificationType.COMMENT_REPLIED,
                    NotificationReferenceType.COMMENT,
                    replyComment.getCommentId(),
                    postId,
                    replyComment.getCommentId(),
                    parentComment.getCommentId(),
                    actorName + " đã trả lời một bình luận trong bài viết của bạn",
                    preview(replyComment.getContent())
            );
        }
    }

    @Override
    @Transactional
    public void notifyCommentEmoted(Comment comment, User actor) {
        if (comment == null) {
            return;
        }

        Post post = comment.getPost();
        String actorName = getDisplayName(actor);
        createNotification(
                comment.getUser(),
                actor,
                NotificationType.COMMENT_EMOTED,
                NotificationReferenceType.COMMENT,
                comment.getCommentId(),
                post == null ? null : post.getPostId(),
                comment.getCommentId(),
                comment.getParentComment() == null ? null : comment.getParentComment().getCommentId(),
                actorName + " đã bày tỏ cảm xúc về bình luận của bạn",
                preview(comment.getContent())
        );
    }

    @Override
    @Transactional
    public void notifyReportCreated(Report report, User actor) {
        if (report == null) {
            return;
        }

        List<User> admins = notificationUserRepository.findByRole_RoleNameIgnoreCaseAndActiveTrue(ADMIN_ROLE);
        for (User admin : admins) {
            createNotification(
                    admin,
                    actor,
                    NotificationType.REPORT_CREATED,
                    NotificationReferenceType.REPORT,
                    report.getReportId(),
                    null,
                    null,
                    null,
                    "Có báo cáo mới cần xử lý",
                    null
            );
        }
    }

    @Override
    @Transactional
    public void notifyReportResolved(Report report, User admin) {
        if (report == null) {
            return;
        }

        createNotification(
                report.getReporter(),
                admin,
                NotificationType.REPORT_RESOLVED,
                NotificationReferenceType.REPORT,
                report.getReportId(),
                null,
                null,
                null,
                "Báo cáo của bạn đã được xử lý",
                null
        );
    }

    @Override
    @Transactional
    public void notifyReportRejected(Report report, User admin) {
        if (report == null) {
            return;
        }

        createNotification(
                report.getReporter(),
                admin,
                NotificationType.REPORT_REJECTED,
                NotificationReferenceType.REPORT,
                report.getReportId(),
                null,
                null,
                null,
                "Báo cáo của bạn đã bị từ chối",
                null
        );
    }

    private void createNotification(
            User recipient,
            User actor,
            NotificationType type,
            NotificationReferenceType referenceType,
            UUID referenceId,
            UUID postId,
            UUID commentId,
            UUID parentCommentId,
            String title,
            String content
    ) {
        if (recipient == null || type == null || referenceType == null || referenceId == null || !StringUtils.hasText(title)) {
            return;
        }
        if (sameUser(recipient, actor)) {
            return;
        }

        Notification notification = Notification.builder()
                .recipient(recipient)
                .actor(actor)
                .type(type)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .postId(postId)
                .commentId(commentId)
                .parentCommentId(parentCommentId)
                .title(title.trim())
                .content(normalizeOptionalText(content))
                .read(false)
                .build();

        notificationRepository.save(notification);
    }

    private PageResponse<NotificationResponse> toPageResponse(Page<Notification> notificationPage) {
        List<NotificationResponse> responses = notificationPage.getContent().stream()
                .map(this::toNotificationResponse)
                .toList();

        return PageResponse.<NotificationResponse>builder()
                .currentPage(notificationPage.getNumber() + 1)
                .totalPages(notificationPage.getTotalPages())
                .pageSize(notificationPage.getSize())
                .totalElements(notificationPage.getTotalElements())
                .data(responses)
                .build();
    }

    private NotificationResponse toNotificationResponse(Notification notification) {
        if (notification == null) {
            return null;
        }

        return NotificationResponse.builder()
                .notificationId(notification.getNotificationId())
                .type(notification.getType())
                .referenceType(notification.getReferenceType())
                .referenceId(notification.getReferenceId())
                .postId(notification.getPostId())
                .commentId(notification.getCommentId())
                .parentCommentId(notification.getParentCommentId())
                .actor(toActorResponse(notification.getActor()))
                .recipient(toActorResponse(notification.getRecipient()))
                .title(notification.getTitle())
                .content(notification.getContent())
                .read(notification.isRead())
                .readAt(notification.getReadAt())
                .createdAt(notification.getCreatedAt())
                .build();
    }

    private NotificationActorResponse toActorResponse(User actor) {
        if (actor == null) {
            return null;
        }

        return NotificationActorResponse.builder()
                .userId(actor.getUserId())
                .userName(getDisplayName(actor))
                .build();
    }

    private String getDisplayName(User user) {
        if (user == null || !StringUtils.hasText(user.getUserName())) {
            return DEFAULT_ACTOR_NAME;
        }
        return user.getUserName().trim();
    }

    private boolean sameUser(User first, User second) {
        return first != null && second != null
                && first.getUserId() != null
                && first.getUserId().equals(second.getUserId());
    }

    private User requireActiveCurrentUser() {
        CustomUserDetails currentUserDetails = SecurityUtils.requireCurrentUser();
        User currentUser = notificationUserRepository.findByUserId(currentUserDetails.getUserId());

        if (currentUser == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        if (!currentUser.isActive()) {
            throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
        }
        return currentUser;
    }

    private Pageable buildPageable(int page, int size) {
        return PageRequest.of(normalizePage(page), normalizeSize(size), Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private int normalizePage(int page) {
        return Math.max(page, 1) - 1;
    }

    private int normalizeSize(int size) {
        return size <= 0 ? 10 : size;
    }

    private String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String preview(String value) {
        String normalized = normalizeOptionalText(value);
        if (normalized == null) {
            return null;
        }
        return normalized.length() <= 180 ? normalized : normalized.substring(0, 180) + "...";
    }
}
