package com.sherwinzeng.mementomed.education.interfaces.rest.migration;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;

import com.sherwinzeng.mementomed.common.auth.MementoAuthHeaders;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;
import com.sherwinzeng.mementomed.education.application.migration.MemoryAlgorithmMigrationApplicationService;
import com.sherwinzeng.mementomed.education.application.migration.MemoryAlgorithmMigrationView;
import com.sherwinzeng.mementomed.education.interfaces.rest.common.AuthenticatedLearnerIdResolver;

/**
 * REST API for asynchronous and reversible memory-algorithm migration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestController
@RequestMapping("/api/v1/medical-education/memory-algorithm-migrations")
@Tag(name = "Memory Algorithm Migration", description = "Reversible memory-algorithm conversion APIs")
public class MemoryAlgorithmMigrationController {
    private final MemoryAlgorithmMigrationApplicationService applicationService;
    private final AuthenticatedLearnerIdResolver learnerIdResolver;

    public MemoryAlgorithmMigrationController(
            MemoryAlgorithmMigrationApplicationService applicationService,
            AuthenticatedLearnerIdResolver learnerIdResolver
    ) {
        this.applicationService = applicationService;
        this.learnerIdResolver = learnerIdResolver;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Queue a conservative memory-algorithm migration")
    public ApiResponse<MemoryAlgorithmMigrationView> requestMigration(
            @RequestHeader(value = MementoAuthHeaders.USER_ID, required = false) String learnerIdHeader,
            @Valid @RequestBody RequestMemoryAlgorithmMigrationRequest request
    ) {
        return ApiResponse.success(applicationService.request(
                learnerIdResolver.requireLearnerId(learnerIdHeader),
                request.targetAlgorithm()
        ));
    }

    @GetMapping("/{migrationId}")
    @Operation(summary = "Get a memory-algorithm migration state")
    public ApiResponse<MemoryAlgorithmMigrationView> getMigration(
            @RequestHeader(value = MementoAuthHeaders.USER_ID, required = false) String learnerIdHeader,
            @PathVariable String migrationId
    ) {
        return ApiResponse.success(applicationService.find(
                learnerIdResolver.requireLearnerId(learnerIdHeader),
                migrationId
        ));
    }

    @PostMapping("/{migrationId}/rollback")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Queue rollback during the five-day rollback window")
    public ApiResponse<MemoryAlgorithmMigrationView> requestRollback(
            @RequestHeader(value = MementoAuthHeaders.USER_ID, required = false) String learnerIdHeader,
            @PathVariable String migrationId
    ) {
        return ApiResponse.success(applicationService.requestRollback(
                learnerIdResolver.requireLearnerId(learnerIdHeader),
                migrationId
        ));
    }
}
