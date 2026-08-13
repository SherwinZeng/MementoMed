package com.sherwinzeng.mementomed.identity.infrastructure.persistence.auth;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for server-side refresh token sessions.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface RefreshTokenMapper extends BaseMapper<RefreshTokenEntity> {
}
