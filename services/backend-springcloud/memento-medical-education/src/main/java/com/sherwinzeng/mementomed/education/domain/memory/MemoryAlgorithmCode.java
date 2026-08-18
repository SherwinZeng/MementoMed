package com.sherwinzeng.mementomed.education.domain.memory;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Stable code for memory scheduling algorithms available to medical learners.
 *
 * <p>The code is selected by the learner's study plan and persisted with each progress record.
 * Algorithm display names are resolved through backend i18n message keys rather than hard-coded
 * in the domain model.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum MemoryAlgorithmCode {
    /**
     * Medical learning review sequence inspired by the Ebbinghaus forgetting curve.
     */
    EBBINGHAUS("ebbinghaus", "memory.algorithm.ebbinghaus"),

    /**
     * SuperMemo 2 spaced repetition algorithm adapted for medical education practice feedback.
     */
    SM2("sm2", "memory.algorithm.sm2"),

    /**
     * Free Spaced Repetition Scheduler based on difficulty, stability, and retrievability.
     */
    FSRS("fsrs", "memory.algorithm.fsrs");

    private static final Map<String, MemoryAlgorithmCode> CODE_INDEX = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(MemoryAlgorithmCode::code, Function.identity()));

    private final String code;
    private final String messageKey;

    MemoryAlgorithmCode(String code, String messageKey) {
        this.code = code;
        this.messageKey = messageKey;
    }

    /**
     * Restores an algorithm code from persistence or API input.
     *
     * @param code stable algorithm code
     * @return matching algorithm code
     * @throws IllegalArgumentException when the code is unknown
     */
    public static MemoryAlgorithmCode fromCode(String code) {
        MemoryAlgorithmCode algorithmCode = CODE_INDEX.get(code);
        if (algorithmCode == null) {
            throw new IllegalArgumentException("Unsupported memory algorithm code: " + code);
        }
        return algorithmCode;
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
}
