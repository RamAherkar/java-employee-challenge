package com.reliaquest.api.exception;

import com.reliaquest.api.constants.ErrorCode;
import com.reliaquest.api.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;

/**
 * Global exception handler for the Employee API.
 * Catches and handles all exceptions thrown by controllers and services,
 * converting them into appropriate HTTP responses with error details.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles EmployeeNotFoundException - returns 404 Not Found.
     *
     * @param ex      The exception
     * @param request The HTTP request
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEmployeeNotFoundException(
            EmployeeNotFoundException ex, HttpServletRequest request) {
        logger.error("Employee not found: {}", ex.getMessage());

        ErrorResponse errorResponse = ErrorResponse.of(
                ex.getErrorCode(), HttpStatus.NOT_FOUND.value(), ex.getMessage(), request.getRequestURI());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    /**
     * Handles ExternalApiException - returns 502 Bad Gateway or 503 Service Unavailable.
     *
     * @param ex      The exception
     * @param request The HTTP request
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(ExternalApiException.class)
    public ResponseEntity<ErrorResponse> handleExternalApiException(
            ExternalApiException ex, HttpServletRequest request) {
        logger.error("External API error: {}", ex.getMessage());
        HttpStatus status = mapExternalError(ex.getErrorCode());
        ErrorResponse body =
                ErrorResponse.of(ex.getErrorCode(), status.value(), ex.getMessage(), request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }

    /**
     * Handles MethodArgumentNotValidException - validation errors from @Valid annotation.
     * Returns 400 Bad Request with detailed field errors.
     *
     * @param ex      The exception
     * @param request The HTTP request
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        logger.error("Validation failed for request: {}", ex.getMessage());

        String errorDetails = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        ErrorResponse errorResponse = ErrorResponse.of(
                ErrorCode.VALIDATION_FAILED,
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed",
                errorDetails,
                request.getRequestURI());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Handles ConstraintViolationException - constraint validation errors.
     * Returns 400 Bad Request.
     *
     * @param ex      The exception
     * @param request The HTTP request
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request) {
        logger.error("Constraint violation: {}", ex.getMessage());

        String errorDetails = ex.getConstraintViolations().stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .collect(Collectors.joining("; "));

        ErrorResponse errorResponse = ErrorResponse.of(
                ErrorCode.VALIDATION_FAILED,
                HttpStatus.BAD_REQUEST.value(),
                "Constraint validation failed",
                errorDetails,
                request.getRequestURI());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Handles ResourceAccessException - network/timeout errors.
     * Returns 504 Gateway Timeout.
     *
     * @param ex      The exception
     * @param request The HTTP request
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ErrorResponse> handleResourceAccessException(
            ResourceAccessException ex, HttpServletRequest request) {
        logger.error("Resource access error: {}", ex.getMessage(), ex);

        ErrorResponse errorResponse = ErrorResponse.of(
                ErrorCode.EXTERNAL_API_TIMEOUT,
                HttpStatus.GATEWAY_TIMEOUT.value(),
                "External API request timed out or is unavailable",
                request.getRequestURI());

        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body(errorResponse);
    }

    /**
     * Handles all other uncaught exceptions.
     * Returns 500 Internal Server Error.
     *
     * @param ex      The exception
     * @param request The HTTP request
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        logger.error("Unexpected error occurred: {}", ex.getMessage(), ex);

        ErrorResponse errorResponse = ErrorResponse.of(
                ErrorCode.INTERNAL_SERVER_ERROR,
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected error occurred",
                request.getRequestURI());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    /**
     * Determines appropriate HTTP status based on error code.
     *
     * @param errorCode The error code
     * @return Appropriate HTTP status
     */
    private HttpStatus mapExternalError(ErrorCode code) {
        switch (code) {
            case EXTERNAL_API_UNAVAILABLE:
                return HttpStatus.SERVICE_UNAVAILABLE;
            case EXTERNAL_API_TIMEOUT:
                return HttpStatus.GATEWAY_TIMEOUT;
            case RATE_LIMIT_EXCEEDED:
                return HttpStatus.TOO_MANY_REQUESTS;
            case EXTERNAL_API_ERROR:
                return HttpStatus.BAD_GATEWAY;
            default:
                return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }
}
