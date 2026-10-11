package com.pgmanagement.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(

        @NotBlank @Size(max = 100) String fullName,

        @NotBlank @Email @Size(max = 150) String email,

        @NotBlank @Size(min = 8, max = 100) String password,

        @Size(max = 15) String phone) {
}