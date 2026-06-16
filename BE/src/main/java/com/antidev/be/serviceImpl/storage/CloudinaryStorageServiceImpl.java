package com.antidev.be.serviceImpl.storage;

import com.antidev.be.constant.AttachmentType;
import com.antidev.be.dto.response.media.UploadedMedia;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.service.storage.MediaStorageService;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Service("cloudinaryMediaStorageService")
@RequiredArgsConstructor
public class CloudinaryStorageServiceImpl implements MediaStorageService {

    private final MediaFileValidator mediaFileValidator;

    @Value("${media.cloudinary.cloud-name:}")
    private String cloudName;

    @Value("${media.cloudinary.api-key:}")
    private String apiKey;

    @Value("${media.cloudinary.api-secret:}")
    private String apiSecret;

    @Value("${media.cloudinary.root-folder:sep490}")
    private String rootFolder;

    @Override
    @SuppressWarnings("unchecked")
    public UploadedMedia upload(MultipartFile file, String targetFolder, UUID ownerId) {
        ensureConfigured();
        AttachmentType attachmentType = mediaFileValidator.validateAndResolveType(file);
        String resourceType = resolveResourceType(attachmentType);
        String extension = mediaFileValidator.getExtension(file.getOriginalFilename());
        String publicId = buildPublicId(targetFolder, ownerId, extension);

        try {
            Map<String, Object> result = cloudinary().uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "resource_type", resourceType,
                    "public_id", publicId,
                    "overwrite", false
            ));

            return UploadedMedia.builder()
                    .url((String) result.get("secure_url"))
                    .publicId((String) result.get("public_id"))
                    .originalFileName(StringUtils.cleanPath(file.getOriginalFilename() == null ? publicId : file.getOriginalFilename()))
                    .storedFileName(publicId.substring(publicId.lastIndexOf('/') + 1))
                    .contentType(file.getContentType())
                    .fileSize(file.getSize())
                    .attachmentType(attachmentType)
                    .resourceType(resourceType)
                    .build();
        } catch (IOException | RuntimeException ex) {
            throw new AppException(ErrorCode.MEDIA_UPLOAD_FAILED);
        }
    }

    @Override
    public void delete(String publicId, String resourceType) {
        if (!StringUtils.hasText(publicId)) {
            return;
        }
        ensureConfigured();
        try {
            cloudinary().uploader().destroy(publicId, ObjectUtils.asMap(
                    "resource_type", StringUtils.hasText(resourceType) ? resourceType : "image"
            ));
        } catch (IOException | RuntimeException ex) {
            throw new AppException(ErrorCode.MEDIA_DELETE_FAILED);
        }
    }

    private Cloudinary cloudinary() {
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }

    private void ensureConfigured() {
        if (!StringUtils.hasText(cloudName) || !StringUtils.hasText(apiKey) || !StringUtils.hasText(apiSecret)) {
            throw new AppException(ErrorCode.STORAGE_PROVIDER_NOT_CONFIGURED);
        }
    }

    private String buildPublicId(String targetFolder, UUID ownerId, String extension) {
        return normalize(rootFolder) + "/" + normalize(targetFolder) + "/" + ownerId + "/" + UUID.randomUUID() + "." + extension;
    }

    private String normalize(String value) {
        if (!StringUtils.hasText(value)) {
            return "community";
        }
        return value.replace("..", "").replace("\\", "/").replaceAll("^/+|/+$", "");
    }

    private String resolveResourceType(AttachmentType type) {
        return type == AttachmentType.VIDEO ? "video" : "image";
    }
}
