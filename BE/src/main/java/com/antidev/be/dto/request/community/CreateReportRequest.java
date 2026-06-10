package com.antidev.be.dto.request.community;

import com.antidev.be.constant.ReportTargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateReportRequest {

    @NotNull
    ReportTargetType targetType;

    @NotNull
    UUID targetId;

    @NotBlank
    @Size(max = 255)
    String reason;

    @Size(max = 1000)
    String description;
}
