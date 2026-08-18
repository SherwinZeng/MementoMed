package com.sherwinzeng.mementomed.education.infrastructure.persistence.plan;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for a learner's long-term study plan.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_learner_study_plan")
public class LearnerStudyPlanEntity {
    @TableId(value = "learner_id", type = IdType.INPUT)
    private Long learnerId;

    @TableField("memory_algorithm_code")
    private String memoryAlgorithmCode;

    @TableField("daily_new_word_target")
    private Integer dailyNewWordTarget;

    @TableField("time_zone")
    private String timeZone;

    @TableField("plan_version")
    private Long planVersion;

    @TableField("created_at")
    private Instant createdAt;

    @TableField("updated_at")
    private Instant updatedAt;
}
