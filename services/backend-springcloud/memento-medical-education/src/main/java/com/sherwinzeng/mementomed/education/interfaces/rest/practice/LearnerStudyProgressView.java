package com.sherwinzeng.mementomed.education.interfaces.rest.practice;

import java.math.BigDecimal;
import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

import com.sherwinzeng.mementomed.education.application.common.MessageLocalizer;
import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;

/**
 * REST view of learner progress after a medical practice attempt.
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 * @param learnerId learner identifier
 * @param studyItemId unified study item identifier
 * @param studyItemTypeCode medical study item type code
 * @param studyItemTypeMessageKey backend i18n message key for the study item type
 * @param studyItemTypeDisplayName localized study item type name resolved by the backend
 * @param memoryAlgorithmCode selected memory scheduling algorithm code
 * @param memoryAlgorithmMessageKey backend i18n message key for the memory algorithm
 * @param memoryAlgorithmDisplayName localized memory algorithm name resolved by the backend
 * @param status learner progress status
 * @param statusMessageKey backend i18n message key for the progress status
 * @param statusDisplayName localized progress status name resolved by the backend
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
        String studyItemTypeMessageKey,
        String studyItemTypeDisplayName,
        String memoryAlgorithmCode,
        String memoryAlgorithmMessageKey,
        String memoryAlgorithmDisplayName,
        String status,
        String statusMessageKey,
        String statusDisplayName,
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
     * @param messageLocalizer backend message localizer
     * @return learner study progress view
     */
    public static LearnerStudyProgressView from(
            LearnerStudyProgress progress,
            MessageLocalizer messageLocalizer
    ) {
        MemoryAlgorithmCode memoryAlgorithmCode = MemoryAlgorithmCode.fromCode(progress.memoryAlgorithmCode());
        return new LearnerStudyProgressView(
                progress.learnerId(),
                progress.studyItemId(),
                progress.studyItemType().code(),
                progress.studyItemType().messageKey(),
                messageLocalizer.resolve(progress.studyItemType().messageKey()),
                progress.memoryAlgorithmCode(),
                memoryAlgorithmCode.messageKey(),
                messageLocalizer.resolve(memoryAlgorithmCode.messageKey()),
                progress.status().name(),
                progress.status().messageKey(),
                messageLocalizer.resolve(progress.status().messageKey()),
                progress.nextReviewAt(),
                progress.lastPracticedAt(),
                progress.practiceCount(),
                progress.lapseCount(),
                progress.masteryLevel(),
                progress.memoryStrength()
        );
    }
}
