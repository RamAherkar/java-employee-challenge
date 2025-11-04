package com.reliaquest.api.exception;

import com.reliaquest.api.constants.ErrorCode;

/**
 * Custom exception thrown when an employee is not found.
 */
public class EmployeeNotFoundException extends RuntimeException {

    private final ErrorCode errorCode;
    private final String employeeId;

    /**
     * Constructs a new EmployeeNotFoundException.
     *
     * @param employeeId The ID of the employee that was not found
     */
    public EmployeeNotFoundException(String employeeId) {
        super(String.format("Employee not found with id: %s", employeeId));
        this.errorCode = ErrorCode.EMPLOYEE_NOT_FOUND;
        this.employeeId = employeeId;
    }

    /**
     * Constructs a new EmployeeNotFoundException with a custom message.
     *
     * @param employeeId The ID of the employee that was not found
     * @param message    Custom error message
     */
    public EmployeeNotFoundException(String employeeId, String message) {
        super(message);
        this.errorCode = ErrorCode.EMPLOYEE_NOT_FOUND;
        this.employeeId = employeeId;
    }

    /**
     * Constructs a new EmployeeNotFoundException with a cause.
     *
     * @param employeeId The ID of the employee that was not found
     * @param message    Custom error message
     * @param cause      The cause of the exception
     */
    public EmployeeNotFoundException(String employeeId, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = ErrorCode.EMPLOYEE_NOT_FOUND;
        this.employeeId = employeeId;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getEmployeeId() {
        return employeeId;
    }
}
