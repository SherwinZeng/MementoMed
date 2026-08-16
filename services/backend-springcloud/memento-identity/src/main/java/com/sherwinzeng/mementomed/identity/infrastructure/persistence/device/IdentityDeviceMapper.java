package com.sherwinzeng.mementomed.identity.infrastructure.persistence.device;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for identity devices.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface IdentityDeviceMapper extends BaseMapper<IdentityDeviceEntity> {
}
