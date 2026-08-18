package com.sherwinzeng.mementomed.admin.application.catalog;

/**
 * Administration command for one medical department vocabulary boundary.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record AdminMedicalDepartmentCommand(
        String departmentCode,
        String chineseName,
        String englishName,
        int displayOrder,
        boolean enabled
) {
}
