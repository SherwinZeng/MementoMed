package com.sherwinzeng.mementomed.identity.infrastructure.persistence.avatar;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;

import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for identity avatar lifecycle persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("identity_avatar_asset")
public class IdentityAvatarAssetEntity {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("asset_id")
    private String assetId;

    @TableField("user_id")
    private Long userId;

    @TableField("object_key")
    private String objectKey;

    @TableField("public_url")
    private String publicUrl;

    @TableField("content_type")
    private String contentType;

    @TableField("content_length")
    private Long contentLength;

    @TableField("asset_status")
    private String assetStatus;

    @TableField("active_marker")
    private Integer activeMarker;

    @TableField("failure_reason")
    private String failureReason;

    @Version
    @TableField("version")
    private Integer version;

    @TableField("activated_at")
    private Instant activatedAt;

    @TableField("retirement_requested_at")
    private Instant retirementRequestedAt;

    @TableField("retired_at")
    private Instant retiredAt;

    @TableField("created_at")
    private Instant createdAt;

    @TableField("updated_at")
    private Instant updatedAt;
}
