package com.sherwinzeng.mementomed.common.interfaces.rest;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Standard REST response wrapper shared by Memento Med bounded contexts.
 *
 * <p>This DTO is intentionally generic and contains no bounded-context-specific concepts, keeping
 * service boundaries clean under DDD.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param code stable response code
 * @param message human-readable response message
 * @param data response payload
 * @param timestamp response creation time
 * @param <T> response payload type
 */
@Schema(description = "Standard API response wrapper")
public record ApiResponse<T>(
        @Schema(description = "Stable response code", example = "SUCCESS")
        String code,

        @Schema(description = "Human-readable response message", example = "OK")
        String message,

        @Schema(description = "Response payload")
        T data,

        @Schema(description = "Response creation time", example = "2026-08-13T02:30:00Z")
        Instant timestamp
) {
    /**
     * Builds a successful response.
     *
     * @param data response payload
     * @param <T> response payload type
     * @return successful API response
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>("SUCCESS", "OK", data, Instant.now());
    }

    /**
     * Builds a successful response with a localized response message.
     *
     * @param data response payload
     * @param message localized response message
     * @param <T> response payload type
     * @return successful API response
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>("SUCCESS", message, data, Instant.now());
    }

    /**
     * Builds a failed response.
     *
     * @param code stable error code
     * @param message error message
     * @return failed API response
     */
    public static ApiResponse<Void> failure(String code, String message) {
        return new ApiResponse<>(code, message, null, Instant.now());
    }
}
