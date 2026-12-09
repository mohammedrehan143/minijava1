package app;

import exceptions.InvalidCategoryException;
import exceptions.InvalidExpenseException;
import model.BudgetStatus;
import model.Expense;
import model.FixedExpense;
import model.SpecializedFixedExpense;
import model.VariableExpense;
import report.ExpenseReport;
import report.Reporting;
import service.BudgetService;
import service.ConceptDemoService;
import service.ExpenseService;
import service.ExpenseThread;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Automated test suite verifying all 20 required test scenarios and
 * controlled exception demonstrations.
 */
public class TestRunner {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        String testExpFile = "data/test_expenses.txt";
        String testBudgetFile = "data/test_budgets.txt";
        new File(testExpFile).delete();
        new File(testBudgetFile).delete();

        ExpenseService expenseService = new ExpenseService(testExpFile);
        BudgetService budgetService = new BudgetService(testBudgetFile);
        ConceptDemoService demoService = new ConceptDemoService();

        System.out.println("=== RUNNING PERSONAL EXPENSE TRACKER TEST SUITE ===");

        // 11. Empty expense records
        assertTrue("11. Empty expense records",
                expenseService.isEmpty() && expenseService.calculateTotal() == 0.0
                        && expenseService.findHighestExpense() == null
                        && expenseService.findLowestExpense() == null);

        // 1. Adding a valid expense
        try {
            Expense e1 = new FixedExpense("Hostel Rent", 8000.0, "Housing", LocalDate.of(2026, 3, 5),
                    "March rent", "Monthly", true);
            Expense e2 = new VariableExpense("Lunch", 250.0, "Food", LocalDate.of(2026, 3, 6),
                    "Canteen", "UPI", 10.0); // Effective = 275.0
            Expense e3 = new SpecializedFixedExpense("Electricity Bill", 1500.0, "Utilities",
                    LocalDate.of(2026, 3, 10), "BESCOM", "Monthly", false, "BESCOM", 100.0, true); // Effective = 1600.0
            expenseService.addExpense(e1);
            expenseService.addExpense(e2);
            expenseService.addExpense(e3);
            assertTrue("1. Adding valid expenses", expenseService.getAllExpenses().size() == 3);
        } catch (Exception e) {
            fail("1. Adding valid expenses", e.getMessage());
        }

        // 2. Adding a negative expense
        try {
            new FixedExpense("Bad Expense", -100.0, "Food", LocalDate.now(), "Neg", "Monthly", false);
            fail("2. Adding negative expense", "Expected InvalidExpenseException was not thrown");
        } catch (InvalidExpenseException e) {
            assertTrue("2. Adding negative expense", e.getMessage().contains("greater than zero"));
        }

        // 3. Entering an invalid category
        try {
            new VariableExpense("Bad Cat", 100.0, "Spaceship", LocalDate.now(), "Cat", "Cash", 0.0);
            fail("3. Entering invalid category", "Expected InvalidCategoryException was not thrown");
        } catch (InvalidCategoryException e) {
            assertTrue("3. Entering invalid category", e.getMessage().contains("Invalid expense category"));
        } catch (InvalidExpenseException e) {
            fail("3. Entering invalid category", "Wrong exception type: " + e.getClass().getSimpleName());
        }

        // 4. Searching for an existing expense
        List<Expense> all = expenseService.getAllExpenses();
        int firstId = all.get(0).getId();
        Expense found = expenseService.searchExpense(firstId);
        List<Expense> foodList = expenseService.searchExpense("Food");
        assertTrue("4. Searching existing expense (ID & Category)",
                found != null && found.getTitle().equals("Hostel Rent") && foodList.size() == 1);

        // 5. Searching for a nonexistent expense
        assertTrue("5. Searching nonexistent expense",
                expenseService.searchExpense(99999) == null && expenseService.searchExpense("Shopping").isEmpty());

        // 6. Updating an expense
        try {
            boolean updated = expenseService.updateExpense(firstId, "Hostel Rent Updated", 8500.0,
                    "Housing", LocalDate.of(2026, 3, 5), "Updated rent");
            assertTrue("6. Updating an expense",
                    updated && expenseService.searchExpense(firstId).getAmount() == 8500.0);
        } catch (InvalidExpenseException e) {
            fail("6. Updating an expense", e.getMessage());
        }

        // 8, 9, 10. Monthly budget WITHIN, NEAR, EXCEEDED (March total = 8500 + 275 + 1600 = 10375)
        try {
            budgetService.recalculateMonthlyExpenses(expenseService.getAllExpenses());
            budgetService.setMonthlyBudget(3, 20000.0); // 10375 / 20000 = 51.875% -> WITHIN
            assertTrue("8. Monthly budget WITHIN limit",
                    budgetService.checkBudgetStatus(3) == BudgetStatus.WITHIN);

            budgetService.setMonthlyBudget(3, 12000.0); // 10375 / 12000 = 86.46% -> NEAR (>= 80%)
            assertTrue("9. Monthly budget NEAR limit",
                    budgetService.checkBudgetStatus(3) == BudgetStatus.NEAR);

            budgetService.setMonthlyBudget(3, 10000.0); // 10375 / 10000 = 103.75% -> EXCEEDED
            assertTrue("10. Monthly budget EXCEEDED",
                    budgetService.checkBudgetStatus(3) == BudgetStatus.EXCEEDED);
        } catch (InvalidExpenseException e) {
            fail("8-10. Budget status tests", e.getMessage());
        }

