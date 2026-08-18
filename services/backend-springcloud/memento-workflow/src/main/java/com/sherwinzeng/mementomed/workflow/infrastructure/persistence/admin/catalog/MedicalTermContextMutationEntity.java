package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.admin.catalog;

import lombok.Getter;
import lombok.Setter;

/**
 * Mutable MyBatis parameter object for one clinical vocabulary context insertion.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
public class MedicalTermContextMutationEntity {
    private Long contextId;
    private Long termId;
    private String departmentCode;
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
}
