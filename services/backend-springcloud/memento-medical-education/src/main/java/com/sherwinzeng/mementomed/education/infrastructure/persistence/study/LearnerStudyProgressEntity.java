package com.sherwinzeng.mementomed.education.infrastructure.persistence.study;

import java.math.BigDecimal;
import java.time.Instant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for persisted learner progress on one medical study item.
 *
 * <p>The entity stores database concerns such as primary key, audit timestamps, and logical delete
 * flag. Domain behavior remains in {@code LearnerStudyProgress}.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_learner_study_progress")
public class LearnerStudyProgressEntity {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("learner_id")
    private Long learnerId;

    @TableField("study_item_id")
    private Long studyItemId;

    @TableField("study_item_type")
    private String studyItemType;

    @TableField("memory_algorithm_code")
    private String memoryAlgorithmCode;

    @TableField("status")
    private String status;

    @TableField("next_review_at")
    private Instant nextReviewAt;

    @TableField("last_practiced_at")
    private Instant lastPracticedAt;

    @TableField("practice_count")
    private Integer practiceCount;

    @TableField("lapse_count")
    private Integer lapseCount;

    @TableField("mastery_level")
    private BigDecimal masteryLevel;

    @TableField("memory_strength")
    private BigDecimal memoryStrength;

    @TableField("algorithm_state_json")
    private String algorithmStateJson;

    @TableLogic(value = "0", delval = "1")
    @TableField("deleted")
    private Integer deleted;

    @TableField("created_at")
    private Instant createdAt;

    @TableField("updated_at")
    private Instant updatedAt;
}
