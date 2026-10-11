package com.pgmanagement.dto;

import com.pgmanagement.entity.Asset.AssetCondition;

import jakarta.validation.constraints.NotNull;

public record AssetConditionRequest(

        @NotNull AssetCondition condition) {
}