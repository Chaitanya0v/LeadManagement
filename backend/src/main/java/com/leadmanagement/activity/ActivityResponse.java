package com.leadmanagement.activity;

import com.leadmanagement.user.UserSummary;

import java.time.LocalDateTime;

public record ActivityResponse(
        Long id,
        Long leadId,
        String type,
        String subject,
        String details,
        LocalDateTime occurredAt,
        UserSummary user,
        LocalDateTime createdAt
) {

    public static ActivityResponse from(LeadActivity activity) {
        return new ActivityResponse(
                activity.getId(),
                activity.getLead().getId(),
                activity.getActivityType().name(),
                activity.getSubject(),
                activity.getDetails(),
                activity.getOccurredAt(),
                UserSummary.from(activity.getUser()),
                activity.getCreatedAt()
        );
    }
}
