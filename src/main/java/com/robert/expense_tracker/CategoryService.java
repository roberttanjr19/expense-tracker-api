package com.robert.expense_tracker;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;  // needed to look up the owner

    public CategoryService(CategoryRepository categoryRepository, UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    public Category createCategory(String name, String userEmail) {
        // find the user this category belongs to, from their token identity
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));

        String trimmedName = name.trim();

        if (categoryRepository.existsByUserIdAndNameIgnoreCase(user.getId(), trimmedName)) {
            throw new DuplicateCategoryException("You already have a category named '" + trimmedName + "'");
        }

        Category category = new Category();
        category.setName(trimmedName);
        category.setUser(user);          // attach the owner
        return categoryRepository.save(category);
    }

    public List<Category> getCategoriesForUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));

        return categoryRepository.findByUserId(user.getId());
    }
}