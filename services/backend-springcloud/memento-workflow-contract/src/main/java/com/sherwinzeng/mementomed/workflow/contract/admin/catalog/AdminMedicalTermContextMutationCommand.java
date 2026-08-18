package com.sherwinzeng.mementomed.workflow.contract.admin.catalog;

import java.io.Serial;
import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Internal mutation input for one department-specific clinical vocabulary context.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminMedicalTermContextMutationCommand implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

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
