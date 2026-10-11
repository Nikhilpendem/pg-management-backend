package com.pgmanagement.dto;

import com.pgmanagement.entity.StaffSalary;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalaryResponse(

        Long id,
        Long staffId,
        String staffName,
        Long hostelId,
        LocalDate salaryMonth,
        BigDecimal amount,
        BigDecimal paidAmount,
        BigDecimal remainingAmount,
        LocalDate paidDate,
        StaffSalary.PaymentStatus status,
        StaffSalary.PaymentMethod paymentMethod,
        String paymentReference,
        String notes) {
}