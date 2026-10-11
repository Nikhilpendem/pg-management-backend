package com.pgmanagement.dto;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentRequest {

    @NotNull(message = "Tenant ID is required")
    @Positive(message = "Tenant ID must be positive")
    private Long tenantId;

    @NotBlank(message = "Document type is required")
    @Size(max = 50)
    private String documentType;

    @Size(max = 100)
    private String documentNumber;

    @NotBlank(message = "Document URL is required")
    @Size(max = 500)
    private String documentUrl;

    @Size(max = 500)
    private String remarks;
}