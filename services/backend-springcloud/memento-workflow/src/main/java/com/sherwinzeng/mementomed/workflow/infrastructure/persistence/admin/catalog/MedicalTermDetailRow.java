package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.admin.catalog;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis row containing canonical medical term and optional speech-profile fields.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
public class MedicalTermDetailRow {
    private Long termId;
    private String englishTerm;
    private String normalizedEnglish;
    private Boolean enabled;
    private Boolean deleted;
    private String speechText;
    private String speechProfileSource;
    private Long speechProfileRevision;
    private LocalDateTime speechProfileCreatedAt;
    private LocalDateTime speechProfileUpdatedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
