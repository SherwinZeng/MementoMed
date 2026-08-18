package com.sherwinzeng.mementomed.workflow.contract.admin.catalog;

/**
 * Versioned internal RPC contract for administration of the canonical medical catalog.
 *
 * <p>The Workflow service owns the database access. Administration clients receive stable read
 * models and never depend on Workflow persistence entities.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface AdminMedicalCatalogRpcService {
    /**
     * Queries canonical medical terms without duplicating department-specific contexts.
     *
     * @param query validated page and filter request
     * @return one page of canonical medical terms
     */
    AdminMedicalTermPageResult queryTerms(AdminMedicalTermPageQuery query);

    /**
     * Reads every persisted field for one canonical term, its speech profile, and clinical contexts.
     *
     * @param termId canonical medical term identifier
     * @return complete term detail, or {@code null} when the canonical term does not exist
     */
    AdminMedicalTermDetail findTermDetail(Long termId);

    /**
     * Queries the curated medical department taxonomy.
     *
     * @param query validated page and filter request
     * @return one page of medical departments
     */
    AdminMedicalDepartmentPageResult queryDepartments(AdminMedicalDepartmentPageQuery query);

    /**
     * Creates one globally deduplicated canonical medical term.
     *
     * @param command canonical term input
     * @return persisted canonical term detail
     */
    AdminMedicalCatalogMutationResult createTerm(AdminMedicalTermMutationCommand command);

    /**
     * Updates canonical identity and speech-text configuration without changing context ownership.
     *
     * @param termId canonical term identifier
     * @param command replacement canonical term input
     * @return persisted canonical term detail
     */
    AdminMedicalCatalogMutationResult updateTerm(Long termId, AdminMedicalTermMutationCommand command);

    /**
     * Deactivates a canonical term while retaining learning history and clinical contexts.
     *
     * @param termId canonical term identifier
     */
    AdminMedicalCatalogMutationResult deactivateTerm(Long termId);

    /**
     * Reactivates a canonical term without replacing its medical identity fields.
     *
     * @param termId canonical term identifier
     */
    AdminMedicalCatalogMutationResult activateTerm(Long termId);

    /**
     * Creates one department-specific clinical vocabulary context.
     *
     * @param command clinical context input
     * @return persisted context detail
     */
    AdminMedicalCatalogMutationResult createTermContext(AdminMedicalTermContextMutationCommand command);

    /**
     * Updates one department-specific clinical vocabulary context.
     *
     * @param contextId clinical context identifier
     * @param command replacement context input
     * @return persisted context detail
     */
    AdminMedicalCatalogMutationResult updateTermContext(
            Long contextId,
            AdminMedicalTermContextMutationCommand command
    );

    /**
     * Deactivates one clinical vocabulary context without physical deletion.
     *
     * @param contextId clinical context identifier
     */
    AdminMedicalCatalogMutationResult deactivateTermContext(Long contextId);

    /**
     * Reactivates one clinical vocabulary context without replacing its curated fields.
     *
     * @param contextId clinical context identifier
     */
    AdminMedicalCatalogMutationResult activateTermContext(Long contextId);

    /**
     * Creates one medical department vocabulary boundary.
     *
     * @param command department input
     * @return persisted department summary
     */
    AdminMedicalCatalogMutationResult createDepartment(AdminMedicalDepartmentMutationCommand command);

    /**
     * Updates one medical department vocabulary boundary.
     *
     * @param departmentCode stable department code
     * @param command replacement department input
     * @return persisted department summary
     */
    AdminMedicalCatalogMutationResult updateDepartment(
            String departmentCode,
            AdminMedicalDepartmentMutationCommand command
    );

    /**
     * Deactivates a medical department while preserving its vocabulary relationships.
     *
     * @param departmentCode stable department code
     */
    AdminMedicalCatalogMutationResult deactivateDepartment(String departmentCode);

    /**
     * Reactivates a medical department while preserving its vocabulary relationships.
     *
     * @param departmentCode stable department code
     */
    AdminMedicalCatalogMutationResult activateDepartment(String departmentCode);
}
