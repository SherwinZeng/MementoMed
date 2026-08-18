package com.sherwinzeng.mementomed.admin.interfaces.rest.catalog;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermView;

/**
 * REST representation of one globally deduplicated canonical medical term.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Schema(description = "Canonical medical term administration view")
public record AdminMedicalTermResponse(
        Long termId,
        String englishTerm,
        String normalizedEnglish,
        String speechText,
        boolean enabled,
        int contextCount,
        int departmentCount,
        List<String> departmentCodes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    /**
     * Maps an application view without exposing the internal RPC contract.
     *
     * @param view application view
     * @return REST response
     */
    public static AdminMedicalTermResponse from(AdminMedicalTermView view) {
        return new AdminMedicalTermResponse(
                view.termId(),
                view.englishTerm(),
                view.normalizedEnglish(),
                view.speechText(),
                view.enabled(),
                view.contextCount(),
                view.departmentCount(),
                view.departmentCodes(),
                view.createdAt(),
                view.updatedAt());
    }
}
