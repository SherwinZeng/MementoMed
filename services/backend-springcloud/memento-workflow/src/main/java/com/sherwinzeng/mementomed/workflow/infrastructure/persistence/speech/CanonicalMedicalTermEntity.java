package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * Read projection of the canonical medical term table used by Workflow deduplication.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_medical_term")
public class CanonicalMedicalTermEntity {
    @TableId("id")
    private Long id;

    @TableField("english_term")
    private String englishTerm;

    @TableField("normalized_english")
    private String normalizedEnglish;

    @TableField("enabled")
    private Boolean enabled;

    @TableField("deleted")
    private Integer deleted;
}
