package com.leadmanagement.lead;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateLeadRequest(
        @NotBlank @Size(max = 50) String firstName,
        @Size(max = 50) String lastName,
        @Email @Size(max = 150) String email,
        @Size(max = 30) String phone,
        @Size(max = 150) String companyName,
        @Size(max = 100) String jobTitle,
        LeadSource source,
        @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal estimatedValue,
        String requirements,
        @Positive Long assignedToId
) {
}
