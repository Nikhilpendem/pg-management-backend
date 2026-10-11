package com.pgmanagement.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class HostelResponse {

    private Long id;

    private String name;

    private String address;

    private String city;

    private String state;

    private String pincode;

    private String contactNumber;

    private String description;

    private Boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}