package com.antidev.be.dto.request.community;

import com.antidev.be.constant.ModerationAction;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ResolveReportRequest {

    @NotNull
    ModerationAction action;

    @Size(max = 1000)
    String resolutionNote;
}
