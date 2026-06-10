package com.antidev.be.repository;

import com.antidev.be.constant.NotificationReferenceType;
import com.antidev.be.constant.NotificationType;
import com.antidev.be.entity.Notification;
import com.antidev.be.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    Page<Notification> findByRecipientOrderByCreatedAtDesc(User recipient, Pageable pageable);

    long countByRecipientAndReadFalse(User recipient);

    Optional<Notification> findByNotificationIdAndRecipient(UUID notificationId, User recipient);

    List<Notification> findByRecipientAndReadFalse(User recipient);

    boolean existsByRecipientAndActorAndTypeAndReferenceTypeAndReferenceId(
            User recipient,
            User actor,
            NotificationType type,
            NotificationReferenceType referenceType,
            UUID referenceId
    );
}
