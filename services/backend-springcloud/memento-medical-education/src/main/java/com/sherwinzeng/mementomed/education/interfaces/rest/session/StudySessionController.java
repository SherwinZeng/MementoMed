package com.sherwinzeng.mementomed.education.interfaces.rest.session;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import com.sherwinzeng.mementomed.common.auth.MementoAuthHeaders;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;
import com.sherwinzeng.mementomed.education.application.session.StudyFeedbackApplicationService;
import com.sherwinzeng.mementomed.education.application.session.StudyFeedbackBatchReceipt;
import com.sherwinzeng.mementomed.education.application.session.StudySessionApplicationService;
import com.sherwinzeng.mementomed.education.application.session.StudySessionCardPage;
import com.sherwinzeng.mementomed.education.application.session.StudySessionView;
import com.sherwinzeng.mementomed.education.interfaces.rest.common.AuthenticatedLearnerIdResolver;

/**
 * REST API for creating and restoring the authenticated learner's daily study session.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestController
@RequestMapping("/api/v1/medical-education/study-sessions")
@Tag(name = "Study Session", description = "Daily vocabulary study-session APIs")
public class StudySessionController {
    private final StudySessionApplicationService applicationService;
    private final StudyFeedbackApplicationService feedbackApplicationService;
    private final AuthenticatedLearnerIdResolver learnerIdResolver;

    public StudySessionController(
            StudySessionApplicationService applicationService,
            StudyFeedbackApplicationService feedbackApplicationService,
            AuthenticatedLearnerIdResolver learnerIdResolver
    ) {
        this.applicationService = applicationService;
        this.feedbackApplicationService = feedbackApplicationService;
        this.learnerIdResolver = learnerIdResolver;
    }

    @PostMapping("/today")
    @Operation(summary = "Create or restore today's deterministic study session")
    public ApiResponse<StudySessionView> createOrGetToday(
            @RequestHeader(value = MementoAuthHeaders.USER_ID, required = false) String learnerIdHeader
    ) {
        return ApiResponse.success(
                applicationService.createOrGetToday(learnerIdResolver.requireLearnerId(learnerIdHeader))
        );
    }

    @GetMapping("/today")
    @Operation(summary = "Get today's existing study session")
    public ApiResponse<StudySessionView> getToday(
            @RequestHeader(value = MementoAuthHeaders.USER_ID, required = false) String learnerIdHeader
    ) {
        return ApiResponse.success(
                applicationService.getToday(learnerIdResolver.requireLearnerId(learnerIdHeader))
        );
    }

    @GetMapping("/{sessionId}/cards")
    @Operation(summary = "Load the next immutable position-cursor page of study cards")
    public ApiResponse<StudySessionCardPage> getCards(
            @RequestHeader(value = MementoAuthHeaders.USER_ID, required = false) String learnerIdHeader,
            @PathVariable String sessionId,
            @RequestParam(defaultValue = "-1") int afterPosition,
            @RequestParam(defaultValue = "10") int limit
    ) {
        Long learnerId = learnerIdResolver.requireLearnerId(learnerIdHeader);
        return ApiResponse.success(applicationService.getCards(learnerId, sessionId, afterPosition, limit));
    }

    @PostMapping("/{sessionId}/feedback-batches")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Atomically submit buffered do-not-know, unsure, or know feedback")
    public ApiResponse<StudyFeedbackBatchReceipt> submitFeedbackBatch(
            @RequestHeader(value = MementoAuthHeaders.USER_ID, required = false) String learnerIdHeader,
            @PathVariable String sessionId,
            @Valid @RequestBody SubmitFeedbackBatchRequest request
    ) {
        Long learnerId = learnerIdResolver.requireLearnerId(learnerIdHeader);
        return ApiResponse.success(feedbackApplicationService.receive(
                request.toCommand(learnerId, sessionId)
        ));
    }

    @GetMapping("/{sessionId}/feedback-batches/{batchId}")
    @Operation(summary = "Get durable feedback receipt and asynchronous processing status")
    public ApiResponse<StudyFeedbackBatchReceipt> getFeedbackBatch(
            @RequestHeader(value = MementoAuthHeaders.USER_ID, required = false) String learnerIdHeader,
            @PathVariable String sessionId,
            @PathVariable String batchId
    ) {
        Long learnerId = learnerIdResolver.requireLearnerId(learnerIdHeader);
        return ApiResponse.success(feedbackApplicationService.find(learnerId, sessionId, batchId));
    }
}
