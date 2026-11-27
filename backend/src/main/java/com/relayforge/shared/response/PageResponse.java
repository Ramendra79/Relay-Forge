package com.relayforge.shared.response;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

/**
 * Envelope for paginated collections: {@code {"data": [...], "page": {...}}}.
 *
 * <p>Request conventions: {@code ?page=0&size=20&sort=createdAt,desc}. Pages are zero-based; the
 * size defaults to 20 and is capped at 100 ({@code spring.data.web.pageable.*}). Controllers accept a
 * {@link org.springframework.data.domain.Pageable} and map entities to DTOs with {@link #from}, so
 * persistence types never leak into the API.
 */
public record PageResponse<T>(List<T> data, PageMetadata page) {

    public record PageMetadata(int number, int size, long totalElements, int totalPages, boolean hasNext,
                               boolean hasPrevious) {
    }

    public static <E, T> PageResponse<T> from(Page<E> page, Function<? super E, ? extends T> mapper) {
        List<T> content = page.getContent().stream().<T>map(mapper).toList();
        return new PageResponse<>(content, new PageMetadata(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext(),
                page.hasPrevious()));
    }
}
