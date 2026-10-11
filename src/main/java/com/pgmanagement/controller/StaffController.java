package com.pgmanagement.controller;

import com.pgmanagement.dto.StaffRequest;
import com.pgmanagement.dto.StaffResponse;
import com.pgmanagement.service.StaffService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @PostMapping
    public ResponseEntity<StaffResponse> createStaff(
            @Valid @RequestBody StaffRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(staffService.createStaff(request));
    }

    @GetMapping
    public ResponseEntity<List<StaffResponse>> getAllStaff() {

        return ResponseEntity.ok(
                staffService.getAllStaff());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StaffResponse> getStaffById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                staffService.getStaffById(id));
    }

    @GetMapping("/hostel/{hostelId}")
    public ResponseEntity<List<StaffResponse>> getStaffByHostel(
            @PathVariable Long hostelId) {

        return ResponseEntity.ok(
                staffService.getStaffByHostel(hostelId));
    }

    @GetMapping("/hostel/{hostelId}/active")
    public ResponseEntity<List<StaffResponse>> getActiveStaffByHostel(
            @PathVariable Long hostelId) {

        return ResponseEntity.ok(
                staffService.getActiveStaffByHostel(hostelId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StaffResponse> updateStaff(
            @PathVariable Long id,
            @Valid @RequestBody StaffRequest request) {

        return ResponseEntity.ok(
                staffService.updateStaff(id, request));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<StaffResponse> deactivateStaff(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                staffService.deactivateStaff(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStaff(
            @PathVariable Long id) {

        staffService.deleteStaff(id);

        return ResponseEntity.noContent().build();
    }
}