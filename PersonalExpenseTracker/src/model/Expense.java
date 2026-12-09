package model;

import exceptions.InvalidCategoryException;
import exceptions.InvalidExpenseException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Abstract base class representing a personal expense record.
 * Demonstrates encapsulation, static counters, final constants,
 * constructor overloading, 'this' keyword, and abstract methods.
 */
public abstract class Expense {
    // Final constants and limits (Module 2)
    public static final double MAX_SINGLE_EXPENSE = 10_000_000.0;
    public static final String CURRENCY = "INR";
    public static final String[] VALID_CATEGORIES = {
        "Food", "Transport", "Utilities", "Housing",
        "Entertainment", "Healthcare", "Education", "Shopping", "Other"
    };

    // Static record counters (Module 2)
    private static int totalRecordsCreated = 0;
    private static int nextId = 1;

    // Private encapsulated fields
    private int id;
    private String title;
    private double amount;
    private String category;
    private LocalDate date;
    private String description;

    // Default constructor
    protected Expense() {
        this.id = nextId++;
        this.title = "Untitled";
        this.amount = 1.0;
        this.category = "Other";
        this.date = LocalDate.now();
        this.description = "";
        totalRecordsCreated++;
    }

    // Parameterized constructor with auto-generated ID
    protected Expense(String title, double amount, String category, LocalDate date, String description)
            throws InvalidExpenseException {
        this(nextId++, title, amount, category, date, description);
    }

    // Parameterized constructor with explicit ID (used when loading from persistence)
    protected Expense(int id, String title, double amount, String category, LocalDate date, String description)
            throws InvalidExpenseException {
        if (id <= 0) {
            throw new InvalidExpenseException("Expense ID must be positive. Received: " + id);
        }
        this.id = id;
        if (id >= nextId) {
            nextId = id + 1;
        }
        setTitle(title);
        setAmount(amount);
        setCategory(category);
        setDate(date);
        setDescription(description);
        totalRecordsCreated++;
    }

    // Abstract methods for Module 3 polymorphism
    public abstract double calculateEffectiveAmount();

    public abstract String getExpenseType();

    public abstract String getFormattedDetails();

    /**
     * Serializes common and subclass-specific fields for file persistence.
     */
    public abstract String toDataRecord();

    // Static counter methods
    public static int getTotalRecordsCreated() {
        return totalRecordsCreated;
    }

    public static void syncNextId(int maxExistingId) {
        if (maxExistingId >= nextId) {
            nextId = maxExistingId + 1;
        }
    }

    public static boolean isValidCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return false;
        }
        for (String valid : VALID_CATEGORIES) {
            if (valid.equalsIgnoreCase(category.trim())) {
                return true;
            }
        }
        return false;
    }

    public static String normalizeCategory(String category) {
        if (category == null) {
            throw new InvalidCategoryException("Category cannot be null.");
        }
        String trimmed = category.trim();
        for (String valid : VALID_CATEGORIES) {
            if (valid.equalsIgnoreCase(trimmed)) {
                return valid;
            }
        }
        throw new InvalidCategoryException("Invalid expense category: '" + category
                + "'. Allowed categories: " + String.join(", ", VALID_CATEGORIES));
    }

    public static LocalDate parseDate(String dateStr) throws InvalidExpenseException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw new InvalidExpenseException("Date cannot be empty. Expected format: YYYY-MM-DD.");
        }
        try {
            return LocalDate.parse(dateStr.trim());
        } catch (DateTimeParseException e) {
            // Exception chaining using cause (Module 4)
            throw new InvalidExpenseException("Invalid date format '" + dateStr + "'. Expected YYYY-MM-DD.", e);
        }
    }

    // Getters and validated setters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) throws InvalidExpenseException {
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidExpenseException("Expense title cannot be empty.");
        }
        this.title = title.trim();
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) throws InvalidExpenseException {
        if (Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new InvalidExpenseException("Expense amount must be a valid finite number.");
        }
        if (amount <= 0) {
            throw new InvalidExpenseException("Expense amount must be greater than zero. Received: " + amount);
        }
        if (amount > MAX_SINGLE_EXPENSE) {
            throw new InvalidExpenseException("Expense amount exceeds maximum limit of "
                    + CURRENCY + " " + MAX_SINGLE_EXPENSE);
        }
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = normalizeCategory(category);
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) throws InvalidExpenseException {
        if (date == null) {
            throw new InvalidExpenseException("Expense date cannot be null.");
        }
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = (description == null) ? "" : description.trim();
    }

    public int getMonthNumber() {
        return date.getMonthValue();
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | %s %.2f | %s | %s",
                id, date, title, CURRENCY, calculateEffectiveAmount(), category, getExpenseType());
    }
}
