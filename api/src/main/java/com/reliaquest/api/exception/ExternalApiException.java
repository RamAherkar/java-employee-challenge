package com.reliaquest.api.exception;

import com.reliaquest.api.constants.ErrorCode;

/**
 * Custom exception thrown when there's an error communicating with the external Employee API.
 */
public class ExternalApiException extends RuntimeException {

    private final ErrorCode errorCode;
    private final Integer httpStatusCode;

    /**
     * Constructs a new ExternalApiException with a default message.
     */
    public ExternalApiException() {
        super("Error communicating with external Employee API");
        this.errorCode = ErrorCode.EXTERNAL_API_ERROR;
        this.httpStatusCode = null;
    }

    /**
     * Constructs a new ExternalApiException with a custom message.
     *
     * @param message Custom error message
     */
    public ExternalApiException(String message) {
        super(message);
        this.errorCode = ErrorCode.EXTERNAL_API_ERROR;
        this.httpStatusCode = null;
    }

    /**
     * Constructs a new ExternalApiException with a message and cause.
     *
     * @param message Custom error message
     * @param cause   The cause of the exception
     */
    public ExternalApiException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = ErrorCode.EXTERNAL_API_ERROR;
        this.httpStatusCode = null;
    }

    /**
     * Constructs a new ExternalApiException with an error code.
     *
     * @param errorCode  The specific error code
     * @param message    Custom error message
     */
    public ExternalApiException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatusCode = null;
    }

    /**
     * Constructs a new ExternalApiException with an error code and HTTP status.
     *
     * @param errorCode      The specific error code
     * @param message        Custom error message
     * @param httpStatusCode The HTTP status code from the external API
     */
    public ExternalApiException(ErrorCode errorCode, String message, Integer httpStatusCode) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatusCode = httpStatusCode;
    }

    /**
     * Constructs a new ExternalApiException with full details.
     *
     * @param errorCode      The specific error code
     * @param message        Custom error message
     * @param cause          The cause of the exception
     * @param httpStatusCode The HTTP status code from the external API
     */
    public ExternalApiException(ErrorCode errorCode, String message, Throwable cause, Integer httpStatusCode) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatusCode = httpStatusCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public Integer getHttpStatusCode() {
        return httpStatusCode;
    }
}
