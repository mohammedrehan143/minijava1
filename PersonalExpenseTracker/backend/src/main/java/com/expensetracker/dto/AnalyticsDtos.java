package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class AnalyticsDtos {

    private AnalyticsDtos() {
    }

    public record MonthlyPoint(
            int year,
            int month,
            String label,
            BigDecimal income,
            BigDecimal expenses,
            BigDecimal savings
    ) {
    }

    public record CategoryBreakdown(
            UUID categoryId,
            String categoryName,
            String color,
            String icon,
            BigDecimal amount,
            BigDecimal percentage
    ) {
    }

    public record DailyTrendPoint(
            LocalDate date,
            BigDecimal income,
            BigDecimal expenses
    ) {
    }
}
