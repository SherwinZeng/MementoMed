package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.admin.catalog;

import lombok.Getter;
import lombok.Setter;

/**
 * Mutable MyBatis parameter object for one canonical medical term insertion.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
public class MedicalTermMutationEntity {
    private Long termId;
    private String englishTerm;
    private String normalizedEnglish;
    private Boolean enabled;
}
