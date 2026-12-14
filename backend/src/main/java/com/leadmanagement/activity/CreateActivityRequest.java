package com.leadmanagement.activity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateActivityRequest(
        @NotNull ActivityType type,
        @NotBlank @Size(max = 150) String subject,
        String details,
        LocalDateTime occurredAt
) {
}
