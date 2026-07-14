package com.robert.expense_tracker;

// A specific exception for "the thing you asked for doesn't exist"
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}