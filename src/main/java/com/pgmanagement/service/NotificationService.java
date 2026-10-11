package com.pgmanagement.service;

import com.pgmanagement.dto.NotificationResponse;
import com.pgmanagement.entity.Notification;
import com.pgmanagement.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;

    // GET ALL TENANT NOTIFICATIONS
    @Transactional(readOnly = true)
    public List<NotificationResponse> getByTenant(
            Long tenantId) {

        return notificationRepository
                .findByTenantIdOrderByCreatedAtDesc(tenantId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET UNREAD NOTIFICATIONS
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadByTenant(
            Long tenantId) {

        return notificationRepository
                .findByTenantIdAndIsReadFalseOrderByCreatedAtDesc(
                        tenantId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // COUNT UNREAD NOTIFICATIONS
    @Transactional(readOnly = true)
    public long getUnreadCount(Long tenantId) {

        return notificationRepository
                .countByTenantIdAndIsReadFalse(tenantId);
    }

    // MARK AS READ
    public NotificationResponse markAsRead(Long id) {

        Notification notification = notificationRepository
                .findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Notification not found with id: " + id));

        notification.setIsRead(true);

        return mapToResponse(
                notificationRepository.save(notification));
    }

    // MARK ALL AS READ
    public void markAllAsRead(Long tenantId) {

        List<Notification> notifications = notificationRepository
                .findByTenantIdOrderByCreatedAtDesc(tenantId);

        notifications.forEach(notification -> notification.setIsRead(true));

        notificationRepository.saveAll(notifications);
    }

    private NotificationResponse mapToResponse(
            Notification notification) {

        return NotificationResponse.builder()
                .id(notification.getId())
                .tenantId(notification.getTenant().getId())
                .announcementId(
                        notification.getAnnouncement() != null
                                ? notification.getAnnouncement().getId()
                                : null)
                .title(notification.getTitle())
                .message(notification.getMessage())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}