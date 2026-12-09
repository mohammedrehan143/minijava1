package model;

import exceptions.InvalidExpenseException;

import java.time.LocalDate;

/**
 * Subclass representing a recurring fixed expense (e.g., Rent, Internet, Insurance).
 */
public class FixedExpense extends Expense {
    private String billingCycle;
    private boolean autoDebit;

    public FixedExpense(String title, double amount, String category, LocalDate date,
                        String description, String billingCycle, boolean autoDebit)
            throws InvalidExpenseException {
        super(title, amount, category, date, description);
        setBillingCycle(billingCycle);
        this.autoDebit = autoDebit;
    }

    public FixedExpense(int id, String title, double amount, String category, LocalDate date,
                        String description, String billingCycle, boolean autoDebit)
            throws InvalidExpenseException {
        super(id, title, amount, category, date, description);
        setBillingCycle(billingCycle);
        this.autoDebit = autoDebit;
    }

    public String getBillingCycle() {
        return billingCycle;
    }

    public void setBillingCycle(String billingCycle) {
        this.billingCycle = (billingCycle == null || billingCycle.trim().isEmpty())
                ? "Monthly"
                : billingCycle.trim();
    }

    public boolean isAutoDebit() {
        return autoDebit;
    }

    public void setAutoDebit(boolean autoDebit) {
        this.autoDebit = autoDebit;
    }

    @Override
    public double calculateEffectiveAmount() {
        return getAmount();
    }

    @Override
    public String getExpenseType() {
        return "Fixed";
    }

    @Override
    public String getFormattedDetails() {
        return String.format("Type: Fixed | Cycle: %s | Auto-Debit: %s | Base: %s %.2f | Effective: %s %.2f",
                billingCycle, autoDebit ? "Yes" : "No",
                CURRENCY, getAmount(), CURRENCY, calculateEffectiveAmount());
    }

    @Override
    public String toDataRecord() {
        return String.join("|",
                "FIXED",
                String.valueOf(getId()),
                sanitize(getTitle()),
                String.valueOf(getAmount()),
                sanitize(getCategory()),
                getDate().toString(),
                sanitize(getDescription()),
                sanitize(billingCycle),
                String.valueOf(autoDebit));
    }

    protected static String sanitize(String value) {
        return value == null ? "" : value.replace("|", "/").replace("\n", " ").replace("\r", "");
    }
}
