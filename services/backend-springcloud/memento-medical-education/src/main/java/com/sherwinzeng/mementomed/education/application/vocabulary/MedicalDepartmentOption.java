package com.sherwinzeng.mementomed.education.application.vocabulary;

import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * Department option exposed to App and H5 vocabulary screens.
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 * @param code stable medical department code
 * @param messageKey backend i18n message key for the department name
 * @param displayOrder ordering used by the first medical vocabulary curriculum
 */
public record MedicalDepartmentOption(
        String code,
        String messageKey,
        int displayOrder
) {
    /**
     * Builds an option from a medical department enum.
     *
     * @param department medical department
     * @param displayOrder ordering used by the curriculum
     * @return department option DTO
     */
    public static MedicalDepartmentOption from(MedicalDepartment department, int displayOrder) {
        return new MedicalDepartmentOption(department.code(), department.messageKey(), displayOrder);
    }
}
