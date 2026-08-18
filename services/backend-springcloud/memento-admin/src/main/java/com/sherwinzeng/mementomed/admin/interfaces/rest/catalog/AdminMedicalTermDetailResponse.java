package com.sherwinzeng.mementomed.admin.interfaces.rest.catalog;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermDetailView;

/**
 * REST representation of every canonical, speech-profile, and clinical-context field for a term.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Schema(description = "Complete canonical medical term administration detail")
public record AdminMedicalTermDetailResponse(
        Long termId,
        String englishTerm,
        String normalizedEnglish,
        boolean enabled,
        boolean deleted,
        String speechText,
        String speechProfileSource,
        Long speechProfileRevision,
        LocalDateTime speechProfileCreatedAt,
        LocalDateTime speechProfileUpdatedAt,
        int contextCount,
        int departmentCount,
        List<String> departmentCodes,
        List<AdminMedicalTermContextResponse> contexts,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    /**
     * Maps a complete application view without exposing Workflow RPC models.
     *
     * @param view complete application view
     * @return REST detail response
     */
    public static AdminMedicalTermDetailResponse from(AdminMedicalTermDetailView view) {
        return new AdminMedicalTermDetailResponse(
                view.termId(),
                view.englishTerm(),
                view.normalizedEnglish(),
                view.enabled(),
                view.deleted(),
                view.speechText(),
                view.speechProfileSource(),
                view.speechProfileRevision(),
                view.speechProfileCreatedAt(),
                view.speechProfileUpdatedAt(),
                view.contextCount(),
                view.departmentCount(),
                view.departmentCodes(),
                view.contexts().stream().map(AdminMedicalTermContextResponse::from).toList(),
                view.createdAt(),
                view.updatedAt());
    }
}
