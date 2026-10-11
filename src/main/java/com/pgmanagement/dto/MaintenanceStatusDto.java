package com.pgmanagement.dto;

import com.pgmanagement.entity.MaintenanceRequest;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MaintenanceStatusDto(

        @NotNull(message = "Status is required") MaintenanceRequest.RequestStatus status,

        Long assignedStaffId,

        @Size(max = 2000) String resolutionNotes) {
}