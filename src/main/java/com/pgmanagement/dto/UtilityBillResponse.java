package com.pgmanagement.dto;

import com.pgmanagement.entity.UtilityBill;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record UtilityBillResponse(

        Long id,

        Long hostelId,
        String hostelName,

        UtilityBill.UtilityType utilityType,

        String providerName,

        BigDecimal amount,

        LocalDate billDate,
        LocalDate dueDate,
        LocalDate paidDate,

        UtilityBill.PaymentStatus status,

        UtilityBill.PaymentMethod paymentMethod,

        String paymentReference,

        String notes,

        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}