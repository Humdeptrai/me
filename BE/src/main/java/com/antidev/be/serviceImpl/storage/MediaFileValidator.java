package com.antidev.be.serviceImpl.storage;

import com.antidev.be.constant.AttachmentType;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class MediaFileValidator {

    private static final long BYTES_PER_MB = 1024L * 1024L;

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Set<String> VIDEO_EXTENSIONS = Set.of("mp4", "webm", "mov");

    private static final Map<String, String> ALLOWED_CONTENT_TYPES_BY_EXTENSION = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "webp", "image/webp",
            "mp4", "video/mp4",
            "webm", "video/webm",
            "mov", "video/quicktime"
    );

    private final long imageMaxSizeBytes;
    private final long videoMaxSizeBytes;

    public MediaFileValidator(
            @Value("${media.validation.image-max-size-mb:10}") long imageMaxSizeMb,
            @Value("${media.validation.video-max-size-mb:100}") long videoMaxSizeMb
    ) {
        this.imageMaxSizeBytes = imageMaxSizeMb * BYTES_PER_MB;
        this.videoMaxSizeBytes = videoMaxSizeMb * BYTES_PER_MB;
    }

    public AttachmentType validateAndResolveType(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        String extension = getExtension(file.getOriginalFilename());
        String contentType = normalizeContentType(file.getContentType());
        String expectedContentType = ALLOWED_CONTENT_TYPES_BY_EXTENSION.get(extension);

        if (expectedContentType == null || !expectedContentType.equals(contentType)) {
            throw new AppException(ErrorCode.UNSUPPORTED_MEDIA_TYPE);
        }

        if (IMAGE_EXTENSIONS.contains(extension)) {
            validateSize(file, imageMaxSizeBytes);
            return AttachmentType.IMAGE;
        }

        if (VIDEO_EXTENSIONS.contains(extension)) {
            validateSize(file, videoMaxSizeBytes);
            return AttachmentType.VIDEO;
        }

        throw new AppException(ErrorCode.UNSUPPORTED_MEDIA_TYPE);
    }

    public String getExtension(String fileName) {
        if (!StringUtils.hasText(fileName) || !fileName.contains(".")) {
            throw new AppException(ErrorCode.UNSUPPORTED_MEDIA_TYPE);
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private String normalizeContentType(String contentType) {
        if (!StringUtils.hasText(contentType)) {
            throw new AppException(ErrorCode.UNSUPPORTED_MEDIA_TYPE);
        }
        int parameterSeparatorIndex = contentType.indexOf(';');
        String normalizedContentType = parameterSeparatorIndex >= 0
                ? contentType.substring(0, parameterSeparatorIndex)
                : contentType;
        return normalizedContentType.trim().toLowerCase(Locale.ROOT);
    }

    private void validateSize(MultipartFile file, long maxSizeBytes) {
        if (file.getSize() > maxSizeBytes) {
            throw new AppException(ErrorCode.MEDIA_FILE_TOO_LARGE);
        }
    }
}
