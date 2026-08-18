package com.sherwinzeng.mementomed.workflow.contract.admin.catalog;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Complete administration read model for one department-specific medical term context.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminMedicalTermContextDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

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
