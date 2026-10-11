package com.pgmanagement.dto;

import com.pgmanagement.entity.Staff;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record StaffResponse(

        Long id,

        Long hostelId,

        String hostelName,

        String fullName,

        String phone,

        String email,

        Staff.StaffRole role,

        BigDecimal salary,

        LocalDate joiningDate,

        LocalDate leavingDate,

        Staff.StaffStatus status,

        String address,

        String notes,

        LocalDateTime createdAt,

        LocalDateTime updatedAt) {
}