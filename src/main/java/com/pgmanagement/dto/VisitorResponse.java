package com.pgmanagement.dto;

import com.pgmanagement.entity.Visitor;

import java.time.LocalDateTime;

public record VisitorResponse(

        Long id,

        Long hostelId,
        String hostelName,

        Long tenantId,
        String tenantName,

        String visitorName,
        String visitorPhone,
        String relationship,
        String purpose,

        LocalDateTime checkInTime,
        LocalDateTime checkOutTime,

        Visitor.VisitorStatus status,

        String notes) {
}