package com.pgmanagement.controller;

import com.pgmanagement.dto.*;
import com.pgmanagement.entity.Complaint;
import com.pgmanagement.service.ComplaintService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    @PostMapping
    public ResponseEntity<ComplaintResponse> createComplaint(
            @Valid @RequestBody ComplaintRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(complaintService.createComplaint(request));
    }

    @GetMapping
    public ResponseEntity<List<ComplaintResponse>> getAllComplaints() {

        return ResponseEntity.ok(
                complaintService.getAllComplaints());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplaintResponse> getComplaintById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                complaintService.getComplaintById(id));
    }

    @GetMapping("/hostel/{hostelId}")
    public ResponseEntity<List<ComplaintResponse>> getByHostel(
            @PathVariable Long hostelId) {

        return ResponseEntity.ok(
                complaintService.getByHostel(hostelId));
    }

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<ComplaintResponse>> getByTenant(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                complaintService.getByTenant(tenantId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ComplaintResponse>> getByStatus(
            @PathVariable Complaint.ComplaintStatus status) {

        return ResponseEntity.ok(
                complaintService.getByStatus(status));
    }

    @GetMapping("/staff/{staffId}")
    public ResponseEntity<List<ComplaintResponse>> getByStaff(
            @PathVariable Long staffId) {

        return ResponseEntity.ok(
                complaintService.getByStaff(staffId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ComplaintResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ComplaintStatusRequest request) {

        return ResponseEntity.ok(
                complaintService.updateStatus(id, request));
    }

    @PatchMapping("/{id}/assign")
    public ResponseEntity<ComplaintResponse> assignStaff(
            @PathVariable Long id,
            @Valid @RequestBody ComplaintAssignRequest request) {

        return ResponseEntity.ok(
                complaintService.assignStaff(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComplaint(
            @PathVariable Long id) {

        complaintService.deleteComplaint(id);

        return ResponseEntity.noContent().build();
    }
}