package com.robert.expense_tracker;

// Thrown when a login attempt fails — wrong email or wrong password.
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
