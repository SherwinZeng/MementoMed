package com.sherwinzeng.mementomed.education.domain.vocabulary;

import java.util.Objects;

import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * Aggregate root for one department-specific learning context of a canonical medical term.
 *
 * <p>{@code termId} is the stable identity used by memory progress, while {@code contextId}
 * identifies the curated workbook row rendered on a card. This separation prevents the same
 * English term from creating independent memory histories when it appears in several departments.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Accessors(fluent = true)
public class MedicalTerm {
    private final Long contextId;
    private final Long termId;
    private String englishTerm;
    private String abbreviation;
    private String chineseTranslation;
    private String chineseDefinition;
    private String medicalSystem;
    private MedicalTermType termType;
    private String differentiation;
    private String clinicalExample;
    private String clinicalExampleTranslation;
    private String keyPoints;
    private String clinicalTip;
    private String sourceReference;
    private String pronunciation;
    private MedicalDepartment department;
    private MedicalTermDifficulty difficulty;
    private boolean compoundTerm;
    private boolean enabled;

    private MedicalTerm(
            Long contextId,
            Long termId,
            String englishTerm,
            String abbreviation,
            String chineseTranslation,
            String chineseDefinition,
            String medicalSystem,
            MedicalTermType termType,
            String differentiation,
            String clinicalExample,
            String clinicalExampleTranslation,
            String keyPoints,
            String clinicalTip,
            String sourceReference,
            String pronunciation,
            MedicalDepartment department,
            MedicalTermDifficulty difficulty,
            boolean compoundTerm,
            boolean enabled
    ) {
        this.contextId = requirePositive(contextId, "contextId");
        this.termId = requirePositive(termId, "termId");
        this.englishTerm = requireNotBlank(englishTerm, "englishTerm");
        this.abbreviation = normalizeOptionalText(abbreviation);
        this.chineseTranslation = requireNotBlank(chineseTranslation, "chineseTranslation");
        this.chineseDefinition = requireNotBlank(chineseDefinition, "chineseDefinition");
        this.medicalSystem = normalizeOptionalText(medicalSystem);
        this.termType = Objects.requireNonNull(termType, "termType must not be null");
        this.differentiation = normalizeOptionalText(differentiation);
        this.clinicalExample = normalizeOptionalText(clinicalExample);
        this.clinicalExampleTranslation = normalizeOptionalText(clinicalExampleTranslation);
        this.keyPoints = normalizeOptionalText(keyPoints);
        this.clinicalTip = normalizeOptionalText(clinicalTip);
        this.sourceReference = normalizeOptionalText(sourceReference);
        this.pronunciation = normalizeOptionalText(pronunciation);
        this.department = Objects.requireNonNull(department, "department must not be null");
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty must not be null");
        this.compoundTerm = compoundTerm;
        this.enabled = enabled;
    }

    /**
     * Rebuilds a complete vocabulary context from persistence.
     */
    public static MedicalTerm rehydrate(
            Long contextId,
            Long termId,
            String englishTerm,
            String abbreviation,
            String chineseTranslation,
            String chineseDefinition,
            String medicalSystem,
            MedicalTermType termType,
            String differentiation,
            String clinicalExample,
            String clinicalExampleTranslation,
            String keyPoints,
            String clinicalTip,
            String sourceReference,
            String pronunciation,
            MedicalDepartment department,
            MedicalTermDifficulty difficulty,
            boolean compoundTerm,
            boolean enabled
    ) {
        return new MedicalTerm(
                contextId,
                termId,
                englishTerm,
                abbreviation,
                chineseTranslation,
                chineseDefinition,
                medicalSystem,
                termType,
                differentiation,
                clinicalExample,
                clinicalExampleTranslation,
                keyPoints,
                clinicalTip,
                sourceReference,
                pronunciation,
                department,
                difficulty,
                compoundTerm,
                enabled
        );
    }

    /**
     * Compatibility factory for tests and administrative creation flows without full context data.
     */
    public static MedicalTerm create(
            Long termId,
            String englishTerm,
            String chineseDefinition,
            String pronunciation,
            String abbreviation,
            MedicalDepartment department,
            MedicalTermDifficulty difficulty,
            String clinicalExample
    ) {
        return create(termId, englishTerm, chineseDefinition, null, pronunciation, abbreviation,
                department, difficulty, clinicalExample);
    }

