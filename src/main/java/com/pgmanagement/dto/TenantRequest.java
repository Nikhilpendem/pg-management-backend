package com.pgmanagement.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class TenantRequest {

    @NotBlank(message = "Full name is required")
    @Size(max = 100)
    private String fullName;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Enter a valid Indian mobile number")
    private String phone;

    @Email(message = "Enter a valid email")
    @Size(max = 150)
    private String email;

    @Size(max = 255)
    private String permanentAddress;

    @Size(max = 100)
    private String emergencyContactName;

    @Pattern(regexp = "^$|^[6-9][0-9]{9}$", message = "Enter a valid emergency contact number")
    private String emergencyContactPhone;

    @NotNull(message = "Joining date is required")
    private LocalDate joiningDate;

    @NotNull(message = "Bed ID is required")
    @Positive(message = "Bed ID must be positive")
    private Long bedId;
}