package com.robert.expense_tracker;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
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
    public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest request, Authentication authentication) {
        Category category = categoryService.createCategory(request.getName(), request.getIcon(),
                request.getMonthlyBudget(), authentication.getName());
        return new CategoryResponse(category);
    }

    @GetMapping
    public List<CategoryResponse> getCategories(Authentication authentication) {
        return categoryService.getCategoriesForUser(authentication.getName()).stream()
                .map(CategoryResponse::new)
                .collect(Collectors.toList());
    }

    // year and month are required, but they're declared optional here on purpose: a param
    // Spring itself rejects as missing produces Spring's own error body, not the shape
    // GlobalExceptionHandler returns everywhere else. Letting the service reject them keeps
    // the 400 consistent with the rest of the API.
    @GetMapping("/budget-status")
    public List<CategoryBudgetStatusResponse> getBudgetStatus(@RequestParam(required = false) Integer year,
                                                               @RequestParam(required = false) Integer month,
                                                               Authentication authentication) {
        return categoryService.getBudgetStatusForUser(authentication.getName(), year, month);
    }

    @PutMapping("/{id}")
    public CategoryResponse renameCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request,
                                            Authentication authentication) {
        Category category = categoryService.renameCategory(id, request.getName(), request.getIcon(),
                request.getMonthlyBudget(), authentication.getName());
        return new CategoryResponse(category);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id, Authentication authentication) {
        categoryService.deleteCategory(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}