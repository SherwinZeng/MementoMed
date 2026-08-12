package com.sherwinzeng.mementomed.education.infrastructure.persistence.vocabulary;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for persisted medical English vocabulary terms.
 *
 * <p>The entity owns relational storage fields and audit metadata. Medical vocabulary behavior
 * remains in the domain aggregate.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_medical_term")
public class MedicalTermEntity {
    @TableId("id")
    private Long id;

    @TableField("english_term")
    private String englishTerm;

    @TableField("chinese_definition")
    private String chineseDefinition;

    @TableField("term_description")
    private String termDescription;

    @TableField("pronunciation")
    private String pronunciation;

    @TableField("abbreviation")
    private String abbreviation;

    @TableField("department_code")
    private String departmentCode;

    @TableField("difficulty_code")
    private String difficultyCode;

    @TableField("compound_term")
    private Boolean compoundTerm;

    @TableField("clinical_example")
    private String clinicalExample;

    @TableField("enabled")
    private Boolean enabled;

    @TableLogic(value = "0", delval = "1")
    @TableField("deleted")
    private Integer deleted;

    @TableField("created_at")
    private Instant createdAt;

    @TableField("updated_at")
    private Instant updatedAt;
}
