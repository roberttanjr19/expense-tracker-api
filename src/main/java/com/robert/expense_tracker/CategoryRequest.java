package com.robert.expense_tracker;

// A simple object to hold the data sent when creating a category.
public class CategoryRequest {
    private String name;
    private Long userId;

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public Long getUserId() {
        return userId;
    }
    public void setUserId(Long userId) {
        this.userId = userId;
    }
}