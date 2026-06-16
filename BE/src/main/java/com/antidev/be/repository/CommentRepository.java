package com.antidev.be.repository;

import com.antidev.be.constant.CommentStatus;
import com.antidev.be.entity.Comment;
import com.antidev.be.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CommentRepository extends JpaRepository<Comment, UUID> {
    List<Comment> findByPostAndParentCommentIsNullAndStatusOrderByCreatedAtAsc(Post post, CommentStatus status);

    List<Comment> findByParentCommentAndStatusOrderByCreatedAtAsc(Comment parentComment, CommentStatus status);

    long countByParentCommentAndStatus(Comment parentComment, CommentStatus status);

    long countByPost(Post post);
}
