package com.sherwinzeng.mementomed.education.infrastructure.persistence.vocabulary;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * MyBatis read mapper joining assets exclusively through the active release pointer.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface MedicalTermAudioAssetQueryMapper {
    @Select("""
            <script>
            SELECT asset.term_id, asset.object_key
            FROM edu_speech_active_release active_release
            INNER JOIN edu_medical_term_audio_asset asset
                ON asset.release_id = active_release.release_id
            WHERE active_release.release_channel = #{channel}
              AND asset.asset_status = 'READY'
              AND asset.term_id IN
              <foreach collection="termIds" item="termId" open="(" separator="," close=")">
                  #{termId}
              </foreach>
            </script>
            """)
    List<MedicalTermAudioAssetRow> selectActiveByTermIds(
            @Param("channel") String channel,
            @Param("termIds") List<Long> termIds
    );
}
