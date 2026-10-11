package com.pgmanagement.controller;

import com.pgmanagement.dto.PaymentRequest;
import com.pgmanagement.dto.RentRequest;
import com.pgmanagement.dto.RentResponse;
import com.pgmanagement.service.RentService;
import com.pgmanagement.dto.RentGenerationResponse;

import java.time.YearMonth;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rents")
@RequiredArgsConstructor
public class RentController {

    private final RentService rentService;

    // CREATE RENT
    @PostMapping
    public ResponseEntity<RentResponse> createRent(
            @Valid @RequestBody RentRequest request) {

        RentResponse response = rentService.createRent(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL RENTS
    @GetMapping
    public ResponseEntity<List<RentResponse>> getAllRents() {

        return ResponseEntity.ok(
                rentService.getAllRents());
    }

    // GET TENANT RENT HISTORY
    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<RentResponse>> getRentsByTenant(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                rentService.getRentsByTenant(tenantId));
    }

    // GET PENDING RENTS
    @GetMapping("/pending")
    public ResponseEntity<List<RentResponse>> getPendingRents() {

        return ResponseEntity.ok(
                rentService.getPendingRents());
    }

    // GET RENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<RentResponse> getRentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                rentService.getRentById(id));
    }

    // RECORD PAYMENT
    @PatchMapping("/{id}/payment")
    public ResponseEntity<RentResponse> recordPayment(
            @PathVariable Long id,
            @Valid @RequestBody PaymentRequest request) {

        return ResponseEntity.ok(
                rentService.recordPayment(id, request));
    }

    @PostMapping("/generate")
    public ResponseEntity<RentGenerationResponse> generateMonthlyRent(
            @RequestParam Long hostelId,
            @RequestParam String month) {

        YearMonth rentMonth;

        try {
            rentMonth = YearMonth.parse(month);
        } catch (Exception exception) {
            throw new IllegalArgumentException(
                    "Invalid month format. Use YYYY-MM");
        }

        RentGenerationResponse response = rentService.generateMonthlyRent(
                hostelId,
                rentMonth);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<RentResponse>> getOverdueRents() {

            return ResponseEntity.ok(
                            rentService.getOverdueRents());
    }
}