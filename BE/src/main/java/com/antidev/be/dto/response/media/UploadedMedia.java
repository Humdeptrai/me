package com.antidev.be.dto.response.media;

import com.antidev.be.constant.AttachmentType;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UploadedMedia {
    String url;
    String publicId;
    String originalFileName;
    String storedFileName;
    String contentType;
    long fileSize;
    AttachmentType attachmentType;
    String resourceType;
}
