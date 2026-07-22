package com.robert.expense_tracker;

// A simple object to hold the data sent when creating a category.
public class CategoryRequest {
    private String name;
    private String icon;   // optional short icon name, e.g. "shopping-cart"; absent -> null

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getIcon() {
        return icon;
    }
    public void setIcon(String icon) {
        this.icon = icon;
    }
}