package com.expensetracker.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummaryResponse(
        int month,
        int year,
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal availableBalance,
        BigDecimal totalAllocatedBudget,
        BigDecimal budgetedExpenses,
        BigDecimal remainingMonthlyBudget,
        BigDecimal monthlySavings,
        String highestSpendingCategory,
        BigDecimal highestSpendingAmount,
        List<BudgetResponse> budgetUtilization,
        List<AnalyticsDtos.CategoryBreakdown> categoryExpenses,
        List<AnalyticsDtos.MonthlyPoint> monthlyTrend
) {
}
