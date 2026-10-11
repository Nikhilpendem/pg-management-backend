package com.pgmanagement.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record VisitorCheckoutRequest(

        @NotNull LocalDateTime checkOutTime) {
}