package com.pgmanagement.entity;



import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "visitors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Visitor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hostel_id", nullable = false)
    private Hostel hostel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @Column(nullable = false, length = 100)
    private String visitorName;

    @Column(nullable = false, length = 15)
    private String visitorPhone;

    @Column(length = 100)
    private String relationship;

    @Column(nullable = false, length = 500)
    private String purpose;

    @Column(nullable = false)
    private LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VisitorStatus status;

    @Column(length = 1000)
    private String notes;

    public enum VisitorStatus {
        CHECKED_IN,
        CHECKED_OUT
    }

    @PrePersist
    protected void onCreate() {

        if (checkInTime == null) {
            checkInTime = LocalDateTime.now();
        }

        if (status == null) {
            status = VisitorStatus.CHECKED_IN;
        }
    }
}