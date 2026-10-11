package com.pgmanagement.controller;

import com.pgmanagement.dto.ExpenseRequest;
import com.pgmanagement.dto.ExpenseResponse;
import com.pgmanagement.service.ExpenseService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

        private final ExpenseService expenseService;

        // =====================================================
        // CREATE EXPENSE
        // =====================================================

        @PostMapping
        public ResponseEntity<ExpenseResponse> createExpense(
                        @Valid @RequestBody ExpenseRequest request) {

                ExpenseResponse response = expenseService.createExpense(request);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(response);
        }

        // =====================================================
        // GET ALL EXPENSES OF CURRENT OWNER
        // =====================================================

        @GetMapping
        public ResponseEntity<List<ExpenseResponse>> getAllExpenses() {

                return ResponseEntity.ok(
                                expenseService.getAllExpenses());
        }

        // =====================================================
        // GET EXPENSE BY ID
        // =====================================================

        @GetMapping("/{id}")
        public ResponseEntity<ExpenseResponse> getExpenseById(
                        @PathVariable Long id) {

                return ResponseEntity.ok(
                                expenseService.getExpenseById(id));
        }

        // =====================================================
        // UPDATE EXPENSE
        // =====================================================

        @PutMapping("/{id}")
        public ResponseEntity<ExpenseResponse> updateExpense(
                        @PathVariable Long id,
                        @Valid @RequestBody ExpenseRequest request) {

                return ResponseEntity.ok(
                                expenseService.updateExpense(
                                                id,
                                                request));
        }

        // =====================================================
        // DELETE EXPENSE
        // =====================================================

        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deleteExpense(
                        @PathVariable Long id) {

                expenseService.deleteExpense(id);

                return ResponseEntity
                                .noContent()
                                .build();
        }

        // =====================================================
        // DATE RANGE FILTER
        // =====================================================

        @GetMapping("/date-range")
        public ResponseEntity<List<ExpenseResponse>> getByDateRange(
                        @RequestParam LocalDate startDate,
                        @RequestParam LocalDate endDate) {

                return ResponseEntity.ok(
                                expenseService.getExpensesByDateRange(
                                                startDate,
                                                endDate));
        }

        // =====================================================
        // CATEGORY FILTER
        // =====================================================

        @GetMapping("/category/{category}")
        public ResponseEntity<List<ExpenseResponse>> getByCategory(
                        @PathVariable String category) {

                return ResponseEntity.ok(
                                expenseService.getExpensesByCategory(
                                                category));
        }

        // =====================================================
        // GET EXPENSES BY HOSTEL
        // =====================================================

        @GetMapping("/hostel/{hostelId}")
        public ResponseEntity<List<ExpenseResponse>> getByHostel(
                        @PathVariable Long hostelId) {

                return ResponseEntity.ok(
                                expenseService.getExpensesByHostel(
                                                hostelId));
        }
}