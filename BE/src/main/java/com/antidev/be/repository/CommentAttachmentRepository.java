package com.antidev.be.repository;

import com.antidev.be.entity.Comment;
import com.antidev.be.entity.CommentAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CommentAttachmentRepository extends JpaRepository<CommentAttachment, UUID> {
    List<CommentAttachment> findByCommentOrderBySortOrderAscCreatedAtAsc(Comment comment);

    Optional<CommentAttachment> findByAttachmentIdAndComment(UUID attachmentId, Comment comment);

    long countByComment(Comment comment);

    void deleteByComment(Comment comment);
}
