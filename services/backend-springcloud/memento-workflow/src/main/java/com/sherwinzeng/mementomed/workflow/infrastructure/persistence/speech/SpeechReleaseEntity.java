package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * Persistence entity for a versioned medical vocabulary speech release.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_speech_release")
public class SpeechReleaseEntity {
    @TableId("release_id")
    private String releaseId;

    @TableField("release_version")
    private String releaseVersion;

    @TableField("provider")
    private String provider;

    @TableField("model")
    private String model;

    @TableField("voice")
    private String voice;

    @TableField("audio_format")
    private String audioFormat;

    @TableField("sample_rate")
    private Integer sampleRate;

    @TableField("release_status")
    private String releaseStatus;

    @TableField("total_task_count")
    private Integer totalTaskCount;

    @TableField("succeeded_task_count")
    private Integer succeededTaskCount;

    @TableField("reused_task_count")
    private Integer reusedTaskCount;

    @TableField("failed_task_count")
    private Integer failedTaskCount;

    @TableField("activated_at")
    private Instant activatedAt;

    @TableField("created_at")
    private Instant createdAt;

    @TableField("updated_at")
    private Instant updatedAt;

    @TableField("version")
    private Long version;
}
