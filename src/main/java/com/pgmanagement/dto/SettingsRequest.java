package com.pgmanagement.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SettingsRequest {

    @NotNull(message = "Hostel ID is required")
    @Positive(message = "Hostel ID must be positive")
    private Long hostelId;

    @NotNull(message = "Default rent is required")
    @DecimalMin(value = "0.01", message = "Default rent must be greater than zero")
    private BigDecimal defaultRent;

    @NotNull(message = "Rent due day is required")
    @Min(value = 1, message = "Due day must be between 1 and 28")
    @Max(value = 28, message = "Due day must be between 1 and 28")
    private Integer rentDueDay;

    @NotNull(message = "Late fee is required")
    @DecimalMin(value = "0.00", message = "Late fee cannot be negative")
    private BigDecimal lateFee;

    @NotNull(message = "Grace period is required")
    @Min(value = 0, message = "Grace period cannot be negative")
    @Max(value = 30, message = "Grace period cannot exceed 30 days")
    private Integer gracePeriodDays;

    @Size(max = 1000, message = "Payment instructions cannot exceed 1000 characters")
    private String paymentInstructions;

    @NotNull(message = "Notification setting is required")
    private Boolean notificationsEnabled;
}