package com.pgmanagement.dto;

import com.pgmanagement.entity.UtilityBill;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UtilityPaymentRequest(

        @NotNull LocalDate paidDate,

        @NotNull UtilityBill.PaymentMethod paymentMethod,

        String paymentReference) {
}