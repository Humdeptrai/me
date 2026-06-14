package com.antidev.be.dto.response.community;

import com.antidev.be.constant.PostStatus;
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
public class PostResponse {
    UUID postId;
    UserSummaryResponse author;
    String title;
    String content;
    PostStatus status;
    CategoryResponse category;
    EmoteSummaryResponse emoteSummary;
    long commentCount;
    long saveCount;
    boolean savedByCurrentUser;
    List<PostAttachmentResponse> attachments;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}

