package com.expensetracker.service;

import com.expensetracker.dto.AnalyticsDtos;
import com.expensetracker.dto.BudgetResponse;
import com.expensetracker.dto.DashboardSummaryResponse;
import com.expensetracker.dto.TransactionResponse;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.Expense;
import com.expensetracker.entity.Income;
import com.expensetracker.entity.Transaction;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.TransactionRepository;
import com.expensetracker.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AnalyticsService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final BudgetService budgetService;
    private final TransactionService transactionService;
    private final AuthenticatedUser authenticatedUser;

    public AnalyticsService(TransactionRepository transactionRepository,
                            CategoryRepository categoryRepository,
                            BudgetService budgetService,
                            TransactionService transactionService,
                            AuthenticatedUser authenticatedUser) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.budgetService = budgetService;
        this.transactionService = transactionService;
        this.authenticatedUser = authenticatedUser;
    }

    public DashboardSummaryResponse getDashboardSummary(Integer month, Integer year) {
        UUID userId = authenticatedUser.getUserId();
        YearMonth target = (month != null && year != null) ? YearMonth.of(year, month) : YearMonth.now();
        LocalDate start = target.atDay(1);
        LocalDate end = target.atEndOfMonth();

        BigDecimal monthIncome = transactionRepository.sumIncomeBetween(userId, start, end);
        BigDecimal monthExpenses = transactionRepository.sumExpenseBetween(userId, start, end);
        BigDecimal monthlySavings = monthIncome.subtract(monthExpenses);

        BigDecimal allIncome = transactionRepository.sumAllIncome(userId);
        BigDecimal allExpense = transactionRepository.sumAllExpense(userId);
        BigDecimal availableBalance = allIncome.subtract(allExpense);

        List<BudgetResponse> budgets = budgetService.getBudgets(target.getMonthValue(), target.getYear());
        BigDecimal totalAllocatedBudget = budgets.stream()
                .map(BudgetResponse::allocatedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal budgetedExpenses = budgets.stream()
                .map(BudgetResponse::spentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remainingMonthlyBudget = totalAllocatedBudget.subtract(budgetedExpenses);

        List<AnalyticsDtos.CategoryBreakdown> categoryExpenses = getCategoryBreakdown(start, end);
        String highestCategory = categoryExpenses.isEmpty() ? "None" : categoryExpenses.get(0).categoryName();
        BigDecimal highestAmount = categoryExpenses.isEmpty() ? BigDecimal.ZERO : categoryExpenses.get(0).amount();

        List<AnalyticsDtos.MonthlyPoint> trend = getMonthlyComparison(
                target.minusMonths(5).atDay(1), target.atEndOfMonth());

        return new DashboardSummaryResponse(
                target.getMonthValue(),
                target.getYear(),
                monthIncome,
                monthExpenses,
                availableBalance,
                totalAllocatedBudget,
                budgetedExpenses,
                remainingMonthlyBudget,
                monthlySavings,
                highestCategory,
                highestAmount,
                budgets,
                categoryExpenses,
                trend
        );
    }

    public List<TransactionResponse> getRecentTransactions() {
        UUID userId = authenticatedUser.getUserId();
        Map<UUID, Category> categoryMap = categoryRepository.findByUserIdOrderByTypeAscNameAsc(userId)
                .stream().collect(Collectors.toMap(Category::getId, Function.identity()));

        return transactionRepository.findTop10ByUserIdOrderByTransactionDateDescCreatedAtDesc(userId)
                .stream()
                .map(tx -> transactionService.toResponse(tx, categoryMap.get(tx.getCategoryId())))
                .toList();
    }

    public List<AnalyticsDtos.MonthlyPoint> getMonthlyComparison(LocalDate startDate, LocalDate endDate) {
        UUID userId = authenticatedUser.getUserId();
        List<Transaction> txs = transactionRepository.findByUserIdAndTransactionDateBetweenOrderByTransactionDateAsc(
                userId, startDate, endDate);

        Map<YearMonth, BigDecimal> incomeByMonth = new LinkedHashMap<>();
        Map<YearMonth, BigDecimal> expenseByMonth = new LinkedHashMap<>();

        YearMonth cursor = YearMonth.from(startDate);
        YearMonth endYm = YearMonth.from(endDate);
        while (!cursor.isAfter(endYm)) {
            incomeByMonth.put(cursor, BigDecimal.ZERO);
            expenseByMonth.put(cursor, BigDecimal.ZERO);
            cursor = cursor.plusMonths(1);
        }

        for (Transaction tx : txs) {
            YearMonth ym = YearMonth.from(tx.getTransactionDate());
            if (Income.TYPE.equals(tx.getTransactionType())) {
                incomeByMonth.merge(ym, tx.getAmount(), BigDecimal::add);
            } else if (Expense.TYPE.equals(tx.getTransactionType())) {
                expenseByMonth.merge(ym, tx.getAmount(), BigDecimal::add);
            }
        }

        List<AnalyticsDtos.MonthlyPoint> points = new ArrayList<>();
        for (YearMonth ym : incomeByMonth.keySet()) {
            BigDecimal inc = incomeByMonth.getOrDefault(ym, BigDecimal.ZERO);
            BigDecimal exp = expenseByMonth.getOrDefault(ym, BigDecimal.ZERO);
            String label = ym.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + ym.getYear();
            points.add(new AnalyticsDtos.MonthlyPoint(
                    ym.getYear(), ym.getMonthValue(), label, inc, exp, inc.subtract(exp)));
        }
        return points;
    }

    public List<AnalyticsDtos.CategoryBreakdown> getCategoryBreakdown(LocalDate startDate, LocalDate endDate) {
        UUID userId = authenticatedUser.getUserId();
        List<Transaction> txs = transactionRepository.findByUserIdAndTransactionDateBetweenOrderByTransactionDateAsc(
                userId, startDate, endDate);

        Map<UUID, Category> categoryMap = categoryRepository.findByUserIdOrderByTypeAscNameAsc(userId)
                .stream().collect(Collectors.toMap(Category::getId, Function.identity()));

        Map<UUID, BigDecimal> totalsByCategory = new HashMap<>();
        BigDecimal grandTotal = BigDecimal.ZERO;

        for (Transaction tx : txs) {
            if (Expense.TYPE.equals(tx.getTransactionType())) {
                totalsByCategory.merge(tx.getCategoryId(), tx.getAmount(), BigDecimal::add);
                grandTotal = grandTotal.add(tx.getAmount());
            }
        }

        final BigDecimal total = grandTotal;
        return totalsByCategory.entrySet().stream()
                .sorted(Map.Entry.<UUID, BigDecimal>comparingByValue().reversed())
                .map(entry -> {
                    Category cat = categoryMap.get(entry.getKey());
                    BigDecimal pct = total.compareTo(BigDecimal.ZERO) > 0
                            ? entry.getValue().multiply(HUNDRED).divide(total, 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    return new AnalyticsDtos.CategoryBreakdown(
                            entry.getKey(),
                            cat != null ? cat.getName() : "Uncategorized",
                            cat != null ? cat.getColor() : "#64748B",
                            cat != null ? cat.getIcon() : "Tag",
                            entry.getValue(),
                            pct
                    );
                })
                .toList();
    }

    public List<AnalyticsDtos.DailyTrendPoint> getDailyTrends(LocalDate startDate, LocalDate endDate) {
        UUID userId = authenticatedUser.getUserId();
        List<Transaction> txs = transactionRepository.findByUserIdAndTransactionDateBetweenOrderByTransactionDateAsc(
                userId, startDate, endDate);

        Map<LocalDate, BigDecimal> incomeByDay = new LinkedHashMap<>();
        Map<LocalDate, BigDecimal> expenseByDay = new LinkedHashMap<>();

        LocalDate cursor = startDate;
        while (!cursor.isAfter(endDate)) {
            incomeByDay.put(cursor, BigDecimal.ZERO);
            expenseByDay.put(cursor, BigDecimal.ZERO);
            cursor = cursor.plusDays(1);
        }

        for (Transaction tx : txs) {
            LocalDate d = tx.getTransactionDate();
            if (Income.TYPE.equals(tx.getTransactionType())) {
                incomeByDay.merge(d, tx.getAmount(), BigDecimal::add);
            } else {
                expenseByDay.merge(d, tx.getAmount(), BigDecimal::add);
            }
        }

        List<AnalyticsDtos.DailyTrendPoint> points = new ArrayList<>();
        for (LocalDate d : incomeByDay.keySet()) {
            points.add(new AnalyticsDtos.DailyTrendPoint(
                    d, incomeByDay.getOrDefault(d, BigDecimal.ZERO), expenseByDay.getOrDefault(d, BigDecimal.ZERO)));
        }
        return points;
    }

    public LocalDate[] resolveDateRange(String preset, LocalDate startDate, LocalDate endDate) {
        LocalDate today = LocalDate.now();
        if ("CUSTOM".equalsIgnoreCase(preset) && startDate != null && endDate != null) {
            return new LocalDate[]{startDate, endDate};
        }
        if ("PREVIOUS_MONTH".equalsIgnoreCase(preset)) {
            YearMonth prev = YearMonth.now().minusMonths(1);
            return new LocalDate[]{prev.atDay(1), prev.atEndOfMonth()};
        }
        if ("LAST_3_MONTHS".equalsIgnoreCase(preset)) {
            return new LocalDate[]{YearMonth.now().minusMonths(2).atDay(1), YearMonth.now().atEndOfMonth()};
        }
        if ("LAST_6_MONTHS".equalsIgnoreCase(preset)) {
            return new LocalDate[]{YearMonth.now().minusMonths(5).atDay(1), YearMonth.now().atEndOfMonth()};
        }
        if ("CURRENT_YEAR".equalsIgnoreCase(preset)) {
            return new LocalDate[]{LocalDate.of(today.getYear(), 1, 1), LocalDate.of(today.getYear(), 12, 31)};
        }
        YearMonth current = YearMonth.now();
        return new LocalDate[]{current.atDay(1), current.atEndOfMonth()};
    }
}
