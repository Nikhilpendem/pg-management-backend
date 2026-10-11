package com.pgmanagement.service;

import com.pgmanagement.dto.AnnouncementRequest;
import com.pgmanagement.dto.AnnouncementResponse;
import com.pgmanagement.dto.NotificationResponse;
import com.pgmanagement.entity.Announcement;
import com.pgmanagement.repository.AnnouncementRepository;


import com.pgmanagement.entity.Hostel;
import com.pgmanagement.repository.HostelRepository;

import com.pgmanagement.entity.Notification;
import com.pgmanagement.repository.NotificationRepository;

import com.pgmanagement.entity.Tenant;
import com.pgmanagement.repository.TenantRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;

    private final HostelRepository hostelRepository;

    private final TenantRepository tenantRepository;

    private final NotificationRepository notificationRepository;

    private final SimpMessagingTemplate messagingTemplate;

    // CREATE ANNOUNCEMENT
    public AnnouncementResponse createAnnouncement(
            AnnouncementRequest request) {

        Hostel hostel = hostelRepository.findById(
                request.getHostelId()).orElseThrow(
                        () -> new RuntimeException(
                                "Hostel not found with id: "
                                        + request.getHostelId()));

        Announcement announcement = Announcement.builder()
                .hostel(hostel)
                .title(request.getTitle())
                .message(request.getMessage())
                .build();

        Announcement savedAnnouncement = announcementRepository.save(announcement);

        List<Tenant> activeTenants = tenantRepository
                .findByStatus(Tenant.TenantStatus.ACTIVE)
                .stream()
                .filter(tenant -> tenant.getBed() != null &&
                        tenant.getBed().getRoom() != null &&
                        tenant.getBed().getRoom().getHostel() != null &&
                        tenant.getBed()
                                .getRoom()
                                .getHostel()
                                .getId()
                                .equals(hostel.getId()))
                .toList();

      for (Tenant tenant : activeTenants) {

    Notification notification = Notification.builder()
            .tenant(tenant)
            .announcement(savedAnnouncement)
            .title(savedAnnouncement.getTitle())
            .message(savedAnnouncement.getMessage())
            .isRead(false)
            .build();

    Notification savedNotification =
            notificationRepository.save(notification);

    // Convert saved notification to response DTO
    NotificationResponse response =
            NotificationResponse.builder()
                    .id(savedNotification.getId())
                    .tenantId(tenant.getId())
                    .announcementId(savedAnnouncement.getId())
                    .title(savedNotification.getTitle())
                    .message(savedNotification.getMessage())
                    .isRead(savedNotification.getIsRead())
                    .createdAt(savedNotification.getCreatedAt())
                    .build();

    // Send real-time notification
    messagingTemplate.convertAndSend(
            "/topic/tenant/" + tenant.getId(),
            response
    );
}
        return mapToResponse(savedAnnouncement);
    }

    // GET ANNOUNCEMENTS BY HOSTEL
    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getByHostel(
            Long hostelId) {

        return announcementRepository
                .findByHostelIdOrderByCreatedAtDesc(hostelId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private AnnouncementResponse mapToResponse(
            Announcement announcement) {

        return AnnouncementResponse.builder()
                .id(announcement.getId())
                .hostelId(announcement.getHostel().getId())
                .title(announcement.getTitle())
                .message(announcement.getMessage())
                .createdAt(announcement.getCreatedAt())
                .build();
    }
}