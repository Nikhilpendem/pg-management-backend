package com.pgmanagement.repository;

import com.pgmanagement.entity.Expense;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository
                extends JpaRepository<Expense, Long> {

        // =====================================================
        // OWNER-SCOPED QUERIES
        // =====================================================

        List<Expense> findAllByHostelOwnerId(
                        Long ownerId);

        Optional<Expense> findByIdAndHostelOwnerId(
                        Long expenseId,
                        Long ownerId);

        List<Expense> findByHostelIdAndHostelOwnerId(
                        Long hostelId,
                        Long ownerId);

        List<Expense> findByExpenseDateBetweenAndHostelOwnerId(
                        LocalDate startDate,
                        LocalDate endDate,
                        Long ownerId);

        List<Expense> findByCategoryIgnoreCaseAndHostelOwnerId(
                        String category,
                        Long ownerId);

        // =====================================================
        // EXISTING COMPATIBILITY QUERIES
        // =====================================================

        List<Expense> findByExpenseDateBetween(
                        LocalDate startDate,
                        LocalDate endDate);

        List<Expense> findByCategoryIgnoreCase(
                        String category);

}