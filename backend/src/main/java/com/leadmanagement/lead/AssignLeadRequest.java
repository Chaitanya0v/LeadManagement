package com.leadmanagement.lead;

import jakarta.validation.constraints.Positive;

public record AssignLeadRequest(@Positive Long assignedToId) {
}
