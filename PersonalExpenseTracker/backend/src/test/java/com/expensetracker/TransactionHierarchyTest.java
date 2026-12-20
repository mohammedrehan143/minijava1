package com.expensetracker;

import com.expensetracker.entity.Expense;
import com.expensetracker.entity.Income;
import com.expensetracker.entity.Transaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TransactionHierarchyTest {

    @Test
    void incomeAndExpenseDemonstratePolymorphism() {
        UUID userId = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();

        Transaction salary = new Income(
                userId, categoryId, "Monthly Salary", new BigDecimal("75000.00"), "Paycheck", LocalDate.now());
        Transaction groceries = new Expense(
                userId, categoryId, "Groceries", new BigDecimal("3200.50"), "Supermarket", LocalDate.now());

        assertEquals("INCOME", salary.getTransactionType());
        assertEquals(new BigDecimal("75000.00"), salary.getSignedAmount());
        assertFalse(salary.impactsBudget());

        assertEquals("EXPENSE", groceries.getTransactionType());
        assertEquals(new BigDecimal("-3200.50"), groceries.getSignedAmount());
        assertTrue(groceries.impactsBudget());
    }
}
