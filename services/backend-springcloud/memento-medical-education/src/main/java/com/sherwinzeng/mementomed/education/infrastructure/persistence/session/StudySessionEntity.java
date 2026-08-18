package com.sherwinzeng.mementomed.education.infrastructure.persistence.session;

import java.time.Instant;
import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for one daily learner study session.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_study_session")
public class StudySessionEntity {
    @TableId(value = "session_id", type = IdType.INPUT)
    private String sessionId;
    @TableField("learner_id") private Long learnerId;
    @TableField("study_date") private LocalDate studyDate;
    @TableField("plan_version") private Long planVersion;
    @TableField("session_sequence") private Integer sessionSequence;
    @TableField("session_version") private Long sessionVersion;
    @TableField("status") private String status;
    @TableField("daily_new_word_target") private Integer dailyNewWordTarget;
    @TableField("due_review_count") private Integer dueReviewCount;
    @TableField("review_item_count") private Integer reviewItemCount;
    @TableField("new_item_count") private Integer newItemCount;
    @TableField("created_at") private Instant createdAt;
    @TableField("updated_at") private Instant updatedAt;
    @TableField("completed_at") private Instant completedAt;
}
