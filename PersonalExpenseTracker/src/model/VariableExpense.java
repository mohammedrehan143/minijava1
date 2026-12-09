package model;

import exceptions.InvalidExpenseException;

import java.time.LocalDate;

/**
 * Subclass representing a variable/discretionary expense (e.g., Dining, Travel, Shopping)
 * which may include an additional service/tax charge percentage.
 */
public class VariableExpense extends Expense {
    private String paymentMethod;
    private double extraChargePercent;

    public VariableExpense(String title, double amount, String category, LocalDate date,
                           String description, String paymentMethod, double extraChargePercent)
            throws InvalidExpenseException {
        super(title, amount, category, date, description);
        setPaymentMethod(paymentMethod);
        setExtraChargePercent(extraChargePercent);
    }

    public VariableExpense(int id, String title, double amount, String category, LocalDate date,
                           String description, String paymentMethod, double extraChargePercent)
            throws InvalidExpenseException {
        super(id, title, amount, category, date, description);
        setPaymentMethod(paymentMethod);
        setExtraChargePercent(extraChargePercent);
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = (paymentMethod == null || paymentMethod.trim().isEmpty())
                ? "UPI"
                : paymentMethod.trim();
    }

    public double getExtraChargePercent() {
        return extraChargePercent;
    }

    public void setExtraChargePercent(double extraChargePercent) throws InvalidExpenseException {
        if (extraChargePercent < 0 || extraChargePercent > 100) {
            throw new InvalidExpenseException("Extra charge percentage must be between 0 and 100.");
        }
        this.extraChargePercent = extraChargePercent;
    }

    @Override
    public double calculateEffectiveAmount() {
        return getAmount() + (getAmount() * (extraChargePercent / 100.0));
    }

    @Override
    public String getExpenseType() {
        return "Variable";
    }

    @Override
    public String getFormattedDetails() {
        return String.format("Type: Variable | Payment: %s | Extra Charge: %.1f%% | Base: %s %.2f | Effective: %s %.2f",
                paymentMethod, extraChargePercent,
                CURRENCY, getAmount(), CURRENCY, calculateEffectiveAmount());
    }

    @Override
    public String toDataRecord() {
        return String.join("|",
                "VARIABLE",
                String.valueOf(getId()),
                sanitize(getTitle()),
                String.valueOf(getAmount()),
                sanitize(getCategory()),
                getDate().toString(),
                sanitize(getDescription()),
                sanitize(paymentMethod),
                String.valueOf(extraChargePercent));
    }

    private static String sanitize(String value) {
        return value == null ? "" : value.replace("|", "/").replace("\n", " ").replace("\r", "");
    }
}
