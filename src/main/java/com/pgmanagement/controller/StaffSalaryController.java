package com.pgmanagement.controller;

import com.pgmanagement.dto.*;
import com.pgmanagement.service.StaffSalaryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff-salaries")
@RequiredArgsConstructor
public class StaffSalaryController {

    private final StaffSalaryService salaryService;

    @PostMapping
    public ResponseEntity<SalaryResponse> createSalary(
            @Valid @RequestBody SalaryRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(salaryService.createSalary(request));
    }

    @GetMapping
    public ResponseEntity<List<SalaryResponse>> getAllSalaries() {

        return ResponseEntity.ok(
                salaryService.getAllSalaries());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalaryResponse> getSalaryById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                salaryService.getSalaryById(id));
    }

    @GetMapping("/staff/{staffId}")
    public ResponseEntity<List<SalaryResponse>> getByStaff(
            @PathVariable Long staffId) {

        return ResponseEntity.ok(
                salaryService.getByStaff(staffId));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<SalaryResponse>> getPendingSalaries() {

        return ResponseEntity.ok(
                salaryService.getPendingSalaries());
    }

    @PatchMapping("/{id}/payment")
    public ResponseEntity<SalaryResponse> recordPayment(
            @PathVariable Long id,
            @Valid @RequestBody SalaryPaymentRequest request) {

        return ResponseEntity.ok(
                salaryService.recordPayment(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSalary(
            @PathVariable Long id) {

        salaryService.deleteSalary(id);

        return ResponseEntity.noContent().build();
    }
}