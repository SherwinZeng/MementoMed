package com.sherwinzeng.mementomed.admin.application.catalog;

import java.util.Optional;

/**
 * Application port for reading the Workflow-owned canonical medical catalog.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface AdminMedicalCatalogGateway {
    /**
     * Reads a page of canonical medical terms from Workflow.
     *
     * @param pageNumber one-based page number
     * @param pageSize page size
     * @param keyword optional term search text
     * @param departmentCode optional department membership filter
     * @param enabled optional canonical term status
     * @return canonical medical term page
     */
    AdminCatalogPage<AdminMedicalTermView> queryTerms(
            int pageNumber,
            int pageSize,
            String keyword,
            String departmentCode,
            Boolean enabled
    );

    /**
     * Reads one complete canonical term detail from Workflow.
     *
     * @param termId canonical medical term identifier
     * @return complete detail when the term exists
     */
    Optional<AdminMedicalTermDetailView> findTermDetail(long termId);

    /**
     * Reads a page of medical departments from Workflow.
     *
     * @param pageNumber one-based page number
     * @param pageSize page size
     * @param keyword optional department search text
     * @param enabled optional department status
     * @return medical department page
     */
    AdminCatalogPage<AdminMedicalDepartmentView> queryDepartments(
            int pageNumber,
            int pageSize,
            String keyword,
            Boolean enabled
    );

    AdminMedicalTermDetailView createTerm(AdminMedicalTermCommand command);

    AdminMedicalTermDetailView updateTerm(long termId, AdminMedicalTermCommand command);

    void deactivateTerm(long termId);

    void activateTerm(long termId);

    AdminMedicalTermContextView createContext(AdminMedicalTermContextCommand command);

    AdminMedicalTermContextView updateContext(long contextId, AdminMedicalTermContextCommand command);

    void deactivateContext(long contextId);

    void activateContext(long contextId);

    AdminMedicalDepartmentView createDepartment(AdminMedicalDepartmentCommand command);

    AdminMedicalDepartmentView updateDepartment(
            String departmentCode,
            AdminMedicalDepartmentCommand command
    );

    void deactivateDepartment(String departmentCode);

    void activateDepartment(String departmentCode);
}
