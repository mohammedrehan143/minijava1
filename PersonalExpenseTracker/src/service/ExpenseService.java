package service;

import exceptions.InvalidCategoryException;
import exceptions.InvalidExpenseException;
import model.Expense;
import model.FixedExpense;
import model.SpecializedFixedExpense;
import model.VariableExpense;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Core service managing Expense records, overloaded search/calculation methods,
 * recursive counting, category totals, and file-based persistence.
 */
public class ExpenseService {
    private final List<Expense> expenses = new ArrayList<>();
    private final String dataFilePath;

    public ExpenseService(String dataFilePath) {
        this.dataFilePath = dataFilePath;
    }

    public void addExpense(Expense expense) throws InvalidExpenseException {
        if (expense == null) {
            throw new InvalidExpenseException("Cannot add a null expense record.");
        }
        expenses.add(expense);
    }

    public List<Expense> getAllExpenses() {
        return Collections.unmodifiableList(expenses);
    }

    public boolean isEmpty() {
        return expenses.isEmpty();
    }

    // --- Method Overloading for Searching (Module 2) ---

    public Expense searchExpense(int id) {
        for (Expense expense : expenses) {
            if (expense.getId() == id) {
                return expense;
            }
        }
        return null;
    }

    public List<Expense> searchExpense(String category) {
        String normalized = Expense.normalizeCategory(category);
        List<Expense> matches = new ArrayList<>();
        for (Expense expense : expenses) {
            if (expense.getCategory().equalsIgnoreCase(normalized)) {
                matches.add(expense);
            }
        }
        return matches;
    }

    public List<Expense> searchExpense(String category, int month) throws InvalidExpenseException {
        if (month < 1 || month > 12) {
            throw new InvalidExpenseException("Month must be between 1 and 12.");
        }
        String normalized = Expense.normalizeCategory(category);
        List<Expense> matches = new ArrayList<>();
        for (Expense expense : expenses) {
            if (expense.getCategory().equalsIgnoreCase(normalized) && expense.getMonthNumber() == month) {
                matches.add(expense);
            }
        }
        return matches;
    }

    // --- Method Overloading for Calculating Totals (Module 2) ---

    public double calculateTotal() {
        double total = 0.0;
        for (Expense expense : expenses) {
            total += expense.calculateEffectiveAmount();
        }
        return total;
    }

    public double calculateTotal(String category) {
        String normalized = Expense.normalizeCategory(category);
        double total = 0.0;
        for (Expense expense : expenses) {
            if (expense.getCategory().equalsIgnoreCase(normalized)) {
                total += expense.calculateEffectiveAmount();
            }
        }
        return total;
    }

    public double calculateTotal(int month) throws InvalidExpenseException {
        if (month < 1 || month > 12) {
            throw new InvalidExpenseException("Month must be between 1 and 12.");
        }
        double total = 0.0;
        for (Expense expense : expenses) {
            if (expense.getMonthNumber() == month) {
                total += expense.calculateEffectiveAmount();
            }
        }
        return total;
    }

    public boolean updateExpense(int id, String title, double amount, String category,
                                 LocalDate date, String description) throws InvalidExpenseException {
        Expense existing = searchExpense(id);
        if (existing == null) {
            return false;
        }
        existing.setTitle(title);
        existing.setAmount(amount);
        existing.setCategory(category);
        existing.setDate(date);
        existing.setDescription(description);
        return true;
    }

