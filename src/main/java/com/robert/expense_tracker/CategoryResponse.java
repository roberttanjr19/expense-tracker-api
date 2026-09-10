package com.robert.expense_tracker;

import java.math.BigDecimal;

public class CategoryResponse {
    private Long id;
    private String name;
    private String icon;
    private BigDecimal monthlyBudget;   // null when this category has no budget set
    private UserResponse user;   // reuse the safe user DTO, not the raw entity

    public CategoryResponse(Category category) {
        this.id = category.getId();
        this.name = category.getName();
        this.icon = category.getIcon();
        this.monthlyBudget = category.getMonthlyBudget();
        this.user = new UserResponse(category.getUser());
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getIcon() { return icon; }
    public BigDecimal getMonthlyBudget() { return monthlyBudget; }
    public UserResponse getUser() { return user; }
}