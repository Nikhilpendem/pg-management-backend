package com.pgmanagement.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class AnnouncementResponse {

    private Long id;

    private Long hostelId;

    private String title;

    private String message;

    private LocalDateTime createdAt;
}