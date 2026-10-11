package com.pgmanagement.entity;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;


@Entity
@Table(name = "staff_salaries", uniqueConstraints = @UniqueConstraint(columnNames = { "staff_id", "salary_month" }))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaffSalary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", nullable = false)
    private Staff staff;

    @Column(name = "salary_month", nullable = false)
    private LocalDate salaryMonth;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal paidAmount;

    private LocalDate paidDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    private String paymentReference;

    private String notes;

    public enum PaymentStatus {
        PENDING,
        PARTIALLY_PAID,
        PAID
    }

    public enum PaymentMethod {
        CASH,
        UPI,
        BANK_TRANSFER
    }

    @PrePersist
    protected void onCreate() {
        if (paidAmount == null) {
            paidAmount = BigDecimal.ZERO;
        }

        if (status == null) {
            status = PaymentStatus.PENDING;
        }
    }
}