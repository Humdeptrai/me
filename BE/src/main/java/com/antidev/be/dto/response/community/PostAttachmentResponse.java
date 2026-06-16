package com.antidev.be.dto.response.community;

import com.antidev.be.constant.AttachmentType;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PostAttachmentResponse {
    UUID attachmentId;
    AttachmentType attachmentType;
    String url;
    String fileUrl;
    String publicId;
    String storedFileName;
    String originalFileName;
    String contentType;
    Long fileSize;
    Integer sortOrder;
    UserSummaryResponse uploader;
    LocalDateTime createdAt;
}
