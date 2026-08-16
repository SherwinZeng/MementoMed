package com.sherwinzeng.mementomed.identity.infrastructure.messaging.inbox;

import java.time.Instant;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for identity inbox records.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface IdentityInboxMessageMapper extends BaseMapper<IdentityInboxMessageEntity> {
    /**
     * Inserts the first delivery atomically and ignores a duplicate event identifier.
     *
     * @param entity initial inbox message
     * @return one when inserted, otherwise zero
     */
    @Insert("""
            INSERT IGNORE INTO identity_inbox_message (
                id, event_id, event_type, aggregate_id, message_status,
                attempt_count, created_at, updated_at
            ) VALUES (
                #{id}, #{eventId}, #{eventType}, #{aggregateId}, #{messageStatus},
                #{attemptCount}, #{createdAt}, #{updatedAt}
            )
            """)
    int insertIgnore(IdentityInboxMessageEntity entity);

    /**
     * Claims a retry or stale processing lease and increments its delivery attempt atomically.
     *
     * @param eventId stable event identifier
     * @param now current claim time
     * @param staleBefore oldest live processing lease
     * @return one when claimed, otherwise zero
     */
    @Update("""
            UPDATE identity_inbox_message
            SET message_status = 'PROCESSING',
                attempt_count = attempt_count + 1,
                updated_at = #{now}
            WHERE event_id = #{eventId}
              AND (
                  message_status = 'RETRY_PENDING'
                  OR (message_status = 'PROCESSING' AND updated_at <= #{staleBefore})
              )
            """)
    int claimForProcessing(
            @Param("eventId") String eventId,
            @Param("now") Instant now,
            @Param("staleBefore") Instant staleBefore
    );
}
