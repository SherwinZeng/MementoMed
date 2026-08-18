package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * Persistence entity for one ready canonical medical term audio asset.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_medical_term_audio_asset")
public class MedicalTermAudioAssetEntity {
    @TableId("asset_id")
    private String assetId;

    @TableField("release_id")
    private String releaseId;

    @TableField("task_id")
    private String taskId;

    @TableField("term_id")
    private Long termId;

    @TableField("content_hash")
    private String contentHash;

    @TableField("object_key")
    private String objectKey;

    @TableField("etag")
    private String etag;

    @TableField("checksum")
    private String checksum;

    @TableField("content_length")
    private Long contentLength;

    @TableField("duration_ms")
    private Long durationMs;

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

    @TableField("asset_status")
    private String assetStatus;

    @TableField("created_at")
    private Instant createdAt;
}
