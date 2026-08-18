package com.sherwinzeng.mementomed.education.interfaces.rest.plan;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sherwinzeng.mementomed.common.auth.MementoAuthHeaders;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;
import com.sherwinzeng.mementomed.education.application.plan.StudyPlanApplicationService;
import com.sherwinzeng.mementomed.education.application.plan.StudyPlanView;
import com.sherwinzeng.mementomed.education.interfaces.rest.common.AuthenticatedLearnerIdResolver;

/**
 * REST API for the authenticated learner's long-term medical study plan.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestController
@RequestMapping("/api/v1/medical-education/study-plan")
@Tag(name = "Study Plan", description = "Long-term learner study-plan APIs")
public class StudyPlanController {
    private final StudyPlanApplicationService applicationService;
    private final AuthenticatedLearnerIdResolver learnerIdResolver;

    public StudyPlanController(
            StudyPlanApplicationService applicationService,
            AuthenticatedLearnerIdResolver learnerIdResolver
    ) {
        this.applicationService = applicationService;
        this.learnerIdResolver = learnerIdResolver;
    }

    @GetMapping
    @Operation(summary = "Get the authenticated learner's current study plan")
    public ApiResponse<StudyPlanView> getCurrentPlan(
            @RequestHeader(value = MementoAuthHeaders.USER_ID, required = false) String learnerIdHeader
    ) {
        Long learnerId = learnerIdResolver.requireLearnerId(learnerIdHeader);
        return ApiResponse.success(applicationService.findCurrentPlan(learnerId).orElse(null));
    }

    @PostMapping
    @Operation(summary = "Create the authenticated learner's first study plan")
    public ApiResponse<StudyPlanView> createPlan(
            @RequestHeader(value = MementoAuthHeaders.USER_ID, required = false) String learnerIdHeader,
            @Valid @RequestBody SaveStudyPlanRequest request
    ) {
        Long learnerId = learnerIdResolver.requireLearnerId(learnerIdHeader);
        return ApiResponse.success(applicationService.createPlan(request.toCommand(learnerId)));
    }

    @PutMapping
    @Operation(summary = "Update departments, daily new-word target, or time zone")
    public ApiResponse<StudyPlanView> updatePlan(
            @RequestHeader(value = MementoAuthHeaders.USER_ID, required = false) String learnerIdHeader,
            @Valid @RequestBody SaveStudyPlanRequest request
    ) {
        Long learnerId = learnerIdResolver.requireLearnerId(learnerIdHeader);
        return ApiResponse.success(applicationService.updateSettings(request.toCommand(learnerId)));
    }
}
