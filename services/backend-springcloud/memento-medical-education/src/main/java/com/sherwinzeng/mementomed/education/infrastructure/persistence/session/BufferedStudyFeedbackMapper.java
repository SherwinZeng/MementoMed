package com.sherwinzeng.mementomed.education.infrastructure.persistence.session;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis mapper for immutable buffered study responses.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface BufferedStudyFeedbackMapper extends BaseMapper<BufferedStudyFeedbackEntity> {
    @Insert("""
            <script>
            INSERT INTO edu_study_feedback_attempt (
                id, batch_id, attempt_position, attempt_id, item_id, presentation_number,
                feedback_code, response_duration_ms, hint_used
            ) VALUES
            <foreach collection="attempts" item="attempt" separator=",">
                (#{attempt.id}, #{attempt.batchId}, #{attempt.attemptPosition}, #{attempt.attemptId},
                 #{attempt.itemId}, #{attempt.presentationNumber}, #{attempt.feedbackCode},
                 #{attempt.responseDurationMillis}, #{attempt.hintUsed})
            </foreach>
            </script>
            """)
    int insertBatch(@Param("attempts") List<BufferedStudyFeedbackEntity> attempts);
}
