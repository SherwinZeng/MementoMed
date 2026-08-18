package com.sherwinzeng.mementomed.admin.interfaces.rest.catalog;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.admin.application.catalog.AdminCatalogPage;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermView;

/**
 * REST page of canonical medical terms.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Schema(description = "Canonical medical term page")
public record AdminMedicalTermPageResponse(
        List<AdminMedicalTermResponse> items,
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
    public static AdminMedicalTermPageResponse from(AdminCatalogPage<AdminMedicalTermView> page) {
        return new AdminMedicalTermPageResponse(
                page.items().stream().map(AdminMedicalTermResponse::from).toList(),
                page.pageNumber(),
                page.pageSize(),
                page.totalElements(),
                page.totalPages());
    }
}
