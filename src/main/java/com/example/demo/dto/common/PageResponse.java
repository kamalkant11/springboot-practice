package com.example.demo.dto.common;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Stable JSON shape for paginated responses.
 *
 * <p>Spring's {@link Page} uses zero-based page numbers and its JSON shape is
 * not a stable API contract. The API exposes one-based page numbers and this
 * small record instead.</p>
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext,
        boolean hasPrevious
) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                List.copyOf(page.getContent()),
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext(),
                page.hasPrevious()
        );
    }
}
