package com.sherwinzeng.mementomed.identity.infrastructure.persistence.phone;

import java.time.Instant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * MyBatis-Plus entity for verified phone login credentials.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@TableName("identity_phone_credential")
public class PhoneCredentialEntity {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("phone_number_hash")
    private String phoneNumberHash;

    @TableField("phone_number_encrypted")
    private String phoneNumberEncrypted;

    @TableField("verified")
    private Boolean verified;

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
