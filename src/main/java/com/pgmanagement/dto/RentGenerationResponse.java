package com.pgmanagement.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RentGenerationResponse {

    private Long hostelId;

    private String month;

    private int totalActiveTenants;

    private int rentsGenerated;

    private int rentsSkipped;

    private String message;
}