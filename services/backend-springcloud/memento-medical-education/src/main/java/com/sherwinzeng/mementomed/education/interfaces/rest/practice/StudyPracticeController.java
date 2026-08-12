package com.sherwinzeng.mementomed.education.interfaces.rest.practice;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sherwinzeng.mementomed.education.application.common.MessageLocalizer;
import com.sherwinzeng.mementomed.education.application.practice.StudyPracticeApplicationService;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.interfaces.rest.common.ApiResponse;

/**
 * REST API for submitting medical study practice attempts.
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
@RestController
@RequestMapping("/api/v1/medical-education/practice")
@Tag(name = "Study Practice", description = "Practice submission and memory schedule APIs")
public class StudyPracticeController {
    private final StudyPracticeApplicationService studyPracticeApplicationService;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public StudyPracticeController(
            StudyPracticeApplicationService studyPracticeApplicationService,
            MessageLocalizer messageLocalizer
    ) {
        this.studyPracticeApplicationService = studyPracticeApplicationService;
        this.messageLocalizer = messageLocalizer;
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
            @Valid @RequestBody SubmitPracticeAttemptRequest request
    ) {
        LearnerStudyProgress progress = studyPracticeApplicationService.submitPracticeAttempt(
                request.toCommand()
        );
        return ApiResponse.success(
                LearnerStudyProgressView.from(progress, messageLocalizer),
                messageLocalizer.resolve("api.response.success")
        );
    }
}
