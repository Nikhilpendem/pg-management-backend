package com.pgmanagement.dto;

import java.math.BigDecimal;

public record ReportResponse(

        long totalHostels,
        long totalRooms,
        long totalBeds,
        long occupiedBeds,
        long availableBeds,
        long activeTenants,

        BigDecimal expectedRent,
        BigDecimal collectedRent,
        BigDecimal pendingRent,

        BigDecimal totalExpenses,

        long pendingMaintenance,
        long inProgressMaintenance,
        long resolvedMaintenance

) {
}