package com.pgmanagement.dto;

import com.pgmanagement.entity.Tenant;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class TenantResponse {

    private Long id;

    private String fullName;

    private String phone;

    private String email;

    private String permanentAddress;

    private String emergencyContactName;

    private String emergencyContactPhone;

    private LocalDate joiningDate;

    private LocalDate leavingDate;

    private Tenant.TenantStatus status;

    private Long hostelId;

    private Long roomId;

    private String roomNumber;

    private Long bedId;

    private Integer bedNumber;
}