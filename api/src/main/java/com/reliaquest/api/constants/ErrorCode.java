package com.reliaquest.api.constants;

/**
 * Enumeration of error codes used throughout the application.
 * Declared to provide consistent error handling and unique trackable identifiers.
 * Each error code has a unique identifier and descriptive message.
 */
public enum ErrorCode {
    // Client Errors
    EMPLOYEE_NOT_FOUND("ERR_001", "Employee not found"),
    VALIDATION_FAILED("ERR_002", "Validation failed"),
    INVALID_INPUT("ERR_003", "Invalid input"),

    // External API Errors
    EXTERNAL_API_ERROR("ERR_101", "External API error"),
    EXTERNAL_API_UNAVAILABLE("ERR_102", "External API unavailable"),
    EXTERNAL_API_TIMEOUT("ERR_103", "External API timeout"),
    RATE_LIMIT_EXCEEDED("ERR_104", "Rate limit exceeded"),

    // Operation Errors
    CREATE_FAILED("ERR_201", "Create operation failed"),
    DELETE_FAILED("ERR_202", "Delete operation failed"),

    // Generic
    INTERNAL_SERVER_ERROR("ERR_900", "Internal server error");

    private final String code;
    private final String message;

    /**
     * Constructor for ErrorCode enum.
     *
     * @param code    Unique error code identifier
     * @param message Human-readable error message
     */
    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * Gets the error code identifier.
     *
     * @return Error code string
     */
    public String getCode() {
        return code;
    }

    /**
     * Gets the error message.
     *
     * @return Error message string
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns formatted error string with code and message.
     *
     * @return Formatted error string
     */
    @Override
    public String toString() {
        return String.format("[%s] %s", code, message);
    }
}
