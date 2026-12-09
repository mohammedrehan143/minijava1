package service;

import model.Expense;
import report.ExpenseReport;
import report.Reporting;

import java.util.Map;

/**
 * Service coordinating report generation and financial insights.
 */
public class ReportService {
    private final ExpenseService expenseService;
    private final BudgetService budgetService;

    public ReportService(ExpenseService expenseService, BudgetService budgetService) {
        this.expenseService = expenseService;
        this.budgetService = budgetService;
    }

    public void printFullReport(int month) {
        Reporting report = new ExpenseReport(expenseService, budgetService, month);
        report.generateSummaryReport();
        printFinancialInsights();
    }

    public void printFinancialInsights() {
        System.out.println("  [4] FINANCIAL INSIGHTS");
        if (expenseService.isEmpty()) {
            System.out.println("  No expenses recorded yet. Add expenses to see financial insights.");
            return;
        }

        double fixedTotal = 0.0;
        double variableTotal = 0.0;
        for (Expense e : expenseService.getAllExpenses()) {
            if ("Variable".equals(e.getExpenseType())) {
                variableTotal += e.calculateEffectiveAmount();
            } else {
                fixedTotal += e.calculateEffectiveAmount();
            }
        }
        double total = fixedTotal + variableTotal;
        System.out.printf("  - Fixed/Committed Spending : INR %,.2f (%.1f%%)%n",
                fixedTotal, Reporting.calculatePercentage(fixedTotal, total));
        System.out.printf("  - Variable Spending        : INR %,.2f (%.1f%%)%n",
                variableTotal, Reporting.calculatePercentage(variableTotal, total));

        String topCategory = "N/A";
        double topAmount = -1.0;
        for (Map.Entry<String, Double> entry : expenseService.getCategoryTotals().entrySet()) {
            if (entry.getValue() > topAmount) {
                topAmount = entry.getValue();
                topCategory = entry.getKey();
            }
        }
        System.out.printf("  - Top Spending Category    : %s (INR %,.2f)%n", topCategory, topAmount);
        System.out.printf("  - Total Records Created    : %d (Session Counter)%n",
                Expense.getTotalRecordsCreated());
    }
}
