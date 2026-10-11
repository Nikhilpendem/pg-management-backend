package com.pgmanagement.service;

import com.pgmanagement.dto.ExpenseRequest;
import com.pgmanagement.dto.ExpenseResponse;
import com.pgmanagement.entity.Expense;
import com.pgmanagement.entity.Hostel;
import com.pgmanagement.entity.Owner;
import com.pgmanagement.repository.ExpenseRepository;
import com.pgmanagement.repository.HostelRepository;
import com.pgmanagement.repository.OwnerRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ExpenseService {

        private final ExpenseRepository expenseRepository;
        private final HostelRepository hostelRepository;
        private final OwnerRepository ownerRepository;

        // =====================================================
        // GET CURRENT LOGGED-IN OWNER
        // =====================================================

        private Owner getCurrentOwner() {

                Authentication authentication = SecurityContextHolder
                                .getContext()
                                .getAuthentication();

                if (authentication == null ||
                                authentication.getName() == null) {

                        throw new RuntimeException(
                                        "User is not authenticated");
                }

                Long ownerId;

                try {
                        ownerId = Long.parseLong(
                                        authentication.getName());

                } catch (NumberFormatException exception) {

                        throw new RuntimeException(
                                        "Invalid owner ID in authentication");
                }

                return ownerRepository.findById(ownerId)
                                .orElseThrow(() -> new RuntimeException(
                                                "Owner not found with id: " + ownerId));
        }

        // =====================================================
        // GET HOSTEL BELONGING TO CURRENT OWNER
        // =====================================================

        private Hostel getOwnerHostel(Long hostelId) {

                Owner owner = getCurrentOwner();

                return hostelRepository
                                .findByIdAndOwnerId(
                                                hostelId,
                                                owner.getId())
                                .orElseThrow(() -> new RuntimeException(
                                                "Hostel not found or does not belong to you"));
        }

        // =====================================================
        // CREATE EXPENSE
        // =====================================================

        public ExpenseResponse createExpense(
                        ExpenseRequest request) {

                Hostel hostel = getOwnerHostel(
                                request.getHostelId());

                Expense expense = Expense.builder()
                                .title(request.getTitle())
                                .category(request.getCategory())
                                .amount(request.getAmount())
                                .expenseDate(request.getExpenseDate())
                                .description(request.getDescription())
                                .paymentMethod(request.getPaymentMethod())
                                .hostel(hostel)
                                .build();

                Expense savedExpense = expenseRepository.save(expense);

                return mapToResponse(savedExpense);
        }

        // =====================================================
        // GET ALL EXPENSES OF CURRENT OWNER
        // =====================================================

        @Transactional(readOnly = true)
        public List<ExpenseResponse> getAllExpenses() {

                Owner owner = getCurrentOwner();

                return expenseRepository
                                .findAllByHostelOwnerId(owner.getId())
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =====================================================
        // GET EXPENSE BY ID
        // =====================================================

        @Transactional(readOnly = true)
        public ExpenseResponse getExpenseById(
                        Long id) {

                Owner owner = getCurrentOwner();

                Expense expense = expenseRepository
                                .findByIdAndHostelOwnerId(
                                                id,
                                                owner.getId())
                                .orElseThrow(() -> new RuntimeException(
                                                "Expense not found with id: " + id));

                return mapToResponse(expense);
        }

        // =====================================================
        // UPDATE EXPENSE
        // =====================================================

        public ExpenseResponse updateExpense(
                        Long id,
                        ExpenseRequest request) {

                Owner owner = getCurrentOwner();

                Expense expense = expenseRepository
                                .findByIdAndHostelOwnerId(
                                                id,
                                                owner.getId())
                                .orElseThrow(() -> new RuntimeException(
                                                "Expense not found with id: " + id));

                /*
                 * Verify that the requested hostel belongs
                 * to the logged-in owner.
                 */
                Hostel hostel = getOwnerHostel(
                                request.getHostelId());

                expense.setTitle(request.getTitle());
                expense.setCategory(request.getCategory());
                expense.setAmount(request.getAmount());
                expense.setExpenseDate(request.getExpenseDate());
                expense.setDescription(request.getDescription());
                expense.setPaymentMethod(request.getPaymentMethod());
                expense.setHostel(hostel);

                Expense updatedExpense = expenseRepository.save(expense);

                return mapToResponse(updatedExpense);
        }

        // =====================================================
        // DELETE EXPENSE
        // =====================================================

        public void deleteExpense(Long id) {

                Owner owner = getCurrentOwner();

                Expense expense = expenseRepository
                                .findByIdAndHostelOwnerId(
                                                id,
                                                owner.getId())
                                .orElseThrow(() -> new RuntimeException(
                                                "Expense not found with id: " + id));

                expenseRepository.delete(expense);
        }

        // =====================================================
        // GET EXPENSES BY DATE RANGE
        // =====================================================

        @Transactional(readOnly = true)
        public List<ExpenseResponse> getExpensesByDateRange(
                        LocalDate startDate,
                        LocalDate endDate) {

                if (startDate == null || endDate == null) {

                        throw new IllegalArgumentException(
                                        "Start date and end date are required");
                }

                if (startDate.isAfter(endDate)) {

                        throw new IllegalArgumentException(
                                        "Start date cannot be after end date");
                }

                Owner owner = getCurrentOwner();

                return expenseRepository
                                .findByExpenseDateBetweenAndHostelOwnerId(
                                                startDate,
                                                endDate,
                                                owner.getId())
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =====================================================
        // GET EXPENSES BY CATEGORY
        // =====================================================

        @Transactional(readOnly = true)
        public List<ExpenseResponse> getExpensesByCategory(
                        String category) {

                if (category == null ||
                                category.isBlank()) {

                        throw new IllegalArgumentException(
                                        "Category cannot be empty");
                }

                Owner owner = getCurrentOwner();

                return expenseRepository
                                .findByCategoryIgnoreCaseAndHostelOwnerId(
                                                category,
                                                owner.getId())
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =====================================================
        // GET EXPENSES BY HOSTEL
        // =====================================================

        @Transactional(readOnly = true)
        public List<ExpenseResponse> getExpensesByHostel(
                        Long hostelId) {

                /*
                 * Verify hostel ownership before fetching
                 * hostel-specific expenses.
                 */
                getOwnerHostel(hostelId);

                Owner owner = getCurrentOwner();

                return expenseRepository
                                .findByHostelIdAndHostelOwnerId(
                                                hostelId,
                                                owner.getId())
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =====================================================
        // ENTITY TO RESPONSE MAPPING
        // =====================================================

        private ExpenseResponse mapToResponse(
                        Expense expense) {

                return ExpenseResponse.builder()
                                .id(expense.getId())
                                .hostelId(
                                                expense.getHostel().getId())
                                .title(expense.getTitle())
                                .category(expense.getCategory())
                                .amount(expense.getAmount())
                                .expenseDate(expense.getExpenseDate())
                                .description(expense.getDescription())
                                .paymentMethod(expense.getPaymentMethod())
                                .createdAt(expense.getCreatedAt())
                                .updatedAt(expense.getUpdatedAt())
                                .build();
        }
}