package com.antidev.be.serviceImpl;

import com.antidev.be.dto.response.community.StoredFile;
import com.antidev.be.dto.response.media.UploadedMedia;
import com.antidev.be.service.FileStorageService;
import com.antidev.be.service.storage.MediaStorageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * Legacy adapter kept only for old callers. Actual storage is delegated to MediaStorageService,
 * so local and Cloudinary behavior always follows media.storage.provider.
 */
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LocalFileStorageServiceImpl implements FileStorageService {

    static final String LEGACY_POST_MEDIA_FOLDER = "community/posts";

    MediaStorageService mediaStorageService;

    @Override
    public StoredFile storePostMedia(MultipartFile file) {
        UploadedMedia uploadedMedia = mediaStorageService.upload(file, LEGACY_POST_MEDIA_FOLDER, UUID.randomUUID());
        return StoredFile.builder()
                .storedFileName(uploadedMedia.getPublicId())
                .fileUrl(uploadedMedia.getUrl())
                .originalFileName(uploadedMedia.getOriginalFileName())
                .contentType(uploadedMedia.getContentType())
                .fileSize(uploadedMedia.getFileSize())
                .build();
    }

    @Override
    public void delete(String storedFileName) {
        mediaStorageService.delete(storedFileName, null);
    }
}
