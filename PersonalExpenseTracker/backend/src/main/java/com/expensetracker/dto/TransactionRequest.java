package com.expensetracker.dto;

import com.expensetracker.validation.TransactionTypeValidator;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionRequest(
        @NotBlank(message = "Title cannot be empty")
        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        @DecimalMax(value = "1000000.00", message = "Transaction amount cannot exceed ₹10,00,000")
        @Digits(integer = 10, fraction = 2, message = "Amount can have at most 10 integer digits and 2 decimal places")
        BigDecimal amount,

        @NotBlank(message = "Transaction type is required")
        @TransactionTypeValidator
        String type,

        @NotNull(message = "Category is required")
        UUID categoryId,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        @NotNull(message = "Transaction date is required")
        LocalDate transactionDate
) {
}
