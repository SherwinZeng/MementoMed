package com.sherwinzeng.mementomed.workflow.contract.admin.catalog;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Administration read model for one curated medical department.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminMedicalDepartmentSummary implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String departmentCode;
    private String chineseName;
    private String englishName;
    private Integer displayOrder;
    private Boolean enabled;
    private Integer canonicalTermCount;
    private Integer contextCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
