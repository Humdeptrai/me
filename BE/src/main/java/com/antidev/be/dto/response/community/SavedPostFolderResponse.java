package com.antidev.be.dto.response.community;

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
public class SavedPostFolderResponse {
    UUID folderId;
    String name;
    long postCount;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}

