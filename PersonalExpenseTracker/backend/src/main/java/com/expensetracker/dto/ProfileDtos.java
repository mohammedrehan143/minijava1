package com.expensetracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public final class ProfileDtos {

    private ProfileDtos() {
    }

    public record ProfileResponse(
            UUID id,
            String email,
            String fullName,
            String currency
    ) {
    }

    public record ProfileUpdateRequest(
            @NotBlank(message = "Full name cannot be empty")
            @Size(max = 100, message = "Full name must not exceed 100 characters")
            String fullName,

            @NotBlank(message = "Currency is required")
            @Pattern(regexp = "^(INR|USD|EUR|GBP|JPY|AUD|CAD)$", message = "Unsupported currency code")
            String currency
    ) {
    }
}
