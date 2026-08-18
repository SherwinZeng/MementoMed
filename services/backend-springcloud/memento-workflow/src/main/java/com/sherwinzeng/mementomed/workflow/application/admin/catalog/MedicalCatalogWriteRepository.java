package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

import com.sherwinzeng.mementomed.workflow.domain.catalog.CanonicalMedicalTermDefinition;
import com.sherwinzeng.mementomed.workflow.domain.catalog.MedicalDepartmentDefinition;
import com.sherwinzeng.mementomed.workflow.domain.catalog.MedicalTermContextDefinition;

/**
 * Write port for administration changes to canonical terms and clinical vocabulary contexts.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface MedicalCatalogWriteRepository {
    long createTerm(CanonicalMedicalTermDefinition definition);

    boolean updateTerm(long termId, CanonicalMedicalTermDefinition definition);

    boolean deactivateTerm(long termId);

    boolean activateTerm(long termId);

    long createContext(MedicalTermContextDefinition definition);

    boolean updateContext(long contextId, MedicalTermContextDefinition definition);

    boolean deactivateContext(long contextId);

    boolean activateContext(long contextId);

    void createDepartment(MedicalDepartmentDefinition definition);

    boolean updateDepartment(String departmentCode, MedicalDepartmentDefinition definition);

    boolean deactivateDepartment(String departmentCode);

    boolean activateDepartment(String departmentCode);
}
