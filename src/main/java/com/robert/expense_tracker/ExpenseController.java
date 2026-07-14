package com.robert.expense_tracker;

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
    public ExpenseResponse createExpense(@Valid @RequestBody ExpenseRequest request) {
        Expense expense = expenseService.createExpense(request);
        return new ExpenseResponse(expense);
    }

    @GetMapping
    public List<ExpenseResponse> getAllExpenses() {
        return expenseService.getAllExpenses().stream()
                .map(ExpenseResponse::new)
                .collect(Collectors.toList());
    }

    @GetMapping("/user/{userId}")
    public List<ExpenseResponse> getExpensesByUser(@PathVariable Long userId) {
        return expenseService.getExpensesByUser(userId).stream()
                .map(ExpenseResponse::new)
                .collect(Collectors.toList());
    }
}