package com.pgmanagement.controller;

import com.pgmanagement.dto.TenantRequest;
import com.pgmanagement.dto.TenantResponse;
import com.pgmanagement.service.TenantService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    // CREATE TENANT
    @PostMapping
    public ResponseEntity<TenantResponse> createTenant(
            @Valid @RequestBody TenantRequest request) {

        TenantResponse response = tenantService.createTenant(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL TENANTS
    @GetMapping
    public ResponseEntity<List<TenantResponse>> getAllTenants() {

        List<TenantResponse> response = tenantService.getAllTenants();

        return ResponseEntity.ok(response);
    }

    // GET TENANT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<TenantResponse> getTenantById(
            @PathVariable Long id) {

        TenantResponse response = tenantService.getTenantById(id);

        return ResponseEntity.ok(response);
    }

    // UPDATE TENANT
    @PutMapping("/{id}")
    public ResponseEntity<TenantResponse> updateTenant(
            @PathVariable Long id,
            @Valid @RequestBody TenantRequest request) {

        TenantResponse response = tenantService.updateTenant(id, request);

        return ResponseEntity.ok(response);
    }

    // REMOVE TENANT
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeTenant(
            @PathVariable Long id) {

        tenantService.removeTenant(id);

        return ResponseEntity.noContent().build();
    }
}