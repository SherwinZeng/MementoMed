package com.sherwinzeng.mementomed.workflow.contract.admin.catalog;

import java.io.Serial;
import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Internal mutation input for one medical department vocabulary boundary.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminMedicalDepartmentMutationCommand implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String departmentCode;
    private String chineseName;
    private String englishName;
    private Integer displayOrder;
    private Boolean enabled;
}
