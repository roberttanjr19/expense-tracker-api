package com.robert.expense_tracker;

// Thrown when an endpoint is given a year/month that doesn't make sense: only one of the two
// supplied, month out of 1-12, or a year outside a sane range. Shared by the optional filter
// on GET /api/expenses and the required month on GET /api/categories/budget-status, so the
// same bad input gets the same 400 message wherever it's sent.
public class InvalidExpenseFilterException extends RuntimeException {
    public InvalidExpenseFilterException(String message) {
        super(message);
    }
}
