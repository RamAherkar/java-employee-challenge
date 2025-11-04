package com.reliaquest.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic wrapper for API responses from the external Mock Employee Service.
 * Follows the response structure defined in the API contract.
 *
 * @param <T> Type of data contained in the response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /**
     * The actual data payload returned by the API.
     * Can be a single object, list, or primitive type.
     */
    private T data;

    /**
     * Status message indicating the result of the request.
     * Typically "Successfully processed request." on success.
     */
    private String status;

    /**
     * Creates a successful response with data.
     *
     * @param data   The response data
     * @param <T>    Type of the data
     * @return ApiResponse with success status
     */
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .data(data)
                .status("Successfully processed request.")
                .build();
    }

    /**
     * Creates a successful response with data and custom status message.
     *
     * @param data   The response data
     * @param status Custom status message
     * @param <T>    Type of the data
     * @return ApiResponse with provided status
     */
    public static <T> ApiResponse<T> success(T data, String status) {
        return ApiResponse.<T>builder().data(data).status(status).build();
    }
}
