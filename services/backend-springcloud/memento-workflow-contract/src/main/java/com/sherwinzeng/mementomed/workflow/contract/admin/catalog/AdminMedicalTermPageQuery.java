package com.sherwinzeng.mementomed.workflow.contract.admin.catalog;

import java.io.Serial;
import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Internal page request for canonical medical term administration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminMedicalTermPageQuery implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int pageNumber;
    private int pageSize;
    private String keyword;
    private String departmentCode;
    private Boolean enabled;
}
