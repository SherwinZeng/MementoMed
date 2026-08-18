package com.sherwinzeng.mementomed.workflow.infrastructure.messaging.inbox;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis mapper with duplicate-safe insertion for workflow Inbox messages.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface WorkflowInboxMessageMapper extends BaseMapper<WorkflowInboxMessageEntity> {
    @Insert("""
            INSERT IGNORE INTO workflow_inbox_message (
                event_id, event_type, aggregate_id, message_status, created_at, updated_at
            ) VALUES (
                #{eventId}, #{eventType}, #{aggregateId}, #{messageStatus}, #{createdAt}, #{updatedAt}
            )
            """)
    int insertIgnore(WorkflowInboxMessageEntity entity);
}
