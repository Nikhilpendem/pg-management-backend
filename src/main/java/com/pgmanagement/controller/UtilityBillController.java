package com.pgmanagement.controller;

import com.pgmanagement.dto.*;
import com.pgmanagement.entity.UtilityBill;
import com.pgmanagement.service.UtilityBillService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/utility-bills")
@RequiredArgsConstructor
public class UtilityBillController {

    private final UtilityBillService billService;

    @PostMapping
    public ResponseEntity<UtilityBillResponse> createBill(
            @Valid @RequestBody UtilityBillRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(billService.createBill(request));
    }

    @GetMapping
    public ResponseEntity<List<UtilityBillResponse>> getAllBills() {

        return ResponseEntity.ok(
                billService.getAllBills());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UtilityBillResponse> getBillById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                billService.getBillById(id));
    }

    @GetMapping("/hostel/{hostelId}")
    public ResponseEntity<List<UtilityBillResponse>> getByHostel(
            @PathVariable Long hostelId) {

        return ResponseEntity.ok(
                billService.getByHostel(hostelId));
    }

    @GetMapping("/type/{utilityType}")
    public ResponseEntity<List<UtilityBillResponse>> getByType(
            @PathVariable UtilityBill.UtilityType utilityType) {

        return ResponseEntity.ok(
                billService.getByType(utilityType));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<UtilityBillResponse>> getPendingBills() {

        return ResponseEntity.ok(
                billService.getPendingBills());
    }

    @PutMapping("/{id}")
    public ResponseEntity<UtilityBillResponse> updateBill(
            @PathVariable Long id,
            @Valid @RequestBody UtilityBillRequest request) {

        return ResponseEntity.ok(
                billService.updateBill(id, request));
    }

    @PatchMapping("/{id}/payment")
    public ResponseEntity<UtilityBillResponse> markAsPaid(
            @PathVariable Long id,
            @Valid @RequestBody UtilityPaymentRequest request) {

        return ResponseEntity.ok(
                billService.markAsPaid(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBill(
            @PathVariable Long id) {

        billService.deleteBill(id);

        return ResponseEntity.noContent().build();
    }
}