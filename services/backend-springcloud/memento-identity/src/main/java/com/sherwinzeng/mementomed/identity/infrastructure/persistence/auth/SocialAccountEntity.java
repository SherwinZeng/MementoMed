package com.sherwinzeng.mementomed.identity.infrastructure.persistence.auth;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for third-party social account bindings.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("identity_social_account")
public class SocialAccountEntity {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("provider")
    private String provider;

    @TableField("provider_user_id_hash")
    private String providerUserIdHash;

    @TableField("provider_user_id_encrypted")
    private String providerUserIdEncrypted;

    @TableField("provider_open_id")
    private String providerOpenId;

    @TableField("provider_union_id")
    private String providerUnionId;

    @TableField("provider_display_name")
    private String providerDisplayName;

    @TableField("provider_avatar_url")
    private String providerAvatarUrl;

    @TableField("sandbox")
    private Boolean sandbox;

    @TableField("bound_at")
    private Instant boundAt;

    @TableField("last_login_at")
    private Instant lastLoginAt;

    @TableLogic(value = "0", delval = "1")
    @TableField("deleted")
    private Integer deleted;

    @TableField("created_at")
    private Instant createdAt;

    @TableField("updated_at")
    private Instant updatedAt;
}
