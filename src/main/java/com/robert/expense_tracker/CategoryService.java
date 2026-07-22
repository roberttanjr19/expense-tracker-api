package com.robert.expense_tracker;

import org.springframework.stereotype.Service;
import java.util.List;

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

    public Category createCategory(String name, String icon, String userEmail) {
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
        category.setUser(user);          // attach the owner
        return categoryRepository.save(category);
    }

    public List<Category> getCategoriesForUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));

        return categoryRepository.findByUserId(user.getId());
    }

    public Category renameCategory(Long id, String newName, String icon, String userEmail) {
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
        return categoryRepository.save(category);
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