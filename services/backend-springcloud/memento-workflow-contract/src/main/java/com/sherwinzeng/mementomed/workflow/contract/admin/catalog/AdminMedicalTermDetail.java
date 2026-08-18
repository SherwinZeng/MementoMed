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
 * Complete administration read model for a canonical medical term and its clinical contexts.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminMedicalTermDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long termId;
    private String englishTerm;
    private String normalizedEnglish;
    private Boolean enabled;
    private Boolean deleted;
    private String speechText;
    private String speechProfileSource;
    private Long speechProfileRevision;
    private LocalDateTime speechProfileCreatedAt;
    private LocalDateTime speechProfileUpdatedAt;
    private Integer contextCount;
    private Integer departmentCount;
    private List<String> departmentCodes = new ArrayList<>();
    private List<AdminMedicalTermContextDetail> contexts = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
