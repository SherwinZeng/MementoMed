package com.sherwinzeng.mementomed.workflow.infrastructure.messaging.outbox;

import java.time.Instant;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis mapper providing atomic Outbox claim and recovery transitions.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface WorkflowOutboxEventMapper extends BaseMapper<WorkflowOutboxEventEntity> {
    @Update("""
            UPDATE workflow_outbox_event
            SET event_status = 'PUBLISHING',
                attempt_count = attempt_count + 1,
                version = version + 1,
                updated_at = #{now}
            WHERE id = #{id}
              AND version = #{version}
              AND event_status IN ('PENDING', 'FAILED')
              AND next_attempt_at <= #{now}
            """)
    int claim(@Param("id") Long id, @Param("version") Integer version, @Param("now") Instant now);

    @Update("""
            UPDATE workflow_outbox_event
            SET event_status = 'FAILED',
                next_attempt_at = #{now},
                last_error = 'Recovered stale outbox publication claim',
                version = version + 1,
                updated_at = #{now}
            WHERE event_status = 'PUBLISHING'
              AND updated_at < #{staleBefore}
            """)
    int recoverStaleClaims(@Param("staleBefore") Instant staleBefore, @Param("now") Instant now);

    @Update("""
            UPDATE workflow_outbox_event outbox_event
            INNER JOIN edu_speech_generation_task generation_task
                ON generation_task.task_id = outbox_event.aggregate_id
            SET outbox_event.event_status = 'CANCELLED',
                outbox_event.last_error = 'Speech release cancelled before publication completed',
                outbox_event.version = outbox_event.version + 1,
                outbox_event.updated_at = #{cancelledAt}
            WHERE generation_task.release_id = #{releaseId}
              AND outbox_event.aggregate_type = 'SpeechGenerationTask'
              AND outbox_event.event_status IN ('PENDING', 'FAILED', 'PUBLISHING')
            """)
    int cancelPendingGenerationEvents(
            @Param("releaseId") String releaseId,
            @Param("cancelledAt") Instant cancelledAt
    );
}
