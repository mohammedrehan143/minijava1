package app;

import service.BudgetService;
import service.ConceptDemoService;
import service.ExpenseService;
import service.ReportService;

import java.util.Scanner;

/**
 * Application entry point for the Personal Expense Tracker (1BCS302).
 */
public class Main {
    private static final String EXPENSES_FILE = "data/expenses.txt";
    private static final String BUDGETS_FILE = "data/budgets.txt";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ExpenseService expenseService = new ExpenseService(EXPENSES_FILE);
        BudgetService budgetService = new BudgetService(BUDGETS_FILE);
        ReportService reportService = new ReportService(expenseService, budgetService);
        ConceptDemoService conceptDemoService = new ConceptDemoService();

        MenuManager menuManager = new MenuManager(
                scanner, expenseService, budgetService, reportService, conceptDemoService);
        menuManager.start();
        scanner.close();
    }
}
