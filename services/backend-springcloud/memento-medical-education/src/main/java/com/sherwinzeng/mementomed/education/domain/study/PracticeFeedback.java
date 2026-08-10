package com.sherwinzeng.mementomed.education.domain.study;

public enum PracticeFeedback {
    AGAIN(0, "忘记"),
    HARD(1, "模糊"),
    GOOD(2, "记得"),
    EASY(3, "熟练");

    private final int quality;
    private final String description;

    PracticeFeedback(int quality, String description) {
        this.quality = quality;
        this.description = description;
    }

    public int quality() {
        return quality;
    }

    public String description() {
        return description;
    }

    public boolean recallFailed() {
        return this == AGAIN;
    }

    public boolean confident() {
        return this == GOOD || this == EASY;
    }
}
