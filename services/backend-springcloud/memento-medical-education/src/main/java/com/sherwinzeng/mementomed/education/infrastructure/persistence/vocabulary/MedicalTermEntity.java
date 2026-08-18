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
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_medical_term_context")
public class MedicalTermEntity {
    @TableId("context_id")
    private Long id;

    @TableField("term_id")
    private Long termId;

    @TableField("english_term")
    private String englishTerm;

    @TableField("chinese_definition")
    private String chineseDefinition;

    @TableField("chinese_translation")
    private String chineseTranslation;

    @TableField("abbreviation")
    private String abbreviation;

    @TableField("medical_system")
    private String medicalSystem;

    @TableField("term_type_code")
    private String termTypeCode;

    @TableField("differentiation")
    private String differentiation;

    @TableField(exist = false)
    private String termDescription;

    @TableField("clinical_example")
    private String clinicalExample;

    @TableField("clinical_example_translation")
    private String clinicalExampleTranslation;

    @TableField("key_points")
    private String keyPoints;

    @TableField("clinical_tip")
    private String clinicalTip;

    @TableField("source_reference")
    private String sourceReference;

    @TableField("pronunciation")
    private String pronunciation;

    @TableField("department_code")
    private String departmentCode;

    @TableField("difficulty_code")
    private String difficultyCode;

    @TableField("compound_term")
    private Boolean compoundTerm;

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
