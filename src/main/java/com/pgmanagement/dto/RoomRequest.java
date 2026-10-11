package com.pgmanagement.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoomRequest {

    @NotNull(message = "Hostel ID is required")
    @Positive(message = "Hostel ID must be positive")
    private Long hostelId;

    @NotBlank(message = "Room number is required")
    @Size(max = 20, message = "Room number must not exceed 20 characters")
    private String roomNumber;

    @NotNull(message = "Sharing capacity is required")
    @Min(value = 1, message = "Sharing capacity must be at least 1")
    @Max(value = 20, message = "Sharing capacity must not exceed 20")
    private Integer sharingCapacity;

    @NotNull(message = "Floor is required")
    @Min(value = 0, message = "Floor cannot be negative")
    private Integer floor;
}