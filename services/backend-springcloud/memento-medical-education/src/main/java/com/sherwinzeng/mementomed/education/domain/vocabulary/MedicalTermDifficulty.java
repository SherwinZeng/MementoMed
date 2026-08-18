package com.sherwinzeng.mementomed.education.domain.vocabulary;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Difficulty level of a medical English term in the vocabulary curriculum.
 *
 * <p>The level describes medical learning complexity, not the learner's memory state. Memory
 * state is tracked separately by {@code LearnerStudyProgress} and the selected scheduling
 * algorithm.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum MedicalTermDifficulty {
    /**
     * Foundational terms that medical students should learn early.
     */
    FOUNDATIONAL("foundational", "medical-term.difficulty.foundational", 1),

    /**
     * Clinical terms commonly used in departments, charts, reports, or ward communication.
     */
    CLINICAL("clinical", "medical-term.difficulty.clinical", 2),

    /**
     * Advanced terms used in specialist learning, exams, or complex clinical contexts.
     */
    ADVANCED("advanced", "medical-term.difficulty.advanced", 3);

    private static final Map<String, MedicalTermDifficulty> CODE_INDEX = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(MedicalTermDifficulty::code, Function.identity()));

    private final String code;
    private final String messageKey;
    private final int level;

    MedicalTermDifficulty(String code, String messageKey, int level) {
        this.code = code;
        this.messageKey = messageKey;
        this.level = level;
    }

    /**
     * Restores a medical term difficulty from persistence or API input.
     *
     * @param code stable difficulty code
     * @return matching medical term difficulty
     * @throws IllegalArgumentException when the code is unknown
     */
    public static MedicalTermDifficulty fromCode(String code) {
        MedicalTermDifficulty difficulty = CODE_INDEX.get(code);
        if (difficulty == null) {
            throw new IllegalArgumentException("Unsupported medical term difficulty code: " + code);
        }
        return difficulty;
    }

    public String code() {
        return code;
    }

    /**
     * Returns the i18n message key used by interface assemblers or DTO converters.
     *
     * @return message key that can be resolved by the backend message source
     */
    public String messageKey() {
        return messageKey;
    }

    /**
     * Returns the numeric difficulty order used for sorting curriculum content.
     *
     * @return ascending difficulty level
     */
    public int level() {
        return level;
    }
}
