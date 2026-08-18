package com.sherwinzeng.mementomed.education.infrastructure.persistence.migration;

import java.math.BigDecimal;
import java.time.Instant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity containing one complete pre-migration progress snapshot.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_memory_migration_snapshot")
public class MemoryMigrationSnapshotEntity {
    @TableId(value = "snapshot_id", type = IdType.INPUT) private String snapshotId;
    @TableField("migration_id") private String migrationId;
    @TableField("item_sequence") private Integer itemSequence;
    @TableField("learner_id") private Long learnerId;
    @TableField("study_item_id") private Long studyItemId;
    @TableField("study_item_type") private String studyItemType;
    @TableField("memory_algorithm_code") private String memoryAlgorithmCode;
    @TableField("progress_status") private String progressStatus;
    @TableField("next_review_at") private Instant nextReviewAt;
    @TableField("last_practiced_at") private Instant lastPracticedAt;
    @TableField("practice_count") private Integer practiceCount;
    @TableField("lapse_count") private Integer lapseCount;
    @TableField("mastery_level") private BigDecimal masteryLevel;
    @TableField("memory_strength") private BigDecimal memoryStrength;
    @TableField("algorithm_state_json") private String algorithmStateJson;
}
