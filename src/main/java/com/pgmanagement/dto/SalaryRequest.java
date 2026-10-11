package com.pgmanagement.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record SalaryRequest(

        @NotNull Long staffId,

        @NotNull LocalDate salaryMonth,

        @NotNull @DecimalMin("0.01") BigDecimal amount,

        String notes) {
}