package com.robert.expense_tracker;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    // Spring builds this query automatically from the method name:
    List<Expense> findByUserId(Long userId);

    // used to check whether a category is safe to delete
    long countByCategoryId(Long categoryId);
}