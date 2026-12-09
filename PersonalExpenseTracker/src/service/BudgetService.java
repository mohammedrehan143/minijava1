package service;

import exceptions.InvalidExpenseException;
import model.BudgetStatus;
import model.Expense;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Month;
import java.util.List;

/**
 * Manages monthly budgets and monthly expense totals using primitive arrays (Module 1).
 * Evaluates BudgetStatus using the NEAR threshold of 80% (0.80).
 */
public class BudgetService {
    public static final int MONTHS_IN_YEAR = 12;
    public static final double NEAR_THRESHOLD_RATIO = 0.80; // 80% of monthly budget

    // Mandatory Module 1 arrays for monthly budgets and monthly expense amounts
    private final double[] monthlyBudgets = new double[MONTHS_IN_YEAR];
    private final double[] monthlyExpenses = new double[MONTHS_IN_YEAR];
    private final String budgetFilePath;

    public BudgetService(String budgetFilePath) {
        this.budgetFilePath = budgetFilePath;
    }

    public void setMonthlyBudget(int month, double amount) throws InvalidExpenseException {
        if (amount < 0) {
            throw new InvalidExpenseException("Monthly budget cannot be negative.");
        }
        try {
            int index = month - 1;
            monthlyBudgets[index] = amount;
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new InvalidExpenseException("Invalid month number: " + month + ". Must be 1 to 12.", e);
        }
    }

    public double getMonthlyBudget(int month) throws InvalidExpenseException {
        try {
            return monthlyBudgets[month - 1];
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new InvalidExpenseException("Invalid month number: " + month + ". Must be 1 to 12.", e);
        }
    }

    public double getMonthlyExpense(int month) throws InvalidExpenseException {
        try {
            return monthlyExpenses[month - 1];
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new InvalidExpenseException("Invalid month number: " + month + ". Must be 1 to 12.", e);
        }
    }

    /**
     * Recomputes the monthlyExpenses array from the current list of expenses.
     */
    public void recalculateMonthlyExpenses(List<Expense> expenses) {
        for (int i = 0; i < MONTHS_IN_YEAR; i++) {
            monthlyExpenses[i] = 0.0;
        }
        for (Expense expense : expenses) {
            int index = expense.getMonthNumber() - 1;
            if (index >= 0 && index < MONTHS_IN_YEAR) {
                monthlyExpenses[index] += expense.calculateEffectiveAmount();
            }
        }
    }

    public BudgetStatus checkBudgetStatus(int month) throws InvalidExpenseException {
        double spent = getMonthlyExpense(month);
        double budget = getMonthlyBudget(month);
        return BudgetStatus.evaluate(spent, budget, NEAR_THRESHOLD_RATIO);
    }

    public double getRemainingBudget(int month) throws InvalidExpenseException {
        double budget = getMonthlyBudget(month);
        double spent = getMonthlyExpense(month);
        return budget - spent;
    }

    public double getBudgetUtilizationPercentage(int month) throws InvalidExpenseException {
        double budget = getMonthlyBudget(month);
        double spent = getMonthlyExpense(month);
        if (budget <= 0.0) {
            return spent > 0.0 ? 100.0 : 0.0;
        }
        return (spent / budget) * 100.0;
    }

    public double[] getAllMonthlyBudgets() {
        return monthlyBudgets.clone();
    }

    public double[] getAllMonthlyExpenses() {
        return monthlyExpenses.clone();
    }

    public static String getMonthName(int month) {
        if (month < 1 || month > 12) {
            return "Invalid";
        }
        return Month.of(month).name();
    }

    public void saveBudgets() throws IOException {
        File file = new File(budgetFilePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(file));
            for (int i = 0; i < MONTHS_IN_YEAR; i++) {
                writer.write((i + 1) + "=" + monthlyBudgets[i]);
                writer.newLine();
            }
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    public void loadBudgets() throws IOException {
        File file = new File(budgetFilePath);
        if (!file.exists()) {
            return;
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    String[] parts = line.split("=");
                    int month = Integer.parseInt(parts[0].trim());
                    double amount = Double.parseDouble(parts[1].trim());
                    if (month >= 1 && month <= MONTHS_IN_YEAR && amount >= 0) {
                        monthlyBudgets[month - 1] = amount;
                    }
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException ignored) {
                    // Skip malformed budget lines safely
                }
            }
        } finally {
            if (reader != null) {
                reader.close();
            }
        }
    }
}
