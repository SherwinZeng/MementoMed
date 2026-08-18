package com.sherwinzeng.mementomed.education.domain.vocabulary;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Stable medical department taxonomy used by vocabulary plans and sampling.
 *
 * <p>Codes are persisted and therefore must never be renamed in place. Chinese display names are
 * localized through message keys, while {@link #englishName()} retains the curated workbook value
 * required by vocabulary cards.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum MedicalDepartment {
    CARDIOVASCULAR_MEDICINE("cardiovascular_medicine", "medical.department.cardiovascular-medicine", "Cardiology"),
    RESPIRATORY_CRITICAL_CARE("respiratory_critical_care", "medical.department.respiratory-critical-care", "Respiratory & Critical Care"),
    GASTROENTEROLOGY("gastroenterology", "medical.department.gastroenterology", "Gastroenterology"),
    NEPHROLOGY("nephrology", "medical.department.nephrology", "Nephrology"),
    HEMATOLOGY("hematology", "medical.department.hematology", "Hematology"),
    ENDOCRINOLOGY("endocrinology", "medical.department.endocrinology", "Endocrinology"),
    RHEUMATOLOGY("rheumatology", "medical.department.rheumatology", "Rheumatology"),
    INFECTIOUS_DISEASES("infectious_diseases", "medical.department.infectious-diseases", "Infectious Diseases"),
    NEUROLOGY("neurology", "medical.department.neurology", "Neurology"),
    ONCOLOGY("oncology", "medical.department.oncology", "Oncology"),
    GENERAL_SURGERY("general_surgery", "medical.department.general-surgery", "General Surgery"),
    ORTHOPEDICS("orthopedics", "medical.department.orthopedics", "Orthopedics"),
    UROLOGY("urology", "medical.department.urology", "Urology"),
    THORACIC_SURGERY("thoracic_surgery", "medical.department.thoracic-surgery", "Thoracic Surgery"),
    CARDIOTHORACIC_SURGERY("cardiothoracic_surgery", "medical.department.cardiothoracic-surgery", "Cardiothoracic Surgery"),
    NEUROSURGERY("neurosurgery", "medical.department.neurosurgery", "Neurosurgery"),
    BURNS_PLASTIC_SURGERY("burns_plastic_surgery", "medical.department.burns-plastic-surgery", "Burns & Plastic Surgery"),
    OBSTETRICS_AND_GYNECOLOGY("obstetrics_and_gynecology", "medical.department.obstetrics-and-gynecology", "Obstetrics and Gynecology"),
    PEDIATRICS("pediatrics", "medical.department.pediatrics", "Pediatrics"),
    EMERGENCY_MEDICINE("emergency_medicine", "medical.department.emergency-medicine", "Emergency Medicine"),
    CRITICAL_CARE_MEDICINE("critical_care_medicine", "medical.department.critical-care-medicine", "Critical Care Medicine"),
    ANESTHESIOLOGY("anesthesiology", "medical.department.anesthesiology", "Anesthesiology"),
    DERMATOLOGY("dermatology", "medical.department.dermatology", "Dermatology"),
    OPHTHALMOLOGY("ophthalmology", "medical.department.ophthalmology", "Ophthalmology"),
    OTORHINOLARYNGOLOGY("otorhinolaryngology", "medical.department.otorhinolaryngology", "Otorhinolaryngology (ENT)"),
    PSYCHIATRY("psychiatry", "medical.department.psychiatry", "Psychiatry"),
    GERIATRICS("geriatrics", "medical.department.geriatrics", "Geriatrics"),
    FAMILY_MEDICINE("family_medicine", "medical.department.family-medicine", "Family Medicine"),
    MEDICAL_IMAGING("medical_imaging", "medical.department.medical-imaging", "Radiology"),
    ULTRASONOGRAPHY("ultrasonography", "medical.department.ultrasonography", "Ultrasonography"),
    LABORATORY_MEDICINE("laboratory_medicine", "medical.department.laboratory-medicine", "Clinical Laboratory"),
    PATHOLOGY("pathology", "medical.department.pathology", "Pathology"),
    NUCLEAR_MEDICINE("nuclear_medicine", "medical.department.nuclear-medicine", "Nuclear Medicine"),
    REHABILITATION_MEDICINE("rehabilitation_medicine", "medical.department.rehabilitation-medicine", "Rehabilitation Medicine");

    private static final Map<String, MedicalDepartment> CODE_INDEX = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(MedicalDepartment::code, Function.identity()));

    private final String code;
    private final String messageKey;
    private final String englishName;

    MedicalDepartment(String code, String messageKey, String englishName) {
        this.code = code;
        this.messageKey = messageKey;
        this.englishName = englishName;
    }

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

    public String messageKey() {
        return messageKey;
    }

    public String englishName() {
        return englishName;
    }
}
