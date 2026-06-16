package com.antidev.be.service;

import com.antidev.be.base.PageResponse;
import com.antidev.be.dto.response.community.NotificationResponse;
import com.antidev.be.entity.Comment;
import com.antidev.be.entity.Post;
import com.antidev.be.entity.Report;
import com.antidev.be.entity.User;

import java.util.UUID;

public interface NotificationService {

    PageResponse<NotificationResponse> getMyNotifications(int page, int size);

    long getUnreadCount();

    NotificationResponse markAsRead(UUID notificationId);

    void markAllAsRead();

    void notifyPostCommented(Post post, Comment comment, User actor);

    void notifyPostEmoted(Post post, User actor);

    void notifyCommentReplied(Comment parentComment, Comment replyComment, User actor);

    void notifyCommentEmoted(Comment comment, User actor);

    void notifyReportCreated(Report report, User actor);

    void notifyReportResolved(Report report, User admin);

    void notifyReportRejected(Report report, User admin);
}
