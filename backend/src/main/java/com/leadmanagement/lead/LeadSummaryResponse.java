package com.leadmanagement.lead;

import com.leadmanagement.user.UserSummary;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LeadSummaryResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String companyName,
        String status,
        String source,
        BigDecimal estimatedValue,
        UserSummary assignedTo,
        LocalDateTime createdAt
) {

    public static LeadSummaryResponse from(Lead lead) {
        return new LeadSummaryResponse(
                lead.getId(),
                lead.getFirstName(),
                lead.getLastName(),
                lead.getEmail(),
                lead.getPhone(),
                lead.getCompanyName(),
                lead.getStatus().name(),
                lead.getSource().name(),
                lead.getEstimatedValue(),
                lead.getAssignedTo() == null ? null : UserSummary.from(lead.getAssignedTo()),
                lead.getCreatedAt()
        );
    }
}