    public boolean deleteExpense(int id) {
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId() == id) {
                expenses.remove(i);
                return true;
            }
        }
        return false;
    }

    public Map<String, Double> getCategoryTotals() {
        Map<String, Double> totals = new LinkedHashMap<>();
        for (String category : Expense.VALID_CATEGORIES) {
            totals.put(category, 0.0);
        }
        for (Expense expense : expenses) {
            String cat = expense.getCategory();
            double current = totals.getOrDefault(cat, 0.0);
            totals.put(cat, current + expense.calculateEffectiveAmount());
        }
        return totals;
    }

    public Expense findHighestExpense() {
        if (expenses.isEmpty()) {
            return null;
        }
        Expense highest = expenses.get(0);
        for (int i = 1; i < expenses.size(); i++) {
            if (expenses.get(i).calculateEffectiveAmount() > highest.calculateEffectiveAmount()) {
                highest = expenses.get(i);
            }
        }
        return highest;
    }

    public Expense findLowestExpense() {
        if (expenses.isEmpty()) {
            return null;
        }
        Expense lowest = expenses.get(0);
        for (int i = 1; i < expenses.size(); i++) {
            if (expenses.get(i).calculateEffectiveAmount() < lowest.calculateEffectiveAmount()) {
                lowest = expenses.get(i);
            }
        }
        return lowest;
    }

    public double calculateAverageExpense() {
        if (expenses.isEmpty()) {
            return 0.0;
        }
        return calculateTotal() / (double) expenses.size();
    }

    // --- Recursive Record Counting (Module 2) ---

    public int countExpensesRecursively() {
        return countExpensesRecursively(expenses, 0);
    }

    public int countExpensesRecursively(List<Expense> list, int index) {
        if (list == null || index >= list.size()) {
            return 0;
        }
        return 1 + countExpensesRecursively(list, index + 1);
    }

    public int countByCategoryRecursively(List<Expense> list, String category, int index) {
        if (list == null || index >= list.size()) {
            return 0;
        }
        int match = list.get(index).getCategory().equalsIgnoreCase(category) ? 1 : 0;
        return match + countByCategoryRecursively(list, category, index + 1);
    }

    // --- File-Based Persistence with Nested Exception Handling & Chaining (Module 4) ---

    public void saveToFile() throws InvalidExpenseException {
        File file = new File(dataFilePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(file));
            for (Expense expense : expenses) {
                writer.write(expense.toDataRecord());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new InvalidExpenseException("Failed to save expenses to file: " + dataFilePath, e);
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException ignored) {
                    // Best-effort close
                }
            }
        }
    }

    public int loadFromFile() throws InvalidExpenseException {
        File file = new File(dataFilePath);
        if (!file.exists()) {
            return 0;
        }
        expenses.clear();
        int maxId = 0;
        int skippedLines = 0;
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                // Nested try-catch: inner block isolates malformed individual lines
                try {
                    Expense parsed = parseRecordLine(line);
                    expenses.add(parsed);
                    if (parsed.getId() > maxId) {
                        maxId = parsed.getId();
                    }
                } catch (InvalidExpenseException | InvalidCategoryException
                        | NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    skippedLines++;
                }
            }
            Expense.syncNextId(maxId);
        } catch (IOException e) {
            throw new InvalidExpenseException("Failed to read expenses from file: " + dataFilePath, e);
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {
                    // Best-effort close
                }
            }
        }
        return skippedLines;
    }

    public Expense parseRecordLine(String line) throws InvalidExpenseException {
        try {
            String[] parts = line.split("\\|", -1);
            String type = parts[0].trim();
            int id = Integer.parseInt(parts[1].trim());
            String title = parts[2].trim();
            double amount = Double.parseDouble(parts[3].trim());
            String category = parts[4].trim();
            LocalDate date = Expense.parseDate(parts[5].trim());
            String description = parts[6].trim();

            switch (type) {
                case "FIXED":
                    String cycle = parts[7].trim();
                    boolean autoDebit = Boolean.parseBoolean(parts[8].trim());
                    return new FixedExpense(id, title, amount, category, date, description, cycle, autoDebit);
                case "VARIABLE":
                    String paymentMethod = parts[7].trim();
                    double extraCharge = Double.parseDouble(parts[8].trim());
                    return new VariableExpense(id, title, amount, category, date, description, paymentMethod, extraCharge);
                case "SPECIALIZED_FIXED":
                    String sCycle = parts[7].trim();
                    boolean sAutoDebit = Boolean.parseBoolean(parts[8].trim());
                    String vendor = parts[9].trim();
                    double lateFee = Double.parseDouble(parts[10].trim());
                    boolean essential = Boolean.parseBoolean(parts[11].trim());
                    return new SpecializedFixedExpense(id, title, amount, category, date, description,
                            sCycle, sAutoDebit, vendor, lateFee, essential);
                default:
                    throw new InvalidExpenseException("Unknown expense record type: " + type);
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            throw new InvalidExpenseException("Malformed expense record line: " + line, e);
        }
    }
}
