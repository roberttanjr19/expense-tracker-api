package com.robert.expense_tracker;

public class CategoryResponse {
    private Long id;
    private String name;
    private UserResponse user;   // reuse the safe user DTO, not the raw entity

    public CategoryResponse(Category category) {
        this.id = category.getId();
        this.name = category.getName();
        this.user = new UserResponse(category.getUser());
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public UserResponse getUser() { return user; }
}