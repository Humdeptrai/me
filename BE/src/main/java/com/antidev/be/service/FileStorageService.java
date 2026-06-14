package com.antidev.be.service;

import com.antidev.be.dto.response.community.StoredFile;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    StoredFile storePostMedia(MultipartFile file);

    void delete(String storedFileName);
}
