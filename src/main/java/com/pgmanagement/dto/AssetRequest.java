package com.pgmanagement.dto;

import com.pgmanagement.entity.Asset.AssetCondition;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AssetRequest(

        @NotNull Long hostelId,

        @NotBlank @Size(max = 100) String assetName,

        @NotBlank @Size(max = 100) String category,

        @NotNull @Min(1) Integer quantity,

        @DecimalMin(value = "0.0") BigDecimal purchasePrice,

        @NotNull AssetCondition condition,

        @Size(max = 100) String location,

        @Size(max = 1000) String notes) {
}