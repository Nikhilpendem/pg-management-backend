package com.pgmanagement.dto;

import jakarta.validation.constraints.*;

public record VisitorRequest(

        @NotNull Long hostelId,

        @NotNull Long tenantId,

        @NotBlank @Size(max = 100) String visitorName,

        @NotBlank @Size(max = 15) String visitorPhone,

        @Size(max = 100) String relationship,

        @NotBlank @Size(max = 500) String purpose,

        @Size(max = 1000) String notes) {
}