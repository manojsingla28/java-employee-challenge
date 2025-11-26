package com.reliaquest.api.exception;

import lombok.Getter;

@Getter
public class EmployeeNotFoundException extends RuntimeException {

    private final String employeeId;

    public EmployeeNotFoundException(String employeeId) {
        super(String.format("Employee not found with id: %s", employeeId));
        this.employeeId = employeeId;
    }

    public EmployeeNotFoundException(String employeeId, String additionalInfo) {
        super(String.format("Employee not found with id: %s. %s", employeeId, additionalInfo));
        this.employeeId = employeeId;
    }
}
