package com.pgmanagement.dto;

public record AuthResponse(

        String accessToken,

        String refreshToken,
        
        String tokenType,

        Long ownerId,

        String fullName,

        String email) {
}