package report;

import exceptions.InvalidExpenseException;
import model.BudgetStatus;
import model.Expense;
import service.BudgetService;
import service.ExpenseService;

import java.util.Map;

/**
 * Generates comprehensive expense and budget reports.
 * Implements Reporting interface and contains an inner report class SummarySection (Module 2).
 */
public class ExpenseReport implements Reporting {
    private final ExpenseService expenseService;
    private final BudgetService budgetService;
    private final int targetMonth;

    public ExpenseReport(ExpenseService expenseService, BudgetService budgetService, int targetMonth) {
        this.expenseService = expenseService;
        this.budgetService = budgetService;
        this.targetMonth = targetMonth;
    }

    /**
     * Inner report class (Module 2) accessing outer report services and interface helpers.
     */
    public class SummarySection {
        public String buildOverviewBlock() {
            StringBuilder sb = new StringBuilder();
            int totalRecords = expenseService.countExpensesRecursively();
            double totalExpenditure = expenseService.calculateTotal();
            double averageExpense = expenseService.calculateAverageExpense();
            Expense highest = expenseService.findHighestExpense();
            Expense lowest = expenseService.findLowestExpense();

            sb.append(String.format("  Total Expense Records (Recursive Count): %d%n", totalRecords));
            sb.append(String.format("  Total Expenditure (All Time)           : %s%n", formatCurrency(totalExpenditure)));
            sb.append(String.format("  Average Expense                        : %s%n", formatCurrency(averageExpense)));
            if (highest != null) {
                sb.append(String.format("  Highest Expense                        : %s (%s)%n",
                        formatCurrency(highest.calculateEffectiveAmount()), highest.getTitle()));
            } else {
                sb.append("  Highest Expense                        : N/A\n");
            }
            if (lowest != null) {
                sb.append(String.format("  Lowest Expense                         : %s (%s)%n",
                        formatCurrency(lowest.calculateEffectiveAmount()), lowest.getTitle()));
            } else {
                sb.append("  Lowest Expense                         : N/A\n");
            }
            return sb.toString();
        }

        public String buildMonthlyBudgetBlock() {
            StringBuilder sb = new StringBuilder();
            budgetService.recalculateMonthlyExpenses(expenseService.getAllExpenses());
            try {
                double monthlySpent = budgetService.getMonthlyExpense(targetMonth);
                double monthlyBudget = budgetService.getMonthlyBudget(targetMonth);
                double remaining = budgetService.getRemainingBudget(targetMonth);
                double utilization = budgetService.getBudgetUtilizationPercentage(targetMonth);
                BudgetStatus status = budgetService.checkBudgetStatus(targetMonth);

                // Type casting demonstration: narrowing double percentage to int bar blocks (Module 1)
                int filledBlocks = (int) Math.min(20, Math.round((utilization / 100.0) * 20));
                StringBuilder bar = new StringBuilder("[");
                for (int i = 0; i < 20; i++) {
                    bar.append(i < filledBlocks ? '#' : '-');
                }
                bar.append("]");

                sb.append(String.format("  Month                                  : %s (Month %d)%n",
                        BudgetService.getMonthName(targetMonth), targetMonth));
                sb.append(String.format("  Monthly Expenditure                    : %s%n", formatCurrency(monthlySpent)));
                sb.append(String.format("  Monthly Budget                         : %s%n", formatCurrency(monthlyBudget)));
                sb.append(String.format("  Remaining Budget                       : %s%n", formatCurrency(remaining)));
                sb.append(String.format("  Budget Utilization                     : %.2f%% %s%n", utilization, bar));
                sb.append(String.format("  Budget Status                          : %s - %s%n",
                        status.getLabel(), status.getAlertMessage()));
            } catch (InvalidExpenseException e) {
                sb.append("  Monthly Budget Error                   : ").append(e.getMessage()).append("\n");
            }
            return sb.toString();
        }

        public String buildCategoryBreakdownBlock() {
            StringBuilder sb = new StringBuilder();
            double grandTotal = expenseService.calculateTotal();
            Map<String, Double> totals = expenseService.getCategoryTotals();
            sb.append(String.format("  %-18s %-18s %-10s%n", "Category", "Total (INR)", "Share (%)"));
            sb.append("  ----------------------------------------------------\n");
            for (Map.Entry<String, Double> entry : totals.entrySet()) {
                double catTotal = entry.getValue();
                double pct = Reporting.calculatePercentage(catTotal, grandTotal);
                sb.append(String.format("  %-18s %-18s %6.2f%%%n",
                        entry.getKey(), formatCurrency(catTotal), pct));
            }
            return sb.toString();
        }
    }

    @Override
    public String buildReportContent() {
        SummarySection section = new SummarySection();
        StringBuilder sb = new StringBuilder();
        sb.append(formatReportHeader("Personal Expense Tracker - Financial Report")).append("\n");
        sb.append("\n[1] OVERALL EXPENDITURE SUMMARY\n");
        sb.append(section.buildOverviewBlock());
        sb.append("\n[2] MONTHLY BUDGET & UTILIZATION\n");
        sb.append(section.buildMonthlyBudgetBlock());
        sb.append("\n[3] CATEGORY-WISE EXPENDITURE\n");
        sb.append(section.buildCategoryBreakdownBlock());
        sb.append("========================================================================\n");
        return sb.toString();
    }

    @Override
    public void generateSummaryReport() {
        System.out.println(buildReportContent());
    }
}
