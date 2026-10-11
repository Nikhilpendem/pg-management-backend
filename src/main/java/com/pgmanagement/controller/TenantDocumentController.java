package com.pgmanagement.controller;

import com.pgmanagement.dto.DocumentRequest;
import com.pgmanagement.dto.DocumentResponse;
import com.pgmanagement.entity.TenantDocument;
import com.pgmanagement.service.TenantDocumentService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenant-documents")
@RequiredArgsConstructor
public class TenantDocumentController {

    private final TenantDocumentService documentService;

    // CREATE
    @PostMapping
    public ResponseEntity<DocumentResponse> createDocument(
            @Valid @RequestBody DocumentRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(documentService.createDocument(request));
    }

    // GET BY TENANT
    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<DocumentResponse>> getByTenant(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                documentService.getDocumentsByTenant(tenantId));
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponse> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                documentService.getDocumentById(id));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<DocumentResponse> updateDocument(
            @PathVariable Long id,
            @Valid @RequestBody DocumentRequest request) {

        return ResponseEntity.ok(
                documentService.updateDocument(id, request));
    }

    // VERIFY
    @PatchMapping("/{id}/verification")
    public ResponseEntity<DocumentResponse> updateVerification(
            @PathVariable Long id,
            @RequestParam TenantDocument.VerificationStatus status) {

        return ResponseEntity.ok(
                documentService.updateVerificationStatus(id, status));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long id) {

        documentService.deleteDocument(id);

        return ResponseEntity.noContent().build();
    }
}