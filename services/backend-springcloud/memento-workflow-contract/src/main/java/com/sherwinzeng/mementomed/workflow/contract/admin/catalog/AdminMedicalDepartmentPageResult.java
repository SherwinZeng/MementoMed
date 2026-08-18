package com.sherwinzeng.mementomed.workflow.contract.admin.catalog;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Internal paginated result for medical department administration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminMedicalDepartmentPageResult implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private List<AdminMedicalDepartmentSummary> items = new ArrayList<>();
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
}
