package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.admin.catalog;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis row containing every persisted clinical context field for administration detail views.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
public class MedicalTermContextRow {
    private Long contextId;
    private Long termId;
    private String departmentCode;
    private String departmentChineseName;
    private String departmentEnglishName;
    private String englishTerm;
    private String abbreviation;
    private String chineseTranslation;
    private String chineseDefinition;
    private String medicalSystem;
    private String termTypeCode;
    private String differentiation;
    private String clinicalExample;
    private String clinicalExampleTranslation;
    private String keyPoints;
    private String clinicalTip;
    private String sourceReference;
    private String pronunciation;
    private String difficultyCode;
    private Boolean compoundTerm;
    private Boolean enabled;
    private Boolean deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
