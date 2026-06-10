package com.antidev.be.dto.response.community;

import com.antidev.be.constant.NotificationReferenceType;
import com.antidev.be.constant.NotificationType;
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
public class NotificationResponse {

    UUID notificationId;
    NotificationType type;
    NotificationReferenceType referenceType;
    UUID referenceId;
    NotificationActorResponse actor;
    String title;
    String content;
    boolean read;
    LocalDateTime readAt;
    LocalDateTime createdAt;
}
