package com.pgmanagement.service;

import com.pgmanagement.dto.DocumentRequest;
import com.pgmanagement.dto.DocumentResponse;
import com.pgmanagement.entity.TenantDocument;
import com.pgmanagement.repository.TenantDocumentRepository;

import com.pgmanagement.entity.Tenant;
import com.pgmanagement.repository.TenantRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TenantDocumentService {

    private final TenantDocumentRepository documentRepository;

    private final TenantRepository tenantRepository;

    // CREATE DOCUMENT
    public DocumentResponse createDocument(
            DocumentRequest request) {

        Tenant tenant = tenantRepository.findById(request.getTenantId())
                .orElseThrow(() -> new RuntimeException(
                        "Tenant not found with id: "
                                + request.getTenantId()));

        TenantDocument document = TenantDocument.builder()
                .tenant(tenant)
                .documentType(request.getDocumentType())
                .documentNumber(request.getDocumentNumber())
                .documentUrl(request.getDocumentUrl())
                .verificationStatus(
                        TenantDocument.VerificationStatus.PENDING)
                .remarks(request.getRemarks())
                .build();

        return mapToResponse(
                documentRepository.save(document));
    }

    // GET DOCUMENTS BY TENANT
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByTenant(
            Long tenantId) {

        if (!tenantRepository.existsById(tenantId)) {
            throw new RuntimeException(
                    "Tenant not found with id: " + tenantId);
        }

        return documentRepository.findByTenantId(tenantId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET DOCUMENT BY ID
    @Transactional(readOnly = true)
    public DocumentResponse getDocumentById(Long id) {

        TenantDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Document not found with id: " + id));

        return mapToResponse(document);
    }

    // UPDATE DOCUMENT
    public DocumentResponse updateDocument(
            Long id,
            DocumentRequest request) {

        TenantDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Document not found with id: " + id));

        if (!document.getTenant().getId()
                .equals(request.getTenantId())) {

            throw new IllegalArgumentException(
                    "Tenant ID cannot be changed");
        }

        document.setDocumentType(request.getDocumentType());
        document.setDocumentNumber(request.getDocumentNumber());
        document.setDocumentUrl(request.getDocumentUrl());
        document.setRemarks(request.getRemarks());

        // Require verification again after document changes
        document.setVerificationStatus(
                TenantDocument.VerificationStatus.PENDING);

        return mapToResponse(
                documentRepository.save(document));
    }

    // VERIFY DOCUMENT
    public DocumentResponse updateVerificationStatus(
            Long id,
            TenantDocument.VerificationStatus status) {

        TenantDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Document not found with id: " + id));

        document.setVerificationStatus(status);

        return mapToResponse(
                documentRepository.save(document));
    }

    // DELETE DOCUMENT
    public void deleteDocument(Long id) {

        TenantDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Document not found with id: " + id));

        documentRepository.delete(document);
    }

    // ENTITY TO RESPONSE
    private DocumentResponse mapToResponse(
            TenantDocument document) {

        return DocumentResponse.builder()
                .id(document.getId())
                .tenantId(document.getTenant().getId())
                .tenantName(document.getTenant().getFullName())
                .documentType(document.getDocumentType())
                .documentNumber(document.getDocumentNumber())
                .documentUrl(document.getDocumentUrl())
                .verificationStatus(
                        document.getVerificationStatus())
                .remarks(document.getRemarks())
                .createdAt(document.getCreatedAt())
                .updatedAt(document.getUpdatedAt())
                .build();
    }
}