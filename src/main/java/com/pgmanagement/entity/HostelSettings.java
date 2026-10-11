package com.pgmanagement.entity;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hostel_settings", uniqueConstraints = @UniqueConstraint(columnNames = "hostel_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HostelSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hostel_id", nullable = false, unique = true)
    private Hostel hostel;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal defaultRent;

    @Column(nullable = false)
    private Integer rentDueDay;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal lateFee;

    @Column(nullable = false)
    private Integer gracePeriodDays;

    @Column(length = 1000)
    private String paymentInstructions;

    @Column(nullable = false)
    private Boolean notificationsEnabled;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}