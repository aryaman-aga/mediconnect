package com.mediconnect.service;

import com.mediconnect.dto.response.NotificationResponse;
import com.mediconnect.dto.response.PageResponse;
import com.mediconnect.exception.ResourceNotFoundException;
import com.mediconnect.model.Notification;
import com.mediconnect.model.NotificationType;
import com.mediconnect.model.User;
import com.mediconnect.repository.NotificationRepository;
import com.mediconnect.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @Autowired private NotificationRepository notificationRepository;
    @Autowired private UserRepository userRepository;

    public void create(String recipientUserId, NotificationType type, String title,
                       String message, String appointmentId) {
        notificationRepository.save(Notification.builder()
                .recipientUserId(recipientUserId)
                .type(type)
                .title(title)
                .message(message)
                .appointmentId(appointmentId)
                .build());
    }

    public PageResponse<NotificationResponse> getCurrentUserNotifications(int page, int size) {
        User user = getCurrentUser();
        Page<Notification> notifications = notificationRepository
                .findByRecipientUserIdOrderByCreatedAtDesc(user.getId(), PageRequest.of(page, size));
        return PageResponse.from(notifications.map(this::toResponse));
    }

    public long getUnreadCount() {
        return notificationRepository.countByRecipientUserIdAndReadFalse(getCurrentUser().getId());
    }

    public NotificationResponse markAsRead(String notificationId) {
        User user = getCurrentUser();
        Notification notification = notificationRepository
                .findByIdAndRecipientUserId(notificationId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        notification.setRead(true);
        return toResponse(notificationRepository.save(notification));
    }

    public void markAllAsRead() {
        User user = getCurrentUser();
        var notifications = notificationRepository.findByRecipientUserIdAndReadFalse(user.getId());
        notifications.forEach(notification -> notification.setRead(true));
        notificationRepository.saveAll(notifications);
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .type(notification.getType())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .appointmentId(notification.getAppointmentId())
                .read(notification.isRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
