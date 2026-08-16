package com.sherwinzeng.mementomed.identity.domain.profile;

import java.util.Arrays;

/**
 * Medical learner stage used to tailor Memento Med study guidance.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum ClinicalTrainingStage {
    /** Undergraduate or postgraduate learner before clinical clerkship. */
    MEDICAL_STUDENT("medical_student"),

    /** Medical learner completing supervised clinical clerkship. */
    CLINICAL_INTERN("clinical_intern"),

    /** Physician completing standardized residency training. */
    RESIDENT_PHYSICIAN("resident_physician"),

    /** Clinician using Memento Med for continuing professional learning. */
    PRACTICING_CLINICIAN("practicing_clinician");

    private final String code;

    ClinicalTrainingStage(String code) {
        this.code = code;
    }

    /**
     * Restores a clinical training stage from its stable API and persistence code.
     *
     * @param code stable clinical training stage code
     * @return matching clinical training stage
     */
    public static ClinicalTrainingStage fromCode(String code) {
        if (code == null) {
            throw new IllegalArgumentException("Clinical training stage is required.");
        }
        return Arrays.stream(values())
                .filter(stage -> stage.code.equals(code.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported clinical training stage code."));
    }

    /**
     * Returns the stable API and persistence code.
     *
     * @return clinical training stage code
     */
    public String code() {
        return code;
    }
}
