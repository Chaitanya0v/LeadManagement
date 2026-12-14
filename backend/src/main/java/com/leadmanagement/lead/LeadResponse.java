package com.leadmanagement.lead;

import com.leadmanagement.user.UserSummary;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LeadResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String companyName,
        String jobTitle,
        String source,
        String status,
        BigDecimal estimatedValue,
        String requirements,
        UserSummary assignedTo,
        UserSummary createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static LeadResponse from(Lead lead) {
        return new LeadResponse(
                lead.getId(),
                lead.getFirstName(),
                lead.getLastName(),
                lead.getEmail(),
                lead.getPhone(),
                lead.getCompanyName(),
                lead.getJobTitle(),
                lead.getSource().name(),
                lead.getStatus().name(),
                lead.getEstimatedValue(),
                lead.getRequirements(),
                lead.getAssignedTo() == null ? null : UserSummary.from(lead.getAssignedTo()),
                UserSummary.from(lead.getCreatedBy()),
                lead.getCreatedAt(),
                lead.getUpdatedAt()
        );
    }
}
