package com.pgmanagement.dto;

import com.pgmanagement.entity.Rent.PaymentMethod;
import com.pgmanagement.entity.Rent.RentStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
public class RentResponse {

    private Long id;

    private Long tenantId;

    private String tenantName;

    private String roomNumber;

    private Integer bedNumber;

    private LocalDate rentMonth;

    private BigDecimal amount;

    private LocalDate dueDate;

    private RentStatus status;

    private PaymentMethod paymentMethod;

    private LocalDate paidDate;

    private String paymentReference;
}