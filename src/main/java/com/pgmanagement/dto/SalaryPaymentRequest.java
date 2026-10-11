package com.pgmanagement.dto;

import com.pgmanagement.entity.StaffSalary;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalaryPaymentRequest(

        @NotNull @DecimalMin("0.01") BigDecimal paidAmount,

        @NotNull LocalDate paidDate,

        @NotNull StaffSalary.PaymentMethod paymentMethod,

        String paymentReference) {
}