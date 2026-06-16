package com.antidev.be.serviceImpl.storage;

import com.antidev.be.constant.AttachmentType;
import com.antidev.be.dto.response.media.UploadedMedia;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.service.storage.MediaStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service("localMediaStorageService")
@RequiredArgsConstructor
public class LocalFileStorageServiceImpl implements MediaStorageService {

    private final MediaFileValidator mediaFileValidator;

    @Value("${media.storage.local-root-path:uploads}")
    private String localRootPath;

    @Value("${media.storage.public-url-prefix:/uploads}")
    private String publicUrlPrefix;

    @Override
    public UploadedMedia upload(MultipartFile file, String targetFolder, UUID ownerId) {
        AttachmentType attachmentType = mediaFileValidator.validateAndResolveType(file);
        String extension = mediaFileValidator.getExtension(file.getOriginalFilename());
        String storedFileName = UUID.randomUUID() + "." + extension;
        Path relativePath = Paths.get(cleanSegment(targetFolder), ownerId.toString(), storedFileName);
        Path destination = Paths.get(localRootPath).resolve(relativePath).normalize();

        try {
            Files.createDirectories(destination.getParent());
            file.transferTo(destination);
        } catch (IOException ex) {
            throw new AppException(ErrorCode.MEDIA_UPLOAD_FAILED);
        }

        String normalizedRelative = relativePath.toString().replace('\\', '/');
        String url = normalizePrefix(publicUrlPrefix) + "/" + normalizedRelative;

        return UploadedMedia.builder()
                .url(url)
                .publicId(normalizedRelative)
                .originalFileName(StringUtils.cleanPath(file.getOriginalFilename() == null ? storedFileName : file.getOriginalFilename()))
                .storedFileName(storedFileName)
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .attachmentType(attachmentType)
                .resourceType(resolveResourceType(attachmentType))
                .build();
    }

    @Override
    public void delete(String publicId, String resourceType) {
        if (!StringUtils.hasText(publicId)) {
            return;
        }
        try {
            Path path = Paths.get(localRootPath).resolve(publicId).normalize();
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // Do not fail business delete when the local file has already been removed.
        }
    }

    private String cleanSegment(String segment) {
        return StringUtils.hasText(segment) ? segment.replace("..", "").replace("\\", "/") : "community";
    }

    private String normalizePrefix(String prefix) {
        if (!StringUtils.hasText(prefix)) {
            return "";
        }
        return prefix.endsWith("/") ? prefix.substring(0, prefix.length() - 1) : prefix;
    }

    private String resolveResourceType(AttachmentType type) {
        return type == AttachmentType.VIDEO ? "video" : "image";
    }
}
