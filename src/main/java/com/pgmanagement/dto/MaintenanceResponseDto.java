package com.pgmanagement.dto;

import com.pgmanagement.entity.MaintenanceRequest;

import java.time.LocalDateTime;

public record MaintenanceResponseDto(

        Long id,

        Long hostelId,
        String hostelName,

        Long tenantId,
        String tenantName,

        Long assignedStaffId,
        String assignedStaffName,

        String title,
        String description,

        MaintenanceRequest.Priority priority,
        MaintenanceRequest.RequestStatus status,

        String resolutionNotes,

        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime resolvedAt) {
}