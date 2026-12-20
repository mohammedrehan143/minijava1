package com.expensetracker.repository;

import com.expensetracker.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for polymorphic Transaction entities (Income and Expense).
 */
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    Optional<Transaction> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByCategoryIdAndUserId(UUID categoryId, UUID userId);

    List<Transaction> findTop10ByUserIdOrderByTransactionDateDescCreatedAtDesc(UUID userId);

    List<Transaction> findByUserIdAndTransactionDateBetweenOrderByTransactionDateAsc(
            UUID userId, LocalDate startDate, LocalDate endDate);

    @Query("""
        SELECT t FROM Transaction t
        WHERE t.userId = :userId
          AND (:type IS NULL OR TYPE(t) = CASE WHEN :type = 'INCOME' THEN com.expensetracker.entity.Income ELSE com.expensetracker.entity.Expense END)
          AND (:categoryId IS NULL OR t.categoryId = :categoryId)
          AND (:startDate IS NULL OR t.transactionDate >= :startDate)
          AND (:endDate IS NULL OR t.transactionDate <= :endDate)
          AND (:search IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(COALESCE(t.description, '')) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Transaction> findFiltered(
            @Param("userId") UUID userId,
            @Param("type") String type,
            @Param("categoryId") UUID categoryId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("search") String search,
            Pageable pageable);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
        WHERE t.userId = :userId
          AND TYPE(t) = com.expensetracker.entity.Income
          AND t.transactionDate BETWEEN :startDate AND :endDate
        """)
    BigDecimal sumIncomeBetween(@Param("userId") UUID userId,
                                @Param("startDate") LocalDate startDate,
                                @Param("endDate") LocalDate endDate);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
        WHERE t.userId = :userId
          AND TYPE(t) = com.expensetracker.entity.Expense
          AND t.transactionDate BETWEEN :startDate AND :endDate
        """)
    BigDecimal sumExpenseBetween(@Param("userId") UUID userId,
                                 @Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
        WHERE t.userId = :userId
          AND t.categoryId = :categoryId
          AND TYPE(t) = com.expensetracker.entity.Expense
          AND t.transactionDate BETWEEN :startDate AND :endDate
        """)
    BigDecimal sumCategoryExpenseBetween(@Param("userId") UUID userId,
                                         @Param("categoryId") UUID categoryId,
                                         @Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
        WHERE t.userId = :userId
          AND TYPE(t) = com.expensetracker.entity.Income
        """)
    BigDecimal sumAllIncome(@Param("userId") UUID userId);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
        WHERE t.userId = :userId
          AND TYPE(t) = com.expensetracker.entity.Expense
        """)
    BigDecimal sumAllExpense(@Param("userId") UUID userId);
}
