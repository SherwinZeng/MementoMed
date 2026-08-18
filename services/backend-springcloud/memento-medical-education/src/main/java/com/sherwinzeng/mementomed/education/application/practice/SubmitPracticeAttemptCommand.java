package com.sherwinzeng.mementomed.education.application.practice;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.study.PracticeFeedback;
import com.sherwinzeng.mementomed.education.domain.study.PracticePerformance;
import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;

/**
 * Command submitted when a learner finishes one medical practice attempt.
 *
 * <p>The command is intentionally content-agnostic. A medical English vocabulary card, clinical
 * case question, drug calculation question, or formula card can all report the same scheduling
 * signals: correctness, score, recall feedback, response duration, and hint usage.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param learnerId learner identifier
 * @param studyItemId unified study item identifier
 * @param studyItemType medical study item type
 * @param memoryAlgorithmCode selected algorithm code used when progress is created
 * @param correct whether the learner's final answer is accepted as correct
 * @param feedback learner's recall or solving difficulty feedback
 * @param score normalized score in the range [0, 100]
 * @param responseDuration time spent before submitting the answer
 * @param hintUsed whether a hint, explanation, or formula reminder was used
 * @param practicedAt time when the practice attempt was completed
 */
public record SubmitPracticeAttemptCommand(
        Long learnerId,
        Long studyItemId,
        StudyItemType studyItemType,
        String memoryAlgorithmCode,
        boolean correct,
        PracticeFeedback feedback,
        BigDecimal score,
        Duration responseDuration,
        boolean hintUsed,
        Instant practicedAt
) {
    public SubmitPracticeAttemptCommand {
        learnerId = requirePositive(learnerId, "learnerId");
        studyItemId = requirePositive(studyItemId, "studyItemId");
        studyItemType = Objects.requireNonNull(studyItemType, "studyItemType must not be null");
        memoryAlgorithmCode = requireMemoryAlgorithmCode(memoryAlgorithmCode);

        PracticePerformance performance = PracticePerformance.answered(
                correct,
                feedback,
                score,
                responseDuration,
                hintUsed,
                practicedAt
        );
        feedback = performance.feedback();
        score = performance.score();
        responseDuration = performance.responseDuration();
        practicedAt = performance.practicedAt();
    }

    /**
     * Converts command data into the domain value object consumed by memory scheduling policies.
     *
     * @return immutable practice performance
     */
    public PracticePerformance toPracticePerformance() {
        return PracticePerformance.answered(
                correct,
                feedback,
                score,
                responseDuration,
                hintUsed,
                practicedAt
        );
    }

    private static Long requirePositive(Long value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
        return value;
    }

    private static String requireMemoryAlgorithmCode(String memoryAlgorithmCode) {
        Objects.requireNonNull(memoryAlgorithmCode, "memoryAlgorithmCode must not be null");
        if (memoryAlgorithmCode.isBlank()) {
            throw new IllegalArgumentException("memoryAlgorithmCode must not be blank");
        }
        return MemoryAlgorithmCode.fromCode(memoryAlgorithmCode).code();
    }
}
