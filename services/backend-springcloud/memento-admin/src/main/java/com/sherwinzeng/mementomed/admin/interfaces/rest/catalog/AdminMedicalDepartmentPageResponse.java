package com.sherwinzeng.mementomed.admin.interfaces.rest.catalog;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.admin.application.catalog.AdminCatalogPage;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalDepartmentView;

/**
 * REST page of curated medical departments.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Schema(description = "Medical department page")
public record AdminMedicalDepartmentPageResponse(
        List<AdminMedicalDepartmentResponse> items,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages
) {
    /**
     * Maps an application page to the public administration response.
     *
     * @param page application page
     * @return REST page response
     */
    public static AdminMedicalDepartmentPageResponse from(AdminCatalogPage<AdminMedicalDepartmentView> page) {
        return new AdminMedicalDepartmentPageResponse(
                page.items().stream().map(AdminMedicalDepartmentResponse::from).toList(),
                page.pageNumber(),
                page.pageSize(),
                page.totalElements(),
                page.totalPages());
    }
}
