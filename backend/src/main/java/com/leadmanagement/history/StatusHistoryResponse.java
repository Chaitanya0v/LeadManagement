package com.leadmanagement.history;

import com.leadmanagement.user.UserSummary;

import java.time.LocalDateTime;

public record StatusHistoryResponse(
        Long id,
        String oldStatus,
        String newStatus,
        String note,
        UserSummary changedBy,
        LocalDateTime changedAt
) {

    public static StatusHistoryResponse from(LeadStatusHistory history) {
        return new StatusHistoryResponse(
                history.getId(),
                history.getOldStatus() == null ? null : history.getOldStatus().name(),
                history.getNewStatus().name(),
                history.getNote(),
                UserSummary.from(history.getChangedBy()),
                history.getChangedAt()
        );
    }
}
