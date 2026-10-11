package com.pgmanagement.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class RentRequest {

    @NotNull(message = "Tenant ID is required")
    @Positive(message = "Tenant ID must be positive")
    private Long tenantId;

    @NotNull(message = "Rent month is required")
    private LocalDate rentMonth;

    @NotNull(message = "Rent amount is required")
    @DecimalMin(value = "0.01", message = "Rent must be greater than zero")
    private BigDecimal amount;

    @NotNull(message = "Due date is required")
    private LocalDate dueDate;
}