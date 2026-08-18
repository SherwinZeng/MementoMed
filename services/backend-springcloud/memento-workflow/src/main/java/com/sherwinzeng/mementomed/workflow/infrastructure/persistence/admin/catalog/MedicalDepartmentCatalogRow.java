package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.admin.catalog;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis row for a medical department administration projection.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
public class MedicalDepartmentCatalogRow {
    private String departmentCode;
    private String chineseName;
    private String englishName;
    private Integer displayOrder;
    private Boolean enabled;
    private Integer canonicalTermCount;
    private Integer contextCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
