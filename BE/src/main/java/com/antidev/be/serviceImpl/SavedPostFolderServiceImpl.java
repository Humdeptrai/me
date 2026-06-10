package com.antidev.be.serviceImpl;

import com.antidev.be.dto.request.community.CreateSavedPostFolderRequest;
import com.antidev.be.dto.request.community.UpdateSavedPostFolderRequest;
import com.antidev.be.dto.response.community.SavedPostFolderResponse;
import com.antidev.be.entity.SavedPost;
import com.antidev.be.entity.SavedPostFolder;
import com.antidev.be.entity.User;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.mapper.CommunityMapper;
import com.antidev.be.repository.SavedPostFolderRepository;
import com.antidev.be.repository.SavedPostRepository;
import com.antidev.be.repository.UserRepository;
import com.antidev.be.security.CustomUserDetails;
import com.antidev.be.security.SecurityUtils;
import com.antidev.be.service.SavedPostFolderService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SavedPostFolderServiceImpl implements SavedPostFolderService {

    UserRepository userRepository;
    SavedPostFolderRepository savedPostFolderRepository;
    SavedPostRepository savedPostRepository;
    CommunityMapper communityMapper;

    @Override
    @Transactional
    public SavedPostFolderResponse createFolder(CreateSavedPostFolderRequest request) {
        User currentUser = requireActiveCurrentUser();
        String name = normalizeName(request.getName());

        if (savedPostFolderRepository.existsByUserAndNameIgnoreCase(currentUser, name)) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        SavedPostFolder folder = SavedPostFolder.builder()
                .user(currentUser)
                .name(name)
                .build();

        return toFolderResponse(savedPostFolderRepository.save(folder));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SavedPostFolderResponse> getUserFolders() {
        User currentUser = requireActiveCurrentUser();
        return savedPostFolderRepository.findByUser(currentUser)
                .stream()
                .map(this::toFolderResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SavedPostFolderResponse getFolderById(UUID folderId) {
        User currentUser = requireActiveCurrentUser();
        SavedPostFolder folder = getCurrentUserFolder(folderId, currentUser);
        return toFolderResponse(folder);
    }

    @Override
    @Transactional
    public SavedPostFolderResponse updateFolder(UUID folderId, UpdateSavedPostFolderRequest request) {
        User currentUser = requireActiveCurrentUser();
        SavedPostFolder folder = getCurrentUserFolder(folderId, currentUser);
        String name = normalizeName(request.getName());

        boolean duplicateName = savedPostFolderRepository.findByUser(currentUser)
                .stream()
                .anyMatch(existing -> !existing.getFolderId().equals(folderId)
                        && existing.getName().equalsIgnoreCase(name));
        if (duplicateName) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        folder.setName(name);
        return toFolderResponse(savedPostFolderRepository.save(folder));
    }

    @Override
    @Transactional
    public void deleteFolder(UUID folderId) {
        User currentUser = requireActiveCurrentUser();
        SavedPostFolder folder = getCurrentUserFolder(folderId, currentUser);

        List<SavedPost> savedPosts = savedPostRepository.findByFolder(folder);
        savedPosts.forEach(savedPost -> savedPost.setFolder(null));
        savedPostRepository.saveAll(savedPosts);

        savedPostFolderRepository.delete(folder);
    }

    private SavedPostFolder getCurrentUserFolder(UUID folderId, User currentUser) {
        return savedPostFolderRepository.findByFolderIdAndUser(folderId, currentUser)
                .orElseThrow(() -> new AppException(ErrorCode.FOLDER_NOT_FOUND));
    }

    private SavedPostFolderResponse toFolderResponse(SavedPostFolder folder) {
        SavedPostFolderResponse response = communityMapper.toSavedPostFolderResponse(folder);
        if (response != null) {
            response.setPostCount(savedPostRepository.countByFolder(folder));
        }
        return response;
    }

    private String normalizeName(String name) {
        if (!StringUtils.hasText(name)) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
        return name.trim();
    }

    private User requireActiveCurrentUser() {
        CustomUserDetails currentUserDetails = SecurityUtils.requireCurrentUser();
        User currentUser = userRepository.findByUserId(currentUserDetails.getUserId());

        if (currentUser == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        if (!currentUser.isActive()) {
            throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
        }
        return currentUser;
    }
}
