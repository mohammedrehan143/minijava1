package app;

import exceptions.InvalidCategoryException;
import exceptions.InvalidExpenseException;
import model.BudgetStatus;
import model.Expense;
import model.FixedExpense;
import model.SpecializedFixedExpense;
import model.VariableExpense;
import service.BudgetService;
import service.ConceptDemoService;
import service.ExpenseService;
import service.ExpenseThread;
import service.ReportService;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Interactive console menu manager handling user input, validation,
 * formatted output, and delegation to service classes.
 */
public class MenuManager {
    private final Scanner scanner;
    private final ExpenseService expenseService;
    private final BudgetService budgetService;
    private final ReportService reportService;
    private final ConceptDemoService conceptDemoService;

    public MenuManager(Scanner scanner, ExpenseService expenseService,
                       BudgetService budgetService, ReportService reportService,
                       ConceptDemoService conceptDemoService) {
        this.scanner = scanner;
        this.expenseService = expenseService;
        this.budgetService = budgetService;
        this.reportService = reportService;
        this.conceptDemoService = conceptDemoService;
    }

    public void start() {
        loadInitialData();
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readIntInput("Enter your choice (1-13): ", 1, 13);
            switch (choice) {
                case 1:
                    handleAddExpense();
                    break;
                case 2:
                    handleViewAllExpenses();
                    break;
                case 3:
                    handleSearchExpense();
                    break;
                case 4:
                    handleUpdateExpense();
                    break;
                case 5:
                    handleDeleteExpense();
                    break;
                case 6:
                    handleCategorySummary();
                    break;
                case 7:
                    handleMonthlySummary();
                    break;
                case 8:
                    handleSetMonthlyBudget();
                    break;
                case 9:
                    handleCheckBudgetStatus();
                    break;
                case 10:
                    handleGenerateReport();
                    break;
                case 11:
                    ExpenseThread.runConcurrentReports(expenseService, budgetService);
                    break;
                case 12:
                    conceptDemoService.runAllDemonstrations(expenseService, budgetService);
                    break;
                case 13:
                    saveAllData();
                    System.out.println("\nThank you for using Personal Expense Tracker. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please select 1 to 13.");
            }
        }
    }

    private void loadInitialData() {
        try {
            int skipped = expenseService.loadFromFile();
            budgetService.loadBudgets();
            budgetService.recalculateMonthlyExpenses(expenseService.getAllExpenses());
            System.out.printf("Loaded %d expense record(s) from storage.%n",
                    expenseService.getAllExpenses().size());
            if (skipped > 0) {
                System.out.printf("Warning: Skipped %d malformed line(s) during load.%n", skipped);
            }
        } catch (InvalidExpenseException | IOException e) {
            System.out.println("Notice: Could not load previous data (" + e.getMessage() + "). Starting fresh.");
        }
    }

    private void saveAllData() {
        try {
            expenseService.saveToFile();
            budgetService.saveBudgets();
        } catch (InvalidExpenseException | IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private void printMainMenu() {
        System.out.println("\n========================================================================");
        System.out.println("               PERSONAL EXPENSE TRACKER (1BCS302) - MAIN MENU");
        System.out.println("========================================================================");
        System.out.println("  1.  Add Expense");
        System.out.println("  2.  View All Expenses");
        System.out.println("  3.  Search Expense");
        System.out.println("  4.  Update Expense");
        System.out.println("  5.  Delete Expense");
        System.out.println("  6.  View Category-wise Summary");
        System.out.println("  7.  View Monthly Summary");
        System.out.println("  8.  Set Monthly Budget");
        System.out.println("  9.  Check Budget Status");
        System.out.println("  10. Generate Expense Report");
        System.out.println("  11. Run Multithreaded Reports");
        System.out.println("  12. Java Concepts Demonstration");
        System.out.println("  13. Exit");
        System.out.println("========================================================================");
    }

    private void handleAddExpense() {
        System.out.println("\n--- Add New Expense (Enter '0' as title to cancel) ---");
        String title = readNonEmptyString("Title: ");
        if ("0".equals(title)) {
            System.out.println("Cancelled. Returning to main menu.");
            return;
        }

        double amount = readDoubleInput("Amount (INR): ");
        System.out.println("Available Categories: " + String.join(", ", Expense.VALID_CATEGORIES));
        String category = readNonEmptyString("Category: ");
        LocalDate date = readDateInput("Date (YYYY-MM-DD, press Enter for today): ");
        String description = readOptionalString("Description: ");

        System.out.println("Select Expense Type: [F] Fixed  [V] Variable  [S] Specialized Fixed");
        char typeCode = readCharCode("Type code (F/V/S): ", new char[] {'F', 'V', 'S'});

        try {
            Expense newExpense;
            if (typeCode == 'F') {
                String cycle = readOptionalString("Billing Cycle (e.g., Monthly/Yearly) [Monthly]: ");
                boolean autoDebit = readBooleanInput("Auto-debit enabled? (true/false): ");
                newExpense = new FixedExpense(title, amount, category, date, description, cycle, autoDebit);
            } else if (typeCode == 'V') {
                String payment = readOptionalString("Payment Method (UPI/Card/Cash) [UPI]: ");
                double extraPct = readDoubleInput("Extra tax/tip % (0 if none): ");
                newExpense = new VariableExpense(title, amount, category, date, description, payment, extraPct);
            } else {
                String cycle = readOptionalString("Billing Cycle [Monthly]: ");
                boolean autoDebit = readBooleanInput("Auto-debit enabled? (true/false): ");
                String vendor = readNonEmptyString("Vendor / Institution Name: ");
                double lateFee = readDoubleInput("Late Fee (INR, 0 if none): ");
                boolean essential = readBooleanInput("Is this essential? (true/false): ");
                newExpense = new SpecializedFixedExpense(title, amount, category, date, description,
                        cycle, autoDebit, vendor, lateFee, essential);
            }

            expenseService.addExpense(newExpense);
            budgetService.recalculateMonthlyExpenses(expenseService.getAllExpenses());
            saveAllData();
            System.out.println("Success: Expense added with ID " + newExpense.getId() + ".");
            checkAndPrintAlertForMonth(newExpense.getMonthNumber());
        } catch (InvalidExpenseException | InvalidCategoryException e) {
            System.out.println("Validation Error: " + e.getMessage());
        }
    }

    private void handleViewAllExpenses() {
        System.out.println("\n--- All Recorded Expenses ---");
        List<Expense> all = expenseService.getAllExpenses();
        if (all.isEmpty()) {
            System.out.println("No expense records found.");
            return;
        }
        printExpenseTable(all);
        System.out.printf("Total Records: %d | Grand Total: INR %,.2f%n",
                all.size(), expenseService.calculateTotal());
    }

    private void handleSearchExpense() {
        System.out.println("\n--- Search Expense ---");
        System.out.println("Search by: [I] Expense ID   [C] Category   [B] Back to Menu");
        char mode = readCharCode("Select option (I/C/B): ", new char[] {'I', 'C', 'B'});
        if (mode == 'B') {
            return;
        }
        if (mode == 'I') {
            int id = readIntInput("Enter Expense ID: ", 1, Integer.MAX_VALUE);
            Expense found = expenseService.searchExpense(id);
            if (found == null) {
                System.out.println("No expense found with ID: " + id);
            } else {
                System.out.println("\nExpense Found:");
                System.out.println("  " + found);
                System.out.println("  " + found.getFormattedDetails());
                System.out.println("  Description: " + (found.getDescription().isEmpty() ? "-" : found.getDescription()));
            }
        } else {
            System.out.println("Available Categories: " + String.join(", ", Expense.VALID_CATEGORIES));
            String category = readNonEmptyString("Enter Category: ");
            try {
                List<Expense> results = expenseService.searchExpense(category);
                if (results.isEmpty()) {
                    System.out.println("No expenses found in category: " + category);
                } else {
                    printExpenseTable(results);
                    System.out.printf("Category Total: INR %,.2f%n", expenseService.calculateTotal(category));
                }
            } catch (InvalidCategoryException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void handleUpdateExpense() {
        System.out.println("\n--- Update Expense ---");
        int id = readIntInput("Enter Expense ID to update (0 to cancel): ", 0, Integer.MAX_VALUE);
        if (id == 0) {
            return;
        }
        Expense existing = expenseService.searchExpense(id);
        if (existing == null) {
            System.out.println("Expense ID " + id + " not found.");
            return;
        }
        System.out.println("Current Record: " + existing);
        String title = readNonEmptyString("New Title: ");
        double amount = readDoubleInput("New Amount (INR): ");
        System.out.println("Available Categories: " + String.join(", ", Expense.VALID_CATEGORIES));
        String category = readNonEmptyString("New Category: ");
        LocalDate date = readDateInput("New Date (YYYY-MM-DD, Enter for today): ");
        String description = readOptionalString("New Description: ");

        try {
            boolean updated = expenseService.updateExpense(id, title, amount, category, date, description);
            if (updated) {
                budgetService.recalculateMonthlyExpenses(expenseService.getAllExpenses());
                saveAllData();
                System.out.println("Success: Expense ID " + id + " updated.");
            }
        } catch (InvalidExpenseException | InvalidCategoryException e) {
            System.out.println("Update Failed: " + e.getMessage());
        }
    }

    private void handleDeleteExpense() {
        System.out.println("\n--- Delete Expense ---");
        int id = readIntInput("Enter Expense ID to delete (0 to cancel): ", 0, Integer.MAX_VALUE);
        if (id == 0) {
            return;
        }
        Expense existing = expenseService.searchExpense(id);
        if (existing == null) {
            System.out.println("Expense ID " + id + " not found.");
            return;
        }
        System.out.println("Selected Record: " + existing);
        char confirm = readCharCode("Are you sure you want to delete this record? (Y/N): ", new char[] {'Y', 'N'});
        if (confirm == 'Y') {
            if (expenseService.deleteExpense(id)) {
                budgetService.recalculateMonthlyExpenses(expenseService.getAllExpenses());
                saveAllData();
                System.out.println("Success: Expense ID " + id + " deleted.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void handleCategorySummary() {
        System.out.println("\n--- Category-wise Expense Summary ---");
        if (expenseService.isEmpty()) {
            System.out.println("No expenses recorded yet.");
            return;
        }
        Map<String, Double> totals = expenseService.getCategoryTotals();
        double grandTotal = expenseService.calculateTotal();
        System.out.printf("%-18s %-18s %-10s%n", "Category", "Total (INR)", "Share");
        System.out.println("------------------------------------------------");
        for (Map.Entry<String, Double> entry : totals.entrySet()) {
            double pct = grandTotal > 0 ? (entry.getValue() / grandTotal) * 100.0 : 0.0;
            System.out.printf("%-18s INR %,-13.2f %6.2f%%%n", entry.getKey(), entry.getValue(), pct);
        }
        System.out.println("------------------------------------------------");
        System.out.printf("%-18s INR %,-13.2f 100.00%%%n", "TOTAL", grandTotal);
    }

    private void handleMonthlySummary() {
        System.out.println("\n--- Monthly Expense Summary ---");
        budgetService.recalculateMonthlyExpenses(expenseService.getAllExpenses());
        double[] expenses = budgetService.getAllMonthlyExpenses();
        double[] budgets = budgetService.getAllMonthlyBudgets();
        System.out.printf("%-12s %-18s %-18s %-14s%n", "Month", "Spent (INR)", "Budget (INR)", "Status");
        System.out.println("------------------------------------------------------------------");
        for (int i = 0; i < BudgetService.MONTHS_IN_YEAR; i++) {
            BudgetStatus status = BudgetStatus.evaluate(expenses[i], budgets[i], BudgetService.NEAR_THRESHOLD_RATIO);
            System.out.printf("%-12s INR %,-13.2f INR %,-13.2f %-14s%n",
                    BudgetService.getMonthName(i + 1), expenses[i], budgets[i], status.getLabel());
        }
    }

    private void handleSetMonthlyBudget() {
        System.out.println("\n--- Set Monthly Budget ---");
        int month = readIntInput("Enter Month (1-12): ", 1, 12);
        double budget = readDoubleInput("Enter Budget Amount (INR): ");
        try {
            budgetService.setMonthlyBudget(month, budget);
            saveAllData();
            System.out.printf("Success: Budget for %s set to INR %,.2f.%n",
                    BudgetService.getMonthName(month), budget);
        } catch (InvalidExpenseException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleCheckBudgetStatus() {
        System.out.println("\n--- Check Monthly Budget Status ---");
        int month = readIntInput("Enter Month (1-12): ", 1, 12);
        budgetService.recalculateMonthlyExpenses(expenseService.getAllExpenses());
        try {
            double spent = budgetService.getMonthlyExpense(month);
            double budget = budgetService.getMonthlyBudget(month);
            double remaining = budgetService.getRemainingBudget(month);
            double utilization = budgetService.getBudgetUtilizationPercentage(month);
            BudgetStatus status = budgetService.checkBudgetStatus(month);

            System.out.printf("Month          : %s%n", BudgetService.getMonthName(month));
            System.out.printf("Budget         : INR %,.2f%n", budget);
            System.out.printf("Spent          : INR %,.2f%n", spent);
            System.out.printf("Remaining      : INR %,.2f%n", remaining);
            System.out.printf("Utilization    : %.2f%%%n", utilization);
            System.out.printf("Status         : %s%n", status.getLabel());
            System.out.printf("Alert          : %s%n", status.getAlertMessage());
        } catch (InvalidExpenseException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleGenerateReport() {
        int month = readIntInput("Enter Month (1-12) for budget section of report: ", 1, 12);
        reportService.printFullReport(month);
    }

    private void checkAndPrintAlertForMonth(int month) {
        try {
            double budget = budgetService.getMonthlyBudget(month);
            if (budget > 0) {
                BudgetStatus status = budgetService.checkBudgetStatus(month);
                if (status != BudgetStatus.WITHIN) {
                    System.out.println("BUDGET ALERT [" + BudgetService.getMonthName(month) + "]: "
                            + status.getAlertMessage());
                }
            }
        } catch (InvalidExpenseException ignored) {
            // Month is always valid from LocalDate
        }
    }

    private void printExpenseTable(List<Expense> list) {
        System.out.println("----------------------------------------------------------------------------------------");
        System.out.printf("%-4s %-12s %-20s %-14s %-15s %-16s%n",
                "ID", "Date", "Title", "Category", "Type", "Effective (INR)");
        System.out.println("----------------------------------------------------------------------------------------");
        for (Expense e : list) {
            String shortTitle = e.getTitle().length() > 18
                    ? e.getTitle().substring(0, 15) + "..."
                    : e.getTitle();
            System.out.printf("%-4d %-12s %-20s %-14s %-15s INR %,-12.2f%n",
                    e.getId(), e.getDate(), shortTitle, e.getCategory(),
                    e.getExpenseType(), e.calculateEffectiveAmount());
        }
        System.out.println("----------------------------------------------------------------------------------------");
    }

    // --- Input Validation Helpers (Module 1 & Module 5 Wrappers) ---

    private int readIntInput(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                Integer parsed = Integer.valueOf(line); // Wrapper class + unboxing
                if (parsed >= min && parsed <= max) {
                    return parsed;
                }
                System.out.printf("Please enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer input. Please try again.");
            }
        }
    }

    private double readDoubleInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                Double parsed = Double.valueOf(line); // Wrapper class
                return parsed;
            } catch (NumberFormatException e) {
                System.out.println("Invalid numeric input. Please enter a valid number.");
            }
        }
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private String readOptionalString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private LocalDate readDateInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return Expense.parseDate(input);
            } catch (InvalidExpenseException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private boolean readBooleanInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toLowerCase();
            if ("true".equals(input) || "yes".equals(input) || "y".equals(input)) {
                return Boolean.TRUE;
            }
            if ("false".equals(input) || "no".equals(input) || "n".equals(input)) {
                return Boolean.FALSE;
            }
            System.out.println("Please enter true/false or yes/no.");
        }
    }

    private char readCharCode(String prompt, char[] allowed) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                char code = Character.toUpperCase(input.charAt(0)); // Character wrapper
                for (char c : allowed) {
                    if (code == c) {
                        return code;
                    }
                }
            }
            System.out.println("Invalid code. Please try again.");
        }
    }
}
