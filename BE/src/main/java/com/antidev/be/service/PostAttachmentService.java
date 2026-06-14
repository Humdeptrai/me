package com.antidev.be.service;

import com.antidev.be.dto.response.community.PostAttachmentResponse;
import com.antidev.be.dto.response.community.PostResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface PostAttachmentService {

    PostResponse createPostWithMedia(String title, String content, UUID categoryId, List<MultipartFile> files);

    List<PostAttachmentResponse> uploadAttachments(UUID postId, List<MultipartFile> files);

    void deleteAttachment(UUID postId, UUID attachmentId);

    List<PostAttachmentResponse> getAttachments(UUID postId);
}
