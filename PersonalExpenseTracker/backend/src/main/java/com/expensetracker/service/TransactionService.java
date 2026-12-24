package com.expensetracker.service;

import com.expensetracker.dto.TransactionRequest;
import com.expensetracker.dto.TransactionResponse;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.Expense;
import com.expensetracker.entity.Income;
import com.expensetracker.entity.Transaction;
import com.expensetracker.exception.BusinessValidationException;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.TransactionRepository;
import com.expensetracker.security.AuthenticatedUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class TransactionService {

    private static final BigDecimal DAILY_EXPENSE_LIMIT = new BigDecimal("1000000.00");

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final AuthenticatedUser authenticatedUser;

    public TransactionService(TransactionRepository transactionRepository,
                              CategoryRepository categoryRepository,
                              AuthenticatedUser authenticatedUser) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.authenticatedUser = authenticatedUser;
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactions(String type, UUID categoryId,
                                                     LocalDate startDate, LocalDate endDate,
                                                     String search, String sortBy, String sortDir,
                                                     int page, int size) {
        UUID userId = authenticatedUser.getUserId();
        String normalizedType = (type != null && !type.isBlank()) ? type.toUpperCase() : null;
        String normalizedSearch = (search != null && !search.isBlank()) ? search.trim() : null;

        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortField = "amount".equalsIgnoreCase(sortBy) ? "amount" : "transactionDate";
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(direction, sortField).and(Sort.by(Sort.Direction.DESC, "createdAt")));

        Map<UUID, Category> categoryMap = categoryRepository.findByUserIdOrderByTypeAscNameAsc(userId)
                .stream().collect(Collectors.toMap(Category::getId, Function.identity()));

        return transactionRepository.findFiltered(userId, normalizedType, categoryId, startDate, endDate, normalizedSearch, pageable)
                .map(tx -> toResponse(tx, categoryMap.get(tx.getCategoryId())));
    }

    public TransactionResponse createTransaction(TransactionRequest request) {
        UUID userId = authenticatedUser.getUserId();
        String normalizedType = request.type().toUpperCase();
        Category category = validateAndGetCategory(userId, request.categoryId(), normalizedType);
        validateDailyExpenseLimit(userId, request.amount(), normalizedType, request.transactionDate(), null);

        Transaction transaction = instantiateTransaction(
                userId,
                category.getId(),
                request.title().trim(),
                request.amount(),
                normalizedType,
                request.description(),
                request.transactionDate()
        );

        Transaction saved = transactionRepository.save(transaction);
        return toResponse(saved, category);
    }

    public TransactionResponse updateTransaction(UUID id, TransactionRequest request) {
        UUID userId = authenticatedUser.getUserId();
        Transaction existing = transactionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found."));

        String normalizedType = request.type().toUpperCase();
        Category category = validateAndGetCategory(userId, request.categoryId(), normalizedType);
        validateDailyExpenseLimit(userId, request.amount(), normalizedType, request.transactionDate(), existing);

        // If discriminator type changed (INCOME <-> EXPENSE), replace the subclass instance cleanly
        if (!existing.getTransactionType().equals(normalizedType)) {
            transactionRepository.delete(existing);
            transactionRepository.flush();
            Transaction replacement = instantiateTransaction(
                    userId,
                    category.getId(),
                    request.title().trim(),
                    request.amount(),
                    normalizedType,
                    request.description(),
                    request.transactionDate()
            );
            return toResponse(transactionRepository.save(replacement), category);
        }

        existing.setCategoryId(category.getId());
        existing.setTitle(request.title().trim());
        existing.setAmount(request.amount());
        existing.setDescription(request.description());
        existing.setTransactionDate(request.transactionDate());

        return toResponse(transactionRepository.save(existing), category);
    }

    public void deleteTransaction(UUID id) {
        UUID userId = authenticatedUser.getUserId();
        Transaction existing = transactionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found."));
        transactionRepository.delete(existing);
    }

    /**
     * Enforces a per-user cumulative expense ceiling for each calendar day.
     * Income transactions are not included in this limit.
     */
    private void validateDailyExpenseLimit(UUID userId, BigDecimal requestedAmount,
                                           String requestedType, LocalDate date,
                                           Transaction transactionBeingUpdated) {
        if (!Expense.TYPE.equals(requestedType)) {
            return;
        }

        BigDecimal currentTotal = transactionRepository.sumExpenseBetween(userId, date, date);

        // When editing an expense on the same date, exclude its old amount before
        // adding the requested amount so it is not counted twice.
        if (transactionBeingUpdated instanceof Expense
                && date.equals(transactionBeingUpdated.getTransactionDate())) {
            currentTotal = currentTotal.subtract(transactionBeingUpdated.getAmount());
        }

        BigDecimal projectedTotal = currentTotal.add(requestedAmount);
        if (projectedTotal.compareTo(DAILY_EXPENSE_LIMIT) > 0) {
            BigDecimal remaining = DAILY_EXPENSE_LIMIT.subtract(currentTotal).max(BigDecimal.ZERO);
            throw new BusinessValidationException(
                    "Daily expense limit of ₹10,00,000 exceeded. You can add up to ₹"
                            + remaining.toPlainString() + " more in expenses for " + date + ".");
        }
    }

    private Category validateAndGetCategory(UUID userId, UUID categoryId, String expectedType) {
        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Selected category not found."));
        if (!category.getType().equalsIgnoreCase(expectedType)) {
            throw new BusinessValidationException(
                    "Category '" + category.getName() + "' is of type " + category.getType()
                            + " and cannot be used for " + expectedType + " transactions.");
        }
        return category;
    }

    private Transaction instantiateTransaction(UUID userId, UUID categoryId, String title,
                                               java.math.BigDecimal amount, String type,
                                               String description, LocalDate date) {
        if (Income.TYPE.equals(type)) {
            return new Income(userId, categoryId, title, amount, description, date);
        }
        return new Expense(userId, categoryId, title, amount, description, date);
    }

    public TransactionResponse toResponse(Transaction tx, Category category) {
        return new TransactionResponse(
                tx.getId(),
                tx.getCategoryId(),
                category != null ? category.getName() : "Uncategorized",
                category != null ? category.getColor() : "#64748B",
                category != null ? category.getIcon() : "Tag",
                tx.getTitle(),
                tx.getAmount(),
                tx.getSignedAmount(),
                tx.getTransactionType(),
                tx.getDescription(),
                tx.getTransactionDate(),
                tx.getCreatedAt()
        );
    }
}
