package com.sherwinzeng.mementomed.workflow.domain.catalog;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Validated medical department taxonomy entry owning a curated clinical vocabulary.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record MedicalDepartmentDefinition(
        String departmentCode,
        String chineseName,
        String englishName,
        int displayOrder,
        boolean enabled
) {
    private static final Pattern CODE_PATTERN = Pattern.compile("[a-z0-9]+(?:_[a-z0-9]+)*");

    public MedicalDepartmentDefinition {
        departmentCode = requireText(departmentCode, 64, "departmentCode").toLowerCase();
        chineseName = requireText(chineseName, 64, "chineseName");
        englishName = requireText(englishName, 128, "englishName");
        if (!CODE_PATTERN.matcher(departmentCode).matches()) {
            throw new IllegalArgumentException("departmentCode must use lowercase letters, digits, and underscores");
        }
        if (displayOrder <= 0) {
            throw new IllegalArgumentException("displayOrder must be positive");
        }
    }

    private static String requireText(String value, int maximumLength, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String normalized = value.strip().replaceAll("\\s+", " ");
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        if (normalized.length() > maximumLength) {
            throw new IllegalArgumentException(fieldName + " must not exceed " + maximumLength + " characters");
        }
        return normalized;
    }
}
