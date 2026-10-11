package com.pgmanagement.dto;

import com.pgmanagement.entity.MaintenanceRequest;
import jakarta.validation.constraints.*;

public record MaintenanceRequestDto(

        @NotNull(message = "Hostel ID is required") Long hostelId,

        @NotNull(message = "Tenant ID is required") Long tenantId,

        Long assignedStaffId,

        @NotBlank(message = "Title is required") @Size(max = 150) String title,

        @NotBlank(message = "Description is required") @Size(max = 2000) String description,

        MaintenanceRequest.Priority priority) {
}