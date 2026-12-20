package com.expensetracker.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Concrete Expense transaction subclass.
 */
@Entity
@DiscriminatorValue("EXPENSE")
public class Expense extends Transaction {

    public static final String TYPE = "EXPENSE";

    public Expense() {
        super();
    }

    public Expense(UUID userId, UUID categoryId, String title, BigDecimal amount,
                   String description, LocalDate transactionDate) {
        super(userId, categoryId, title, amount, description, transactionDate);
    }

    @Override
    public String getTransactionType() {
        return TYPE;
    }

    @Override
    public BigDecimal getSignedAmount() {
        return getAmount().negate();
    }

    @Override
    public boolean impactsBudget() {
        return true;
    }
}
