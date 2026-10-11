package com.pgmanagement.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class SettingsResponse {

    private Long id;

    private Long hostelId;

    private BigDecimal defaultRent;

    private Integer rentDueDay;

    private BigDecimal lateFee;

    private Integer gracePeriodDays;

    private String paymentInstructions;

    private Boolean notificationsEnabled;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}