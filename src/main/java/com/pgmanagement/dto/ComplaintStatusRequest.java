package com.pgmanagement.dto;

import com.pgmanagement.entity.Complaint.ComplaintStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ComplaintStatusRequest(

        @NotNull ComplaintStatus status,

        @Size(max = 2000) String resolutionNotes) {
}