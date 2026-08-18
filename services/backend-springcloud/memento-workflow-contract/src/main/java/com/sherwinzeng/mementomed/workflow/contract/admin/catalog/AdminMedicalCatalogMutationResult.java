package com.sherwinzeng.mementomed.workflow.contract.admin.catalog;

import java.io.Serial;
import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Transport-safe result for administration medical catalog mutations.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminMedicalCatalogMutationResult implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private boolean successful;
    private String code;
    private String message;
    private AdminMedicalTermDetail term;
    private AdminMedicalTermContextDetail context;
    private AdminMedicalDepartmentSummary department;
}
