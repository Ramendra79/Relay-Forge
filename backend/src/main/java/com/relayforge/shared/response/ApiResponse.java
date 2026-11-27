package com.relayforge.shared.response;

/**
 * Envelope for successful single-resource responses: {@code {"data": {...}}}.
 *
 * <p>Collections use {@link PageResponse}. Errors never use this type; they are returned as
 * RFC 9457 Problem Details. Keeping {@code data} at the top level leaves room for future
 * metadata without breaking clients.
 */
public record ApiResponse<T>(T data) {

    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(data);
    }
}
