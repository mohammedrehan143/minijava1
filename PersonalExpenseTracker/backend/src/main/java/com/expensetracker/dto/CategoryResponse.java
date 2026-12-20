package com.expensetracker.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CategoryResponse(
        UUID id,
        String name,
        String type,
        String color,
        String icon,
        OffsetDateTime createdAt
) {
}
