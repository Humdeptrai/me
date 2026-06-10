package com.antidev.be.service;

import com.antidev.be.dto.request.community.CreateSavedPostFolderRequest;
import com.antidev.be.dto.request.community.UpdateSavedPostFolderRequest;
import com.antidev.be.dto.response.community.SavedPostFolderResponse;

import java.util.List;
import java.util.UUID;

public interface SavedPostFolderService {

    SavedPostFolderResponse createFolder(CreateSavedPostFolderRequest request);

    List<SavedPostFolderResponse> getUserFolders();

    SavedPostFolderResponse getFolderById(UUID folderId);

    SavedPostFolderResponse updateFolder(UUID folderId, UpdateSavedPostFolderRequest request);

    void deleteFolder(UUID folderId);
}
