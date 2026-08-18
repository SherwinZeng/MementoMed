package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for canonical term speech-text profiles.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface MedicalTermSpeechProfileMapper extends BaseMapper<MedicalTermSpeechProfileEntity> {
    @Insert("""
            INSERT INTO edu_medical_term_speech_profile (
                term_id, speech_text, profile_source, revision, created_at, updated_at
            ) VALUES (
                #{termId}, #{speechText}, #{profileSource}, #{revision}, #{createdAt}, #{updatedAt}
            )
            ON DUPLICATE KEY UPDATE
                speech_text = VALUES(speech_text),
                profile_source = VALUES(profile_source),
                revision = VALUES(revision),
                updated_at = VALUES(updated_at)
            """)
    int upsert(MedicalTermSpeechProfileEntity entity);
}
