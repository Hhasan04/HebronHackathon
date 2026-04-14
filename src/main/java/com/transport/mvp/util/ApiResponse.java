package com.transport.mvp.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * Standardized API response wrapper for all endpoints.
 * Wraps data in a consistent envelope with status, message, and timestamp.
 *
 * @param <T> type of the response data payload
 */
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        LocalDateTime timestamp
) {

    /** Factory method for a successful response with data and message. */
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /** Factory method for a successful response with data only. */
    public static <T> ApiResponse<T> success(T data) {
        return success(data, "Success");
    }

    /** Factory method for an error response. */
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
