package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        UUID categoryId,
        String categoryName,
        String categoryColor,
        String categoryIcon,
        String title,
        BigDecimal amount,
        BigDecimal signedAmount,
        String type,
        String description,
        LocalDate transactionDate,
        OffsetDateTime createdAt
) {
}
