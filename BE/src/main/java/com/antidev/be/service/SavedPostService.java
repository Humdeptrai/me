package com.antidev.be.service;

import com.antidev.be.base.PageResponse;
import com.antidev.be.dto.request.community.SavePostRequest;
import com.antidev.be.dto.response.community.SavedPostResponse;

import java.util.UUID;

public interface SavedPostService {

    SavedPostResponse savePost(UUID postId, SavePostRequest request);

    void unsavePost(UUID postId);

    boolean isPostSaved(UUID postId);

    PageResponse<SavedPostResponse> getSavedPostsByFolder(UUID folderId, int page, int size);

    PageResponse<SavedPostResponse> getSavedPostsWithoutFolder(int page, int size);
}
