package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

/**
 * Validated filters for querying globally deduplicated canonical medical terms.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record MedicalTermCatalogQuery(
        int pageNumber,
        int pageSize,
        String keyword,
        String departmentCode,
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
