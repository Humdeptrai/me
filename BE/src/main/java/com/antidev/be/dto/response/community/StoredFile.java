package com.antidev.be.dto.response.community;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StoredFile {
    String storedFileName;
    String fileUrl;
    String originalFileName;
    String contentType;
    Long fileSize;
}
