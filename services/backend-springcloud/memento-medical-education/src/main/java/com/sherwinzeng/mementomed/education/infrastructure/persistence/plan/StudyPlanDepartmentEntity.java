package com.sherwinzeng.mementomed.education.infrastructure.persistence.plan;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for one department preference in a learner study plan.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_learner_plan_department")
public class StudyPlanDepartmentEntity {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("learner_id")
    private Long learnerId;

    @TableField("department_code")
    private String departmentCode;

    @TableField("preference_weight")
    private BigDecimal preferenceWeight;

    @TableField("primary_department")
    private Boolean primaryDepartment;
}
