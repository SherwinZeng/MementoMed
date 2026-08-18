package com.sherwinzeng.mementomed.admin.interfaces.rest.catalog;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermContextCommand;

/**
 * Validated REST input containing every editable clinical vocabulary context field.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record AdminMedicalTermContextMutationRequest(
        @Min(1) long termId,
        @NotBlank @Size(max = 64) String departmentCode,
        @NotBlank @Size(max = 255) String englishTerm,
        @Size(max = 255) String abbreviation,
        @NotBlank @Size(max = 255) String chineseTranslation,
        @NotBlank @Size(max = 1024) String chineseDefinition,
        @NotBlank @Size(max = 64) String medicalSystem,
        @NotBlank @Size(max = 32) String termTypeCode,
        @NotBlank @Size(max = 2048) String differentiation,
        @NotBlank @Size(max = 2048) String clinicalExample,
        @NotBlank @Size(max = 2048) String clinicalExampleTranslation,
        @NotBlank @Size(max = 1024) String keyPoints,
        @NotBlank @Size(max = 2048) String clinicalTip,
        @NotBlank @Size(max = 255) String sourceReference,
        @NotBlank @Size(max = 255) String pronunciation,
        @NotBlank @Size(max = 32) String difficultyCode,
        @NotNull Boolean compoundTerm,
        @NotNull Boolean enabled
) {
    public AdminMedicalTermContextCommand toCommand() {
        return new AdminMedicalTermContextCommand(
                termId,
                departmentCode,
                englishTerm,
                abbreviation,
                chineseTranslation,
                chineseDefinition,
                medicalSystem,
                termTypeCode,
                differentiation,
                clinicalExample,
                clinicalExampleTranslation,
                keyPoints,
                clinicalTip,
                sourceReference,
                pronunciation,
                difficultyCode,
                Boolean.TRUE.equals(compoundTerm),
                Boolean.TRUE.equals(enabled));
    }
}
