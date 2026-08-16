package com.sherwinzeng.mementomed.identity.infrastructure.messaging.outbox;

import java.time.Instant;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper with atomic state transitions for identity outbox records.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface IdentityOutboxEventMapper extends BaseMapper<IdentityOutboxEventEntity> {
    /**
     * Atomically claims one ready outbox event for publication.
     */
    @Update("""
            UPDATE identity_outbox_event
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

    /**
     * Recovers publication claims left behind by a terminated service instance.
     */
    @Update("""
            UPDATE identity_outbox_event
            SET event_status = 'FAILED',
                next_attempt_at = #{now},
                last_error = 'Recovered stale outbox publication claim',
                version = version + 1,
                updated_at = #{now}
            WHERE event_status = 'PUBLISHING'
              AND updated_at < #{staleBefore}
            """)
    int recoverStaleClaims(@Param("staleBefore") Instant staleBefore, @Param("now") Instant now);
}
