package com.sherwinzeng.mementomed.identity.infrastructure.persistence.auth;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for third-party social account bindings.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface SocialAccountMapper extends BaseMapper<SocialAccountEntity> {
}
