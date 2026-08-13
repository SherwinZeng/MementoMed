package com.sherwinzeng.mementomed.identity.infrastructure.persistence.phone;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for verified phone login credentials.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface PhoneCredentialMapper extends BaseMapper<PhoneCredentialEntity> {
}
