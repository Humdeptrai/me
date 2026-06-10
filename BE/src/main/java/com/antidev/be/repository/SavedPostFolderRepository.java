package com.antidev.be.repository;

import com.antidev.be.entity.SavedPostFolder;
import com.antidev.be.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SavedPostFolderRepository extends JpaRepository<SavedPostFolder, UUID> {
    List<SavedPostFolder> findByUser(User user);

    Optional<SavedPostFolder> findByFolderIdAndUser(UUID folderId, User user);

    boolean existsByUserAndNameIgnoreCase(User user, String name);
}

