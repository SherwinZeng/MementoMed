package com.sherwinzeng.mementomed.admin.application.catalog;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Coordinates administration catalog queries without acquiring database ownership.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class AdminMedicalCatalogApplicationService {
    private final AdminMedicalCatalogGateway medicalCatalogGateway;

    @Autowired
    public AdminMedicalCatalogApplicationService(AdminMedicalCatalogGateway medicalCatalogGateway) {
        this.medicalCatalogGateway = Objects.requireNonNull(
                medicalCatalogGateway, "medicalCatalogGateway must not be null");
    }

    /**
     * Returns one page of globally deduplicated canonical medical terms.
     *
     * @param pageNumber one-based page number
     * @param pageSize page size
     * @param keyword optional term search text
     * @param departmentCode optional department membership filter
     * @param enabled optional canonical term status
     * @return canonical term page
     */
    public AdminCatalogPage<AdminMedicalTermView> queryTerms(
            int pageNumber,
            int pageSize,
            String keyword,
            String departmentCode,
            Boolean enabled
    ) {
        return medicalCatalogGateway.queryTerms(pageNumber, pageSize, keyword, departmentCode, enabled);
    }

    /**
     * Returns every persisted field available for one canonical medical term detail.
     *
     * @param termId canonical medical term identifier
     * @return complete administration detail
     */
    public AdminMedicalTermDetailView getTermDetail(long termId) {
        if (termId <= 0) {
            throw new IllegalArgumentException("termId must be a positive identifier");
        }
        return medicalCatalogGateway.findTermDetail(termId)
                .orElseThrow(() -> new AdminMedicalTermNotFoundException(termId));
    }

    /**
     * Returns one page of curated medical departments.
     *
     * @param pageNumber one-based page number
     * @param pageSize page size
     * @param keyword optional department search text
     * @param enabled optional department status
     * @return medical department page
     */
    public AdminCatalogPage<AdminMedicalDepartmentView> queryDepartments(
            int pageNumber,
            int pageSize,
            String keyword,
            Boolean enabled
    ) {
        return medicalCatalogGateway.queryDepartments(pageNumber, pageSize, keyword, enabled);
    }

    public AdminMedicalTermDetailView createTerm(AdminMedicalTermCommand command) {
        return medicalCatalogGateway.createTerm(Objects.requireNonNull(command, "command must not be null"));
    }

    public AdminMedicalTermDetailView updateTerm(long termId, AdminMedicalTermCommand command) {
        requirePositive(termId, "termId");
        return medicalCatalogGateway.updateTerm(
                termId,
                Objects.requireNonNull(command, "command must not be null"));
    }

    public void deactivateTerm(long termId) {
        requirePositive(termId, "termId");
        medicalCatalogGateway.deactivateTerm(termId);
    }

    public void activateTerm(long termId) {
        requirePositive(termId, "termId");
        medicalCatalogGateway.activateTerm(termId);
    }

    public AdminMedicalTermContextView createContext(AdminMedicalTermContextCommand command) {
        return medicalCatalogGateway.createContext(
                Objects.requireNonNull(command, "command must not be null"));
    }

    public AdminMedicalTermContextView updateContext(
            long contextId,
            AdminMedicalTermContextCommand command
    ) {
        requirePositive(contextId, "contextId");
        return medicalCatalogGateway.updateContext(
                contextId,
                Objects.requireNonNull(command, "command must not be null"));
    }

    public void deactivateContext(long contextId) {
        requirePositive(contextId, "contextId");
        medicalCatalogGateway.deactivateContext(contextId);
    }

    public void activateContext(long contextId) {
        requirePositive(contextId, "contextId");
        medicalCatalogGateway.activateContext(contextId);
    }

    public AdminMedicalDepartmentView createDepartment(AdminMedicalDepartmentCommand command) {
        return medicalCatalogGateway.createDepartment(
                Objects.requireNonNull(command, "command must not be null"));
    }

    public AdminMedicalDepartmentView updateDepartment(
            String departmentCode,
            AdminMedicalDepartmentCommand command
    ) {
        return medicalCatalogGateway.updateDepartment(
                requireDepartmentCode(departmentCode),
                Objects.requireNonNull(command, "command must not be null"));
    }

    public void deactivateDepartment(String departmentCode) {
        medicalCatalogGateway.deactivateDepartment(requireDepartmentCode(departmentCode));
    }

    public void activateDepartment(String departmentCode) {
        medicalCatalogGateway.activateDepartment(requireDepartmentCode(departmentCode));
    }

    private void requirePositive(long value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
    }

    private String requireDepartmentCode(String value) {
        Objects.requireNonNull(value, "departmentCode must not be null");
        String normalized = value.strip().toLowerCase();
        if (normalized.isBlank() || normalized.length() > 64) {
            throw new IllegalArgumentException("departmentCode must contain between 1 and 64 characters");
        }
        return normalized;
    }
}
