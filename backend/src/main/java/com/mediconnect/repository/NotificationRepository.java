package com.mediconnect.repository;

import com.mediconnect.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends MongoRepository<Notification, String> {
    Page<Notification> findByRecipientUserIdOrderByCreatedAtDesc(String recipientUserId, Pageable pageable);
    Optional<Notification> findByIdAndRecipientUserId(String id, String recipientUserId);
    List<Notification> findByRecipientUserIdAndReadFalse(String recipientUserId);
    long countByRecipientUserIdAndReadFalse(String recipientUserId);
}
