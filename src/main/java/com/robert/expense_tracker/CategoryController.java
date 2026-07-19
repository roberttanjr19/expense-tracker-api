package com.robert.expense_tracker;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public CategoryResponse createCategory(@RequestBody CategoryRequest request, Authentication authentication) {
        Category category = categoryService.createCategory(request.getName(), authentication.getName());
        return new CategoryResponse(category);
    }

    @GetMapping
    public List<CategoryResponse> getCategories(Authentication authentication) {
        return categoryService.getCategoriesForUser(authentication.getName()).stream()
                .map(CategoryResponse::new)
                .collect(Collectors.toList());
    }
}