package com.pgmanagement.dto;

import com.pgmanagement.entity.TenantDocument;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class DocumentResponse {

    private Long id;

    private Long tenantId;

    private String tenantName;

    private String documentType;

    private String documentNumber;

    private String documentUrl;

    private TenantDocument.VerificationStatus verificationStatus;

    private String remarks;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}