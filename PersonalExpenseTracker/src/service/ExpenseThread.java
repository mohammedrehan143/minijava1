package service;

import model.Expense;

import java.util.List;
import java.util.Map;

/**
 * Worker thread for concurrent report generation (Module 5).
 * Supports two modes:
 * - MONTHLY_SUMMARY: Computes monthly expenditure across 12 months.
 * - CATEGORY_SUMMARY: Computes category-wise expenditure totals.
 */
public class ExpenseThread extends Thread {
    public enum TaskType {
        MONTHLY_SUMMARY,
        CATEGORY_SUMMARY
    }

    private final TaskType taskType;
    private final ExpenseService expenseService;
    private final BudgetService budgetService;
    private String resultOutput = "";

    public ExpenseThread(String name, TaskType taskType,
                         ExpenseService expenseService, BudgetService budgetService) {
        super(name);
        this.taskType = taskType;
        this.expenseService = expenseService;
        this.budgetService = budgetService;
    }

    public String getResultOutput() {
        return resultOutput;
    }

    @Override
    public void run() {
        StringBuilder sb = new StringBuilder();
        if (taskType == TaskType.MONTHLY_SUMMARY) {
            sb.append(String.format("[%s | Priority: %d] Monthly Expense Summary:%n",
                    getName(), getPriority()));
            List<Expense> snapshot = expenseService.getAllExpenses();
            budgetService.recalculateMonthlyExpenses(snapshot);
            double[] monthlyTotals = budgetService.getAllMonthlyExpenses();
            double[] monthlyBudgets = budgetService.getAllMonthlyBudgets();

            for (int i = 0; i < BudgetService.MONTHS_IN_YEAR; i++) {
                if (monthlyTotals[i] > 0 || monthlyBudgets[i] > 0) {
                    sb.append(String.format("  %-10s : Spent INR %,.2f | Budget INR %,.2f%n",
                            BudgetService.getMonthName(i + 1), monthlyTotals[i], monthlyBudgets[i]));
                }
            }
            if (snapshot.isEmpty()) {
                sb.append("  No expense records available for monthly summary.\n");
            }
        } else if (taskType == TaskType.CATEGORY_SUMMARY) {
            sb.append(String.format("[%s | Priority: %d] Category-wise Expense Summary:%n",
                    getName(), getPriority()));
            Map<String, Double> categoryTotals = expenseService.getCategoryTotals();
            boolean anyNonZero = false;
            for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
                if (entry.getValue() > 0) {
                    anyNonZero = true;
                    sb.append(String.format("  %-15s : INR %,.2f%n", entry.getKey(), entry.getValue()));
                }
            }
            if (!anyNonZero) {
                sb.append("  No category expenses recorded yet.\n");
            }
        }

        // Small simulated processing delay to make thread state & isAlive() observable
        try {
            Thread.sleep(80);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        this.resultOutput = sb.toString();
    }

    /**
     * Executes both worker threads concurrently, inspecting states, priorities,
     * isAlive(), and joining before displaying final combined results.
     */
    public static void runConcurrentReports(ExpenseService expenseService, BudgetService budgetService) {
        ExpenseThread monthlyThread = new ExpenseThread(
                "MonthlySummaryThread", TaskType.MONTHLY_SUMMARY, expenseService, budgetService);
        ExpenseThread categoryThread = new ExpenseThread(
                "CategorySummaryThread", TaskType.CATEGORY_SUMMARY, expenseService, budgetService);

        monthlyThread.setPriority(Thread.MAX_PRIORITY);
        categoryThread.setPriority(Thread.NORM_PRIORITY);

        System.out.println("\n--- Multithreaded Report Execution ---");
        System.out.printf("Before start() -> %s: state=%s, isAlive=%b, priority=%d%n",
                monthlyThread.getName(), monthlyThread.getState(), monthlyThread.isAlive(), monthlyThread.getPriority());
        System.out.printf("Before start() -> %s: state=%s, isAlive=%b, priority=%d%n",
                categoryThread.getName(), categoryThread.getState(), categoryThread.isAlive(), categoryThread.getPriority());

        monthlyThread.start();
        categoryThread.start();

        System.out.printf("After start()  -> %s: state=%s, isAlive=%b%n",
                monthlyThread.getName(), monthlyThread.getState(), monthlyThread.isAlive());
        System.out.printf("After start()  -> %s: state=%s, isAlive=%b%n",
                categoryThread.getName(), categoryThread.getState(), categoryThread.isAlive());

        try {
            monthlyThread.join();
            categoryThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Report threads interrupted: " + e.getMessage());
        }

        System.out.printf("After join()   -> %s: state=%s, isAlive=%b%n",
                monthlyThread.getName(), monthlyThread.getState(), monthlyThread.isAlive());
        System.out.printf("After join()   -> %s: state=%s, isAlive=%b%n",
                categoryThread.getName(), categoryThread.getState(), categoryThread.isAlive());

        System.out.println("\n--- Combined Thread Outputs ---");
        System.out.print(monthlyThread.getResultOutput());
        System.out.print(categoryThread.getResultOutput());
    }
}
