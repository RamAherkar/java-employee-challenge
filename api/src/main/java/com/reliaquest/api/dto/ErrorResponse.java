package com.reliaquest.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.reliaquest.api.constants.ErrorCode;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for API error responses.
 * Provides detailed error information to API consumers.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    /**
     * Timestamp when the error occurred
     */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    /**
     * HTTP status code
     */
    private int status;

    /**
     * Application-specific error code
     */
    private String errorCode;

    /**
     * Human-readable error message
     */
    private String message;

    /**
     * Additional error details (optional)
     */
    private String details;

    /**
     * Request path where the error occurred
     */
    private String path;

    /**
     * Creates an ErrorResponse from an ErrorCode enum.
     *
     * @param errorCode The error code enum
     * @param status    HTTP status code
     * @param message   Custom error message
     * @param path      Request path
     * @return ErrorResponse instance
     */
    public static ErrorResponse of(ErrorCode errorCode, int status, String message, String path) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .errorCode(errorCode.getCode())
                .message(message)
                .path(path)
                .build();
    }

    /**
     * Creates an ErrorResponse with details.
     *
     * @param errorCode The error code enum
     * @param status    HTTP status code
     * @param message   Custom error message
     * @param details   Additional error details
     * @param path      Request path
     * @return ErrorResponse instance
     */
    public static ErrorResponse of(ErrorCode errorCode, int status, String message, String details, String path) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .errorCode(errorCode.getCode())
                .message(message)
                .details(details)
                .path(path)
                .build();
    }
}
