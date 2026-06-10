package com.antidev.be.dto.response.community;

import com.antidev.be.constant.EmoteType;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmoteSummaryResponse {
    Map<EmoteType, Long> counts;
    EmoteType currentUserEmote;
    long total;
}

