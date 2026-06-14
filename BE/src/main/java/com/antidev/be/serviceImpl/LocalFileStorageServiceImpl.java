package com.antidev.be.serviceImpl;

import com.antidev.be.dto.response.community.StoredFile;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.properties.CommunityMediaProperties;
import com.antidev.be.service.FileStorageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LocalFileStorageServiceImpl implements FileStorageService {

    CommunityMediaProperties mediaProperties;

    @Override
    public StoredFile storePostMedia(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new AppException(ErrorCode.FILE_REQUIRED);
        }

        String extension = resolveSafeExtension(file.getOriginalFilename());
        String storedFileName = UUID.randomUUID() + extension;

        try {
            Path storageRoot = Paths.get(mediaProperties.getStoragePath()).toAbsolutePath().normalize();
            Files.createDirectories(storageRoot);

            Path destination = storageRoot.resolve(storedFileName).normalize();
            if (!destination.startsWith(storageRoot)) {
                throw new AppException(ErrorCode.INVALID_FILE_NAME);
            }

            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            return StoredFile.builder()
                    .storedFileName(storedFileName)
                    .fileUrl("/" + normalizeUrl(mediaProperties.getStoragePath()) + "/" + storedFileName)
                    .originalFileName(StringUtils.cleanPath(file.getOriginalFilename() == null ? storedFileName : file.getOriginalFilename()))
                    .contentType(file.getContentType())
                    .fileSize(file.getSize())
                    .build();
        } catch (IOException ex) {
            throw new AppException(ErrorCode.FILE_UPLOAD_FAILED);
        }
    }

    @Override
    public void delete(String storedFileName) {
        if (!StringUtils.hasText(storedFileName)) {
            return;
        }
        try {
            Path storageRoot = Paths.get(mediaProperties.getStoragePath()).toAbsolutePath().normalize();
            Path target = storageRoot.resolve(storedFileName).normalize();
            if (target.startsWith(storageRoot)) {
                Files.deleteIfExists(target);
            }
        } catch (IOException ignored) {
            // Physical file cleanup should not break the main business flow.
        }
    }

    private String resolveSafeExtension(String originalFileName) {
        if (!StringUtils.hasText(originalFileName)) {
            throw new AppException(ErrorCode.INVALID_FILE_NAME);
        }

        String cleanName = StringUtils.cleanPath(originalFileName);
        int dotIndex = cleanName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == cleanName.length() - 1) {
            throw new AppException(ErrorCode.INVALID_FILE_NAME);
        }

        String extension = cleanName.substring(dotIndex).toLowerCase(Locale.ROOT);
        if (!extension.matches("\\.(jpg|jpeg|png|webp|mp4|webm|mov)")) {
            throw new AppException(ErrorCode.FILE_TYPE_NOT_ALLOWED);
        }
        return extension;
    }

    private String normalizeUrl(String path) {
        return path.replace('\\', '/').replaceAll("^/+", "").replaceAll("/+$", "");
    }
}
