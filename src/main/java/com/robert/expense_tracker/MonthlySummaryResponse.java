package com.robert.expense_tracker;

import java.math.BigDecimal;

// One row of GET /api/expenses/summary/months: total spent (and how many expenses were
// logged) in a given calendar month. Built directly by the JPQL constructor expression in
// ExpenseRepository - no Expense entities are loaded to produce this, the database sums them.
public class MonthlySummaryResponse {
    private Integer year;
    private Integer month;
    private BigDecimal total;
    private Long count;

    public MonthlySummaryResponse(Integer year, Integer month, BigDecimal total, Long count) {
        this.year = year;
        this.month = month;
        this.total = total;
        this.count = count;
    }

    public Integer getYear() { return year; }
    public Integer getMonth() { return month; }
    public BigDecimal getTotal() { return total; }
    public Long getCount() { return count; }
}
