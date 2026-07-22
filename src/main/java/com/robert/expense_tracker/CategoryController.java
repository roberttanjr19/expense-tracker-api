package com.robert.expense_tracker;

import org.springframework.http.ResponseEntity;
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
        Category category = categoryService.createCategory(request.getName(), request.getIcon(), authentication.getName());
        return new CategoryResponse(category);
    }

    @GetMapping
    public List<CategoryResponse> getCategories(Authentication authentication) {
        return categoryService.getCategoriesForUser(authentication.getName()).stream()
                .map(CategoryResponse::new)
                .collect(Collectors.toList());
    }

    @PutMapping("/{id}")
    public CategoryResponse renameCategory(@PathVariable Long id, @RequestBody CategoryRequest request,
                                            Authentication authentication) {
        Category category = categoryService.renameCategory(id, request.getName(), request.getIcon(), authentication.getName());
        return new CategoryResponse(category);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id, Authentication authentication) {
        categoryService.deleteCategory(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}