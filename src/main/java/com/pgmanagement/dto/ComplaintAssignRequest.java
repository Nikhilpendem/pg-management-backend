package com.pgmanagement.dto;

import jakarta.validation.constraints.NotNull;

public record ComplaintAssignRequest(

        @NotNull Long staffId) {
}