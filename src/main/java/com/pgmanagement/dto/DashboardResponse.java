package com.pgmanagement.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class DashboardResponse {

    private long totalHostels;

    private long totalRooms;

    private long totalBeds;

    private long occupiedBeds;

    private long availableBeds;

    private long activeTenants;

    private BigDecimal expectedRent;

    private BigDecimal collectedRent;

    private BigDecimal pendingRent;
}