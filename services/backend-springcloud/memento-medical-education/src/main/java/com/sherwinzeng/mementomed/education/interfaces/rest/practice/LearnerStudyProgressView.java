package com.sherwinzeng.mementomed.education.interfaces.rest.practice;

import java.math.BigDecimal;
import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;

/**
 * REST view of learner progress after a medical practice attempt.
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 * @param learnerId learner identifier
 * @param studyItemId unified study item identifier
 * @param studyItemTypeCode medical study item type code
 * @param memoryAlgorithmCode selected memory scheduling algorithm code
 * @param status learner progress status
 * @param nextReviewAt next time when the item should be reviewed
 * @param lastPracticedAt latest completed practice time
 * @param practiceCount number of completed practice attempts
 * @param lapseCount number of failed recall attempts
 * @param masteryLevel normalized mastery ratio in [0, 1]
 * @param memoryStrength normalized memory strength ratio in [0, 1]
 */
@Schema(description = "Learner study progress view")
public record LearnerStudyProgressView(
        Long learnerId,
        Long studyItemId,
        String studyItemTypeCode,
        String memoryAlgorithmCode,
        String status,
        Instant nextReviewAt,
        Instant lastPracticedAt,
        int practiceCount,
        int lapseCount,
        BigDecimal masteryLevel,
        BigDecimal memoryStrength
) {
    /**
     * Builds a REST view from the learner progress aggregate.
     *
     * @param progress learner progress aggregate
     * @return learner study progress view
     */
    public static LearnerStudyProgressView from(LearnerStudyProgress progress) {
        return new LearnerStudyProgressView(
                progress.learnerId(),
                progress.studyItemId(),
                progress.studyItemType().code(),
                progress.memoryAlgorithmCode(),
                progress.status().name(),
                progress.nextReviewAt(),
                progress.lastPracticedAt(),
                progress.practiceCount(),
                progress.lapseCount(),
                progress.masteryLevel(),
                progress.memoryStrength()
        );
    }
}
