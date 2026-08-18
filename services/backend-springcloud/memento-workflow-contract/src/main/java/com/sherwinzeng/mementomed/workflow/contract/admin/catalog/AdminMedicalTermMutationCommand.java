package com.sherwinzeng.mementomed.workflow.contract.admin.catalog;

import java.io.Serial;
import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Internal mutation input for one globally deduplicated canonical medical term.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminMedicalTermMutationCommand implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String englishTerm;
    private String speechText;
    private Boolean enabled;
}
