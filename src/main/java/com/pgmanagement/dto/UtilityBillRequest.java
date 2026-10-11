package com.pgmanagement.dto;

import com.pgmanagement.entity.UtilityBill;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UtilityBillRequest(

        @NotNull Long hostelId,

        @NotNull UtilityBill.UtilityType utilityType,

        @NotBlank @Size(max = 150) String providerName,

        @NotNull @DecimalMin("0.01") BigDecimal amount,

        @NotNull LocalDate billDate,

        LocalDate dueDate,

        String notes) {
}