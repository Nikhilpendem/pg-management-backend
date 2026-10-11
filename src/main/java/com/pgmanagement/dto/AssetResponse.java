package com.pgmanagement.dto;

import com.pgmanagement.entity.Asset.AssetCondition;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AssetResponse(

        Long id,

        Long hostelId,
        String hostelName,

        String assetName,
        String category,

        Integer quantity,
        Integer availableQuantity,

        BigDecimal purchasePrice,

        AssetCondition condition,

        String location,
        String notes,

        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}