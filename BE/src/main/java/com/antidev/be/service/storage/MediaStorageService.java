package com.antidev.be.service.storage;

import com.antidev.be.dto.response.media.UploadedMedia;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface MediaStorageService {
    UploadedMedia upload(MultipartFile file, String targetFolder, UUID ownerId);

    void delete(String publicId, String resourceType);
}
