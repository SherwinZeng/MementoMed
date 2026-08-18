package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

import java.util.Optional;

/**
 * Read port for administration access to canonical medical terms and departments.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface MedicalCatalogReadRepository {
    /**
     * Queries canonical medical terms using database-level pagination.
     *
     * @param query validated query
     * @return one page of canonical terms
     */
    CatalogPage<MedicalTermCatalogItem> queryTerms(MedicalTermCatalogQuery query);

    /**
     * Reads a complete canonical term projection without loading detail fields into list queries.
     *
     * @param termId canonical medical term identifier
     * @return complete detail when the term exists
     */
    Optional<MedicalTermCatalogDetail> findTermDetail(long termId);

    /**
     * Reads one clinical vocabulary context by its stable identifier.
     *
     * @param contextId clinical context identifier
     * @return context when present
     */
    Optional<MedicalTermContextItem> findContext(long contextId);

    /**
     * Queries medical departments using database-level pagination.
     *
     * @param query validated query
     * @return one page of medical departments
     */
    CatalogPage<MedicalDepartmentCatalogItem> queryDepartments(MedicalDepartmentCatalogQuery query);

    /**
     * Reads one medical department by its stable code.
     *
     * @param departmentCode stable department code
     * @return department when present
     */
    Optional<MedicalDepartmentCatalogItem> findDepartment(String departmentCode);
}
