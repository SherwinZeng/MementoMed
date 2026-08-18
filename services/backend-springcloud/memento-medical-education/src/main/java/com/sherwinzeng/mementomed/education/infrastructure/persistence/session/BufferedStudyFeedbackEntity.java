package com.sherwinzeng.mementomed.education.infrastructure.persistence.session;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for one immutable response in a feedback audit batch.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_study_feedback_attempt")
public class BufferedStudyFeedbackEntity {
    @TableId(value = "id", type = IdType.ASSIGN_ID) private Long id;
    @TableField("batch_id") private String batchId;
    @TableField("attempt_position") private Integer attemptPosition;
    @TableField("attempt_id") private String attemptId;
    @TableField("item_id") private String itemId;
    @TableField("presentation_number") private Integer presentationNumber;
    @TableField("feedback_code") private String feedbackCode;
    @TableField("response_duration_ms") private Long responseDurationMillis;
    @TableField("hint_used") private Boolean hintUsed;
}
