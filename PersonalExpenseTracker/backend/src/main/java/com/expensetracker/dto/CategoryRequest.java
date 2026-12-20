package com.expensetracker.dto;

import com.expensetracker.validation.TransactionTypeValidator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Category name cannot be empty")
        @Size(max = 60, message = "Category name must not exceed 60 characters")
        String name,

        @NotBlank(message = "Category type is required")
        @TransactionTypeValidator
        String type,

        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Color must be a valid hex code (e.g. #4F46E5)")
        String color,

        @Size(max = 40, message = "Icon name must not exceed 40 characters")
        String icon
) {
}
