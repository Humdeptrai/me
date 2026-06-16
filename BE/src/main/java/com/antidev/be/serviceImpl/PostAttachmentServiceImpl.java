package com.antidev.be.serviceImpl;

import com.antidev.be.constant.PostStatus;
import com.antidev.be.dto.response.community.PostAttachmentResponse;
import com.antidev.be.dto.response.community.PostResponse;
import com.antidev.be.entity.Post;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.mapper.CommunityMapper;
import com.antidev.be.repository.PostAttachmentRepository;
import com.antidev.be.repository.PostRepository;
import com.antidev.be.service.PostAttachmentService;
import com.antidev.be.service.PostService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostAttachmentServiceImpl implements PostAttachmentService {

    PostRepository postRepository;
    PostAttachmentRepository postAttachmentRepository;
    CommunityMapper communityMapper;
    PostService postService;

    @Override
    @Transactional
    public PostResponse createPostWithMedia(String title, String content, UUID categoryId, List<MultipartFile> files) {
        return postService.createPostWithMedia(title, content, categoryId, files);
    }

    @Override
    @Transactional
    public List<PostAttachmentResponse> uploadAttachments(UUID postId, List<MultipartFile> files) {
        postService.addAttachments(postId, files);
        return getAttachments(postId);
    }

    @Override
    @Transactional
    public void deleteAttachment(UUID postId, UUID attachmentId) {
        postService.deleteAttachment(postId, attachmentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostAttachmentResponse> getAttachments(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
        if (post.getStatus() == PostStatus.DELETED || post.getStatus() == PostStatus.HIDDEN) {
            throw new AppException(ErrorCode.POST_NOT_FOUND);
        }
        return postAttachmentRepository.findByPostOrderBySortOrderAscCreatedAtAsc(post).stream()
                .map(communityMapper::toPostAttachmentResponse)
                .toList();
    }
}
