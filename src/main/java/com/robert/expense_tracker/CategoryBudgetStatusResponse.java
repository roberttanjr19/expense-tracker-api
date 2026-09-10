package com.robert.expense_tracker;

import java.math.BigDecimal;

// One row of GET /api/categories/budget-status?year=Y&month=M: one of the user's categories
// with what it spent that month measured against its budget.
//
// remaining and exceeded are deliberately mutually exclusive, and both are null when the
// category has no budget: a null tells the client "there is nothing to show here", which is
// a clearer signal than a 0 that could equally mean "exactly on budget".
public class CategoryBudgetStatusResponse {
    private Long categoryId;
    private String name;
    private String icon;
    private BigDecimal monthlyBudget;   // null when no budget is set
    private BigDecimal spent;           // always present; 0.00 when nothing was spent
    private BigDecimal remaining;       // budget - spent, only while spent <= budget
    private BigDecimal exceeded;        // spent - budget, only once spent > budget

    public CategoryBudgetStatusResponse(Long categoryId, String name, String icon,
                                        BigDecimal monthlyBudget, BigDecimal spent,
                                        BigDecimal remaining, BigDecimal exceeded) {
        this.categoryId = categoryId;
        this.name = name;
        this.icon = icon;
        this.monthlyBudget = monthlyBudget;
        this.spent = spent;
        this.remaining = remaining;
        this.exceeded = exceeded;
    }

    public Long getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public String getIcon() { return icon; }
    public BigDecimal getMonthlyBudget() { return monthlyBudget; }
    public BigDecimal getSpent() { return spent; }
    public BigDecimal getRemaining() { return remaining; }
    public BigDecimal getExceeded() { return exceeded; }
}
