package com.sherwinzeng.mementomed.admin.application.catalog;

import java.util.List;

/**
 * Immutable administration page independent of the internal RPC transport.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record AdminCatalogPage<T>(
        List<T> items,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages
) {
    public AdminCatalogPage {
        items = List.copyOf(items);
    }
}
