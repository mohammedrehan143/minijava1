package service;

import exceptions.InvalidCategoryException;
import exceptions.InvalidExpenseException;
import model.BudgetStatus;
import model.Expense;
import model.FixedExpense;
import model.SpecializedFixedExpense;
import model.VariableExpense;
import report.ExpenseReport;
import report.Reporting;

import java.time.LocalDate;
import java.util.List;

/**
 * Provides interactive, working demonstrations of all required Java syllabus
 * concepts across Modules 1 to 5 without disrupting normal application flow.
 */
public class ConceptDemoService {

    public void runAllDemonstrations(ExpenseService expenseService, BudgetService budgetService) {
        System.out.println("\n========================================================================");
        System.out.println("  JAVA SYLLABUS CONCEPTS DEMONSTRATION (1BCS302 - Modules 1 to 5)");
        System.out.println("========================================================================");

        demonstratePolymorphism();
        demonstrateRecursionAndOverloading(expenseService);
        demonstrateInterfaceMethods(expenseService, budgetService);
        demonstrateExceptionsAndChaining();
        demonstrateControlledUncaughtException();
        demonstrateEnumsAndWrappers();
        ExpenseThread.runConcurrentReports(expenseService, budgetService);

        System.out.println("========================================================================");
        System.out.println("  All Java concept demonstrations completed safely.");
        System.out.println("========================================================================");
    }

    public void demonstratePolymorphism() {
        System.out.println("\n[Module 3] Runtime Polymorphism (Base Reference -> Subclass Objects):");
        try {
            Expense[] polyExpenses = new Expense[] {
                new FixedExpense("Broadband Plan", 999.0, "Utilities", LocalDate.now(),
                        "Fiber internet", "Monthly", true),
                new VariableExpense("Team Lunch", 1200.0, "Food", LocalDate.now(),
                        "Restaurant bill", "UPI", 5.0),
                new SpecializedFixedExpense("Home Loan EMI", 15000.0, "Housing", LocalDate.now(),
                        "Monthly EMI", "Monthly", true, "HDFC Bank", 250.0, true)
            };
            for (Expense e : polyExpenses) {
                System.out.println("  " + e.getFormattedDetails());
            }
        } catch (InvalidExpenseException e) {
            System.out.println("  Polymorphism demo error: " + e.getMessage());
        }
    }

    public void demonstrateRecursionAndOverloading(ExpenseService expenseService) {
        System.out.println("\n[Module 2] Recursive Record Counting & Method Overloading:");
        List<Expense> list = expenseService.getAllExpenses();
        int totalRecursive = expenseService.countExpensesRecursively(list, 0);
        int foodRecursive = expenseService.countByCategoryRecursively(list, "Food", 0);
        System.out.println("  Recursive total count        : " + totalRecursive);
        System.out.println("  Recursive 'Food' count       : " + foodRecursive);
        System.out.printf("  Overloaded calculateTotal()  : INR %.2f%n", expenseService.calculateTotal());
        System.out.printf("  Overloaded calculateTotal(Food): INR %.2f%n", expenseService.calculateTotal("Food"));
    }

    public void demonstrateInterfaceMethods(ExpenseService expenseService, BudgetService budgetService) {
        System.out.println("\n[Module 4] Interface Default, Static & Private Helper Methods:");
        Reporting report = new ExpenseReport(expenseService, budgetService, LocalDate.now().getMonthValue());
        System.out.println("  Static getReportTimestamp()  : " + Reporting.getReportTimestamp());
        System.out.printf("  Static calculatePercentage() : %.2f%%%n", Reporting.calculatePercentage(250, 1000));
        System.out.println("  Default formatCurrency()     : " + report.formatCurrency(12345.67));
        report.printDivider();
    }

    public void demonstrateExceptionsAndChaining() {
        System.out.println("\n[Module 4] Checked, Unchecked, Nested Try-Catch & Exception Chaining:");

        // 1. Checked exception (negative amount)
        try {
            new FixedExpense("Invalid Item", -500.0, "Food", LocalDate.now(), "Test", "Monthly", false);
        } catch (InvalidExpenseException e) {
            System.out.println("  Caught Checked InvalidExpenseException   : " + e.getMessage());
        }

        // 2. Unchecked exception (invalid category)
        try {
            Expense.normalizeCategory("InvalidXYZ");
        } catch (InvalidCategoryException e) {
            System.out.println("  Caught Unchecked InvalidCategoryException: " + e.getMessage());
        }

        // 3. Nested try-catch + parsing + array index + exception chaining
        try {
            try {
                int[] months = new int[12];
                months[15] = 100; // triggers ArrayIndexOutOfBoundsException
            } catch (ArrayIndexOutOfBoundsException innerEx) {
                throw new InvalidExpenseException("Chained error while indexing monthly array", innerEx);
            }
        } catch (InvalidExpenseException chainedEx) {
            System.out.println("  Caught Chained Exception : " + chainedEx.getMessage());
            System.out.println("  Root Cause               : " + chainedEx.getCause().getClass().getSimpleName()
                    + " - " + chainedEx.getCause().getMessage());
        } finally {
            System.out.println("  Finally block executed   : Exception demo resources cleaned up.");
        }
    }

    public void demonstrateControlledUncaughtException() {
        System.out.println("\n[Module 4] Controlled Uncaught Exception (Isolated Thread):");
        Thread faultyThread = new Thread(() -> {
            // Intentionally trigger an uncaught ArithmeticException
            int result = 100 / 0;
            System.out.println(result);
        }, "ControlledUncaughtDemoThread");

        faultyThread.setUncaughtExceptionHandler((thread, throwable) ->
                System.out.printf("  UncaughtExceptionHandler captured [%s] on %s: %s%n",
                        throwable.getClass().getSimpleName(), thread.getName(), throwable.getMessage()));

        faultyThread.start();
        try {
            faultyThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("  Main application continues normally after isolated uncaught exception.");
    }

    public void demonstrateEnumsAndWrappers() {
        System.out.println("\n[Module 5] Enum (values/valueOf) & Wrapper Boxing/Unboxing:");
        System.out.print("  BudgetStatus.values(): ");
        for (BudgetStatus status : BudgetStatus.values()) {
            System.out.print(status.name() + " ");
        }
        System.out.println();
        BudgetStatus parsedStatus = BudgetStatus.valueOf("NEAR");
        System.out.println("  BudgetStatus.valueOf(\"NEAR\"): " + parsedStatus.getLabel());

        // Boxing, unboxing in expressions & method calls, Boolean & Character wrappers
        Double boxedAmount = 1500.50; // autoboxing
        Double boxedTax = Double.valueOf(99.50); // explicit boxing
        double totalUnboxed = boxedAmount + boxedTax; // auto-unboxing in arithmetic expression
        double doubled = applyServiceFee(boxedAmount); // unboxing in method call

        Boolean isValidFlag = Boolean.valueOf("true"); // Boolean wrapper validation
        Character menuCode = Character.toUpperCase('a'); // Character wrapper

        System.out.printf("  Autoboxing/Unboxing sum: %.2f | Method call result: %.2f%n",
                totalUnboxed, doubled);
        System.out.printf("  Boolean wrapper: %b | Character code: '%c' (isLetter=%b)%n",
                isValidFlag, menuCode, Character.isLetter(menuCode));
    }

    private double applyServiceFee(double amount) {
        return amount * 1.02;
    }
}
