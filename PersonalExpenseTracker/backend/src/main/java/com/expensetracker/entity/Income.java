package com.expensetracker.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Concrete Income transaction subclass.
 */
@Entity
@DiscriminatorValue("INCOME")
public class Income extends Transaction {

    public static final String TYPE = "INCOME";

    public Income() {
        super();
    }

    public Income(UUID userId, UUID categoryId, String title, BigDecimal amount,
                  String description, LocalDate transactionDate) {
        super(userId, categoryId, title, amount, description, transactionDate);
    }

    @Override
    public String getTransactionType() {
        return TYPE;
    }

    @Override
    public BigDecimal getSignedAmount() {
        return getAmount();
    }

    @Override
    public boolean impactsBudget() {
        return false;
    }
}
