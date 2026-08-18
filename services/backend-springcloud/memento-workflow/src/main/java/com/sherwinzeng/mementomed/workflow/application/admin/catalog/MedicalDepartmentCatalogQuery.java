package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

/**
 * Validated filters for querying the curated medical department taxonomy.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record MedicalDepartmentCatalogQuery(
        int pageNumber,
        int pageSize,
        String keyword,
        Boolean enabled
) {
    /**
     * Returns the zero-based database offset without narrowing large page numbers.
     *
     * @return row offset
     */
    public long offset() {
        return Math.multiplyExact((long) pageNumber - 1L, pageSize);
    }
}
