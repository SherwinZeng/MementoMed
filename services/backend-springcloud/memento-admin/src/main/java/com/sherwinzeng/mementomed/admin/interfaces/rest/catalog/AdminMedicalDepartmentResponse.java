package com.sherwinzeng.mementomed.admin.interfaces.rest.catalog;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalDepartmentView;

/**
 * REST representation of one curated medical department.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Schema(description = "Medical department administration view")
public record AdminMedicalDepartmentResponse(
        String departmentCode,
        String chineseName,
        String englishName,
        int displayOrder,
        boolean enabled,
        int canonicalTermCount,
        int contextCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    /**
     * Maps an application view without exposing the internal RPC contract.
     *
     * @param view application view
     * @return REST response
     */
    public static AdminMedicalDepartmentResponse from(AdminMedicalDepartmentView view) {
        return new AdminMedicalDepartmentResponse(
                view.departmentCode(),
                view.chineseName(),
                view.englishName(),
                view.displayOrder(),
                view.enabled(),
                view.canonicalTermCount(),
                view.contextCount(),
                view.createdAt(),
                view.updatedAt());
    }
}
