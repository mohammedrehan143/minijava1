package model;

import exceptions.InvalidExpenseException;

import java.time.LocalDate;

/**
 * Specialized subclass of FixedExpense representing essential/contractual fixed
 * obligations (e.g., Loan EMI, Utility Bill, Tuition) with a vendor and optional late fee.
 */
public class SpecializedFixedExpense extends FixedExpense {
    private String vendorName;
    private double lateFee;
    private boolean essential;

    public SpecializedFixedExpense(String title, double amount, String category, LocalDate date,
                                   String description, String billingCycle, boolean autoDebit,
                                   String vendorName, double lateFee, boolean essential)
            throws InvalidExpenseException {
        super(title, amount, category, date, description, billingCycle, autoDebit);
        setVendorName(vendorName);
        setLateFee(lateFee);
        this.essential = essential;
    }

    public SpecializedFixedExpense(int id, String title, double amount, String category, LocalDate date,
                                   String description, String billingCycle, boolean autoDebit,
                                   String vendorName, double lateFee, boolean essential)
            throws InvalidExpenseException {
        super(id, title, amount, category, date, description, billingCycle, autoDebit);
        setVendorName(vendorName);
        setLateFee(lateFee);
        this.essential = essential;
    }

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = (vendorName == null || vendorName.trim().isEmpty())
                ? "General Vendor"
                : vendorName.trim();
    }

    public double getLateFee() {
        return lateFee;
    }

    public void setLateFee(double lateFee) throws InvalidExpenseException {
        if (lateFee < 0) {
            throw new InvalidExpenseException("Late fee cannot be negative.");
        }
        this.lateFee = lateFee;
    }

    public boolean isEssential() {
        return essential;
    }

    public void setEssential(boolean essential) {
        this.essential = essential;
    }

    @Override
    public double calculateEffectiveAmount() {
        return super.calculateEffectiveAmount() + lateFee;
    }

    @Override
    public String getExpenseType() {
        return "SpecializedFixed";
    }

    @Override
    public String getFormattedDetails() {
        return String.format("Type: SpecializedFixed | Vendor: %s | Essential: %s | Late Fee: %s %.2f | Effective: %s %.2f",
                vendorName, essential ? "Yes" : "No",
                CURRENCY, lateFee, CURRENCY, calculateEffectiveAmount());
    }

    @Override
    public String toDataRecord() {
        return String.join("|",
                "SPECIALIZED_FIXED",
                String.valueOf(getId()),
                sanitize(getTitle()),
                String.valueOf(getAmount()),
                sanitize(getCategory()),
                getDate().toString(),
                sanitize(getDescription()),
                sanitize(getBillingCycle()),
                String.valueOf(isAutoDebit()),
                sanitize(vendorName),
                String.valueOf(lateFee),
                String.valueOf(essential));
    }
}
