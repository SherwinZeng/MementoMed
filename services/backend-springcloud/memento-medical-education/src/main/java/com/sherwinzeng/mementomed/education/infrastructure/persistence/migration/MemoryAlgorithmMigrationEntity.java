package com.sherwinzeng.mementomed.education.infrastructure.persistence.migration;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for one memory-algorithm migration state machine.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_memory_algorithm_migration")
public class MemoryAlgorithmMigrationEntity {
    @TableId(value = "migration_id", type = IdType.INPUT) private String migrationId;
    @TableField("learner_id") private Long learnerId;
    @TableField("source_algorithm_code") private String sourceAlgorithmCode;
    @TableField("target_algorithm_code") private String targetAlgorithmCode;
    @TableField("status") private String status;
    @TableField("total_item_count") private Integer totalItemCount;
    @TableField("migrated_item_count") private Integer migratedItemCount;
    @TableField("restored_item_count") private Integer restoredItemCount;
    @TableField("requested_at") private Instant requestedAt;
    @TableField("started_at") private Instant startedAt;
    @TableField("completed_at") private Instant completedAt;
    @TableField("rollback_deadline_at") private Instant rollbackDeadlineAt;
    @TableField("rollback_started_at") private Instant rollbackStartedAt;
    @TableField("rolled_back_at") private Instant rolledBackAt;
    @TableField("failed_at") private Instant failedAt;
    @TableField("failure_reason") private String failureReason;
}
