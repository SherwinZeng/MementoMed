package com.sherwinzeng.mementomed.admin.interfaces.rest.catalog;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalCatalogApplicationService;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;

/**
 * Administration REST APIs for canonical medical terms and department taxonomy.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Validated
@RestController
@RequestMapping("/api/v1/admin/medical-catalog")
@Tag(name = "Admin Medical Catalog", description = "Administration queries for medical terms and departments")
public class AdminMedicalCatalogController {
    private final AdminMedicalCatalogApplicationService applicationService;

    @Autowired
    public AdminMedicalCatalogController(AdminMedicalCatalogApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    /**
     * Lists canonical medical terms with optional department membership filtering.
     *
     * @param pageNumber one-based page number
     * @param pageSize page size capped at one hundred records
     * @param keyword optional English term search text
     * @param departmentCode optional medical department membership
     * @param enabled optional canonical term status
     * @return one canonical medical term page
     */
    @GetMapping("/terms")
    @Operation(
            summary = "Page canonical medical terms",
            description = "Returns globally deduplicated terms and aggregates all non-deleted department contexts."
    )
    public ApiResponse<AdminMedicalTermPageResponse> terms(
            @RequestParam(defaultValue = "1") @Min(1) int pageNumber,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int pageSize,
            @RequestParam(required = false) @Size(max = 255) String keyword,
            @RequestParam(required = false) @Size(max = 64) String departmentCode,
            @RequestParam(required = false) Boolean enabled
    ) {
        return ApiResponse.success(AdminMedicalTermPageResponse.from(
                applicationService.queryTerms(
                        pageNumber,
                        pageSize,
                        keyword,
                        departmentCode,
                        enabled)));
    }

    /**
     * Reads every persisted field for one canonical term and its department-specific contexts.
     *
     * @param termId canonical medical term identifier
     * @return complete canonical term detail
     */
    @GetMapping("/terms/{termId}")
    @Operation(
            summary = "Read complete canonical medical term detail",
            description = "Returns canonical identity, speech profile, and every active department context field."
    )
    public ApiResponse<AdminMedicalTermDetailResponse> termDetail(
            @PathVariable @Min(1) long termId
    ) {
        return ApiResponse.success(AdminMedicalTermDetailResponse.from(
                applicationService.getTermDetail(termId)));
    }

    /**
     * Lists curated medical departments and their current catalog totals.
     *
     * @param pageNumber one-based page number
     * @param pageSize page size capped at one hundred records
     * @param keyword optional localized or English department search text
     * @param enabled optional department status
     * @return one medical department page
     */
    @GetMapping("/departments")
    @Operation(
            summary = "Page medical departments",
            description = "Returns the curated department taxonomy with canonical term and context totals."
    )
    public ApiResponse<AdminMedicalDepartmentPageResponse> departments(
            @RequestParam(defaultValue = "1") @Min(1) int pageNumber,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int pageSize,
            @RequestParam(required = false) @Size(max = 255) String keyword,
            @RequestParam(required = false) Boolean enabled
    ) {
        return ApiResponse.success(AdminMedicalDepartmentPageResponse.from(
                applicationService.queryDepartments(pageNumber, pageSize, keyword, enabled)));
    }

    @PostMapping("/terms")
    @Operation(summary = "Create canonical medical term")
    public ApiResponse<AdminMedicalTermDetailResponse> createTerm(
            @Valid @RequestBody AdminMedicalTermMutationRequest request
    ) {
        return ApiResponse.success(AdminMedicalTermDetailResponse.from(
                applicationService.createTerm(request.toCommand())));
    }

    @PutMapping("/terms/{termId}")
    @Operation(summary = "Update canonical medical term")
    public ApiResponse<AdminMedicalTermDetailResponse> updateTerm(
            @PathVariable @Min(1) long termId,
            @Valid @RequestBody AdminMedicalTermMutationRequest request
    ) {
        return ApiResponse.success(AdminMedicalTermDetailResponse.from(
                applicationService.updateTerm(termId, request.toCommand())));
    }

    @DeleteMapping("/terms/{termId}")
    @Operation(
            summary = "Deactivate canonical medical term",
            description = "Sets enabled to false and preserves all persisted history."
    )
    public ApiResponse<Void> deactivateTerm(@PathVariable @Min(1) long termId) {
        applicationService.deactivateTerm(termId);
        return ApiResponse.success(null, "Canonical medical term deactivated.");
    }

    @PutMapping("/terms/{termId}/activation")
    @Operation(summary = "Reactivate canonical medical term")
    public ApiResponse<Void> activateTerm(@PathVariable @Min(1) long termId) {
        applicationService.activateTerm(termId);
        return ApiResponse.success(null, "Canonical medical term activated.");
    }

    @PostMapping("/terms/{termId}/contexts")
    @Operation(summary = "Create department-specific medical vocabulary context")
    public ApiResponse<AdminMedicalTermContextResponse> createContext(
            @PathVariable @Min(1) long termId,
            @Valid @RequestBody AdminMedicalTermContextMutationRequest request
    ) {
        if (termId != request.termId()) {
            throw new IllegalArgumentException("Path termId must match request termId");
        }
        return ApiResponse.success(AdminMedicalTermContextResponse.from(
                applicationService.createContext(request.toCommand())));
    }

    @PutMapping("/contexts/{contextId}")
    @Operation(summary = "Update department-specific medical vocabulary context")
    public ApiResponse<AdminMedicalTermContextResponse> updateContext(
            @PathVariable @Min(1) long contextId,
            @Valid @RequestBody AdminMedicalTermContextMutationRequest request
    ) {
        return ApiResponse.success(AdminMedicalTermContextResponse.from(
                applicationService.updateContext(contextId, request.toCommand())));
    }

    @DeleteMapping("/contexts/{contextId}")
    @Operation(
            summary = "Deactivate medical vocabulary context",
            description = "Sets enabled to false and preserves the clinical source row."
    )
    public ApiResponse<Void> deactivateContext(@PathVariable @Min(1) long contextId) {
        applicationService.deactivateContext(contextId);
        return ApiResponse.success(null, "Medical vocabulary context deactivated.");
    }

    @PutMapping("/contexts/{contextId}/activation")
    @Operation(summary = "Reactivate medical vocabulary context")
    public ApiResponse<Void> activateContext(@PathVariable @Min(1) long contextId) {
        applicationService.activateContext(contextId);
        return ApiResponse.success(null, "Medical vocabulary context activated.");
    }

    @PostMapping("/departments")
    @Operation(summary = "Create medical department vocabulary boundary")
    public ApiResponse<AdminMedicalDepartmentResponse> createDepartment(
            @Valid @RequestBody AdminMedicalDepartmentMutationRequest request
    ) {
        return ApiResponse.success(AdminMedicalDepartmentResponse.from(
                applicationService.createDepartment(request.toCommand())));
    }

    @PutMapping("/departments/{departmentCode}")
    @Operation(summary = "Update medical department vocabulary boundary")
    public ApiResponse<AdminMedicalDepartmentResponse> updateDepartment(
            @PathVariable @Size(max = 64) String departmentCode,
            @Valid @RequestBody AdminMedicalDepartmentMutationRequest request
    ) {
        return ApiResponse.success(AdminMedicalDepartmentResponse.from(
                applicationService.updateDepartment(departmentCode, request.toCommand())));
    }

    @DeleteMapping("/departments/{departmentCode}")
    @Operation(
            summary = "Deactivate medical department",
            description = "Sets enabled to false and preserves all vocabulary relationships."
    )
    public ApiResponse<Void> deactivateDepartment(
            @PathVariable @Size(max = 64) String departmentCode
    ) {
        applicationService.deactivateDepartment(departmentCode);
        return ApiResponse.success(null, "Medical department deactivated.");
    }

    @PutMapping("/departments/{departmentCode}/activation")
    @Operation(summary = "Reactivate medical department")
    public ApiResponse<Void> activateDepartment(
            @PathVariable @Size(max = 64) String departmentCode
    ) {
        applicationService.activateDepartment(departmentCode);
        return ApiResponse.success(null, "Medical department activated.");
    }
}
