package com.robert.expense_tracker;

import java.math.BigDecimal;

// One row of GET /api/income/summary/months: total earned (and how many income entries were
// logged) in a given calendar month. Built directly by the JPQL constructor expression in
// IncomeRepository - the database sums the rows, Java never sees the individual incomes.
//
// This deliberately duplicates the shape of MonthlySummaryResponse rather than reusing it.
// The two produce identical JSON today, but keeping them separate means a field added to the
// expense summary later can't silently change the income API, and vice versa.
public class IncomeMonthlySummaryResponse {
    private Integer year;
    private Integer month;
    private BigDecimal total;
    private Long count;

    public IncomeMonthlySummaryResponse(Integer year, Integer month, BigDecimal total, Long count) {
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
