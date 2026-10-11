package com.pgmanagement.controller;

import com.pgmanagement.dto.NotificationResponse;
import com.pgmanagement.service.NotificationService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<NotificationResponse>> getByTenant(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                notificationService.getByTenant(tenantId));
    }

    @GetMapping("/tenant/{tenantId}/unread")
    public ResponseEntity<List<NotificationResponse>> getUnread(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                notificationService.getUnreadByTenant(tenantId));
    }

    @GetMapping("/tenant/{tenantId}/unread-count")
    public ResponseEntity<Long> getUnreadCount(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                notificationService.getUnreadCount(tenantId));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markAsRead(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                notificationService.markAsRead(id));
    }

    @PatchMapping("/tenant/{tenantId}/read-all")
    public ResponseEntity<Void> markAllAsRead(
            @PathVariable Long tenantId) {

        notificationService.markAllAsRead(tenantId);

        return ResponseEntity.noContent().build();
    }
}