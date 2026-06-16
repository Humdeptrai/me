package com.antidev.be.dto.response.community;

import com.antidev.be.constant.CommentStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CommentResponse {
    UUID commentId;
    UUID postId;
    UserSummaryResponse user;
    UUID parentCommentId;
    String content;
    CommentStatus status;
    List<AttachmentResponse> attachments;
    long replyCount;
    EmoteSummaryResponse emoteSummary;
    List<CommentResponse> replies;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
