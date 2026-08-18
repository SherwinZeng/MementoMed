package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper with bounded batch insertion for immutable speech assets.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface MedicalTermAudioAssetMapper extends BaseMapper<MedicalTermAudioAssetEntity> {
    @Insert("""
            <script>
            INSERT INTO edu_medical_term_audio_asset (
                asset_id, release_id, task_id, term_id, content_hash, object_key,
                etag, checksum, content_length, duration_ms, provider, model, voice,
                audio_format, sample_rate, asset_status, created_at
            ) VALUES
            <foreach collection="list" item="item" separator=",">
                (
                    #{item.assetId}, #{item.releaseId}, #{item.taskId}, #{item.termId},
                    #{item.contentHash}, #{item.objectKey}, #{item.etag}, #{item.checksum},
                    #{item.contentLength}, #{item.durationMs}, #{item.provider}, #{item.model},
                    #{item.voice}, #{item.audioFormat}, #{item.sampleRate},
                    #{item.assetStatus}, #{item.createdAt}
                )
            </foreach>
            </script>
            """)
    int insertBatch(List<MedicalTermAudioAssetEntity> entities);
}
