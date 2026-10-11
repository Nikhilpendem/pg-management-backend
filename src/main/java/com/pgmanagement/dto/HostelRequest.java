package com.pgmanagement.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HostelRequest {

    @NotBlank(message = "Hostel name is required")
    @Size(max = 150, message = "Hostel name must not exceed 150 characters")
    private String name;

    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State must not exceed 100 characters")
    private String state;

    @Pattern(regexp = "^[0-9]{6}$", message = "Pincode must contain exactly 6 digits")
    private String pincode;

    @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Enter a valid Indian mobile number")
    private String contactNumber;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
}