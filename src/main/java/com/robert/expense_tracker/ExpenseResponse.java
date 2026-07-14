package com.robert.expense_tracker;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ExpenseResponse {
    private Long id;
    private BigDecimal amount;
    private String description;
    private LocalDate expenseDate;
    private UserResponse user;
    private CategoryResponse category;
    private LocalDateTime createdAt;

    public ExpenseResponse(Expense expense) {
        this.id = expense.getId();
        this.amount = expense.getAmount();
        this.description = expense.getDescription();
        this.expenseDate = expense.getExpenseDate();
        this.user = new UserResponse(expense.getUser());
        this.category = new CategoryResponse(expense.getCategory());
        this.createdAt = expense.getCreatedAt();
    }

    public Long getId() { return id; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public LocalDate getExpenseDate() { return expenseDate; }
    public UserResponse getUser() { return user; }
    public CategoryResponse getCategory() { return category; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}