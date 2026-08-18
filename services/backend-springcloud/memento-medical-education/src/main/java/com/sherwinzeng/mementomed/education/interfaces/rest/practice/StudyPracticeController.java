package com.sherwinzeng.mementomed.education.interfaces.rest.practice;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.education.application.memory.MemoryAlgorithmOption;
import com.sherwinzeng.mementomed.education.application.memory.MemoryAlgorithmQueryApplicationService;
import com.sherwinzeng.mementomed.education.application.practice.StudyPracticeApplicationService;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;
import com.sherwinzeng.mementomed.common.auth.MementoAuthHeaders;
import com.sherwinzeng.mementomed.education.interfaces.rest.common.AuthenticatedLearnerIdResolver;

/**
 * REST API for submitting medical study practice attempts.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestController
@RequestMapping("/api/v1/medical-education/practice")
@Tag(name = "Study Practice", description = "Practice submission and memory schedule APIs")
public class StudyPracticeController {
    private final StudyPracticeApplicationService studyPracticeApplicationService;
    private final MemoryAlgorithmQueryApplicationService memoryAlgorithmQueryApplicationService;
    private final MessageLocalizer messageLocalizer;
    private final AuthenticatedLearnerIdResolver learnerIdResolver;

    @Autowired
    public StudyPracticeController(
            StudyPracticeApplicationService studyPracticeApplicationService,
            MemoryAlgorithmQueryApplicationService memoryAlgorithmQueryApplicationService,
            MessageLocalizer messageLocalizer,
            AuthenticatedLearnerIdResolver learnerIdResolver
    ) {
        this.studyPracticeApplicationService = studyPracticeApplicationService;
        this.memoryAlgorithmQueryApplicationService = memoryAlgorithmQueryApplicationService;
        this.messageLocalizer = messageLocalizer;
        this.learnerIdResolver = learnerIdResolver;
    }

    /**
     * Lists memory algorithms currently supported by medical study scheduling.
     *
     * @return supported memory algorithm options
     */
    @GetMapping("/memory-algorithms")
    @Operation(
            summary = "List supported memory algorithms",
            description = "Returns memory algorithms registered by the medical education scheduling domain."
    )
    public ApiResponse<List<MemoryAlgorithmOption>> listSupportedMemoryAlgorithms() {
        return ApiResponse.success(
                memoryAlgorithmQueryApplicationService.listSupportedAlgorithmOptions(),
                successMessage()
        );
    }

    /**
     * Submits one completed practice attempt and updates learner memory progress.
     *
     * @param request practice attempt request
     * @return learner progress after scheduling
     */
    @PostMapping("/attempts")
    @Operation(
            summary = "Submit a practice attempt",
            description = "Updates learner progress and calculates the next review schedule."
    )
    public ApiResponse<LearnerStudyProgressView> submitPracticeAttempt(
            @RequestHeader(value = MementoAuthHeaders.USER_ID, required = false) String learnerIdHeader,
            @Valid @RequestBody SubmitPracticeAttemptRequest request
    ) {
        LearnerStudyProgress progress = studyPracticeApplicationService.submitPracticeAttempt(
                request.toCommand(learnerIdResolver.requireLearnerId(learnerIdHeader))
        );
        return ApiResponse.success(
                LearnerStudyProgressView.from(progress, messageLocalizer),
                successMessage()
        );
    }

    private String successMessage() {
        return messageLocalizer.resolve("api.response.success");
    }
}
