package com.expensetracker.service;

import com.expensetracker.dto.CategoryRequest;
import com.expensetracker.dto.CategoryResponse;
import com.expensetracker.entity.Category;
import com.expensetracker.exception.BusinessValidationException;
import com.expensetracker.exception.DuplicateResourceException;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.BudgetRepository;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.TransactionRepository;
import com.expensetracker.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final AuthenticatedUser authenticatedUser;

    public CategoryService(CategoryRepository categoryRepository,
                           TransactionRepository transactionRepository,
                           BudgetRepository budgetRepository,
                           AuthenticatedUser authenticatedUser) {
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
        this.authenticatedUser = authenticatedUser;
    }

    public List<CategoryResponse> getAllCategories(String type) {
        UUID userId = authenticatedUser.getUserId();
        ensureDefaultCategories(userId);

        List<Category> categories = (type != null && !type.isBlank())
                ? categoryRepository.findByUserIdAndTypeOrderByNameAsc(userId, type.toUpperCase())
                : categoryRepository.findByUserIdOrderByTypeAscNameAsc(userId);

        return categories.stream().map(this::toResponse).toList();
    }

    public CategoryResponse createCategory(CategoryRequest request) {
        UUID userId = authenticatedUser.getUserId();
        String normalizedType = request.type().toUpperCase();
        String trimmedName = request.name().trim();

        if (categoryRepository.existsByUserIdAndNameIgnoreCaseAndType(userId, trimmedName, normalizedType)) {
            throw new DuplicateResourceException("Category '" + trimmedName + "' already exists for " + normalizedType);
        }

        Category category = new Category(
                userId,
                trimmedName,
                normalizedType,
                request.color() != null ? request.color() : "#4F46E5",
                request.icon() != null && !request.icon().isBlank() ? request.icon().trim() : "Tag"
        );
        return toResponse(categoryRepository.save(category));
    }

    public CategoryResponse updateCategory(UUID id, CategoryRequest request) {
        UUID userId = authenticatedUser.getUserId();
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));

        String normalizedType = request.type().toUpperCase();
        String trimmedName = request.name().trim();

        if ((!category.getName().equalsIgnoreCase(trimmedName) || !category.getType().equals(normalizedType))
                && categoryRepository.existsByUserIdAndNameIgnoreCaseAndType(userId, trimmedName, normalizedType)) {
            throw new DuplicateResourceException("Category '" + trimmedName + "' already exists for " + normalizedType);
        }

        if (!category.getType().equals(normalizedType)
                && (transactionRepository.existsByCategoryIdAndUserId(id, userId)
                    || budgetRepository.existsByCategoryIdAndUserId(id, userId))) {
            throw new BusinessValidationException("Cannot change category type while transactions or budgets reference it.");
        }

        category.setName(trimmedName);
        category.setType(normalizedType);
        if (request.color() != null) {
            category.setColor(request.color());
        }
        if (request.icon() != null && !request.icon().isBlank()) {
            category.setIcon(request.icon().trim());
        }
        return toResponse(categoryRepository.save(category));
    }

    public void deleteCategory(UUID id) {
        UUID userId = authenticatedUser.getUserId();
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));

        if (transactionRepository.existsByCategoryIdAndUserId(id, userId)) {
            throw new BusinessValidationException("Cannot delete category because it has existing transactions.");
        }
        if (budgetRepository.existsByCategoryIdAndUserId(id, userId)) {
            throw new BusinessValidationException("Cannot delete category because it has existing budgets.");
        }
        categoryRepository.delete(category);
    }

    public void ensureDefaultCategories(UUID userId) {
        if (categoryRepository.countByUserId(userId) > 0) {
            return;
        }
        List<Category> defaults = List.of(
                new Category(userId, "Salary", "INCOME", "#10B981", "Briefcase"),
                new Category(userId, "Freelancing", "INCOME", "#059669", "Laptop"),
                new Category(userId, "Business", "INCOME", "#0D9488", "Building2"),
                new Category(userId, "Investments", "INCOME", "#0284C7", "TrendingUp"),
                new Category(userId, "Other Income", "INCOME", "#6366F1", "PlusCircle"),
                new Category(userId, "Food", "EXPENSE", "#EF4444", "Utensils"),
                new Category(userId, "Transportation", "EXPENSE", "#F97316", "Car"),
                new Category(userId, "Shopping", "EXPENSE", "#EC4899", "ShoppingBag"),
                new Category(userId, "Education", "EXPENSE", "#8B5CF6", "GraduationCap"),
                new Category(userId, "Entertainment", "EXPENSE", "#A855F7", "Film"),
                new Category(userId, "Healthcare", "EXPENSE", "#14B8A6", "HeartPulse"),
                new Category(userId, "Bills", "EXPENSE", "#F59E0B", "Receipt"),
                new Category(userId, "Rent", "EXPENSE", "#64748B", "Home"),
                new Category(userId, "Travel", "EXPENSE", "#3B82F6", "Plane"),
                new Category(userId, "Other Expenses", "EXPENSE", "#71717A", "MoreHorizontal")
        );
        categoryRepository.saveAll(defaults);
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getType(), c.getColor(), c.getIcon(), c.getCreatedAt());
    }
}
