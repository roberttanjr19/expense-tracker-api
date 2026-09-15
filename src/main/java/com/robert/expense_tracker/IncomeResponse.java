package com.robert.expense_tracker;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// What income looks like going OUT, built from the entity by the constructor below - the
// same shape as ExpenseResponse. The nested user is a UserResponse, never the raw User
// entity, so the password field can't accidentally be serialised into a response.
public class IncomeResponse {
    private Long id;
    private BigDecimal amount;
    private String source;
    private String description;
    private LocalDate incomeDate;
    private UserResponse user;
    private LocalDateTime createdAt;

    public IncomeResponse(Income income) {
        this.id = income.getId();
        this.amount = income.getAmount();
        this.source = income.getSource();
        this.description = income.getDescription();
        this.incomeDate = income.getIncomeDate();
        this.user = new UserResponse(income.getUser());
        this.createdAt = income.getCreatedAt();
    }

    public Long getId() { return id; }
    public BigDecimal getAmount() { return amount; }
    public String getSource() { return source; }
    public String getDescription() { return description; }
    public LocalDate getIncomeDate() { return incomeDate; }
    public UserResponse getUser() { return user; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
