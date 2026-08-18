package com.sherwinzeng.mementomed.admin.interfaces.rest.catalog;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermContextView;

/**
 * REST representation containing every field of a department-specific medical term context.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Schema(description = "Complete department-specific medical term context")
public record AdminMedicalTermContextResponse(
        Long contextId,
        Long termId,
        String departmentCode,
        String departmentChineseName,
        String departmentEnglishName,
        String englishTerm,
        String abbreviation,
        String chineseTranslation,
        String chineseDefinition,
        String medicalSystem,
        String termTypeCode,
        String differentiation,
        String clinicalExample,
        String clinicalExampleTranslation,
        String keyPoints,
        String clinicalTip,
        String sourceReference,
        String pronunciation,
        String difficultyCode,
        boolean compoundTerm,
        boolean enabled,
        boolean deleted,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    /**
     * Maps an application context view without exposing internal Workflow contracts.
     *
     * @param view application context view
     * @return REST context response
     */
    public static AdminMedicalTermContextResponse from(AdminMedicalTermContextView view) {
        return new AdminMedicalTermContextResponse(
                view.contextId(),
                view.termId(),
                view.departmentCode(),
                view.departmentChineseName(),
                view.departmentEnglishName(),
                view.englishTerm(),
                view.abbreviation(),
                view.chineseTranslation(),
                view.chineseDefinition(),
                view.medicalSystem(),
                view.termTypeCode(),
                view.differentiation(),
                view.clinicalExample(),
                view.clinicalExampleTranslation(),
                view.keyPoints(),
                view.clinicalTip(),
                view.sourceReference(),
                view.pronunciation(),
                view.difficultyCode(),
                view.compoundTerm(),
                view.enabled(),
                view.deleted(),
                view.createdAt(),
                view.updatedAt());
    }
}
