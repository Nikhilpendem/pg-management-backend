package com.pgmanagement.controller;

import com.pgmanagement.dto.*;
import com.pgmanagement.service.VisitorService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/visitors")
@RequiredArgsConstructor
public class VisitorController {

    private final VisitorService visitorService;

    @PostMapping
    public ResponseEntity<VisitorResponse> createVisitor(
            @Valid @RequestBody VisitorRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(visitorService.createVisitor(request));
    }

    @GetMapping
    public ResponseEntity<List<VisitorResponse>> getAllVisitors() {

        return ResponseEntity.ok(
                visitorService.getAllVisitors());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VisitorResponse> getVisitorById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                visitorService.getVisitorById(id));
    }

    @GetMapping("/hostel/{hostelId}")
    public ResponseEntity<List<VisitorResponse>> getByHostel(
            @PathVariable Long hostelId) {

        return ResponseEntity.ok(
                visitorService.getByHostel(hostelId));
    }

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<VisitorResponse>> getByTenant(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                visitorService.getByTenant(tenantId));
    }

    @GetMapping("/active")
    public ResponseEntity<List<VisitorResponse>> getActiveVisitors() {

        return ResponseEntity.ok(
                visitorService.getActiveVisitors());
    }

    @PatchMapping("/{id}/checkout")
    public ResponseEntity<VisitorResponse> checkoutVisitor(
            @PathVariable Long id,
            @Valid @RequestBody VisitorCheckoutRequest request) {

        return ResponseEntity.ok(
                visitorService.checkoutVisitor(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVisitor(
            @PathVariable Long id) {

        visitorService.deleteVisitor(id);

        return ResponseEntity.noContent().build();
    }
}