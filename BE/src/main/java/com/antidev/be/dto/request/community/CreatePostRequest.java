package com.antidev.be.dto.request.community;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreatePostRequest {
    @Size(max = 255, message = "TITLE_MAX_LENGTH")
    String title;

    @NotBlank(message = "CONTENT_REQUIRED")
    @Size(max = 5000, message = "CONTENT_MAX_LENGTH")
    String content;

    UUID categoryId;
}

