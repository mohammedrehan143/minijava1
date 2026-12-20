package com.expensetracker.service;

import com.expensetracker.dto.BudgetRequest;
import com.expensetracker.dto.BudgetResponse;
import com.expensetracker.entity.Budget;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.Expense;
import com.expensetracker.exception.BusinessValidationException;
import com.expensetracker.exception.DuplicateResourceException;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.BudgetRepository;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.TransactionRepository;
import com.expensetracker.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class BudgetService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal WARNING_THRESHOLD = new BigDecimal("75");

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final AuthenticatedUser authenticatedUser;

    public BudgetService(BudgetRepository budgetRepository,
                         CategoryRepository categoryRepository,
                         TransactionRepository transactionRepository,
                         AuthenticatedUser authenticatedUser) {
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.authenticatedUser = authenticatedUser;
    }

    @Transactional(readOnly = true)
    public List<BudgetResponse> getBudgets(Integer month, Integer year) {
        UUID userId = authenticatedUser.getUserId();
        List<Budget> budgets = (month != null && year != null)
                ? budgetRepository.findByUserIdAndMonthAndYearOrderByCreatedAtAsc(userId, month, year)
                : budgetRepository.findByUserIdOrderByYearDescMonthDesc(userId);

        Map<UUID, Category> categoryMap = categoryRepository.findByUserIdOrderByTypeAscNameAsc(userId)
                .stream().collect(Collectors.toMap(Category::getId, Function.identity()));

        return budgets.stream()
                .map(b -> buildBudgetResponse(b, categoryMap.get(b.getCategoryId())))
                .toList();
    }

    public BudgetResponse createBudget(BudgetRequest request) {
        UUID userId = authenticatedUser.getUserId();
        Category category = validateExpenseCategory(userId, request.categoryId());

        if (budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYear(
                userId, request.categoryId(), request.month(), request.year())) {
            throw new DuplicateResourceException(
                    "A budget for '" + category.getName() + "' already exists for " + request.month() + "/" + request.year());
        }

        Budget budget = new Budget(userId, request.categoryId(), request.amount(), request.month(), request.year());
        return buildBudgetResponse(budgetRepository.save(budget), category);
    }

    public BudgetResponse updateBudget(UUID id, BudgetRequest request) {
        UUID userId = authenticatedUser.getUserId();
        Budget existing = budgetRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found."));

        Category category = validateExpenseCategory(userId, request.categoryId());

        boolean periodOrCategoryChanged = !existing.getCategoryId().equals(request.categoryId())
                || !existing.getMonth().equals(request.month())
                || !existing.getYear().equals(request.year());

        if (periodOrCategoryChanged && budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYear(
                userId, request.categoryId(), request.month(), request.year())) {
            throw new DuplicateResourceException(
                    "A budget for '" + category.getName() + "' already exists for " + request.month() + "/" + request.year());
        }

        existing.setCategoryId(request.categoryId());
        existing.setAmount(request.amount());
        existing.setMonth(request.month());
        existing.setYear(request.year());

        return buildBudgetResponse(budgetRepository.save(existing), category);
    }

    public void deleteBudget(UUID id) {
        UUID userId = authenticatedUser.getUserId();
        Budget existing = budgetRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found."));
        budgetRepository.delete(existing);
    }

    private Category validateExpenseCategory(UUID userId, UUID categoryId) {
        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
        if (!Expense.TYPE.equals(category.getType())) {
            throw new BusinessValidationException("Budgets can only be assigned to EXPENSE categories.");
        }
        return category;
    }

    public BudgetResponse buildBudgetResponse(Budget budget, Category category) {
        YearMonth ym = YearMonth.of(budget.getYear(), budget.getMonth());
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        BigDecimal spent = transactionRepository.sumCategoryExpenseBetween(
                budget.getUserId(), budget.getCategoryId(), start, end);
        BigDecimal allocated = budget.getAmount();
        BigDecimal remaining = allocated.subtract(spent);

        BigDecimal percentage = allocated.compareTo(BigDecimal.ZERO) > 0
                ? spent.multiply(HUNDRED).divide(allocated, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        String status;
        if (percentage.compareTo(HUNDRED) >= 0) {
            status = "EXCEEDED";
        } else if (percentage.compareTo(WARNING_THRESHOLD) >= 0) {
            status = "WARNING";
        } else {
            status = "NORMAL";
        }

        return new BudgetResponse(
                budget.getId(),
                budget.getCategoryId(),
                category != null ? category.getName() : "Unknown",
                category != null ? category.getColor() : "#64748B",
                category != null ? category.getIcon() : "Tag",
                allocated,
                spent,
                remaining,
                percentage,
                status,
                budget.getMonth(),
                budget.getYear(),
                budget.getCreatedAt()
        );
    }
}
