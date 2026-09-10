package com.robert.expense_tracker;

import java.math.BigDecimal;

// One row of the per-category spend aggregation in ExpenseRepository: how much a single
// category was spent on inside one calendar month. Built directly by a JPQL constructor
// expression, so the database does the SUM and no Expense entities are ever loaded.
//
// Only categories that actually HAVE expenses in the month produce a row - a category with
// no spending simply doesn't appear, which is why CategoryService defaults it to zero
// rather than relying on SUM returning something.
public record CategorySpendRow(Long categoryId, BigDecimal total) {
}
