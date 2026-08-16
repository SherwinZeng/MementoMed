package com.sherwinzeng.mementomed.identity.domain.profile;

import java.util.Arrays;

/**
 * Primary medical department selected for personalized Memento Med study content.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum PrimaryMedicalDepartment {
    /** Cardiovascular medicine learning content. */
    CARDIOVASCULAR_MEDICINE("cardiovascular_medicine"),

    /** Neurology learning content. */
    NEUROLOGY("neurology"),

    /** Laboratory medicine learning content. */
    LABORATORY_MEDICINE("laboratory_medicine"),

    /** Medical imaging learning content. */
    MEDICAL_IMAGING("medical_imaging"),

    /** Obstetrics and gynecology learning content. */
    OBSTETRICS_AND_GYNECOLOGY("obstetrics_and_gynecology");

    private final String code;

    PrimaryMedicalDepartment(String code) {
        this.code = code;
    }

    /**
     * Restores a primary medical department from its stable API and persistence code.
     *
     * @param code stable primary medical department code
     * @return matching primary medical department
     */
    public static PrimaryMedicalDepartment fromCode(String code) {
        if (code == null) {
            throw new IllegalArgumentException("Primary medical department is required.");
        }
        return Arrays.stream(values())
                .filter(department -> department.code.equals(code.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported primary medical department code."));
    }

    /**
     * Returns the stable API and persistence code.
     *
     * @return primary medical department code
     */
    public String code() {
        return code;
    }
}
