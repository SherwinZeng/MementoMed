package com.sherwinzeng.mementomed.education.interfaces.rest.practice;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import com.sherwinzeng.mementomed.education.application.practice.SubmitPracticeAttemptCommand;
import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;

/**
 * REST request for submitting one completed medical practice attempt.
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 * @param learnerId learner identifier
 * @param studyItemId unified study item identifier
 * @param studyItemTypeCode medical study item type code
 * @param memoryAlgorithmCode selected memory scheduling algorithm code for new progress
 * @param correct whether the final answer is accepted as correct
 * @param feedback learner recall or solving difficulty feedback
 * @param score normalized score in the range [0, 100]
 * @param responseDurationSeconds time spent before submitting the answer
 * @param hintUsed whether a hint, explanation, or formula reminder was used
 * @param practicedAt time when the practice attempt was completed
 */
@Schema(description = "Practice attempt submission request")
public record SubmitPracticeAttemptRequest(
        @Schema(description = "Learner identifier", example = "1001")
        @NotNull
        @Positive
        Long learnerId,

        @Schema(description = "Unified study item identifier", example = "2001")
        @NotNull
        @Positive
        Long studyItemId,

        @Schema(description = "Study item type code", example = "vocabulary_card")
        @NotBlank
        String studyItemTypeCode,

        @Schema(description = "Memory algorithm code", example = "fsrs")
        @NotBlank
        String memoryAlgorithmCode,

        @Schema(description = "Whether the final answer is accepted as correct", example = "true")
        boolean correct,

        @Schema(description = "Learner feedback", example = "GOOD")
        @NotNull
        PracticeFeedback feedback,

        @Schema(description = "Normalized score in [0, 100]", example = "100")
        @NotNull
        @DecimalMin("0.0")
        @DecimalMax("100.0")
        BigDecimal score,

        @Schema(description = "Response duration in seconds", example = "18")
        @PositiveOrZero
        long responseDurationSeconds,

        @Schema(description = "Whether learning assistance was used", example = "false")
        boolean hintUsed,

        @Schema(description = "Practice completion time", example = "2026-08-12T01:30:00Z")
        @NotNull
        Instant practicedAt
) {
    /**
     * Converts this REST request into an application command.
     *
     * @return practice attempt command
     */
    public SubmitPracticeAttemptCommand toCommand() {
        return new SubmitPracticeAttemptCommand(
                learnerId,
                studyItemId,
                StudyItemType.fromCode(studyItemTypeCode),
                memoryAlgorithmCode,
                correct,
                feedback,
                score,
                Duration.ofSeconds(responseDurationSeconds),
                hintUsed,
                practicedAt
        );
    }
}
