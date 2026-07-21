package com.robert.expense_tracker;

// Thrown when a user tries to delete a category that still has expenses attached.
public class CategoryHasExpensesException extends RuntimeException {
    public CategoryHasExpensesException(String message) {
        super(message);
    }
}
