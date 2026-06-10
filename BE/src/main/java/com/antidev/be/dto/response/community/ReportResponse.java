package com.antidev.be.dto.response.community;

import com.antidev.be.constant.ModerationAction;
import com.antidev.be.constant.ReportStatus;
import com.antidev.be.constant.ReportTargetType;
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
public class ReportResponse {

    UUID reportId;
    UserSummaryResponse reporter;
    ReportTargetType targetType;
    UUID targetId;
    String reason;
    String description;
    ReportStatus status;
    UserSummaryResponse admin;
    ModerationAction action;
    String resolutionNote;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
