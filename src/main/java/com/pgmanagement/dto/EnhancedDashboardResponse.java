package com.pgmanagement.dto;

import java.math.BigDecimal;

public record EnhancedDashboardResponse(

        long totalHostels,
        long totalRooms,
        long totalBeds,
        long occupiedBeds,
        long availableBeds,
        long activeTenants,

        double occupancyPercentage,

        BigDecimal expectedRent,
        BigDecimal collectedRent,
        BigDecimal pendingRent,

        BigDecimal totalExpenses,
        BigDecimal netIncome,

        long pendingMaintenance,
        long inProgressMaintenance,
        long resolvedMaintenance

) {
}