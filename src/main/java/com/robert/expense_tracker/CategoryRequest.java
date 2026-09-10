package com.robert.expense_tracker;

import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

// A simple object to hold the data sent when creating a category.
public class CategoryRequest {
    private String name;
    private String icon;   // optional short icon name, e.g. "shopping-cart"; absent -> null

    // Optional monthly spending limit. Absent/null is valid and means "no budget" - on an
    // update that CLEARS any budget already set, the same way an absent icon clears the icon.
    // @DecimalMin ignores nulls, so it only rejects a value that was actually supplied.
    @DecimalMin(value = "0.0", message = "monthlyBudget must be zero or greater")
    private BigDecimal monthlyBudget;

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

    public BigDecimal getMonthlyBudget() {
        return monthlyBudget;
    }
    public void setMonthlyBudget(BigDecimal monthlyBudget) {
        this.monthlyBudget = monthlyBudget;
    }
}