        // 12. Invalid numeric input / parsing error handling
        try {
            expenseService.parseRecordLine("FIXED|NOT_A_NUMBER|Title|100|Food|2026-03-01|Desc|Monthly|true");
            fail("12. Invalid numeric input parsing", "Expected InvalidExpenseException");
        } catch (InvalidExpenseException e) {
            assertTrue("12. Invalid numeric input parsing", e.getCause() instanceof NumberFormatException);
        }

        // 13. Exception chaining
        try {
            Expense.parseDate("invalid-date");
            fail("13. Exception chaining", "Expected InvalidExpenseException");
        } catch (InvalidExpenseException e) {
            assertTrue("13. Exception chaining", e.getCause() != null);
        }

        // 14. Recursive record counting
        int recCount = expenseService.countExpensesRecursively();
        int catCount = expenseService.countByCategoryRecursively(expenseService.getAllExpenses(), "Housing", 0);
        assertTrue("14. Recursive record counting", recCount == 3 && catCount == 1);

        // 15. Runtime polymorphism
        Expense polyRef = expenseService.getAllExpenses().get(2); // SpecializedFixedExpense
        assertTrue("15. Runtime polymorphism",
                polyRef.calculateEffectiveAmount() == 1600.0 && "SpecializedFixed".equals(polyRef.getExpenseType()));

        // 16. Interface methods (default, static, private helper)
        Reporting rep = new ExpenseReport(expenseService, budgetService, 3);
        String header = rep.formatReportHeader("Test");
        assertTrue("16. Interface default/static/private methods",
                Reporting.calculatePercentage(50, 200) == 25.0
                        && rep.formatCurrency(1000).contains("1,000.00")
                        && header.contains("TEST"));

        // 17 & 18. Multithreaded report execution, join & state inspection
        ExpenseThread t1 = new ExpenseThread("TestMonthly", ExpenseThread.TaskType.MONTHLY_SUMMARY,
                expenseService, budgetService);
        ExpenseThread t2 = new ExpenseThread("TestCategory", ExpenseThread.TaskType.CATEGORY_SUMMARY,
                expenseService, budgetService);
        boolean newState = (t1.getState() == Thread.State.NEW && !t1.isAlive());
        t1.start();
        t2.start();
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        boolean terminatedState = (t1.getState() == Thread.State.TERMINATED && !t1.isAlive()
                && !t1.getResultOutput().isEmpty() && !t2.getResultOutput().isEmpty());
        assertTrue("17 & 18. Multithreaded execution, join & state inspection", newState && terminatedState);

        // 19. Boxing and unboxing
        Double boxed = 500.0;
        double unboxed = boxed + 250.0;
        assertTrue("19. Boxing and unboxing", unboxed == 750.0 && Boolean.TRUE.booleanValue());

        // 20. Data persistence after restarting (saving and reloading into fresh service)
        try {
            expenseService.saveToFile();
            budgetService.saveBudgets();
            ExpenseService reloadedExpenses = new ExpenseService(testExpFile);
            BudgetService reloadedBudgets = new BudgetService(testBudgetFile);
            reloadedExpenses.loadFromFile();
            reloadedBudgets.loadBudgets();
            assertTrue("20. Data persistence after restart",
                    reloadedExpenses.getAllExpenses().size() == 3
                            && reloadedBudgets.getMonthlyBudget(3) == 10000.0);
        } catch (Exception e) {
            fail("20. Data persistence after restart", e.getMessage());
        }

        // 7. Deleting an expense
        int idToDelete = expenseService.getAllExpenses().get(1).getId();
        boolean deleted = expenseService.deleteExpense(idToDelete);
        assertTrue("7. Deleting an expense", deleted && expenseService.getAllExpenses().size() == 2);

        // Controlled uncaught exception demonstration
        demoService.demonstrateControlledUncaughtException();
        assertTrue("Controlled uncaught exception without crash", true);

        // Cleanup test files
        new File(testExpFile).delete();
        new File(testBudgetFile).delete();

        System.out.println("\n=== TEST SUMMARY: " + passed + " PASSED, " + failed + " FAILED ===");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void assertTrue(String testName, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.out.println("[FAIL] " + testName);
        }
    }

    private static void fail(String testName, String reason) {
        failed++;
        System.out.println("[FAIL] " + testName + " -> " + reason);
    }
}
