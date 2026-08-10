package com.sherwinzeng.mementomed.education.domain.study;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum StudyItemType {
    VOCABULARY_CARD("vocabulary_card", "医学英语词卡", false),
    CLINICAL_CASE_QUESTION("clinical_case_question", "临床病例题", true),
    DRUG_CALCULATION_QUESTION("drug_calculation_question", "药物计算题", true),
    FORMULA_CARD("formula_card", "医学公式卡", false);

    private static final Map<String, StudyItemType> CODE_INDEX = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(StudyItemType::code, Function.identity()));

    private final String code;
    private final String description;
    private final boolean questionBased;

    StudyItemType(String code, String description, boolean questionBased) {
        this.code = code;
        this.description = description;
        this.questionBased = questionBased;
    }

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

    public String description() {
        return description;
    }

    public boolean questionBased() {
        return questionBased;
    }
}
