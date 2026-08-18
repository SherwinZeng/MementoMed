package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

import java.util.List;

/**
 * Immutable page used by Workflow medical catalog query use cases.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param items current page items
 * @param pageNumber one-based page number
 * @param pageSize requested page size
 * @param totalElements total matching records
 * @param totalPages total number of pages
 * @param <T> catalog item type
 */
public record CatalogPage<T>(
        List<T> items,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages
) {
    public CatalogPage {
        items = List.copyOf(items);
    }

    /**
     * Creates a stable page and calculates the total page count.
     *
     * @param items current page items
     * @param pageNumber one-based page number
     * @param pageSize requested page size
     * @param totalElements total matching records
     * @param <T> catalog item type
     * @return immutable page
     */
    public static <T> CatalogPage<T> of(
            List<T> items,
            int pageNumber,
            int pageSize,
            long totalElements
    ) {
        int totalPages = totalElements == 0
                ? 0
                : Math.toIntExact((totalElements + pageSize - 1L) / pageSize);
        return new CatalogPage<>(items, pageNumber, pageSize, totalElements, totalPages);
    }
}
