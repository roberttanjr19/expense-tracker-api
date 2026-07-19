package com.robert.expense_tracker;

// Thrown when a user tries to create a category name they already have.
public class DuplicateCategoryException extends RuntimeException {
    public DuplicateCategoryException(String message) {
        super(message);
    }
}
