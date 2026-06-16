package com.antidev.be.service;

import com.antidev.be.dto.request.community.AddEmoteRequest;
import com.antidev.be.dto.response.community.EmoteSummaryResponse;
import org.springframework.stereotype.Service;

import java.util.UUID;
@Service
public interface CommentEmoteService {
    EmoteSummaryResponse addEmote(UUID commentId, AddEmoteRequest request);

    void removeEmote(UUID commentId);

    EmoteSummaryResponse getEmoteSummary(UUID commentId);
}