    /**
     * Compatibility factory for tests and administrative creation flows without full context data.
     */
    public static MedicalTerm create(
            Long termId,
            String englishTerm,
            String chineseDefinition,
            String termDescription,
            String pronunciation,
            String abbreviation,
            MedicalDepartment department,
            MedicalTermDifficulty difficulty,
            String clinicalExample
    ) {
        return rehydrate(
                termId,
                termId,
                englishTerm,
                abbreviation,
                chineseDefinition,
                chineseDefinition,
                null,
                MedicalTermType.DISEASE,
                termDescription,
                clinicalExample,
                null,
                null,
                null,
                null,
                pronunciation,
                department,
                difficulty,
                false,
                true
        );
    }

    public static MedicalTerm createCompound(
            Long termId,
            String englishTerm,
            String chineseDefinition,
            String pronunciation,
            String abbreviation,
            MedicalDepartment department,
            MedicalTermDifficulty difficulty,
            String clinicalExample
    ) {
        return createCompound(termId, englishTerm, chineseDefinition, null, pronunciation,
                abbreviation, department, difficulty, clinicalExample);
    }

    public static MedicalTerm createCompound(
            Long termId,
            String englishTerm,
            String chineseDefinition,
            String termDescription,
            String pronunciation,
            String abbreviation,
            MedicalDepartment department,
            MedicalTermDifficulty difficulty,
            String clinicalExample
    ) {
        MedicalTerm term = create(termId, englishTerm, chineseDefinition, termDescription,
                pronunciation, abbreviation, department, difficulty, clinicalExample);
        term.compoundTerm = true;
        return term;
    }

    /**
     * Compatibility rehydration for existing adapters and focused domain tests.
     */
    public static MedicalTerm rehydrate(
            Long termId,
            String englishTerm,
            String chineseDefinition,
            String termDescription,
            String pronunciation,
            String abbreviation,
            MedicalDepartment department,
            MedicalTermDifficulty difficulty,
            boolean compoundTerm,
            String clinicalExample,
            boolean enabled
    ) {
        MedicalTerm term = create(termId, englishTerm, chineseDefinition, termDescription,
                pronunciation, abbreviation, department, difficulty, clinicalExample);
        term.compoundTerm = compoundTerm;
        term.enabled = enabled;
        return term;
    }

    public Long studyItemId() {
        return termId;
    }

    public StudyItemType studyItemType() {
        return StudyItemType.VOCABULARY_CARD;
    }

    /**
     * Legacy accessor retained while clients migrate to the explicit differentiation field.
     */
    public String termDescription() {
        return differentiation;
    }

    public void reviseLearningContent(String chineseDefinition, String clinicalExample) {
        this.chineseDefinition = requireNotBlank(chineseDefinition, "chineseDefinition");
        this.clinicalExample = normalizeOptionalText(clinicalExample);
    }

    public void reviseLearningContent(String chineseDefinition, String termDescription, String clinicalExample) {
        reviseLearningContent(
                chineseDefinition,
                termDescription,
                clinicalExample,
                clinicalExampleTranslation
        );
    }

    /**
     * Revises department-specific explanatory content for a medical vocabulary context.
     */
    public void reviseLearningContent(
            String chineseDefinition,
            String termDescription,
            String clinicalExample,
            String clinicalExampleTranslation
    ) {
        this.chineseDefinition = requireNotBlank(chineseDefinition, "chineseDefinition");
        this.differentiation = normalizeOptionalText(termDescription);
        this.clinicalExample = normalizeOptionalText(clinicalExample);
        this.clinicalExampleTranslation = normalizeOptionalText(clinicalExampleTranslation);
    }

    public void updatePronunciation(String pronunciation) {
        this.pronunciation = normalizeOptionalText(pronunciation);
    }

    public void updateAbbreviation(String abbreviation) {
        this.abbreviation = normalizeOptionalText(abbreviation);
    }

    public void moveToDepartment(MedicalDepartment department) {
        this.department = Objects.requireNonNull(department, "department must not be null");
    }

    public void adjustDifficulty(MedicalTermDifficulty difficulty) {
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty must not be null");
    }

    public void enable() {
        this.enabled = true;
    }

    public void disable() {
        this.enabled = false;
    }

    private static Long requirePositive(Long value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
        return value;
    }

    private static String requireNotBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String normalizedValue = value.strip();
        if (normalizedValue.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return normalizedValue;
    }

    private static String normalizeOptionalText(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
