package com.pgmanagement.dto;

import com.pgmanagement.entity.Complaint;

import java.time.LocalDateTime;

public record ComplaintResponse(

        Long id,

        Long hostelId,
        String hostelName,

        Long tenantId,
        String tenantName,

        Long assignedStaffId,
        String assignedStaffName,

        String title,
        String description,

        Complaint.Priority priority,
        Complaint.ComplaintStatus status,

        String resolutionNotes,

        LocalDateTime resolvedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}