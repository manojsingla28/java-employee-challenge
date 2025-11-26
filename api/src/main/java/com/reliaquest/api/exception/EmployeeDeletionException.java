package com.reliaquest.api.exception;

public class EmployeeDeletionException extends RuntimeException {
    public EmployeeDeletionException(String id) {
        super("Failed to delete employee with id: " + id);
    }

    public EmployeeDeletionException(String message, Throwable cause) {
        super(message, cause);
    }
}
