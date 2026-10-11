package com.pgmanagement.dto;

import com.pgmanagement.entity.Staff;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StaffRequest(

        @NotNull(message = "Hostel ID is required") Long hostelId,

        @NotBlank(message = "Full name is required") @Size(max = 100) String fullName,

        @NotBlank(message = "Phone number is required") @Size(max = 15) String phone,

        @Email(message = "Invalid email format") @Size(max = 100) String email,

        @NotNull(message = "Staff role is required") Staff.StaffRole role,

        @DecimalMin(value = "0.0", message = "Salary cannot be negative") BigDecimal salary,

        LocalDate joiningDate,

        LocalDate leavingDate,

        Staff.StaffStatus status,

        @Size(max = 500) String address,

        @Size(max = 1000) String notes) {
}