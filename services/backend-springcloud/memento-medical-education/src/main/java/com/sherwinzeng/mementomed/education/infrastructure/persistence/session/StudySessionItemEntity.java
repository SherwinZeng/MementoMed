package com.sherwinzeng.mementomed.education.infrastructure.persistence.session;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for one stable item in a learner study session.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_study_session_item")
public class StudySessionItemEntity {
    @TableId(value = "item_id", type = IdType.INPUT)
    private String itemId;
    @TableField("session_id") private String sessionId;
    @TableField("position") private Integer position;
    @TableField("term_id") private Long termId;
    @TableField("context_id") private Long contextId;
    @TableField("department_code") private String departmentCode;
    @TableField("item_source") private String itemSource;
    @TableField("status") private String status;
    @TableField("presentation_count") private Integer presentationCount;
    @TableField("learning_step") private Integer learningStep;
    @TableField("attempt_id") private String attemptId;
    @TableField("feedback_code") private String feedbackCode;
    @TableField("response_duration_ms") private Long responseDurationMillis;
    @TableField("hint_used") private Boolean hintUsed;
    @TableField("last_answered_at") private Instant lastAnsweredAt;
    @TableField("completed_at") private Instant completedAt;
}
