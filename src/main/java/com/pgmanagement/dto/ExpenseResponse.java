package com.pgmanagement.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class ExpenseResponse {

    private Long id;

    private Long hostelId;

    private String title;

    private String category;

    private BigDecimal amount;

    private LocalDate expenseDate;

    private String description;

    private String paymentMethod;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}