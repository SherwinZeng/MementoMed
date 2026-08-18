package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.admin.catalog;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis row for a canonical medical term administration projection.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
public class MedicalTermCatalogRow {
    private Long termId;
    private String englishTerm;
    private String normalizedEnglish;
    private String speechText;
    private Boolean enabled;
    private Integer contextCount;
    private Integer departmentCount;
    private String departmentCodes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
