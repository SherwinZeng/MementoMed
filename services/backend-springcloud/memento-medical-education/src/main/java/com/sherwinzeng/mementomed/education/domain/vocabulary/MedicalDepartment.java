package com.sherwinzeng.mementomed.education.domain.vocabulary;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Medical department taxonomy used by medical English vocabulary learning.
 *
 * <p>The enum starts with the first five departments selected for Memento Med vocabulary training
 * and can be extended as the curriculum grows. Display names are resolved through backend i18n
 * message keys instead of being hard-coded in the domain model.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
public enum MedicalDepartment {
    /**
     * Cardiovascular medicine terms, such as myocardial infarction and arrhythmia.
     */
    CARDIOVASCULAR_MEDICINE(
            "cardiovascular_medicine",
            "medical.department.cardiovascular-medicine"
    ),

    /**
     * Neurology terms, such as seizure, stroke, and cranial nerve examination.
     */
    NEUROLOGY("neurology", "medical.department.neurology"),

    /**
     * Laboratory medicine terms for clinical tests, biomarkers, and specimens.
     */
    LABORATORY_MEDICINE("laboratory_medicine", "medical.department.laboratory-medicine"),

    /**
     * Medical imaging terms for radiology, ultrasound, CT, MRI, and image findings.
     */
    MEDICAL_IMAGING("medical_imaging", "medical.department.medical-imaging"),

    /**
     * Obstetrics and gynecology terms for pregnancy, delivery, and reproductive health.
     */
    OBSTETRICS_AND_GYNECOLOGY(
            "obstetrics_and_gynecology",
            "medical.department.obstetrics-and-gynecology"
    );

    private static final Map<String, MedicalDepartment> CODE_INDEX = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(MedicalDepartment::code, Function.identity()));

    private final String code;
    private final String messageKey;

    MedicalDepartment(String code, String messageKey) {
        this.code = code;
        this.messageKey = messageKey;
    }

    /**
     * Restores a medical department from persistence or API input.
     *
     * @param code stable medical department code
     * @return matching medical department
     * @throws IllegalArgumentException when the code is unknown
     */
    public static MedicalDepartment fromCode(String code) {
        MedicalDepartment department = CODE_INDEX.get(code);
        if (department == null) {
            throw new IllegalArgumentException("Unsupported medical department code: " + code);
        }
        return department;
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
