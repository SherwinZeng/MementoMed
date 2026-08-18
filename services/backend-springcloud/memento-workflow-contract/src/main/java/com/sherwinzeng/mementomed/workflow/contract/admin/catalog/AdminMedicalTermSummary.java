package com.sherwinzeng.mementomed.workflow.contract.admin.catalog;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Administration read model for one globally deduplicated canonical medical term.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminMedicalTermSummary implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long termId;
    private String englishTerm;
    private String normalizedEnglish;
    private String speechText;
    private Boolean enabled;
    private Integer contextCount;
    private Integer departmentCount;
    private List<String> departmentCodes = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
