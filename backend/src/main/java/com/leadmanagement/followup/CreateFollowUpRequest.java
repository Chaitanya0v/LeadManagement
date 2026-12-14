package com.leadmanagement.followup;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateFollowUpRequest(
        @NotBlank @Size(max = 150) String title,
        String notes,
        @NotNull LocalDateTime dueAt,
        @Positive Long assignedToId
) {
}
