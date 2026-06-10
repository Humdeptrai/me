package com.antidev.be.repository;

import com.antidev.be.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationUserRepository extends JpaRepository<User, UUID> {

    User findByUserId(UUID userId);

    List<User> findByRole_RoleNameIgnoreCaseAndActiveTrue(String roleName);
}
