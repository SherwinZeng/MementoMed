package com.sherwinzeng.mementomed.identity.infrastructure.persistence.avatar;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for identity avatar assets.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface IdentityAvatarAssetMapper extends BaseMapper<IdentityAvatarAssetEntity> {
    /**
     * Persists the complete mutable lifecycle snapshot, including intentional null values.
     *
     * @param entity avatar lifecycle snapshot
     * @return one when the optimistic version matched, otherwise zero
     */
    @Update("""
            UPDATE identity_avatar_asset
            SET object_key = #{entity.objectKey},
                public_url = #{entity.publicUrl},
                content_type = #{entity.contentType},
                content_length = #{entity.contentLength},
                asset_status = #{entity.assetStatus},
                active_marker = #{entity.activeMarker},
                failure_reason = #{entity.failureReason},
                version = version + 1,
                activated_at = #{entity.activatedAt},
                retirement_requested_at = #{entity.retirementRequestedAt},
                retired_at = #{entity.retiredAt},
                updated_at = #{entity.updatedAt}
            WHERE id = #{entity.id}
              AND version = #{entity.version}
            """)
    int updateLifecycle(@Param("entity") IdentityAvatarAssetEntity entity);
}
