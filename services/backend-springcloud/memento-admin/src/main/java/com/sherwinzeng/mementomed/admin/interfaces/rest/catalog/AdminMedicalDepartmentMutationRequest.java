package com.sherwinzeng.mementomed.admin.interfaces.rest.catalog;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalDepartmentCommand;

/**
 * Validated REST input for one medical department vocabulary boundary.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record AdminMedicalDepartmentMutationRequest(
        @NotBlank
        @Size(max = 64)
        @Pattern(regexp = "[a-z0-9]+(?:_[a-z0-9]+)*")
        String departmentCode,
        @NotBlank @Size(max = 64) String chineseName,
        @NotBlank @Size(max = 128) String englishName,
        @NotNull @Min(1) Integer displayOrder,
        @NotNull Boolean enabled
) {
    public AdminMedicalDepartmentCommand toCommand() {
        return new AdminMedicalDepartmentCommand(
                departmentCode,
                chineseName,
                englishName,
                displayOrder == null ? 0 : displayOrder,
                Boolean.TRUE.equals(enabled));
    }
}
