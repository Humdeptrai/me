package com.antidev.be.repository;

import com.antidev.be.entity.Post;
import com.antidev.be.entity.SavedPost;
import com.antidev.be.entity.SavedPostFolder;
import com.antidev.be.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SavedPostRepository extends JpaRepository<SavedPost, UUID> {
    Optional<SavedPost> findByPostAndUser(Post post, User user);

    boolean existsByPostAndUser(Post post, User user);

    void deleteByPostAndUser(Post post, User user);

    List<SavedPost> findByUser(User user);

    List<SavedPost> findByUserAndFolder(User user, SavedPostFolder folder);

    long countByPost(Post post);
}

