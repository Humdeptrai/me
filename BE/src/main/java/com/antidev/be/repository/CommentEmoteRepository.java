package com.antidev.be.repository;

import com.antidev.be.constant.EmoteType;
import com.antidev.be.entity.Comment;
import com.antidev.be.entity.CommentEmote;
import com.antidev.be.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CommentEmoteRepository extends JpaRepository<CommentEmote, UUID> {
    Optional<CommentEmote> findByCommentAndUser(Comment comment, User user);

    boolean existsByCommentAndUser(Comment comment, User user);

    void deleteByCommentAndUser(Comment comment, User user);

    long countByComment(Comment comment);

    long countByCommentAndEmoteType(Comment comment, EmoteType emoteType);
}
