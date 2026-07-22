package com.robert.expense_tracker;

// Thrown when GET /api/expenses is called with a year/month filter that doesn't make sense
// (only one of the two supplied, month out of 1-12, or a year outside a sane range).
public class InvalidExpenseFilterException extends RuntimeException {
    public InvalidExpenseFilterException(String message) {
        super(message);
    }
}
