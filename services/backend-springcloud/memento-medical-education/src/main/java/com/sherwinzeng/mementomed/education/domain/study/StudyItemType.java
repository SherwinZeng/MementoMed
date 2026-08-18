package com.sherwinzeng.mementomed.education.domain.study;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Type of learning content that can participate in medical education practice and spaced review.
 *
 * <p>The type is intentionally content-agnostic for the learning engine. Vocabulary cards,
 * clinical case questions, drug dosage calculations, and formula cards share the same progress
 * and memory scheduling model, while their medical content details remain in their own bounded
 * contexts.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum StudyItemType {
    /**
     * Medical English vocabulary card, such as a cardiology term with clinical usage examples.
     */
    VOCABULARY_CARD("vocabulary_card", "study.item-type.vocabulary-card", false),

    /**
     * Clinical case question used to train diagnostic reasoning and decision-making.
     */
    CLINICAL_CASE_QUESTION("clinical_case_question", "study.item-type.clinical-case-question", true),

    /**
     * Drug dosage or infusion calculation question, usually requiring numeric and unit validation.
     */
    DRUG_CALCULATION_QUESTION("drug_calculation_question", "study.item-type.drug-calculation-question", true),

    /**
     * Medical formula card, such as renal clearance, BMI, or dose conversion formulas.
     */
    FORMULA_CARD("formula_card", "study.item-type.formula-card", false);

    private static final Map<String, StudyItemType> CODE_INDEX = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(StudyItemType::code, Function.identity()));

    private final String code;
    private final String messageKey;
    private final boolean questionBased;

    StudyItemType(String code, String messageKey, boolean questionBased) {
        this.code = code;
        this.messageKey = messageKey;
        this.questionBased = questionBased;
    }

    /**
     * Restores a study item type from the stable code stored by persistence or exposed by APIs.
     *
     * @param code stable study item type code
     * @return matching study item type
     * @throws IllegalArgumentException when the code is unknown
     */
    public static StudyItemType fromCode(String code) {
        StudyItemType type = CODE_INDEX.get(code);
        if (type == null) {
            throw new IllegalArgumentException("Unsupported study item type code: " + code);
        }
        return type;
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
     * Identifies content that is naturally answered as a question rather than reviewed as a card.
     *
     * @return true for clinical case and drug calculation questions
     */
    public boolean questionBased() {
        return questionBased;
    }
}
