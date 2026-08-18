package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import java.time.Instant;
import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper with bounded batch insertion for speech tasks.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface SpeechGenerationTaskMapper extends BaseMapper<SpeechGenerationTaskEntity> {
    @Select("SELECT * FROM edu_speech_generation_task WHERE task_id = #{taskId} FOR UPDATE")
    SpeechGenerationTaskEntity selectByIdForUpdate(@Param("taskId") String taskId);

    @Update("""
            UPDATE edu_speech_generation_task
            SET task_status = 'CANCELLED',
                completed_at = #{cancelledAt},
                updated_at = #{cancelledAt}
            WHERE release_id = #{releaseId}
              AND task_status IN ('PENDING', 'DISPATCHED')
            """)
    int cancelIncompleteByReleaseId(
            @Param("releaseId") String releaseId,
            @Param("cancelledAt") Instant cancelledAt
    );

    @Insert("""
            <script>
            INSERT INTO edu_speech_generation_task (
                task_id, release_id, term_id, speech_text, content_hash, object_key,
                task_status, failure_code, failure_message, provider_request_id,
                dispatched_at, completed_at, created_at, updated_at
            ) VALUES
            <foreach collection="list" item="item" separator=",">
                (
                    #{item.taskId}, #{item.releaseId}, #{item.termId}, #{item.speechText},
                    #{item.contentHash}, #{item.objectKey}, #{item.taskStatus},
                    #{item.failureCode}, #{item.failureMessage}, #{item.providerRequestId},
                    #{item.dispatchedAt}, #{item.completedAt}, #{item.createdAt}, #{item.updatedAt}
                )
            </foreach>
            </script>
            """)
    int insertBatch(List<SpeechGenerationTaskEntity> entities);
}
