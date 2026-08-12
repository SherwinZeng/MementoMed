package com.sherwinzeng.mementomed.education.domain.vocabulary;

import java.util.Objects;

import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * Aggregate root representing one medical English vocabulary term.
 *
 * <p>The aggregate owns medical classification and learning metadata for a term. It does not own
 * learner memory state; after a learner practices this term, progress is tracked through
 * {@code LearnerStudyProgress} using {@link #studyItemId()} and {@link #studyItemType()}.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
@Getter
@Accessors(fluent = true)
public class MedicalTerm {
    private final Long termId;
    private String englishTerm;
    private String chineseDefinition;
    private String termDescription;
    private String pronunciation;
    private String abbreviation;
    private MedicalDepartment department;
    private MedicalTermDifficulty difficulty;
    private boolean compoundTerm;
    private String clinicalExample;
    private boolean enabled;

    private MedicalTerm(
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
        this.termId = requirePositive(termId, "termId");
        this.englishTerm = requireNotBlank(englishTerm, "englishTerm");
        this.chineseDefinition = requireNotBlank(chineseDefinition, "chineseDefinition");
        this.termDescription = normalizeOptionalText(termDescription);
        this.pronunciation = normalizeOptionalText(pronunciation);
        this.abbreviation = normalizeOptionalText(abbreviation);
        this.department = Objects.requireNonNull(department, "department must not be null");
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty must not be null");
        this.compoundTerm = compoundTerm;
        this.clinicalExample = normalizeOptionalText(clinicalExample);
        this.enabled = enabled;
    }

    /**
     * Creates an enabled medical English term for vocabulary learning.
     *
     * @param termId vocabulary term identifier
     * @param englishTerm English medical term
     * @param chineseDefinition Chinese definition used by learners
     * @param pronunciation pronunciation or phonetic transcription
     * @param abbreviation common clinical abbreviation or short form
     * @param department medical department classification
     * @param difficulty curriculum difficulty
     * @param clinicalExample clinical usage example
     * @return enabled medical term aggregate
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
        return create(
                termId,
                englishTerm,
                chineseDefinition,
                null,
                pronunciation,
                abbreviation,
                department,
                difficulty,
                clinicalExample
        );
    }

    /**
     * Creates an enabled medical English term for vocabulary learning.
     *
     * @param termId vocabulary term identifier
     * @param englishTerm English medical term
     * @param chineseDefinition Chinese definition used by learners
     * @param termDescription learner-facing explanation of the term
     * @param pronunciation pronunciation or phonetic transcription
     * @param abbreviation common clinical abbreviation or short form
     * @param department medical department classification
     * @param difficulty curriculum difficulty
     * @param clinicalExample clinical usage example
     * @return enabled medical term aggregate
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
        return new MedicalTerm(
                termId,
                englishTerm,
                chineseDefinition,
                termDescription,
                pronunciation,
                abbreviation,
                department,
                difficulty,
                false,
                clinicalExample,
                true
        );
    }

    /**
     * Creates an enabled compound medical English term for vocabulary learning.
     *
     * @param termId vocabulary term identifier
     * @param englishTerm English medical term
     * @param chineseDefinition Chinese definition used by learners
     * @param pronunciation pronunciation or phonetic transcription
     * @param abbreviation common clinical abbreviation or short form
     * @param department medical department classification
     * @param difficulty curriculum difficulty
     * @param clinicalExample clinical usage example
     * @return enabled compound medical term aggregate
     */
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
        return createCompound(
                termId,
                englishTerm,
                chineseDefinition,
                null,
                pronunciation,
                abbreviation,
                department,
                difficulty,
                clinicalExample
        );
    }

    /**
     * Creates an enabled compound medical English term for vocabulary learning.
     *
     * @param termId vocabulary term identifier
     * @param englishTerm English medical term
     * @param chineseDefinition Chinese definition used by learners
     * @param termDescription learner-facing explanation of the term
     * @param pronunciation pronunciation or phonetic transcription
     * @param abbreviation common clinical abbreviation or short form
     * @param department medical department classification
     * @param difficulty curriculum difficulty
     * @param clinicalExample clinical usage example
     * @return enabled compound medical term aggregate
     */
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
        return new MedicalTerm(
                termId,
                englishTerm,
                chineseDefinition,
                termDescription,
                pronunciation,
                abbreviation,
                department,
                difficulty,
                true,
                clinicalExample,
                true
        );
    }

    /**
     * Rebuilds a medical term aggregate from persistence.
     *
     * @param termId vocabulary term identifier
     * @param englishTerm English medical term
     * @param chineseDefinition Chinese definition used by learners
     * @param termDescription learner-facing explanation of the term
     * @param pronunciation pronunciation or phonetic transcription
     * @param abbreviation common clinical abbreviation or short form
     * @param department medical department classification
     * @param difficulty curriculum difficulty
     * @param compoundTerm whether the term is a compound medical expression
     * @param clinicalExample clinical usage example
     * @param enabled whether the term can be practiced by learners
     * @return rehydrated medical term aggregate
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
        return new MedicalTerm(
                termId,
                englishTerm,
                chineseDefinition,
                termDescription,
                pronunciation,
                abbreviation,
                department,
                difficulty,
                compoundTerm,
                clinicalExample,
                enabled
        );
    }

    /**
     * Returns the study item identifier used by the shared learning progress model.
     *
     * @return vocabulary term identifier
     */
    public Long studyItemId() {
        return termId;
    }

    /**
     * Returns the shared study item type for this aggregate.
     *
     * @return vocabulary card study item type
     */
    public StudyItemType studyItemType() {
        return StudyItemType.VOCABULARY_CARD;
    }

    /**
     * Revises the learner-facing definition and clinical example of this medical term.
     *
     * @param chineseDefinition Chinese definition used by learners
     * @param clinicalExample clinical usage example
     */
    public void reviseLearningContent(String chineseDefinition, String clinicalExample) {
        this.chineseDefinition = requireNotBlank(chineseDefinition, "chineseDefinition");
        this.clinicalExample = normalizeOptionalText(clinicalExample);
    }

    /**
     * Revises all learner-facing learning content of this medical term.
     *
     * @param chineseDefinition Chinese definition used by learners
     * @param termDescription learner-facing explanation of the term
     * @param clinicalExample clinical usage example
     */
    public void reviseLearningContent(
            String chineseDefinition,
            String termDescription,
            String clinicalExample
    ) {
        this.chineseDefinition = requireNotBlank(chineseDefinition, "chineseDefinition");
        this.termDescription = normalizeOptionalText(termDescription);
        this.clinicalExample = normalizeOptionalText(clinicalExample);
    }

    /**
     * Updates pronunciation metadata without changing the medical meaning.
     *
     * @param pronunciation pronunciation or phonetic transcription
     */
    public void updatePronunciation(String pronunciation) {
        this.pronunciation = normalizeOptionalText(pronunciation);
    }

    /**
     * Updates the common clinical abbreviation or short form for this term.
     *
     * @param abbreviation clinical abbreviation or short form
     */
    public void updateAbbreviation(String abbreviation) {
        this.abbreviation = normalizeOptionalText(abbreviation);
    }

    /**
     * Moves this term to another medical department when curriculum classification changes.
     *
     * @param department target medical department
     */
    public void moveToDepartment(MedicalDepartment department) {
        this.department = Objects.requireNonNull(department, "department must not be null");
    }

    /**
     * Adjusts the curriculum difficulty for this term.
     *
     * @param difficulty target difficulty level
     */
    public void adjustDifficulty(MedicalTermDifficulty difficulty) {
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty must not be null");
    }

    /**
     * Makes this term available for learner practice.
     */
    public void enable() {
        this.enabled = true;
    }

    /**
     * Removes this term from learner practice without deleting historical progress.
     */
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
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.strip();
    }
}
