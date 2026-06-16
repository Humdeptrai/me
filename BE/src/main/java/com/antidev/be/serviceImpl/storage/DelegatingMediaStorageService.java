package com.antidev.be.serviceImpl.storage;

import com.antidev.be.dto.response.media.UploadedMedia;
import com.antidev.be.service.storage.MediaStorageService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@Primary
public class DelegatingMediaStorageService implements MediaStorageService {

    private final MediaStorageService localStorage;
    private final MediaStorageService cloudinaryStorage;

    @Value("${media.storage.provider:local}")
    private String provider;

    public DelegatingMediaStorageService(
            @Qualifier("localMediaStorageService") MediaStorageService localStorage,
            @Qualifier("cloudinaryMediaStorageService") MediaStorageService cloudinaryStorage) {
        this.localStorage = localStorage;
        this.cloudinaryStorage = cloudinaryStorage;
    }

    @Override
    public UploadedMedia upload(MultipartFile file, String targetFolder, UUID ownerId) {
        return selectedProvider().upload(file, targetFolder, ownerId);
    }

    @Override
    public void delete(String publicId, String resourceType) {
        selectedProvider().delete(publicId, resourceType);
    }

    private MediaStorageService selectedProvider() {
        return "cloudinary".equalsIgnoreCase(provider) ? cloudinaryStorage : localStorage;
    }
}
