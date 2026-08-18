package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import java.time.Instant;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * Mapper providing locked release reads, optimistic updates, and atomic active-pointer switches.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface SpeechReleaseMapper extends BaseMapper<SpeechReleaseEntity> {
    @Select("SELECT * FROM edu_speech_release WHERE release_id = #{releaseId} FOR UPDATE")
    SpeechReleaseEntity selectByIdForUpdate(@Param("releaseId") String releaseId);

    @Update("""
            UPDATE edu_speech_release
            SET release_status = #{entity.releaseStatus},
                succeeded_task_count = #{entity.succeededTaskCount},
                reused_task_count = #{entity.reusedTaskCount},
                failed_task_count = #{entity.failedTaskCount},
                activated_at = #{entity.activatedAt},
                updated_at = #{entity.updatedAt},
                version = #{entity.version}
            WHERE release_id = #{entity.releaseId}
              AND version = #{expectedVersion}
            """)
    int updateOptimistically(
            @Param("entity") SpeechReleaseEntity entity,
            @Param("expectedVersion") long expectedVersion
    );

    @Insert("""
            INSERT INTO edu_speech_active_release (release_channel, release_id, activated_at)
            VALUES (#{channel}, #{releaseId}, #{activatedAt})
            ON DUPLICATE KEY UPDATE
                release_id = VALUES(release_id),
                activated_at = VALUES(activated_at)
            """)
    int upsertActiveRelease(
            @Param("channel") String channel,
            @Param("releaseId") String releaseId,
            @Param("activatedAt") Instant activatedAt
    );
}
