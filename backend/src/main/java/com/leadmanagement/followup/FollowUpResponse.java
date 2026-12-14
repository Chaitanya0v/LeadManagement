package com.leadmanagement.followup;

import com.leadmanagement.user.UserSummary;

import java.time.LocalDateTime;

public record FollowUpResponse(
        Long id,
        Long leadId,
        String title,
        String notes,
        LocalDateTime dueAt,
        String status,
        LocalDateTime completedAt,
        UserSummary assignedTo,
        UserSummary createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static FollowUpResponse from(FollowUp followUp) {
        return new FollowUpResponse(
                followUp.getId(),
                followUp.getLead().getId(),
                followUp.getTitle(),
                followUp.getNotes(),
                followUp.getDueAt(),
                followUp.getStatus().name(),
                followUp.getCompletedAt(),
                UserSummary.from(followUp.getAssignedTo()),
                UserSummary.from(followUp.getCreatedBy()),
                followUp.getCreatedAt(),
                followUp.getUpdatedAt()
        );
    }
}
