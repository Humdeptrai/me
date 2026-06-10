package com.antidev.be.repository;

import com.antidev.be.entity.Post;
import com.antidev.be.entity.SavedPost;
import com.antidev.be.entity.SavedPostFolder;
import com.antidev.be.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    Page<SavedPost> findByUser(User user, Pageable pageable);

    List<SavedPost> findByUserAndFolder(User user, SavedPostFolder folder);

    Page<SavedPost> findByUserAndFolder(User user, SavedPostFolder folder, Pageable pageable);

    Page<SavedPost> findByUserAndFolderIsNull(User user, Pageable pageable);

    long countByPost(Post post);

    long countByFolder(SavedPostFolder folder);

    List<SavedPost> findByFolder(SavedPostFolder folder);
}
