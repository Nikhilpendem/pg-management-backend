package com.pgmanagement.controller;

import com.pgmanagement.dto.*;
import com.pgmanagement.entity.MaintenanceRequest;
import com.pgmanagement.service.MaintenanceService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
@RequiredArgsConstructor
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    @PostMapping
    public ResponseEntity<MaintenanceResponseDto> createRequest(
            @Valid @RequestBody MaintenanceRequestDto request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(maintenanceService.createRequest(request));
    }

    @GetMapping
    public ResponseEntity<List<MaintenanceResponseDto>> getAllRequests() {

        return ResponseEntity.ok(
                maintenanceService.getAllRequests());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaintenanceResponseDto> getRequestById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                maintenanceService.getRequestById(id));
    }

    @GetMapping("/hostel/{hostelId}")
    public ResponseEntity<List<MaintenanceResponseDto>> getByHostel(
            @PathVariable Long hostelId) {

        return ResponseEntity.ok(
                maintenanceService.getByHostel(hostelId));
    }

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<MaintenanceResponseDto>> getByTenant(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                maintenanceService.getByTenant(tenantId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<MaintenanceResponseDto>> getByStatus(
            @PathVariable MaintenanceRequest.RequestStatus status) {

        return ResponseEntity.ok(
                maintenanceService.getByStatus(status));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<MaintenanceResponseDto> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody MaintenanceStatusDto request) {

        return ResponseEntity.ok(
                maintenanceService.updateStatus(id, request));
    }

    @PatchMapping("/{id}/assign/{staffId}")
    public ResponseEntity<MaintenanceResponseDto> assignStaff(
            @PathVariable Long id,
            @PathVariable Long staffId) {

        return ResponseEntity.ok(
                maintenanceService.assignStaff(id, staffId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRequest(
            @PathVariable Long id) {

        maintenanceService.deleteRequest(id);

        return ResponseEntity.noContent().build();
    }
}