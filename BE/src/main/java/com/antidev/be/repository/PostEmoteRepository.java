package com.antidev.be.repository;

import com.antidev.be.constant.EmoteType;
import com.antidev.be.entity.Post;
import com.antidev.be.entity.PostEmote;
import com.antidev.be.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PostEmoteRepository extends JpaRepository<PostEmote, UUID> {
    Optional<PostEmote> findByPostAndUser(Post post, User user);

    boolean existsByPostAndUser(Post post, User user);

    void deleteByPostAndUser(Post post, User user);

    long countByPost(Post post);

    long countByPostAndEmoteType(Post post, EmoteType emoteType);
}

