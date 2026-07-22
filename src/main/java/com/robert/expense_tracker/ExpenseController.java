package com.robert.expense_tracker;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public ExpenseResponse createExpense(@Valid @RequestBody ExpenseRequest request, Authentication authentication) {
        Expense expense = expenseService.createExpense(request, authentication.getName());
        return new ExpenseResponse(expense);
    }

    @GetMapping
    public List<ExpenseResponse> getExpenses(@RequestParam(required = false) Integer year,
                                              @RequestParam(required = false) Integer month,
                                              Authentication authentication) {
        return expenseService.getExpensesForUser(authentication.getName(), year, month).stream()
                .map(ExpenseResponse::new)
                .collect(Collectors.toList());
    }

    @GetMapping("/summary/months")
    public List<MonthlySummaryResponse> getMonthlySummaries(Authentication authentication) {
        return expenseService.getMonthlySummariesForUser(authentication.getName());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseResponse> updateExpense(@PathVariable Long id,
                                                           @Valid @RequestBody ExpenseRequest request,
                                                           Authentication authentication) {
        Expense expense = expenseService.updateExpense(id, request, authentication.getName());
        return ResponseEntity.ok(new ExpenseResponse(expense));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id, Authentication authentication) {
        expenseService.deleteExpense(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}