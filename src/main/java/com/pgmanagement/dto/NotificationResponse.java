package com.pgmanagement.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class NotificationResponse {

    private Long id;

    private Long tenantId;

    private Long announcementId;

    private String title;

    private String message;

    private Boolean isRead;

    private LocalDateTime createdAt;
}