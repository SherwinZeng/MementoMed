package com.sherwinzeng.mementomed.admin.interfaces.rest.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermCommand;

/**
 * Validated REST input for canonical medical identity and speech-text administration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record AdminMedicalTermMutationRequest(
        @NotBlank @Size(max = 255) String englishTerm,
        @NotBlank @Size(max = 1024) String speechText,
        @NotNull Boolean enabled
) {
    public AdminMedicalTermCommand toCommand() {
        return new AdminMedicalTermCommand(englishTerm, speechText, Boolean.TRUE.equals(enabled));
    }
}
