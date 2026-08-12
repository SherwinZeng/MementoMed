package com.sherwinzeng.mementomed.education.domain.study;

/**
 * Learner's subjective recall feedback after a medical learning item is practiced.
 *
 * <p>The feedback scale is shared by vocabulary recall, clinical case review, drug calculation
 * drills, and formula practice. Memory scheduling policies use the quality value as a stable
 * difficulty signal, but the enum itself does not encode a concrete scheduling algorithm.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
public enum PracticeFeedback {
    /**
     * The learner failed to recall or solve the item and should review it soon.
     */
    AGAIN(0, "practice.feedback.again"),

    /**
     * The learner solved the item with uncertainty, hesitation, or significant effort.
     */
    HARD(1, "practice.feedback.hard"),

    /**
     * The learner recalled or solved the item correctly with acceptable confidence.
     */
    GOOD(2, "practice.feedback.good"),

    /**
     * The learner recalled or solved the item easily and confidently.
     */
    EASY(3, "practice.feedback.easy");

    private final int quality;
    private final String messageKey;

    PracticeFeedback(int quality, String messageKey) {
        this.quality = quality;
        this.messageKey = messageKey;
    }

    public int quality() {
        return quality;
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
     * Indicates a failed recall signal for memory decay and lapse counting.
     *
     * @return true when the learner selected {@link #AGAIN}
     */
    public boolean recallFailed() {
        return this == AGAIN;
    }

    /**
     * Indicates whether the learner showed reliable mastery in this practice attempt.
     *
     * @return true for {@link #GOOD} and {@link #EASY}
     */
    public boolean confident() {
        return this == GOOD || this == EASY;
    }
}
