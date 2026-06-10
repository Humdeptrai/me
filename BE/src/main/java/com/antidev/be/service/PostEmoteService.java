package com.antidev.be.service;

import com.antidev.be.dto.request.community.AddEmoteRequest;
import com.antidev.be.dto.response.community.EmoteSummaryResponse;

import java.util.UUID;

public interface PostEmoteService {

    EmoteSummaryResponse addEmote(UUID postId, AddEmoteRequest request);

    void removeEmote(UUID postId);

    EmoteSummaryResponse getEmoteSummary(UUID postId);
}
