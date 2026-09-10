package com.robert.expense_tracker;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;  // needed to look up the owner
    private final ExpenseRepository expenseRepository;  // needed to check for attached expenses before delete

    public CategoryService(CategoryRepository categoryRepository, UserRepository userRepository,
                            ExpenseRepository expenseRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.expenseRepository = expenseRepository;
    }

    public Category createCategory(String name, String icon, BigDecimal monthlyBudget, String userEmail) {
        // find the user this category belongs to, from their token identity
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));

        String trimmedName = name.trim();

        if (categoryRepository.existsByUserIdAndNameIgnoreCase(user.getId(), trimmedName)) {
            throw new DuplicateCategoryException("You already have a category named '" + trimmedName + "'");
        }

        Category category = new Category();
        category.setName(trimmedName);
        category.setIcon(icon);          // null if the request didn't include one
        category.setMonthlyBudget(monthlyBudget);  // null if the request didn't include one
        category.setUser(user);          // attach the owner
        return categoryRepository.save(category);
    }

    public List<Category> getCategoriesForUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));

        return categoryRepository.findByUserId(user.getId());
    }

    public Category renameCategory(Long id, String newName, String icon, BigDecimal monthlyBudget,
                                    String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + id));

        // ownership check: this category must belong to the logged-in user
        if (!category.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Category not found with id " + id);
        }

        String trimmedName = newName.trim();

        // only enforce the duplicate check if the name is actually changing;
        // renaming to the same name (or just a different case of it) is a no-op, not a duplicate
        boolean isActuallyChanging = !trimmedName.equalsIgnoreCase(category.getName());
        if (isActuallyChanging && categoryRepository.existsByUserIdAndNameIgnoreCase(user.getId(), trimmedName)) {
            throw new DuplicateCategoryException("You already have a category named '" + trimmedName + "'");
        }

        category.setName(trimmedName);
        category.setIcon(icon);          // null if the request didn't include one
        // Set unconditionally, exactly like the icon above: sending no monthlyBudget (or an
        // explicit null) is how you CLEAR a budget that was previously set.
        category.setMonthlyBudget(monthlyBudget);
        return categoryRepository.save(category);
    }

    // Budget status for one calendar month: every category the user owns, what they spent on
    // it that month, and how that lands against its budget.
    //
    // Two queries, not one, and never a list of expenses: the database returns one summed row
    // per category that had spending, and the user's categories are loaded anyway for their
    // name/icon/budget. Joining the two in Java is what lets a category with NO expenses this
    // month still appear, showing 0.00 spent and its whole budget remaining - the aggregation
    // alone simply has no row for it.
    public List<CategoryBudgetStatusResponse> getBudgetStatusForUser(String userEmail, Integer year, Integer month) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));

        // Unlike GET /api/expenses, there's no "no filter" case here - a budget is always read
        // against a specific month, so both parts are required. Same rules and same messages.
        if (year == null || month == null) {
            throw new InvalidExpenseFilterException("Both year and month are required.");
        }

        if (month < 1 || month > 12) {
            throw new InvalidExpenseFilterException("month must be between 1 and 12");
        }

        if (year < 1900 || year > 2100) {
            throw new InvalidExpenseFilterException("year must be between 1900 and 2100");
        }

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth()); // last day of that month, leap years included

        Map<Long, BigDecimal> spentByCategoryId = expenseRepository
                .findCategorySpendByUserIdAndMonth(user.getId(), start, end).stream()
                .collect(Collectors.toMap(CategorySpendRow::categoryId, CategorySpendRow::total));

        List<CategoryBudgetStatusResponse> statuses = new ArrayList<>();
        for (Category category : categoryRepository.findByUserId(user.getId())) {
            // Nothing spent on this category this month -> no aggregated row -> zero.
            BigDecimal spent = spentByCategoryId.getOrDefault(category.getId(), BigDecimal.ZERO)
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal budget = category.getMonthlyBudget();
            BigDecimal remaining = null;
            BigDecimal exceeded = null;

            if (budget != null) {
                budget = budget.setScale(2, RoundingMode.HALF_UP);
                // compareTo, not equals: equals would call 100.0 and 100.00 different numbers.
                if (spent.compareTo(budget) > 0) {
                    exceeded = spent.subtract(budget);
                } else {
                    remaining = budget.subtract(spent);
                }
            }

            statuses.add(new CategoryBudgetStatusResponse(
                    category.getId(), category.getName(), category.getIcon(),
                    budget, spent, remaining, exceeded));
        }

        return statuses;
    }

    public void deleteCategory(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + id));

        // ownership check: this category must belong to the logged-in user
        if (!category.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Category not found with id " + id);
        }

        if (expenseRepository.countByCategoryId(id) > 0) {
            throw new CategoryHasExpensesException(
                    "Cannot delete a category that still has expenses. Reassign or delete them first.");
        }

        categoryRepository.delete(category);
    }
}