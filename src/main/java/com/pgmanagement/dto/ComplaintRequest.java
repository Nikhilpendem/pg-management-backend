package com.pgmanagement.dto;

import com.pgmanagement.entity.Complaint.Priority;

import jakarta.validation.constraints.*;

public record ComplaintRequest(

        @NotNull Long hostelId,

        @NotNull Long tenantId,

        @NotBlank @Size(max = 150) String title,

        @NotBlank @Size(max = 2000) String description,

        @NotNull Priority priority) {
}