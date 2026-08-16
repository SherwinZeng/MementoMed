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
 * MyBatis-Plus entity for server-side refresh token sessions.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("identity_refresh_token")
public class RefreshTokenEntity {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("token_id")
    private String tokenId;

    @TableField("token_family_id")
    private String tokenFamilyId;

    @TableField("token_hash")
    private String tokenHash;

    @TableField("login_provider")
    private String loginProvider;

    @TableField("sandbox")
    private Boolean sandbox;

    @TableField("client_type")
    private String clientType;

    @TableField("device_id")
    private String deviceId;

    @TableField("device_name")
    private String deviceName;

    @TableField("issued_at")
    private Instant issuedAt;

    @TableField("expires_at")
    private Instant expiresAt;

    @TableField("last_used_at")
    private Instant lastUsedAt;

    @TableField("revoked_at")
    private Instant revokedAt;

    @TableField("revoke_reason")
    private String revokeReason;

    @TableField("replaced_by_token_id")
    private String replacedByTokenId;

    @TableLogic(value = "0", delval = "1")
    @TableField("deleted")
    private Integer deleted;

    @TableField("created_at")
    private Instant createdAt;

    @TableField("updated_at")
    private Instant updatedAt;
}
