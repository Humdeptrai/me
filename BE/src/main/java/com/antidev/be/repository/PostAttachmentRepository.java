package com.antidev.be.repository;

import com.antidev.be.constant.PostAttachmentType;
import com.antidev.be.entity.Post;
import com.antidev.be.entity.PostAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PostAttachmentRepository extends JpaRepository<PostAttachment, UUID> {

    List<PostAttachment> findByPostOrderBySortOrderAscCreatedAtAsc(Post post);

    long countByPost(Post post);

    long countByPostAndAttachmentType(Post post, PostAttachmentType attachmentType);

    Optional<PostAttachment> findByAttachmentIdAndPost(UUID attachmentId, Post post);

    void deleteByPost(Post post);
}
