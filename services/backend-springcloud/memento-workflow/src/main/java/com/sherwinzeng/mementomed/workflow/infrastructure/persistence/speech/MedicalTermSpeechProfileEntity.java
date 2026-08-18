package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * Persistence entity for one canonical medical term speech-text correction.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("edu_medical_term_speech_profile")
public class MedicalTermSpeechProfileEntity {
    @TableId("term_id")
    private Long termId;

    @TableField("speech_text")
    private String speechText;

    @TableField("profile_source")
    private String profileSource;

    @TableField("revision")
    private Long revision;

    @TableField("created_at")
    private Instant createdAt;

    @TableField("updated_at")
    private Instant updatedAt;
}
