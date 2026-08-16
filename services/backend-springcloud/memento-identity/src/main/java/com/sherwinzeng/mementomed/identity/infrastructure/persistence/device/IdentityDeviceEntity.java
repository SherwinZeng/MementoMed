package com.sherwinzeng.mementomed.identity.infrastructure.persistence.device;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for account-scoped identity devices.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("identity_device")
public class IdentityDeviceEntity {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("public_device_id")
    private String publicDeviceId;

    @TableField("user_id")
    private Long userId;

    @TableField("installation_id_hash")
    private String installationIdHash;

    @TableField("device_name")
    private String deviceName;

    @TableField("client_type")
    private String clientType;

    @TableField("trust_status")
    private String trustStatus;

    @TableField("device_status")
    private String deviceStatus;

    @TableField("first_seen_at")
    private Instant firstSeenAt;

    @TableField("last_active_at")
    private Instant lastActiveAt;

    @TableField("trusted_at")
    private Instant trustedAt;

    @TableField("revoked_at")
    private Instant revokedAt;

    @Version
    @TableField("version")
    private Integer version;

    @TableLogic(value = "0", delval = "1")
    @TableField("deleted")
    private Integer deleted;

    @TableField("created_at")
    private Instant createdAt;

    @TableField("updated_at")
    private Instant updatedAt;
}
