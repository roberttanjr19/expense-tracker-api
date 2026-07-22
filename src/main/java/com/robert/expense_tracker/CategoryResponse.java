package com.robert.expense_tracker;

public class CategoryResponse {
    private Long id;
    private String name;
    private String icon;
    private UserResponse user;   // reuse the safe user DTO, not the raw entity

    public CategoryResponse(Category category) {
        this.id = category.getId();
        this.name = category.getName();
        this.icon = category.getIcon();
        this.user = new UserResponse(category.getUser());
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getIcon() { return icon; }
    public UserResponse getUser() { return user; }
}