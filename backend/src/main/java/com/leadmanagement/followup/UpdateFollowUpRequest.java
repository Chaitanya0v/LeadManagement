package com.leadmanagement.followup;

import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record UpdateFollowUpRequest(
        @Size(max = 150) String title,
        String notes,
        LocalDateTime dueAt,
        FollowUpStatus status
) {
}
