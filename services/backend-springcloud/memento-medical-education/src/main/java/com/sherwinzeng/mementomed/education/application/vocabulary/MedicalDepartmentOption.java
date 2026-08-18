package com.sherwinzeng.mementomed.education.application.vocabulary;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * Department option exposed to App and H5 vocabulary screens.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param code stable medical department code
 * @param messageKey backend i18n message key for the department name
 * @param displayName localized department name resolved by the backend
 * @param englishName curated English department name
 * @param displayOrder ordering used by the first medical vocabulary curriculum
 */
public record MedicalDepartmentOption(
        String code,
        String messageKey,
        String displayName,
        String englishName,
        int displayOrder
) {
    /**
     * Builds an option from a medical department enum.
     *
     * @param department medical department
     * @param messageLocalizer backend message localizer
     * @param displayOrder ordering used by the curriculum
     * @return department option DTO
     */
    public static MedicalDepartmentOption from(
            MedicalDepartment department,
            MessageLocalizer messageLocalizer,
            int displayOrder
    ) {
        return new MedicalDepartmentOption(
                department.code(),
                department.messageKey(),
                messageLocalizer.resolve(department.messageKey()),
                department.englishName(),
                displayOrder
        );
    }
}
