package com.leadmanagement.lead;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChangeLeadStatusRequest(
        @NotNull LeadStatus status,
        @Size(max = 255) String note
) {
}
