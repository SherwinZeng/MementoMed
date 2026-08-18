package com.sherwinzeng.mementomed.workflow.contract.admin.catalog;

import java.io.Serial;
import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Internal page request for medical department administration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminMedicalDepartmentPageQuery implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int pageNumber;
    private int pageSize;
    private String keyword;
    private Boolean enabled;
}
