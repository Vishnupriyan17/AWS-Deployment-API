package com.moneymanager.api.category;

import com.moneymanager.api.category.dto.CategoryRequest;
import com.moneymanager.api.exception.ApiException;
import com.moneymanager.api.transaction.TransactionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private static final String DEFAULT_COLOR = "#3a6ea5";

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    public CategoryService(CategoryRepository categoryRepository, TransactionRepository transactionRepository) {
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
    }

    /** Starter categories so a new user can record transactions straight away. */
    public void createDefaults(Long userId) {
        categoryRepository.saveAll(List.of(
                new CategoryEntity(userId, "Salary", CategoryType.INCOME, "#00b894"),
                new CategoryEntity(userId, "Freelance", CategoryType.INCOME, "#0984e3"),
                new CategoryEntity(userId, "Other Income", CategoryType.INCOME, "#00cec9"),
                new CategoryEntity(userId, "Food & Dining", CategoryType.EXPENSE, "#e17055"),
                new CategoryEntity(userId, "Groceries", CategoryType.EXPENSE, "#fdcb6e"),
                new CategoryEntity(userId, "Transport", CategoryType.EXPENSE, "#74b9ff"),
                new CategoryEntity(userId, "Rent", CategoryType.EXPENSE, "#a29bfe"),
                new CategoryEntity(userId, "Bills & Utilities", CategoryType.EXPENSE, "#fd79a8"),
                new CategoryEntity(userId, "Shopping", CategoryType.EXPENSE, "#e84393"),
                new CategoryEntity(userId, "Health", CategoryType.EXPENSE, "#55efc4"),
                new CategoryEntity(userId, "Entertainment", CategoryType.EXPENSE, "#ffeaa7"),
                new CategoryEntity(userId, "Other Expense", CategoryType.EXPENSE, "#b2bec3")));
    }

    public List<CategoryEntity> getAll(Long userId) {
        return categoryRepository.findByUserIdOrderByTypeAscNameAsc(userId);
    }

    public CategoryEntity getOwned(Long id, Long userId) {
        return categoryRepository.findByIdAndUserId(id, userId).orElseThrow(() -> ApiException.notFound("Category"));
    }

    public CategoryEntity create(Long userId, CategoryRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByUserIdAndTypeAndNameIgnoreCase(userId, request.type(), name)) {
            throw new ApiException(HttpStatus.CONFLICT, "Category already exists with name: " + name);
        }
        return categoryRepository.save(new CategoryEntity(userId, name, request.type(),
                request.color() != null ? request.color() : DEFAULT_COLOR));
    }

    public CategoryEntity update(Long id, Long userId, CategoryRequest request) {
        CategoryEntity category = getOwned(id, userId);
        String name = request.name().trim();
        if (categoryRepository.existsByUserIdAndTypeAndNameIgnoreCaseAndIdNot(userId, request.type(), name, id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Category already exists with name: " + name);
        }
        // Changing the type would make existing transactions point at a category of the wrong kind.
        if (category.getType() != request.type() && transactionRepository.existsByCategoryId(id)) {
            throw ApiException.badRequest("Cannot change the type of a category that has transactions");
        }
        category.setName(name);
        category.setType(request.type());
        if (request.color() != null) {
            category.setColor(request.color());
        }
        return categoryRepository.save(category);
    }

    public void delete(Long id, Long userId) {
        CategoryEntity category = getOwned(id, userId);
        if (transactionRepository.existsByCategoryId(id)) {
            throw ApiException.badRequest("Cannot delete a category that has transactions");
        }
        categoryRepository.delete(category);
    }
}
