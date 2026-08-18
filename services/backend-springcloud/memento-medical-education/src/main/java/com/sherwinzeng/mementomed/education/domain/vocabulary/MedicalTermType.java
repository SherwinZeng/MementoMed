package com.sherwinzeng.mementomed.education.domain.vocabulary;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Clinical content type of a medical vocabulary context.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public enum MedicalTermType {
    DISEASE("disease", "疾病"),
    SIGN_SYMPTOM("sign_symptom", "症状体征"),
    LABORATORY_TEST("laboratory_test", "检验指标"),
    PROCEDURE("procedure", "手术操作"),
    MEDICATION("medication", "药物"),
    IMAGING_FINDING("imaging_finding", "影像描述"),
    DEVICE("device", "器械"),
    PATHOLOGY_FINDING("pathology_finding", "病理描述"),
    STATISTICS("statistics", "统计术语");

    private static final Map<String, MedicalTermType> CODE_INDEX = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(MedicalTermType::code, Function.identity()));

    private final String code;
    private final String displayName;

    MedicalTermType(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public static MedicalTermType fromCode(String code) {
        MedicalTermType type = CODE_INDEX.get(code);
        if (type == null) {
            throw new IllegalArgumentException("Unsupported medical term type code: " + code);
        }
        return type;
    }

    public String code() {
        return code;
    }

    public String displayName() {
        return displayName;
    }
}
